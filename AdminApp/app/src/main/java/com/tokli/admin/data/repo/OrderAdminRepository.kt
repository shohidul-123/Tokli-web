package com.tokli.admin.data.repo

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.tokli.admin.data.model.Order

class OrderAdminRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun observeOrders(onUpdate: (List<Order>) -> Unit, onError: (Exception) -> Unit): ListenerRegistration {
        return db.collection("orders").addSnapshotListener { value, error ->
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

    fun updateStatus(orderId: String, status: String, onResult: (Result<Unit>) -> Unit) {
        db.collection("orders").document(orderId).update("status", status)
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { onResult(Result.failure(it)) }
    }
}
