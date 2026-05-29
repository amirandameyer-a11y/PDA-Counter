package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppConfig
import com.example.data.AppDatabase
import com.example.data.ScanRecord
import com.example.data.ScanRepository
import com.example.data.User
import com.example.data.HistoryRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class AppScreen {
    LOGIN,
    REGISTER,
    MAIN_SCAN
}

class ScanViewModel(
    application: Application,
    private val repository: ScanRepository
) : AndroidViewModel(application) {

    private val _currentScreen = MutableStateFlow(AppScreen.LOGIN)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    val allUsers: StateFlow<List<User>> = repository.allUsersFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val appConfig: StateFlow<AppConfig> = repository.appConfigFlow
        .map { it ?: AppConfig() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppConfig()
        )

    val uniqueScanCount: StateFlow<Int> = repository.uniqueScanCountFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val allScans: StateFlow<List<ScanRecord>> = repository.allScansFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allHistory: StateFlow<List<HistoryRecord>> = repository.allHistoryFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _clockSeconds = MutableStateFlow(0)
    val clockState: StateFlow<String> = _clockSeconds
        .map { totalSeconds ->
            val hours = totalSeconds / 3600
            val minutes = (totalSeconds % 3600) / 60
            val seconds = totalSeconds % 60
            String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "00:00:00"
        )

    private var lastScanTimeMillis = System.currentTimeMillis()

    init {
        // Sync in-memory clock with DB of previous session when config initially loads/changes
        // Also reset inactivity timer when clock is started manually or automatically.
        viewModelScope.launch {
            var wasRunning = false
            appConfig.collect { config ->
                if (!config.isRunning) {
                    _clockSeconds.value = config.elapsedSeconds
                } else if (!wasRunning) {
                    // Just transitioned to active/running
                    lastScanTimeMillis = System.currentTimeMillis()
                }
                wasRunning = config.isRunning
            }
        }

        // Observe scans to reset inactivity timer whenever a scan is added
        viewModelScope.launch {
            allScans.collect {
                lastScanTimeMillis = System.currentTimeMillis()
            }
        }

        // Extremely precise ticking loop running completely in memory with inactivity auto-pause
        viewModelScope.launch {
            while (true) {
                delay(1000)
                val config = appConfig.value
                if (config.isRunning) {
                    val idleTimeSecs = (System.currentTimeMillis() - lastScanTimeMillis) / 1000
                    if (idleTimeSecs >= 10) {
                        // More than 10 seconds without scans -> auto-pause!
                        launch(Dispatchers.IO) {
                            try {
                                val currentConfig = repository.getAppConfig()
                                if (currentConfig.isRunning) {
                                    repository.saveAppConfig(currentConfig.copy(isRunning = false, elapsedSeconds = _clockSeconds.value))
                                }
                            } catch (e: Exception) {
                                // ignore
                            }
                        }
                    } else {
                        _clockSeconds.value += 1
                        val currentSecs = _clockSeconds.value
                        // Asynchronously save to Room DB on Dispatchers.IO to completely avoid main thread or coroutine clock lag
                        launch(Dispatchers.IO) {
                            try {
                                val currentConfig = repository.getAppConfig()
                                if (currentConfig.isRunning) {
                                    repository.saveAppConfig(currentConfig.copy(elapsedSeconds = currentSecs))
                                }
                            } catch (e: Exception) {
                                // ignore background IO exceptions
                            }
                        }
                    }
                }
            }
        }

        // Initialize default app config in database if not present
        viewModelScope.launch {
            val config = repository.getAppConfig()
            if (config.id != 1) {
                repository.saveAppConfig(AppConfig(id = 1))
            }
        }

        // Initialize default admin user if database is empty
        viewModelScope.launch {
            if (repository.getUserCount() == 0) {
                repository.insertUser(
                    User(
                        name = "Admin",
                        role = "Administrador",
                        email = "admin@pda.com",
                        accountType = "ADMIN",
                        password = "admin",
                        pin = "1234"
                    )
                )
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun login(username: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val user = repository.getUserByName(username.trim())
            if (user != null) {
                if (user.password == password) {
                    _currentUser.value = user
                    val currentConfig = repository.getAppConfig()
                    repository.saveAppConfig(
                        currentConfig.copy(
                            operatorId = user.name,
                            meta = 0,
                            master = 0
                        )
                    )
                    _currentScreen.value = AppScreen.MAIN_SCAN
                    onSuccess()
                } else {
                    onError("Senha incorreta.")
                }
            } else {
                onError("Usuário não encontrado.")
            }
        }
    }

    fun registerUser(
        name: String,
        role: String,
        email: String,
        accountType: String,
        password: String,
        pin: String,
        equipe: String,
        tecnico: String,
        supervisor: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            if (name.isBlank() || role.isBlank() || email.isBlank() || password.isBlank() || pin.length != 4 || equipe.isBlank()) {
                onError("Preencha todos os campos do cadastro com dados válidos (PIN deve ter 4 dígitos e Equipe selecionada).")
                return@launch
            }
            val existingName = repository.getUserByName(name.trim())
            if (existingName != null) {
                onError("Este nome de usuário já está cadastrado.")
                return@launch
            }
            val existingEmail = repository.getUserByEmail(email.trim())
            if (existingEmail != null) {
                onError("Este e-mail já está cadastrado.")
                return@launch
            }
            val newUser = User(
                name = name.trim(),
                role = role.trim(),
                email = email.trim(),
                accountType = accountType,
                password = password,
                pin = pin,
                equipe = equipe,
                tecnico = tecnico,
                supervisor = supervisor
            )
            val id = repository.insertUser(newUser)
            if (id > 0) {
                onSuccess()
            } else {
                onError("Erro ao salvar o novo usuário.")
            }
        }
    }

    fun registerFromAdminUser(user: User, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            if (user.name.isBlank() || user.role.isBlank() || user.email.isBlank() || user.password.isBlank() || user.pin.length != 4) {
                onError("Preencha todos os campos com dados válidos.")
                return@launch
            }
            val existingName = repository.getUserByName(user.name.trim())
            if (existingName != null) {
                onError("Nome de usuário já cadastrado.")
                return@launch
            }
            val existingEmail = repository.getUserByEmail(user.email.trim())
            if (existingEmail != null) {
                onError("E-mail já cadastrado.")
                return@launch
            }
            repository.insertUser(user)
            onSuccess()
        }
    }

    fun forgotPassword(username: String, pin: String, newPass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val user = repository.getUserByName(username.trim())
            if (user == null) {
                onError("Usuário não encontrado.")
                return@launch
            }
            if (user.pin != pin) {
                onError("PIN de desbloqueio incorreto.")
                return@launch
            }
            if (newPass.isBlank()) {
                onError("Digite a nova senha.")
                return@launch
            }
            val updated = user.copy(password = newPass)
            repository.updateUser(updated)
            if (_currentUser.value?.id == user.id) {
                _currentUser.value = updated
            }
            onSuccess()
        }
    }

    fun updateUserData(user: User, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            if (user.name.isBlank() || user.role.isBlank() || user.email.isBlank() || user.password.isBlank() || user.pin.length != 4) {
                onError("Preencha todos os campos de forma válida.")
                return@launch
            }
            repository.updateUser(user)
            if (_currentUser.value?.id == user.id) {
                _currentUser.value = user
                val currentConfig = repository.getAppConfig()
                repository.saveAppConfig(currentConfig.copy(operatorId = user.name))
            }
            onSuccess()
        }
    }

    fun deleteUser(user: User) {
        viewModelScope.launch {
            repository.deleteUser(user)
            if (_currentUser.value?.id == user.id) {
                logout()
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _currentScreen.value = AppScreen.LOGIN
        viewModelScope.launch {
            val current = repository.getAppConfig()
            repository.saveAppConfig(current.copy(isRunning = false, elapsedSeconds = _clockSeconds.value))
        }
    }

    fun setOperatorId(opId: String) {
        val filtered = opId.filter { it.isLetterOrDigit() || it.isWhitespace() }.take(30)
        viewModelScope.launch {
            val current = repository.getAppConfig()
            repository.saveAppConfig(current.copy(operatorId = filtered))
        }
    }

    fun setLinha(linha: String) {
        viewModelScope.launch {
            val current = repository.getAppConfig()
            repository.saveAppConfig(current.copy(linha = linha))
        }
    }

    fun setPosicao(pos: String) {
        viewModelScope.launch {
            val current = repository.getAppConfig()
            repository.saveAppConfig(current.copy(posicao = pos))
        }
    }

    fun setMeta(metaString: String) {
        val parsed = metaString.filter { it.isDigit() }.take(8)
        val metaVal = parsed.toIntOrNull() ?: 0
        viewModelScope.launch {
            val current = repository.getAppConfig()
            repository.saveAppConfig(current.copy(meta = metaVal))
        }
    }

    fun setMaster(masterString: String) {
        val parsed = masterString.filter { it.isDigit() }.take(2)
        val masterVal = parsed.toIntOrNull() ?: 0
        viewModelScope.launch {
            val current = repository.getAppConfig()
            repository.saveAppConfig(current.copy(master = masterVal))
        }
    }

    fun toggleRunning() {
        viewModelScope.launch {
            val current = repository.getAppConfig()
            val newState = !current.isRunning
            if (newState) {
                lastScanTimeMillis = System.currentTimeMillis()
                _clockSeconds.value = current.elapsedSeconds
                repository.saveAppConfig(current.copy(isRunning = true))
            } else {
                repository.saveAppConfig(current.copy(isRunning = false, elapsedSeconds = _clockSeconds.value))
            }
        }
    }

    fun simulateBarcodeScan(barcode: String) {
        viewModelScope.launch {
            val config = repository.getAppConfig()
            if (config.isRunning) {
                repository.insertScanIfUnique(barcode)
            }
        }
    }

    fun clearAllScans() {
        viewModelScope.launch {
            repository.clearAllScans()
        }
    }

    fun saveSessionToHistory(moodIndex: Int) {
        viewModelScope.launch {
            val currentConfig = repository.getAppConfig()
            val uniqueCount = uniqueScanCount.value
            val delivery = if (currentConfig.meta > 0) {
                (uniqueCount.toDouble() / currentConfig.meta.toDouble() * 100.0)
            } else {
                0.0
            }
            val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
            val record = HistoryRecord(
                date = dateStr,
                operatorName = _currentUser.value?.name ?: currentConfig.operatorId.ifEmpty { "Sistema" },
                meta = currentConfig.meta,
                master = currentConfig.master,
                totalScans = uniqueCount,
                deliveryPercentage = delivery,
                activeTime = clockState.value,
                moodIndex = moodIndex
            )
            repository.insertHistory(record)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun resetAllState() {
        viewModelScope.launch {
            _clockSeconds.value = 0
            repository.clearAllScans()
            repository.saveAppConfig(
                AppConfig(
                    id = 1,
                    operatorId = _currentUser.value?.name ?: "",
                    linha = "",
                    posicao = "",
                    meta = 0,
                    master = 0,
                    isRunning = false,
                    elapsedSeconds = 0
                )
            )
        }
    }

    class Factory(
        private val application: Application,
        private val repository: ScanRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ScanViewModel::class.java)) {
                return ScanViewModel(application, repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
