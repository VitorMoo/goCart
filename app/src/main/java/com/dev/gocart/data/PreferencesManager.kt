package com.dev.gocart.data

import android.content.Context
import android.content.SharedPreferences
import com.dev.gocart.model.ShoppingItem
import com.dev.gocart.model.ShoppingList
import com.dev.gocart.model.User
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object PreferencesManager {
    private const val PREFS_NAME = "gocart_prefs"
    private const val KEY_USERS = "users"
    private const val KEY_SHOPPING_LISTS = "shopping_lists"
    private const val KEY_SHOPPING_ITEMS = "shopping_items"
    private const val KEY_CURRENT_USER_ID = "current_user_id"

    private lateinit var prefs: SharedPreferences
    private val gson = Gson()

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun saveUsers(users: List<User>) {
        val json = gson.toJson(users)
        prefs.edit().putString(KEY_USERS, json).apply()
    }

    fun loadUsers(): MutableList<User> {
        val json = prefs.getString(KEY_USERS, null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<User>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveShoppingLists(lists: List<ShoppingList>) {
        val json = gson.toJson(lists)
        prefs.edit().putString(KEY_SHOPPING_LISTS, json).apply()
    }

    fun loadShoppingLists(): MutableList<ShoppingList> {
        val json = prefs.getString(KEY_SHOPPING_LISTS, null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<ShoppingList>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveShoppingItems(items: List<ShoppingItem>) {
        val json = gson.toJson(items)
        prefs.edit().putString(KEY_SHOPPING_ITEMS, json).apply()
    }

    fun loadShoppingItems(): MutableList<ShoppingItem> {
        val json = prefs.getString(KEY_SHOPPING_ITEMS, null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<ShoppingItem>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveCurrentUserId(userId: Int?) {
        if (userId != null) {
            prefs.edit().putInt(KEY_CURRENT_USER_ID, userId).apply()
        } else {
            prefs.edit().remove(KEY_CURRENT_USER_ID).apply()
        }
    }

    fun loadCurrentUserId(): Int? {
        val userId = prefs.getInt(KEY_CURRENT_USER_ID, -1)
        return if (userId != -1) userId else null
    }
}

