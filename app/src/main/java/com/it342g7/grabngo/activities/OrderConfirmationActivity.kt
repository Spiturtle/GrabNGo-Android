package com.it342g7.grabngo.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.it342g7.grabngo.R
import com.it342g7.grabngo.data.local.CartStore
import com.it342g7.grabngo.ui.formatPrice

class OrderConfirmationActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_confirmation)

        val orderId = intent.getStringExtra("orderId") ?: "N/A"
        val pickupDate = intent.getStringExtra("pickupDate") ?: "N/A"
        val pickupTime = intent.getStringExtra("pickupTime") ?: "N/A"
        val totalAmount = intent.getDoubleExtra("totalAmount", 0.0)

        findViewById<TextView>(R.id.confOrderIdText).text = "Order ID: #$orderId"
        findViewById<TextView>(R.id.confDateText).text = pickupDate
        findViewById<TextView>(R.id.confTimeText).text = pickupTime
        findViewById<TextView>(R.id.confTotalText).text = formatPrice(totalAmount)

        val mealsContainer = findViewById<LinearLayout>(R.id.confMealsContainer)
        val cartStore = CartStore(this)
        val items = cartStore.getItems()

        items.forEach { item ->
            val row = layoutInflater.inflate(R.layout.item_checkout_summary, mealsContainer, false)
            row.findViewById<TextView>(R.id.checkoutLineNameText).text = "${item.quantity}x ${item.name}"
            row.findViewById<TextView>(R.id.checkoutLinePriceText).text = formatPrice(item.price * item.quantity)
            mealsContainer.addView(row)
        }

        findViewById<Button>(R.id.confHomeButton).setOnClickListener {
            cartStore.clear()
            val intent = Intent(this, DashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
