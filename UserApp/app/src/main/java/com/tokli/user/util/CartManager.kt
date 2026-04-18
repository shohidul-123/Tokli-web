package com.tokli.user.util

import com.tokli.user.data.model.CartItem
import com.tokli.user.data.model.Product

object CartManager {
    private val items = mutableListOf<CartItem>()

    fun add(product: Product) {
        val existing = items.find { it.product.id == product.id }
        if (existing != null) {
            existing.quantity += 1
        } else {
            items.add(CartItem(product))
        }
    }

    fun getItems(): List<CartItem> = items.toList()
    fun clear() = items.clear()
    fun total(): Double = items.sumOf { it.lineTotal() }
}
