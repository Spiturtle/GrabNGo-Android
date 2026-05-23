package com.it342g7.grabngo.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import com.it342g7.grabngo.R
import com.it342g7.grabngo.data.local.CartStore
import com.it342g7.grabngo.data.model.Meal
import com.it342g7.grabngo.ui.formatPrice
import com.it342g7.grabngo.ui.showToast

class MealDetailActivity : Activity() {
    private var quantity = 1
    private lateinit var quantityText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val meal = Meal(
            id = intent.getLongExtra("id", 0L),
            name = intent.getStringExtra("name").orEmpty(),
            description = intent.getStringExtra("description"),
            price = intent.getDoubleExtra("price", 0.0),
            available = intent.getBooleanExtra("available", true)
        )
        val cartStore = CartStore(this)
        setContentView(R.layout.activity_meal_detail)

        findViewById<TextView>(R.id.detailMealNameText).text = meal.name
        findViewById<TextView>(R.id.detailMealPriceText).text = formatPrice(meal.price)
        findViewById<TextView>(R.id.detailMealDescriptionText).text = meal.description ?: "No description available."
        findViewById<TextView>(R.id.detailAvailabilityText).apply {
            text = if (meal.available) "Available" else "Unavailable"
            setTextColor(context.getColor(if (meal.available) R.color.grabngo_success else R.color.grabngo_error))
            setBackgroundResource(if (meal.available) R.drawable.bg_status_success else R.drawable.bg_status_error)
        }
        quantityText = findViewById(R.id.detailQuantityText)
        updateQuantity()

        findViewById<Button>(R.id.detailBackTopButton).setOnClickListener { finish() }
        findViewById<Button>(R.id.detailIncreaseButton).setOnClickListener { quantity++; updateQuantity() }
        findViewById<Button>(R.id.detailDecreaseButton).setOnClickListener { if (quantity > 1) quantity--; updateQuantity() }
        findViewById<Button>(R.id.detailAddCartButton).apply {
            isEnabled = meal.available
            alpha = if (meal.available) 1f else 0.45f
            setOnClickListener {
                cartStore.addMeal(meal, quantity)
                showToast("Added to cart.")
            }
        }
        findViewById<Button>(R.id.detailProceedButton).setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }
    }

    private fun updateQuantity() { quantityText.text = quantity.toString() }
}
