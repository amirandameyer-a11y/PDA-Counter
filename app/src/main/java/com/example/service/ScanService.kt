package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.data.AppDatabase
import com.example.data.ScanRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class ScanService : Service() {
    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)
    private lateinit var repository: ScanRepository

    private var scanReceiver: BroadcastReceiver? = null

    override fun onCreate() {
        super.onCreate()
        val db = AppDatabase.getDatabase(this)
        repository = ScanRepository(db.scanDao(), db.userDao(), db.historyDao())

        createNotificationChannel()
        val notification = createNotification("Scanner MT90 Ativo", "Aguardando leituras do coletor...")
        startForeground(NOTIFICATION_ID, notification)

        registerScannerReceiver()
        Log.d("ScanService", "ScanService Created successfully")
    }

    private fun registerScannerReceiver() {
        val actions = listOf(
            "nlscan.action.SCANNER_RESULT",
            "android.intent.action.SCANRESULT",
            "com.android.server.scannerservice.broadcast",
            "com.android.scanservice.output.string",
            "com.barcode.sendBroadcast",
            "com.symbol.datawedge.api_RESULT_ACTION",
            "com.symbol.datawedge.ACTION",
            "com.symbol.datawedge.scan",
            "com.symbol.action.BARCODE",
            "action.BARCODE",
            "com.android.scanservice.barcode",
            "com.honeywell.decode.action",
            "com.honeywell.decodestate",
            "com.honeywell.shared",
            "barcode.action.SCAN",
            "com.scan.on_scan",
            "com.seuic.android.QueryScannedCode",
            "android.intent.action.BARCODE_RESULT"
        )

        scanReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action in actions) {
                    val barcode = intent.getStringExtra("SCAN_BARCODE1")
                        ?: intent.getStringExtra("scan_result")
                        ?: intent.getStringExtra("barcode_string")
                        ?: intent.getStringExtra("value")
                        ?: intent.getStringExtra("data")
                        ?: intent.getStringExtra("barcode")
                        ?: intent.getStringExtra("barcode_data")
                        ?: intent.getStringExtra("scanned_code")
                        ?: intent.getStringExtra("code")
                        ?: intent.getStringExtra("com.symbol.datawedge.data_string")
                        ?: intent.getStringExtra("com.symbol.datawedge.barcode_string")
                        ?: intent.getByteArrayExtra("com.symbol.datawedge.decode_data")?.toString(Charsets.UTF_8)
                    
                    Log.d("ScanService", "Scanner Broadcast received: action=${intent.action}, barcode=$barcode")
                    
                    if (barcode != null && barcode.isNotBlank()) {
                        serviceScope.launch {
                            val isSaved = repository.insertScanIfUnique(barcode)
                            if (isSaved) {
                                Log.d("ScanService", "Barcode counted: $barcode")
                            } else {
                                Log.d("ScanService", "Barcode ignored or already exists: $barcode")
                            }
                        }
                    }
                }
            }
        }
        
        val filter = IntentFilter()
        actions.forEach { action ->
            filter.addAction(action)
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(scanReceiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                registerReceiver(scanReceiver, filter)
            }
        } else {
            registerReceiver(scanReceiver, filter)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        scanReceiver?.let {
            try {
                unregisterReceiver(it)
            } catch (e: Exception) {
                Log.e("ScanService", "Receiver error during destruction", e)
            }
        }
        serviceScope.cancel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Scanner Newland MT90",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notificação para manter o coletor de leituras ativo"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(serviceChannel)
        }
    }

    private fun createNotification(title: String, text: String): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "ScanServiceChannel"
        const val NOTIFICATION_ID = 1001
    }
}
