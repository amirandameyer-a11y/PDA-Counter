package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history_records")
data class HistoryRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,          // e.g. "24/05/2026"
    val operatorName: String,  // operator name who worked this session
    val meta: Int,
    val master: Int,
    val totalScans: Int,       // Unique reads
    val deliveryPercentage: Double, // Entrega %
    val activeTime: String,    // e.g. "01:23:45"
    val moodIndex: Int         // Mood emoji representation (0-4)
)
