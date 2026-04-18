package com.tokli.user.data.model

data class CartItem(
    val product: Product,
    var quantity: Int = 1
) {
    fun lineTotal(): Double = product.price * quantity
}
