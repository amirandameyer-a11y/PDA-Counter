package com.example.data

import kotlinx.coroutines.flow.Flow

class ScanRepository(
    private val scanDao: ScanDao,
    private val userDao: UserDao,
    private val historyDao: HistoryDao
) {
    val appConfigFlow: Flow<AppConfig?> = scanDao.getAppConfigFlow()
    val allScansFlow: Flow<List<ScanRecord>> = scanDao.getAllScansFlow()
    val uniqueScanCountFlow: Flow<Int> = scanDao.getUniqueScanCountFlow()
    val allHistoryFlow: Flow<List<HistoryRecord>> = historyDao.getAllHistoryFlow()

    suspend fun insertHistory(record: HistoryRecord) {
        historyDao.insertHistory(record)
    }

    suspend fun clearHistory() {
        historyDao.clearHistory()
    }

    suspend fun getAppConfig(): AppConfig {
        return scanDao.getAppConfig() ?: AppConfig()
    }

    suspend fun saveAppConfig(config: AppConfig) {
        scanDao.insertOrUpdateConfig(config)
    }

    suspend fun updateIsRunning(isRunning: Boolean) {
        val current = getAppConfig()
        scanDao.insertOrUpdateConfig(current.copy(isRunning = isRunning))
    }

    suspend fun insertScanIfUnique(barcode: String): Boolean {
        var config = getAppConfig()
        val cleanedBarcode = barcode.trim()
        if (cleanedBarcode.isEmpty()) return false

        // Automatically wake up the timer to running status when a scan occurs
        if (!config.isRunning) {
            config = config.copy(isRunning = true)
            saveAppConfig(config)
        }
        
        val alreadyExists = scanDao.hasBarcodeBeenScanned(cleanedBarcode)
        if (!alreadyExists) {
            val record = ScanRecord(
                barcode = cleanedBarcode,
                operatorId = config.operatorId,
                linha = config.linha,
                posicao = config.posicao
            )
            val rowId = scanDao.insertScan(record)
            return rowId > 0
        }
        return false
    }

    suspend fun clearAllScans() {
        scanDao.clearScans()
    }

    // User operations
    val allUsersFlow: Flow<List<User>> = userDao.getAllUsersFlow()
    suspend fun getAllUsers(): List<User> = userDao.getAllUsers()
    suspend fun getUserByEmail(email: String): User? = userDao.getUserByEmail(email)
    suspend fun getUserByName(name: String): User? = userDao.getUserByName(name)
    suspend fun getUserById(id: Long): User? = userDao.getUserById(id)
    suspend fun insertUser(user: User): Long = userDao.insertUser(user)
    suspend fun updateUser(user: User) = userDao.updateUser(user)
    suspend fun deleteUser(user: User) = userDao.deleteUser(user)
    suspend fun getUserCount(): Int = userDao.getUserCount()
}
