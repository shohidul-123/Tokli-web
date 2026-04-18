package com.tokli.user.data.repo

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.tokli.user.data.model.CartItem
import com.tokli.user.data.model.Order

class OrderRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun placeOrder(userId: String, items: List<CartItem>, onResult: (Result<Unit>) -> Unit) {
        val total = items.sumOf { it.lineTotal() }
        val payload = hashMapOf(
            "userId" to userId,
            "productList" to items.map {
                mapOf(
                    "productId" to it.product.id,
                    "name" to it.product.name,
                    "price" to it.product.price,
                    "quantity" to it.quantity,
                    "imageUrl" to it.product.imageUrl
                )
            },
            "totalPrice" to total,
            "status" to "Pending",
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("orders").add(payload)
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { onResult(Result.failure(it)) }
    }

    fun observeOrders(userId: String, onUpdate: (List<Order>) -> Unit, onError: (Exception) -> Unit): ListenerRegistration {
        return db.collection("orders")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    onError(error)
                    return@addSnapshotListener
                }

                val orders = value?.documents?.mapNotNull { doc ->
                    doc.toObject(Order::class.java)?.copy(id = doc.id)
                }.orEmpty().sortedByDescending { it.timestamp }
                onUpdate(orders)
            }
    }
}
