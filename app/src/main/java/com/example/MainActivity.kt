package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.data.AppDatabase
import com.example.data.ScanRepository
import com.example.service.ScanService
import com.example.ui.ScanScreen
import com.example.ui.ScanViewModel
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: ScanViewModel

    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        // Handle post-notification callback gracefully
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getDatabase(applicationContext)
        val repository = ScanRepository(database.scanDao(), database.userDao(), database.historyDao())
        
        viewModel = ScanViewModel(application, repository)

        // Prompt for notification permissions in modern Android versions
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        // Active State Synchronizer: Toggles Foreground ScanService dynamically
        lifecycleScope.launch {
            viewModel.appConfig.collectLatest { config ->
                val serviceIntent = Intent(this@MainActivity, ScanService::class.java)
                if (config.isRunning) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        try {
                            startForegroundService(serviceIntent)
                        } catch (e: Exception) {
                            // Suppress block/retry if running in limited sandbox
                            startService(serviceIntent)
                        }
                    } else {
                        startService(serviceIntent)
                    }
                } else {
                    stopService(serviceIntent)
                }
            }
        }

        setContent {
            MyApplicationTheme {
                ScanScreen(viewModel = viewModel)
            }
        }
    }
}
