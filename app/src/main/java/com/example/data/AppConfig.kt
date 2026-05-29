package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_config")
data class AppConfig(
    @PrimaryKey val id: Int = 1,
    val operatorId: String = "",
    val linha: String = "L01",
    val posicao: String = "",
    val meta: Int = 1000,
    val master: Int = 2,
    val isRunning: Boolean = false,
    val elapsedSeconds: Int = 0
)
