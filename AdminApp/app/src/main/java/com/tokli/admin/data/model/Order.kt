package com.tokli.admin.data.model

data class Order(
    val id: String = "",
    val userId: String = "",
    val productList: List<Map<String, Any>> = emptyList(),
    val totalPrice: Double = 0.0,
    val status: String = "Pending",
    val timestamp: Long = 0L
)
