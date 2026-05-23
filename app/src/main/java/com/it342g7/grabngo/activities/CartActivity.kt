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
import com.it342g7.grabngo.ui.setupBottomNavigation

class CartActivity : Activity() {
    private lateinit var cartStore: CartStore
    private lateinit var cartContainer: LinearLayout
    private lateinit var countText: TextView
    private lateinit var totalText: TextView
    private lateinit var checkoutButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cartStore = CartStore(this)
        setContentView(R.layout.activity_cart)

        cartContainer = findViewById(R.id.cartContainer)
        countText = findViewById(R.id.cartCountText)
        totalText = findViewById(R.id.cartTotalText)
        checkoutButton = findViewById(R.id.cartCheckoutButton)
        findViewById<Button>(R.id.cartBackButton).setOnClickListener { finish() }
        checkoutButton.setOnClickListener { startActivity(Intent(this, CheckoutActivity::class.java)) }
        setupBottomNavigation("cart")
    }

    override fun onResume() {
        super.onResume()
        renderCart()
    }

    private fun renderCart() {
        cartContainer.removeAllViews()
        val items = cartStore.getItems()
        countText.text = "${cartStore.count()} items"
        totalText.text = formatPrice(cartStore.total())
        checkoutButton.isEnabled = items.isNotEmpty()
        checkoutButton.alpha = if (items.isNotEmpty()) 1f else 0.45f
        if (items.isEmpty()) {
            addEmptyState("Your cart is empty.")
            return
        }
        items.forEach { item ->
            val view = layoutInflater.inflate(R.layout.item_cart, cartContainer, false)
            view.findViewById<TextView>(R.id.cartItemNameText).text = item.name
            view.findViewById<TextView>(R.id.cartItemPriceText).text = "${formatPrice(item.price)} each"
            view.findViewById<TextView>(R.id.cartQuantityText).text = item.quantity.toString()
            view.findViewById<Button>(R.id.cartPlusButton).setOnClickListener {
                cartStore.updateQuantity(item.mealId, item.quantity + 1)
                renderCart()
            }
            view.findViewById<Button>(R.id.cartMinusButton).setOnClickListener {
                cartStore.updateQuantity(item.mealId, (item.quantity - 1).coerceAtLeast(1))
                renderCart()
            }
            view.findViewById<Button>(R.id.cartRemoveButton).setOnClickListener {
                cartStore.remove(item.mealId)
                renderCart()
            }
            cartContainer.addView(view)
        }
    }

    private fun addEmptyState(message: String) {
        val empty = layoutInflater.inflate(R.layout.item_empty_state, cartContainer, false) as TextView
        empty.text = message
        cartContainer.addView(empty)
    }
}
