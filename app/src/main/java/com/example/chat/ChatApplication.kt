package com.example.chat

import android.app.Application
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue

class ChatApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        val auth = FirebaseAuth.getInstance()
        val uid = auth.currentUser?.uid ?: return

        val userRef = FirebaseDatabase.getInstance()
            .getReference("users").child(uid)

        // onDisconnect : Firebase exécute automatiquement ceci
        // quand l'utilisateur perd la connexion (ferme l'app, réseau coupé)
        userRef.onDisconnect().updateChildren(
            mapOf(
                "online" to false,
                "lastSeen" to ServerValue.TIMESTAMP // Timestamp serveur précis
            )
        )

        // Marque en ligne immédiatement
        userRef.updateChildren(mapOf("online" to true))
    }
}