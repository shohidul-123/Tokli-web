package com.tokli.admin.ui.products

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.tokli.admin.data.repo.ProductAdminRepository
import com.tokli.admin.databinding.ActivityAddEditProductBinding

class AddEditProductActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddEditProductBinding
    private val repo = ProductAdminRepository()
    private var pickedImage: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val productId = intent.getStringExtra("id")
        binding.etName.setText(intent.getStringExtra("name").orEmpty())
        binding.etPrice.setText(intent.getDoubleExtra("price", 0.0).takeIf { it > 0 }?.toString().orEmpty())
        binding.etDescription.setText(intent.getStringExtra("description").orEmpty())

        binding.btnChooseImage.setOnClickListener {
            startActivityForResult(Intent(Intent.ACTION_GET_CONTENT).setType("image/*"), 1001)
        }

        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val price = binding.etPrice.text.toString().toDoubleOrNull()
            val description = binding.etDescription.text.toString().trim()

            if (name.isBlank() || price == null || description.isBlank()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            repo.saveProduct(productId, name, price, description, pickedImage) {
                it.onSuccess {
                    Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
                    finish()
                }.onFailure { e ->
                    Toast.makeText(this, e.message ?: "Save failed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001 && resultCode == Activity.RESULT_OK) {
            pickedImage = data?.data
            binding.tvImagePicked.text = pickedImage?.toString() ?: "No image"
        }
    }
}
