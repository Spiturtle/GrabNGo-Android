package com.it342g7.grabngo.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.google.gson.Gson
import com.it342g7.grabngo.R
import com.it342g7.grabngo.data.local.SessionManager
import com.it342g7.grabngo.data.model.Order
import com.it342g7.grabngo.mvp.OrderHistoryContract
import com.it342g7.grabngo.mvp.OrderHistoryPresenter
import com.it342g7.grabngo.ui.bindStatus
import com.it342g7.grabngo.ui.formatPrice
import com.it342g7.grabngo.ui.setupBottomNavigation
import com.it342g7.grabngo.ui.showToast

class OrderHistoryActivity : Activity(), OrderHistoryContract.View {
    private lateinit var presenter: OrderHistoryContract.Presenter
    private lateinit var session: SessionManager
    private lateinit var loading: ProgressBar
    private lateinit var orderContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        presenter = OrderHistoryPresenter(this)
        session = SessionManager(this)
        setContentView(R.layout.activity_order_history)

        loading = findViewById(R.id.ordersLoading)
        orderContainer = findViewById(R.id.ordersContainer)
        findViewById<Button>(R.id.ordersRefreshButton).setOnClickListener { presenter.loadOrders(session.email()) }
        findViewById<Button>(R.id.ordersBackButton).setOnClickListener { finish() }
        setupBottomNavigation("orders")
    }

    override fun onResume() {
        super.onResume()
        presenter.loadOrders(session.email())
    }

    override fun showLoading(isLoading: Boolean) { loading.visibility = if (isLoading) View.VISIBLE else View.GONE }
    override fun showOrders(orders: List<Order>) { renderOrders(orders) }
    override fun showError(message: String) { showToast(message) }

    private fun renderOrders(orders: List<Order>) {
        orderContainer.removeAllViews()
        if (orders.isEmpty()) {
            addEmptyState("No orders yet.")
            return
        }

        val grouped = orders.groupBy { it.orderId ?: it.id?.toString() ?: "unknown" }
        val sortedGroups = grouped.entries.sortedByDescending { it.value.maxOfOrNull { o -> o.id ?: 0L } ?: 0L }

        sortedGroups.forEach { (orderId, items) ->
            val first = items.first()
            val groupView = layoutInflater.inflate(R.layout.item_order_group, orderContainer, false)

            groupView.findViewById<TextView>(R.id.groupOrderIdText).text = "Order #$orderId"
            groupView.findViewById<TextView>(R.id.groupStatusText).bindStatus(first.status)
            
            val total = items.sumOf { it.mealPrice ?: 0.0 }
            groupView.findViewById<TextView>(R.id.groupTotalText).text = formatPrice(total)
            
            val mealCounts = items.groupBy { it.mealName ?: "Unknown Meal" }
            val summary = mealCounts.entries.joinToString(", ") { "${it.value.size}x ${it.key}" }
            groupView.findViewById<TextView>(R.id.groupItemSummaryText).text = summary

            groupView.setOnClickListener {
                val intent = Intent(this, OrderDetailsActivity::class.java)
                intent.putExtra("order_id", orderId)
                intent.putExtra("items_json", Gson().toJson(items))
                startActivity(intent)
            }

            orderContainer.addView(groupView)
        }
    }

    private fun addEmptyState(message: String) {
        val empty = layoutInflater.inflate(R.layout.item_empty_state, orderContainer, false) as TextView
        empty.text = message
        orderContainer.addView(empty)
    }
}
