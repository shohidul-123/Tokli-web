package com.tokli.admin.ui.dashboard

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.tokli.admin.data.repo.AdminAuthRepository
import com.tokli.admin.databinding.ActivityDashboardBinding
import com.tokli.admin.ui.auth.AdminLoginActivity
import com.tokli.admin.ui.orders.OrdersActivity
import com.tokli.admin.ui.products.ManageProductsActivity

class DashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardBinding
    private val db = FirebaseFirestore.getInstance()
    private val authRepo = AdminAuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnManageProducts.setOnClickListener { startActivity(Intent(this, ManageProductsActivity::class.java)) }
        binding.btnViewOrders.setOnClickListener { startActivity(Intent(this, OrdersActivity::class.java)) }
        binding.btnLogout.setOnClickListener {
            authRepo.logout()
            startActivity(Intent(this, AdminLoginActivity::class.java))
            finishAffinity()
        }
    }

    override fun onStart() {
        super.onStart()
        db.collection("products").get().addOnSuccessListener {
            binding.tvProductsSummary.text = "Products: ${it.size()}"
        }
        db.collection("orders").get().addOnSuccessListener {
            binding.tvOrdersSummary.text = "Orders: ${it.size()}"
        }
    }
}
