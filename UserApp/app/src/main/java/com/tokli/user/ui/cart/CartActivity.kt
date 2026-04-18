package com.tokli.user.ui.cart

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.tokli.user.data.repo.AuthRepository
import com.tokli.user.data.repo.OrderRepository
import com.tokli.user.databinding.ActivityCartBinding
import com.tokli.user.util.CartManager

class CartActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCartBinding
    private val adapter = CartAdapter()
    private val orderRepo = OrderRepository()
    private val authRepo = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerCart.layoutManager = LinearLayoutManager(this)
        binding.recyclerCart.adapter = adapter

        render()

        binding.btnPlaceOrder.setOnClickListener {
            val uid = authRepo.currentUserId()
            if (uid == null) {
                Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val items = CartManager.getItems()
            if (items.isEmpty()) {
                Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            orderRepo.placeOrder(uid, items) {
                it.onSuccess {
                    CartManager.clear()
                    render()
                    Toast.makeText(this, "Order placed", Toast.LENGTH_SHORT).show()
                }.onFailure { e ->
                    Toast.makeText(this, e.message ?: "Failed to place order", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun render() {
        val items = CartManager.getItems()
        adapter.submit(items)
        binding.tvTotal.text = "Total: $${CartManager.total()}"
    }
}
