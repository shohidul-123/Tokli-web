package com.tokli.admin.data.repo

import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.storage.FirebaseStorage
import com.tokli.admin.data.model.Product

class ProductAdminRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) {
    fun observeProducts(onUpdate: (List<Product>) -> Unit, onError: (Exception) -> Unit): ListenerRegistration {
        return db.collection("products").addSnapshotListener { value, error ->
            if (error != null) {
                onError(error)
                return@addSnapshotListener
            }
            val products = value?.documents?.mapNotNull { doc ->
                doc.toObject(Product::class.java)?.copy(id = doc.id)
            }.orEmpty()
            onUpdate(products)
        }
    }

    fun saveProduct(productId: String?, name: String, price: Double, description: String, imageUri: Uri?, onResult: (Result<Unit>) -> Unit) {
        if (imageUri == null) {
            val payload = mapOf("name" to name, "price" to price, "description" to description)
            saveWithoutImage(productId, payload, onResult)
            return
        }

        val path = "products/${System.currentTimeMillis()}.jpg"
        val ref = storage.reference.child(path)
        ref.putFile(imageUri)
            .continueWithTask { ref.downloadUrl }
            .addOnSuccessListener { uri ->
                val payload = mapOf(
                    "name" to name,
                    "price" to price,
                    "description" to description,
                    "imageUrl" to uri.toString()
                )
                saveWithoutImage(productId, payload, onResult)
            }
            .addOnFailureListener { onResult(Result.failure(it)) }
    }

    private fun saveWithoutImage(productId: String?, payload: Map<String, Any>, onResult: (Result<Unit>) -> Unit) {
        val ref = if (productId.isNullOrBlank()) db.collection("products").document() else db.collection("products").document(productId)
        ref.set(payload)
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { onResult(Result.failure(it)) }
    }

    fun deleteProduct(id: String, onResult: (Result<Unit>) -> Unit) {
        db.collection("products").document(id).delete()
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { onResult(Result.failure(it)) }
    }
}
