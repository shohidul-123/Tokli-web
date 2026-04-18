package com.tokli.user.ui.home

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.ListenerRegistration
import com.tokli.user.data.repo.AuthRepository
import com.tokli.user.data.repo.ProductRepository
import com.tokli.user.databinding.ActivityMainBinding
import com.tokli.user.ui.auth.LoginActivity
import com.tokli.user.ui.cart.CartActivity
import com.tokli.user.ui.orders.OrderHistoryActivity

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val authRepo = AuthRepository()
    private val productRepo = ProductRepository()
    private var listener: ListenerRegistration? = null

    private val adapter = ProductAdapter { product ->
        startActivity(Intent(this, ProductDetailActivity::class.java).putExtra("product", product.id).apply {
            putExtra("name", product.name)
            putExtra("price", product.price)
            putExtra("description", product.description)
            putExtra("image", product.imageUrl)
        })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerProducts.layoutManager = LinearLayoutManager(this)
        binding.recyclerProducts.adapter = adapter

        binding.btnCart.setOnClickListener { startActivity(Intent(this, CartActivity::class.java)) }
        binding.btnOrders.setOnClickListener { startActivity(Intent(this, OrderHistoryActivity::class.java)) }
        binding.btnLogout.setOnClickListener {
            authRepo.logout()
            startActivity(Intent(this, LoginActivity::class.java))
            finishAffinity()
        }
    }

    override fun onStart() {
        super.onStart()
        listener = productRepo.observeProducts(
            onUpdate = { adapter.submit(it) },
            onError = { Toast.makeText(this, it.message ?: "Failed to load products", Toast.LENGTH_SHORT).show() }
        )
    }

    override fun onStop() {
        super.onStop()
        listener?.remove()
    }
}
