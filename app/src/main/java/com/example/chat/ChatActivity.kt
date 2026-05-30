package com.example.chat

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.chat.databinding.ActivityChatBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.util.UUID

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private lateinit var adapter: MessageAdapter

    private var messagesListener: ChildEventListener? = null
    private var receiverStatusListener: ValueEventListener? = null

    private lateinit var chatId: String
    private lateinit var receiverId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        // Bouton retour dans la toolbar
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference

        val currentUid = auth.currentUser!!.uid

        // Récupère les infos du destinataire depuis UsersActivity
        receiverId = intent.getStringExtra("receiverId") ?: ""
        val receiverName = intent.getStringExtra("receiverName") ?: "Inconnu"
        val receiverOnline = intent.getBooleanExtra("receiverOnline", false)

        // Génère un ID de conversation unique et identique des 2 côtés
        // Ex: si uid1 = "BBB" et uid2 = "AAA" → chatId = "AAA_BBB" toujours
        chatId = if (currentUid < receiverId) {
            "${currentUid}_${receiverId}"
        } else {
            "${receiverId}_${currentUid}"
        }

        // Affiche le nom du destinataire dans la toolbar
        binding.tvReceiverName.text = receiverName

        // Affiche le statut initial reçu depuis UsersActivity
        updateOnlineStatus(receiverOnline)

        // Écoute en temps réel le statut en ligne du destinataire
        listenToReceiverStatus()

        // Initialise le RecyclerView
        // stackFromEnd = true : les messages partent du bas comme WhatsApp
        val layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        adapter = MessageAdapter(mutableListOf(), currentUid)
        binding.recyclerMessages.layoutManager = layoutManager
        binding.recyclerMessages.adapter = adapter

        // Charge les messages existants et écoute les nouveaux
        loadMessages()

        // Quand l'utilisateur clique sur le champ de texte
        // → scrolle vers le dernier message après ouverture du clavier
        binding.etMessage.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.recyclerMessages.postDelayed({
                    if (adapter.itemCount > 0) {
                        binding.recyclerMessages.scrollToPosition(adapter.itemCount - 1)
                    }
                }, 300)
            }
        }

        // Envoi du message au clic sur le bouton envoyer
        binding.btnSend.setOnClickListener {
            val text = binding.etMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                sendMessage(text, currentUid)
                binding.etMessage.setText("") // Vide le champ après envoi
            }
        }

        // Envoi du message en appuyant sur Entrée du clavier
        binding.etMessage.setOnEditorActionListener { _, _, _ ->
            val text = binding.etMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                sendMessage(text, currentUid)
                binding.etMessage.setText("")
            }
            true
        }
    }
    // Met à jour le texte du statut dans la toolbar
    private fun updateOnlineStatus(online: Boolean) {
        if (online) {
            binding.tvOnlineStatus.text = "En ligne"
            binding.tvOnlineStatus.setTextColor(
                resources.getColor(android.R.color.white, theme)
            )
        } else {
            binding.tvOnlineStatus.text = "Hors ligne"
            binding.tvOnlineStatus.setTextColor(
                android.graphics.Color.parseColor("#B0BEC5")
            )
        }
    }

    // Écoute en temps réel les changements de statut du destinataire
    private fun listenToReceiverStatus() {
        receiverStatusListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val online = snapshot.child("online")
                    .getValue(Boolean::class.java) ?: false
                updateOnlineStatus(online)
            }
            override fun onCancelled(error: DatabaseError) {}
        }

        database.child("users")
            .child(receiverId)
            .addValueEventListener(receiverStatusListener!!)
    }

    // Envoie un message et le sauvegarde dans Firebase
    private fun sendMessage(text: String, senderId: String) {
        val messageId = UUID.randomUUID().toString()
        val message = Message(
            messageId = messageId,
            senderId = senderId,
            receiverId = receiverId,
            text = text,
            timestamp = System.currentTimeMillis()
        )

        // Sauvegarde sous /messages/{chatId}/{messageId}
        database.child("messages")
            .child(chatId)
            .child(messageId)
            .setValue(message)
            .addOnFailureListener {
                // Affiche une erreur si l'envoi échoue
                android.widget.Toast.makeText(
                    this,
                    "Erreur d'envoi du message",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
    }

    // Charge les messages et écoute les nouveaux en temps réel
    private fun loadMessages() {
        messagesListener = object : ChildEventListener {

            // Appelé pour chaque message existant + chaque nouveau message
            override fun onChildAdded(
                snapshot: DataSnapshot,
                previousChildName: String?
            ) {
                val message = snapshot.getValue(Message::class.java) ?: return
                adapter.addMessage(message)

                // Scroll automatique vers le bas à chaque nouveau message
                binding.recyclerMessages.scrollToPosition(adapter.itemCount - 1)
            }

            override fun onChildChanged(s: DataSnapshot, p: String?) {}
            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(s: DataSnapshot, p: String?) {}
            override fun onCancelled(error: DatabaseError) {
                android.widget.Toast.makeText(
                    this@ChatActivity,
                    "Erreur de chargement : ${error.message}",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }

        // orderByChild("timestamp") garantit l'ordre chronologique
        database.child("messages")
            .child(chatId)
            .orderByChild("timestamp")
            .addChildEventListener(messagesListener!!)
    }

    // Bouton retour de la toolbar
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    override fun onDestroy() {
        super.onDestroy()

        // Détache les listeners pour éviter les fuites mémoire
        messagesListener?.let {
            database.child("messages")
                .child(chatId)
                .removeEventListener(it)
        }

        receiverStatusListener?.let {
            database.child("users")
                .child(receiverId)
                .removeEventListener(it)
        }
    }
}