package com.example.chat

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// Modèle représentant un message dans Firebase
data class Message(
    val messageId: String = "",
    val senderId: String = "",        // UID de l'expéditeur
    val receiverId: String = "",      // UID du destinataire
    val text: String = "",
    val timestamp: Long = 0L          // Pour trier les messages par ordre chronologique
)