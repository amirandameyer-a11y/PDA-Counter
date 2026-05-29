package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val role: String, // Função
    val email: String, // E-mail
    val accountType: String, // "OPER" or "ADMIN"
    val password: String, // Senha
    val pin: String, // Pin de desbloqueio (4 digits)
    val equipe: String = "",
    val tecnico: String = "",
    val supervisor: String = ""
)
