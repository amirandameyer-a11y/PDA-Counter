package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_records")
data class ScanRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val barcode: String,
    val timestamp: Long = System.currentTimeMillis(),
    val operatorId: String = "",
    val linha: String = "",
    val posicao: String = ""
)
