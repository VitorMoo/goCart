package com.dev.gocart.model

data class ShoppingList(
    val id: Int,
    val title: String,
    val imageUri: String? = null,
    val userId: Int
)
