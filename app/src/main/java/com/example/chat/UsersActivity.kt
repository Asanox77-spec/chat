package com.example.chat

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.chat.databinding.ActivityUsersBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class UsersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUsersBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private lateinit var adapter: UsersAdapter
    private var usersListener: ValueEventListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUsersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference

        adapter = UsersAdapter(mutableListOf()) { selectedUser ->
            openChat(selectedUser)
        }
        binding.recyclerUsers.layoutManager = LinearLayoutManager(this)
        binding.recyclerUsers.adapter = adapter

        loadUsers()

        // Écoute ce que l'utilisateur tape dans la recherche
        binding.searchView.setOnQueryTextListener(
            object : SearchView.OnQueryTextListener {

                // Appelé à chaque lettre tapée
                override fun onQueryTextChange(newText: String?): Boolean {
                    adapter.filter(newText ?: "")
                    return true
                }

                // Appelé quand on appuie sur le bouton Rechercher du clavier
                override fun onQueryTextSubmit(query: String?): Boolean {
                    adapter.filter(query ?: "")
                    binding.searchView.clearFocus() // Ferme le clavier
                    return true
                }
            }
        )
    }

    private fun loadUsers() {
        val currentUid = auth.currentUser?.uid ?: return

        usersListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val userList = mutableListOf<User>()
                for (child in snapshot.children) {
                    val user = child.getValue(User::class.java) ?: continue
                    if (user.uid != currentUid) {
                        userList.add(user)
                    }
                }
                userList.sortByDescending { it.online }
                adapter.updateUsers(userList)
            }
            override fun onCancelled(error: DatabaseError) {}
        }

        database.child("users").addValueEventListener(usersListener!!)
    }

    private fun openChat(user: User) {
        val intent = Intent(this, ChatActivity::class.java).apply {
            putExtra("receiverId", user.uid)
            putExtra("receiverName", user.username)
            putExtra("receiverOnline", user.online)
        }
        startActivity(intent)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menu.add(0, 1, 0, "Déconnexion")
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == 1) logout()
        return true
    }

    private fun logout() {
        val uid = auth.currentUser?.uid
        uid?.let {
            database.child("users").child(it).updateChildren(
                mapOf("online" to false, "lastSeen" to System.currentTimeMillis())
            )
        }
        auth.signOut()
        startActivity(Intent(this, AuthActivity::class.java))
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        usersListener?.let {
            database.child("users").removeEventListener(it)
        }
    }
}