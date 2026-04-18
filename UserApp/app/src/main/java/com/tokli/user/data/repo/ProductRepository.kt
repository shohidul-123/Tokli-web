package com.tokli.user.data.repo

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.tokli.user.data.model.Product

class ProductRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun observeProducts(onUpdate: (List<Product>) -> Unit, onError: (Exception) -> Unit): ListenerRegistration {
        return db.collection("products")
            .addSnapshotListener { value, error ->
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
}
