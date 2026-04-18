package com.tokli.user.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.tokli.user.data.repo.AuthRepository
import com.tokli.user.databinding.ActivityRegisterBinding
import com.tokli.user.ui.home.MainActivity

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private val authRepo = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (name.isBlank() || email.isBlank() || password.length < 6) {
                Toast.makeText(this, "All fields are required (password min 6)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            authRepo.register(name, email, password) {
                it.onSuccess {
                    startActivity(Intent(this, MainActivity::class.java))
                    finishAffinity()
                }.onFailure { e ->
                    Toast.makeText(this, e.message ?: "Registration failed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
