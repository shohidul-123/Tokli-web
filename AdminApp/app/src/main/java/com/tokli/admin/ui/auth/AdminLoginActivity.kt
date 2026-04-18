package com.tokli.admin.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.tokli.admin.data.repo.AdminAuthRepository
import com.tokli.admin.databinding.ActivityAdminLoginBinding
import com.tokli.admin.ui.dashboard.DashboardActivity

class AdminLoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAdminLoginBinding
    private val repo = AdminAuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (repo.currentUserId() != null) {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            if (email.isBlank() || password.length < 6) {
                Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            repo.login(email, password) {
                it.onSuccess {
                    startActivity(Intent(this, DashboardActivity::class.java))
                    finish()
                }.onFailure { e ->
                    Toast.makeText(this, e.message ?: "Login failed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
