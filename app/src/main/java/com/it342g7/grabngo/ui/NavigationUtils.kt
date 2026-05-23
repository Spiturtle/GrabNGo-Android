package com.it342g7.grabngo.ui

import android.app.Activity
import android.content.Intent
import android.widget.Button
import com.it342g7.grabngo.R
import com.it342g7.grabngo.activities.CartActivity
import com.it342g7.grabngo.activities.DashboardActivity
import com.it342g7.grabngo.activities.OrderHistoryActivity
import com.it342g7.grabngo.activities.ProfileActivity

fun Activity.setupBottomNavigation(activeTab: String) {
    val homeBtn = findViewById<Button>(R.id.navHomeButton)
    val cartBtn = findViewById<Button>(R.id.navCartButton)
    val ordersBtn = findViewById<Button>(R.id.navOrdersButton)
    val profileBtn = findViewById<Button>(R.id.navProfileButton)

    val activeColor = getColor(R.color.grabngo_secondary)
    val inactiveColor = getColor(R.color.grabngo_muted)

    homeBtn?.setTextColor(if (activeTab == "home") activeColor else inactiveColor)
    cartBtn?.setTextColor(if (activeTab == "cart") activeColor else inactiveColor)
    ordersBtn?.setTextColor(if (activeTab == "orders") activeColor else inactiveColor)
    profileBtn?.setTextColor(if (activeTab == "profile") activeColor else inactiveColor)

    homeBtn?.setOnClickListener {
        if (activeTab != "home") {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
        }
    }
    cartBtn?.setOnClickListener {
        if (activeTab != "cart") {
            startActivity(Intent(this, CartActivity::class.java))
            if (this !is DashboardActivity) finish()
        }
    }
    ordersBtn?.setOnClickListener {
        if (activeTab != "orders") {
            startActivity(Intent(this, OrderHistoryActivity::class.java))
            if (this !is DashboardActivity) finish()
        }
    }
    profileBtn?.setOnClickListener {
        if (activeTab != "profile") {
            startActivity(Intent(this, ProfileActivity::class.java))
            if (this !is DashboardActivity) finish()
        }
    }
}
