package com.example.chat

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.chat.databinding.ActivityAuthBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding
    private lateinit var auth: FirebaseAuth
    private var isRegisterMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // Si déjà connecté → UsersActivity directement
        if (auth.currentUser != null) {
            goToUsers()
            return
        }

        // Bouton principal
        binding.btnAuth.setOnClickListener {
            // Efface les erreurs précédentes
            clearErrors()

            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val username = binding.etUsername.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()

            if (isRegisterMode) {
                // Validation complète pour l'inscription
                if (validateRegister(email, password, confirmPassword, username)) {
                    register(email, password, username)
                }
            } else {
                // Validation simple pour la connexion
                if (validateLogin(email, password)) {
                    login(email, password)
                }
            }
        }

        // Bascule entre connexion et inscription
        binding.btnToggle.setOnClickListener {
            isRegisterMode = !isRegisterMode
            clearErrors()
            updateUI()
        }
    }

    // Validation des champs d'inscription
    private fun validateRegister(
        email: String,
        password: String,
        confirmPassword: String,
        username: String
    ): Boolean {

        var isValid = true

        // Vérifie le nom d'utilisateur
        if (username.isEmpty()) {
            binding.layoutUsername.error = "Le nom d'utilisateur est requis"
            isValid = false
        } else if (username.length < 3) {
            binding.layoutUsername.error = "Minimum 3 caractères"
            isValid = false
        }

        // Vérifie l'email
        if (email.isEmpty()) {
            binding.layoutEmail.error = "L'email est requis"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.layoutEmail.error = "Email invalide"
            isValid = false
        }

        // Vérifie le mot de passe
        if (password.isEmpty()) {
            binding.layoutPassword.error = "Le mot de passe est requis"
            isValid = false
        } else if (password.length < 6) {
            binding.layoutPassword.error = "Minimum 6 caractères"
            isValid = false
        }

        // Vérifie la confirmation du mot de passe
        if (confirmPassword.isEmpty()) {
            binding.layoutConfirmPassword.error = "Confirmez votre mot de passe"
            isValid = false
        } else if (password != confirmPassword) {
            // Les deux mots de passe ne correspondent pas
            binding.layoutConfirmPassword.error = "Les mots de passe ne correspondent pas"
            binding.layoutPassword.error = " " // Marque aussi le champ password en rouge
            isValid = false
        }

        return isValid
    }

    // Validation des champs de connexion
    private fun validateLogin(email: String, password: String): Boolean {

        var isValid = true

        if (email.isEmpty()) {
            binding.layoutEmail.error = "L'email est requis"
            isValid = false
        }
        if (password.isEmpty()) {
            binding.layoutPassword.error = "Le mot de passe est requis"
            isValid = false
        }

        return isValid
    }

    // Efface tous les messages d'erreur
    private fun clearErrors() {
        binding.layoutUsername.error = null
        binding.layoutEmail.error = null
        binding.layoutPassword.error = null
        binding.layoutConfirmPassword.error = null
    }

    // Met à jour l'interface selon le mode
    private fun updateUI() {
        if (isRegisterMode) {
            binding.layoutUsername.visibility = View.VISIBLE
            binding.layoutConfirmPassword.visibility = View.VISIBLE
            binding.btnAuth.text = "S'inscrire"
            binding.btnToggle.text = "Déjà un compte ? Se connecter"
        } else {
            binding.layoutUsername.visibility = View.GONE
            binding.layoutConfirmPassword.visibility = View.GONE
            binding.btnAuth.text = "Se connecter"
            binding.btnToggle.text = "Pas de compte ? S'inscrire"
        }
    }

    // Inscription Firebase
    private fun register(email: String, password: String, username: String) {
        showLoading(true)
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user!!.uid
                val user = User(
                    uid = uid,
                    email = email,
                    username = username,
                    online = true,
                    lastSeen = System.currentTimeMillis()
                )
                FirebaseDatabase.getInstance().getReference("users")
                    .child(uid)
                    .setValue(user)
                    .addOnSuccessListener {
                        showLoading(false)
                        goToUsers()
                    }
                    .addOnFailureListener { e ->
                        showLoading(false)
                        Toast.makeText(this, "Erreur : ${e.message}", Toast.LENGTH_LONG).show()
                    }
            }
            .addOnFailureListener { e ->
                showLoading(false)
                // Affiche l'erreur Firebase sous le champ email
                binding.layoutEmail.error = when {
                    e.message?.contains("email") == true -> "Cet email est déjà utilisé"
                    e.message?.contains("password") == true -> "Mot de passe trop faible"
                    else -> "Erreur : ${e.message}"
                }
            }
    }

    // Connexion Firebase
    private fun login(email: String, password: String) {
        showLoading(true)
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                val uid = auth.currentUser!!.uid
                FirebaseDatabase.getInstance().getReference("users")
                    .child(uid)
                    .updateChildren(mapOf(
                        "online" to true,
                        "lastSeen" to System.currentTimeMillis()
                    ))
                showLoading(false)
                goToUsers()
            }
            .addOnFailureListener { e ->
                showLoading(false)
                // Affiche l'erreur Firebase sous le bon champ
                when {
                    e.message?.contains("password") == true ->
                        binding.layoutPassword.error = "Mot de passe incorrect"
                    e.message?.contains("user") == true ->
                        binding.layoutEmail.error = "Aucun compte avec cet email"
                    else ->
                        binding.layoutEmail.error = "Erreur : ${e.message}"
                }
            }
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnAuth.isEnabled = !show
        binding.btnToggle.isEnabled = !show
    }

    private fun goToUsers() {
        startActivity(Intent(this, UsersActivity::class.java))
        finish()
    }
}