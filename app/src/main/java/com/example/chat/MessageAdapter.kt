package com.example.chat

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.chat.databinding.ItemMessageReceivedBinding
import com.example.chat.databinding.ItemMessageSentBinding
import java.text.SimpleDateFormat
import java.util.*

class MessageAdapter(
    private val messages: MutableList<Message>,
    private val currentUserId: String
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val TYPE_SENT = 1      // Message que j'ai envoyé
        const val TYPE_RECEIVED = 2  // Message reçu
    }

    // ViewHolder pour les messages envoyés
    inner class SentViewHolder(val binding: ItemMessageSentBinding) :
        RecyclerView.ViewHolder(binding.root)

    // ViewHolder pour les messages reçus
    inner class ReceivedViewHolder(val binding: ItemMessageReceivedBinding) :
        RecyclerView.ViewHolder(binding.root)

    // Détermine le type de vue selon l'expéditeur
    override fun getItemViewType(position: Int): Int {
        return if (messages[position].senderId == currentUserId) TYPE_SENT else TYPE_RECEIVED
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_SENT) {
            val b = ItemMessageSentBinding.inflate(
                LayoutInflater.from(parent.context), parent, false)
            SentViewHolder(b)
        } else {
            val b = ItemMessageReceivedBinding.inflate(
                LayoutInflater.from(parent.context), parent, false)
            ReceivedViewHolder(b)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val msg = messages[position]
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        val time = sdf.format(Date(msg.timestamp))

        if (holder is SentViewHolder) {
            holder.binding.tvMessageText.text = msg.text
            holder.binding.tvMessageTime.text = time
        } else if (holder is ReceivedViewHolder) {
            holder.binding.tvMessageText.text = msg.text
            holder.binding.tvMessageTime.text = time
        }
    }

    override fun getItemCount() = messages.size

    fun addMessage(message: Message) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }
}