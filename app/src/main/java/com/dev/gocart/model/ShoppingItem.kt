package com.dev.gocart.model

data class ShoppingItem(
    val id: Int,
    val listId: Int,
    val name: String,
    val quantity: Double,
    val unit: String,
    val category: String,
    val isPurchased: Boolean = false
)

