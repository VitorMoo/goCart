package com.dev.gocart.model

sealed class ShoppingItemDisplay {
    data class CategoryHeader(val categoryName: String) : ShoppingItemDisplay()
    data class Item(val item: ListItem) : ShoppingItemDisplay()
}
