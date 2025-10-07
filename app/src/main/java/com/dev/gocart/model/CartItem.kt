package com.dev.gocart.model

data class CartItem(
    val productId: Int,
    var quantity: Double,
    val product: Product
) {
    fun getTotalPrice(): Double = product.price * quantity
}

