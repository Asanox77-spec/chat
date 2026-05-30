package com.example.chat

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.chat.databinding.ItemUserBinding
import java.text.SimpleDateFormat
import java.util.*

class UsersAdapter(
    private val users: MutableList<User>,
    private val onClick: (User) -> Unit
) : RecyclerView.Adapter<UsersAdapter.UserViewHolder>() {

    // Liste complète (ne change jamais)
    private val allUsers = mutableListOf<User>()

    inner class UserViewHolder(val binding: ItemUserBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemUserBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        val b = holder.binding

        b.tvInitial.text = user.username.firstOrNull()?.uppercase() ?: "?"
        b.tvUsername.text = user.username

        if (user.online) {
            b.tvStatus.text = "En ligne"
            b.tvStatus.setTextColor(Color.parseColor("#4CAF50"))
            b.viewOnlineIndicator.setBackgroundResource(R.drawable.circle_online_green)
        } else {
            val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
            val lastSeen = sdf.format(Date(user.lastSeen))
            b.tvStatus.text = "Vu à $lastSeen"
            b.tvStatus.setTextColor(Color.parseColor("#9E9E9E"))
            b.viewOnlineIndicator.setBackgroundResource(R.drawable.circle_online_grey)
        }

        holder.itemView.setOnClickListener { onClick(user) }
    }

    override fun getItemCount() = users.size

    // Appelée quand Firebase charge les users
    fun updateUsers(newUsers: List<User>) {
        allUsers.clear()
        allUsers.addAll(newUsers)
        users.clear()
        users.addAll(newUsers)
        notifyDataSetChanged()
    }

    // Filtre la liste selon le texte saisi
    fun filter(query: String) {
        users.clear()
        if (query.isEmpty()) {
            // Si recherche vide → affiche tout
            users.addAll(allUsers)
        } else {
            // Filtre par nom (insensible à la casse)
            val lowerQuery = query.lowercase().trim()
            users.addAll(
                allUsers.filter { user ->
                    user.username.lowercase().contains(lowerQuery)
                }
            )
        }
        notifyDataSetChanged()
    }
}