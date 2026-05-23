package com.it342g7.grabngo.data.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.it342g7.grabngo.data.model.CartItem
import com.it342g7.grabngo.data.model.Meal

class CartStore(context: Context) {
    private val prefs = context.getSharedPreferences("grabngo_cart", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getItems(): MutableList<CartItem> {
        val json = prefs.getString(KEY_ITEMS, "[]") ?: "[]"
        val type = object : TypeToken<MutableList<CartItem>>() {}.type
        return runCatching { gson.fromJson<MutableList<CartItem>>(json, type) }.getOrElse { mutableListOf() }
    }

    fun addMeal(meal: Meal, quantity: Int) {
        val items = getItems()
        val existing = items.firstOrNull { it.mealId == meal.id }
        if (existing != null) {
            existing.quantity += quantity.coerceAtLeast(1)
        } else {
            items.add(
                CartItem(
                    mealId = meal.id,
                    name = meal.name,
                    description = meal.description,
                    price = meal.price,
                    available = meal.available,
                    quantity = quantity.coerceAtLeast(1)
                )
            )
        }
        save(items)
    }

    fun updateQuantity(mealId: Long, quantity: Int) {
        val items = getItems()
        val item = items.firstOrNull { it.mealId == mealId }
        if (item != null) {
            item.quantity = quantity.coerceAtLeast(1)
            save(items)
        }
    }

    fun remove(mealId: Long) {
        val items = getItems().filterNot { it.mealId == mealId }.toMutableList()
        save(items)
    }

    fun clear() {
        prefs.edit().remove(KEY_ITEMS).apply()
    }

    fun count(): Int = getItems().sumOf { it.quantity }
    fun total(): Double = getItems().sumOf { it.price * it.quantity }

    private fun save(items: List<CartItem>) {
        prefs.edit().putString(KEY_ITEMS, gson.toJson(items)).apply()
    }

    companion object {
        private const val KEY_ITEMS = "items"
    }
}
