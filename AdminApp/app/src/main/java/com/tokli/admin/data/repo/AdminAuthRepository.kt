package com.tokli.admin.data.repo

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AdminAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun login(email: String, password: String, onResult: (Result<Unit>) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                val uid = auth.currentUser?.uid.orEmpty()
                db.collection("admins").document(uid).get()
                    .addOnSuccessListener { doc ->
                        if (doc.exists()) onResult(Result.success(Unit))
                        else onResult(Result.failure(Exception("Not an admin account")))
                    }
                    .addOnFailureListener { onResult(Result.failure(it)) }
            }
            .addOnFailureListener { onResult(Result.failure(it)) }
    }

    fun currentUserId(): String? = auth.currentUser?.uid
    fun logout() = auth.signOut()
}
