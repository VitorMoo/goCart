package com.dev.gocart.data

import android.content.Context
import com.dev.gocart.model.ShoppingItem
import com.dev.gocart.model.ShoppingList
import com.dev.gocart.model.User
import com.dev.gocart.model.Product
import com.dev.gocart.model.CartItem

object DataManager {
    private var isInitialized = false

    val users: MutableList<User> = mutableListOf()
    val shoppingLists: MutableList<ShoppingList> = mutableListOf()
    val shoppingItems: MutableList<ShoppingItem> = mutableListOf()

    val products: MutableList<Product> = mutableListOf()

    val cart: MutableList<CartItem> = mutableListOf()

    var currentUser: User? = null
        set(value) {
            field = value
            saveCurrentUser()
        }

    fun initialize(context: Context) {
        if (isInitialized) return
        isInitialized = true

        PreferencesManager.init(context)
        loadData()

        if (users.isEmpty()) {
            initializeTestUser()
        }
        if (products.isEmpty()) {
            initializeSampleProducts()
        }
    }

    private fun loadData() {
        users.clear()
        users.addAll(PreferencesManager.loadUsers())

        shoppingLists.clear()
        shoppingLists.addAll(PreferencesManager.loadShoppingLists())

        shoppingItems.clear()
        shoppingItems.addAll(PreferencesManager.loadShoppingItems())

        val userId = PreferencesManager.loadCurrentUserId()
        currentUser = users.find { it.id == userId }
    }

    private fun saveUsers() {
        PreferencesManager.saveUsers(users)
    }

    private fun saveShoppingLists() {
        PreferencesManager.saveShoppingLists(shoppingLists)
    }

    private fun saveShoppingItems() {
        PreferencesManager.saveShoppingItems(shoppingItems)
    }

    private fun saveCurrentUser() {
        PreferencesManager.saveCurrentUserId(currentUser?.id)
    }

    private fun initializeTestUser() {
        users.add(
            User(
                id = 1,
                name = "Teste Usuario",
                email = "teste@gocart.com",
                password = "Teste@123"
            )
        )
        saveUsers()
    }

    private fun initializeSampleProducts() {
        products.addAll(listOf(
            Product(1, "Maçã", "Maçã vermelha fresca", 4.99, "Frutas", null, "kg"),
            Product(2, "Banana", "Banana prata", 3.49, "Frutas", null, "kg"),
            Product(3, "Leite Integral", "Leite integral 1L", 4.50, "Laticínios", null, "un"),
            Product(4, "Pão Francês", "Pão francês fresquinho", 12.90, "Padaria", null, "kg"),
            Product(5, "Arroz Branco", "Arroz branco tipo 1 - 5kg", 25.90, "Grãos", null, "un"),
            Product(6, "Feijão Preto", "Feijão preto 1kg", 8.90, "Grãos", null, "un"),
            Product(7, "Carne Bovina", "Carne bovina de primeira", 35.90, "Carnes", null, "kg"),
            Product(8, "Frango", "Peito de frango", 18.90, "Carnes", null, "kg"),
            Product(9, "Tomate", "Tomate fresco", 5.99, "Verduras", null, "kg"),
            Product(10, "Alface", "Alface crespa", 2.99, "Verduras", null, "un"),
            Product(11, "Cerveja", "Cerveja lata 350ml", 3.50, "Bebidas", null, "un"),
            Product(12, "Refrigerante", "Refrigerante 2L", 6.99, "Bebidas", null, "un")
        ))
    }

    fun addToCart(product: Product, quantity: Double = 1.0) {
        val existingItem = cart.find { it.productId == product.id }
        if (existingItem != null) {
            existingItem.quantity += quantity
        } else {
            cart.add(CartItem(product.id, quantity, product))
        }
    }

    fun removeFromCart(productId: Int) {
        cart.removeAll { it.productId == productId }
    }

    fun updateCartItemQuantity(productId: Int, quantity: Double) {
        val item = cart.find { it.productId == productId }
        if (item != null) {
            if (quantity <= 0) {
                removeFromCart(productId)
            } else {
                item.quantity = quantity
            }
        }
    }

    fun getCartTotal(): Double {
        return cart.sumOf { it.getTotalPrice() }
    }

    fun clearCart() {
        cart.clear()
    }

    fun getCartItemCount(): Int {
        return cart.size
    }

    fun updateItemPurchased(itemId: Int, isPurchased: Boolean) {
        val item = shoppingItems.find { it.id == itemId }
        if (item != null) {
            val index = shoppingItems.indexOf(item)
            shoppingItems[index] = item.copy(isPurchased = isPurchased)
            saveShoppingItems()
        }
    }

    fun deleteShoppingItem(itemId: Int) {
        shoppingItems.removeAll { it.id == itemId }
        saveShoppingItems()
    }

    fun addUser(user: User) {
        users.add(user)
        saveUsers()
    }

    fun addShoppingList(list: ShoppingList) {
        shoppingLists.add(list)
        saveShoppingLists()
    }

    fun updateShoppingList(list: ShoppingList) {
        val index = shoppingLists.indexOfFirst { it.id == list.id }
        if (index != -1) {
            shoppingLists[index] = list
            saveShoppingLists()
        }
    }

    fun deleteShoppingList(list: ShoppingList) {
        shoppingLists.remove(list)
        saveShoppingLists()
        // Também remover itens relacionados
        shoppingItems.removeAll { it.listId == list.id }
        saveShoppingItems()
    }

    fun addShoppingItem(item: ShoppingItem) {
        shoppingItems.add(item)
        saveShoppingItems()
    }

    fun updateShoppingItem(item: ShoppingItem) {
        val index = shoppingItems.indexOfFirst { it.id == item.id }
        if (index != -1) {
            shoppingItems[index] = item
            saveShoppingItems()
        }
    }

    fun getCurrentUserShoppingLists(): List<ShoppingList> {
        val userId = currentUser?.id ?: return emptyList()
        return shoppingLists.filter { it.userId == userId }
    }

    fun getCurrentUserShoppingItems(listId: Int): List<ShoppingItem> {
        val list = shoppingLists.find { it.id == listId }
        if (list == null || list.userId != currentUser?.id) {
            return emptyList()
        }
        return shoppingItems.filter { it.listId == listId }
    }
}
