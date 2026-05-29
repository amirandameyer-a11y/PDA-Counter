package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanDao {
    @Query("SELECT * FROM app_config WHERE id = 1")
    fun getAppConfigFlow(): Flow<AppConfig?>

    @Query("SELECT * FROM app_config WHERE id = 1")
    suspend fun getAppConfig(): AppConfig?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateConfig(config: AppConfig)

    @Query("SELECT * FROM scan_records ORDER BY timestamp DESC")
    fun getAllScansFlow(): Flow<List<ScanRecord>>

    @Query("SELECT COUNT(DISTINCT barcode) FROM scan_records")
    fun getUniqueScanCountFlow(): Flow<Int>

    @Query("SELECT EXISTS(SELECT 1 FROM scan_records WHERE barcode = :barcode LIMIT 1)")
    suspend fun hasBarcodeBeenScanned(barcode: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertScan(scan: ScanRecord): Long

    @Query("DELETE FROM scan_records")
    suspend fun clearScans()
}
