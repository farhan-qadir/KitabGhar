package com.kitaabghar.utils

import android.content.Context
import android.content.SharedPreferences
import com.kitaabghar.data.models.Book
import org.json.JSONArray
import org.json.JSONObject

class CartHelper(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("KitaabGhar_Cart", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_CART_ITEMS = "cart_items"
    }

    fun addToCart(book: Book) {
        val cartItems = getCartItems().toMutableList()
        if (!cartItems.any { it.id == book.id }) {
            cartItems.add(book)
            saveCart(cartItems)
        }
    }

    fun removeFromCart(bookId: Int) {
        val cartItems = getCartItems().toMutableList()
        cartItems.removeAll { it.id == bookId }
        saveCart(cartItems)
    }

    fun getCartItems(): List<Book> {
        val cartJson = sharedPreferences.getString(KEY_CART_ITEMS, "[]") ?: "[]"
        val books = mutableListOf<Book>()
        try {
            val jsonArray = JSONArray(cartJson)
            for (i in 0 until jsonArray.length()) {
                val jsonObj = jsonArray.getJSONObject(i)
                val book = Book(
                    id = jsonObj.getInt("id"),
                    title = jsonObj.getString("title"),
                    author = jsonObj.getString("author"),
                    description = jsonObj.getString("description"),
                    genre = jsonObj.getString("genre"),
                    userId = jsonObj.getInt("userId"),
                    isPredefined = jsonObj.getBoolean("isPredefined"),
                    coverUrl = jsonObj.optString("coverUrl", "")
                )
                books.add(book)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return books
    }

    fun isInCart(bookId: Int): Boolean {
        return getCartItems().any { it.id == bookId }
    }

    fun getCartCount(): Int {
        return getCartItems().size
    }

    fun clearCart() {
        saveCart(emptyList())
    }

    private fun saveCart(books: List<Book>) {
        try {
            val jsonArray = JSONArray()
            for (book in books) {
                val jsonObj = JSONObject().apply {
                    put("id", book.id)
                    put("title", book.title)
                    put("author", book.author)
                    put("description", book.description)
                    put("genre", book.genre)
                    put("userId", book.userId)
                    put("isPredefined", book.isPredefined)
                    put("coverUrl", book.coverUrl)
                }
                jsonArray.put(jsonObj)
            }
            sharedPreferences.edit().apply {
                putString(KEY_CART_ITEMS, jsonArray.toString())
                apply()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
