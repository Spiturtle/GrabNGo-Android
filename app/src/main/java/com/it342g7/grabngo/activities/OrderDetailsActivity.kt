package com.it342g7.grabngo.activities

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.it342g7.grabngo.R
import com.it342g7.grabngo.data.model.Order
import com.it342g7.grabngo.ui.bindStatus
import com.it342g7.grabngo.ui.formatPrice

class OrderDetailsActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_details)

        val json = intent.getStringExtra("items_json")
        val orderId = intent.getStringExtra("order_id") ?: "N/A"
        
        val type = object : TypeToken<List<Order>>() {}.type
        val items: List<Order> = Gson().fromJson(json, type) ?: emptyList()

        if (items.isEmpty()) {
            finish()
            return
        }

        val first = items.first()
        findViewById<Button>(R.id.detailsBackButton).setOnClickListener { finish() }
        
        findViewById<TextView>(R.id.detailsOrderIdText).text = "Order #$orderId"
        findViewById<TextView>(R.id.detailsStatusText).bindStatus(first.status)
        findViewById<TextView>(R.id.detailsPickupDateText).text = "Date: ${first.pickupDate.orEmpty()}"
        findViewById<TextView>(R.id.detailsPickupTimeText).text = "Time: ${first.pickupTime.orEmpty()}"

        val container = findViewById<LinearLayout>(R.id.detailsItemsContainer)
        var total = 0.0

        val mealCounts = items.groupBy { it.mealName ?: "Unknown Meal" }
        mealCounts.forEach { (name, mealItems) ->
            val quantity = mealItems.size
            val price = mealItems.first().mealPrice ?: 0.0
            total += (price * quantity)

            val itemView = layoutInflater.inflate(R.layout.item_checkout_summary, container, false)
            itemView.findViewById<TextView>(R.id.checkoutLineNameText).text = "${quantity}x $name"
            itemView.findViewById<TextView>(R.id.checkoutLinePriceText).text = formatPrice(price * quantity)
            container.addView(itemView)
        }

        findViewById<TextView>(R.id.detailsTotalText).text = formatPrice(total)
    }
}
