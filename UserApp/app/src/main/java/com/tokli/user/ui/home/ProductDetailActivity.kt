package com.tokli.user.ui.home

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.tokli.user.data.model.Product
import com.tokli.user.databinding.ActivityProductDetailBinding
import com.tokli.user.util.CartManager

class ProductDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProductDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val product = Product(
            id = intent.getStringExtra("product").orEmpty(),
            name = intent.getStringExtra("name").orEmpty(),
            price = intent.getDoubleExtra("price", 0.0),
            description = intent.getStringExtra("description").orEmpty(),
            imageUrl = intent.getStringExtra("image").orEmpty()
        )

        binding.tvName.text = product.name
        binding.tvPrice.text = "$${product.price}"
        binding.tvDescription.text = product.description
        binding.tvImageHint.text = if (product.imageUrl.isBlank()) "No image URL" else product.imageUrl

        binding.btnAddToCart.setOnClickListener {
            CartManager.add(product)
            Toast.makeText(this, "Added to cart", Toast.LENGTH_SHORT).show()
        }
    }
}
