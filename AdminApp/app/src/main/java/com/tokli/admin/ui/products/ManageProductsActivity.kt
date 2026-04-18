package com.tokli.admin.ui.products

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.ListenerRegistration
import com.tokli.admin.data.repo.ProductAdminRepository
import com.tokli.admin.databinding.ActivityManageProductsBinding

class ManageProductsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityManageProductsBinding
    private val repo = ProductAdminRepository()
    private var listener: ListenerRegistration? = null

    private val adapter = ProductAdminAdapter(
        onEdit = {
            startActivity(Intent(this, AddEditProductActivity::class.java).apply {
                putExtra("id", it.id)
                putExtra("name", it.name)
                putExtra("price", it.price)
                putExtra("description", it.description)
            })
        },
        onDelete = { product ->
            repo.deleteProduct(product.id) {
                it.onFailure { e -> Toast.makeText(this, e.message ?: "Delete failed", Toast.LENGTH_SHORT).show() }
            }
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManageProductsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerProducts.layoutManager = LinearLayoutManager(this)
        binding.recyclerProducts.adapter = adapter
        binding.fabAdd.setOnClickListener { startActivity(Intent(this, AddEditProductActivity::class.java)) }
    }

    override fun onStart() {
        super.onStart()
        listener = repo.observeProducts(
            onUpdate = { adapter.submit(it) },
            onError = { Toast.makeText(this, it.message ?: "Load failed", Toast.LENGTH_SHORT).show() }
        )
    }

    override fun onStop() {
        super.onStop()
        listener?.remove()
    }
}
