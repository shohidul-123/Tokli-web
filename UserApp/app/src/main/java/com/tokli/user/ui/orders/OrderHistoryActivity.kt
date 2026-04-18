package com.tokli.user.ui.orders

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.ListenerRegistration
import com.tokli.user.data.repo.AuthRepository
import com.tokli.user.data.repo.OrderRepository
import com.tokli.user.databinding.ActivityOrderHistoryBinding

class OrderHistoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrderHistoryBinding
    private val adapter = OrderAdapter()
    private val authRepo = AuthRepository()
    private val orderRepo = OrderRepository()
    private var listener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerOrders.layoutManager = LinearLayoutManager(this)
        binding.recyclerOrders.adapter = adapter
    }

    override fun onStart() {
        super.onStart()
        val uid = authRepo.currentUserId() ?: return
        listener = orderRepo.observeOrders(
            uid,
            onUpdate = { adapter.submit(it) },
            onError = { Toast.makeText(this, it.message ?: "Failed to load orders", Toast.LENGTH_SHORT).show() }
        )
    }

    override fun onStop() {
        super.onStop()
        listener?.remove()
    }
}
