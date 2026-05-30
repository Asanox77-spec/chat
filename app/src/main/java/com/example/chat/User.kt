package com.example.chat

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
// Modèle représentant un utilisateur dans Firebase
data class User(
    val uid: String = "",
    val email: String = "",
    val username: String = "",
    val online: Boolean = false,      // true = en ligne
    val lastSeen: Long = 0L           // timestamp dernière connexion
)