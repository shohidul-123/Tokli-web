package com.tokli.admin.ui.orders

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.ListenerRegistration
import com.tokli.admin.data.repo.OrderAdminRepository
import com.tokli.admin.databinding.ActivityOrdersBinding

class OrdersActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrdersBinding
    private val repo = OrderAdminRepository()
    private var listener: ListenerRegistration? = null

    private val adapter = OrderAdminAdapter { order, status ->
        repo.updateStatus(order.id, status) {
            it.onFailure { e -> Toast.makeText(this, e.message ?: "Update failed", Toast.LENGTH_SHORT).show() }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerOrders.layoutManager = LinearLayoutManager(this)
        binding.recyclerOrders.adapter = adapter
    }

    override fun onStart() {
        super.onStart()
        listener = repo.observeOrders(
            onUpdate = { adapter.submit(it) },
            onError = { Toast.makeText(this, it.message ?: "Failed to load orders", Toast.LENGTH_SHORT).show() }
        )
    }

    override fun onStop() {
        super.onStop()
        listener?.remove()
    }
}
