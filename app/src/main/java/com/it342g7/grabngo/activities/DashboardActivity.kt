package com.it342g7.grabngo.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.it342g7.grabngo.R
import com.it342g7.grabngo.data.local.CartStore
import com.it342g7.grabngo.data.local.SessionManager
import com.it342g7.grabngo.data.model.Meal
import com.it342g7.grabngo.mvp.MealContract
import com.it342g7.grabngo.mvp.MealPresenter
import com.it342g7.grabngo.ui.formatPrice
import com.it342g7.grabngo.ui.setupBottomNavigation
import com.it342g7.grabngo.ui.showToast

class DashboardActivity : Activity(), MealContract.View {
    private lateinit var presenter: MealContract.Presenter
    private lateinit var session: SessionManager
    private lateinit var cartStore: CartStore
    private lateinit var loading: ProgressBar
    private lateinit var mealContainer: LinearLayout
    private lateinit var searchInput: EditText
    private var meals: List<Meal> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = SessionManager(this)
        cartStore = CartStore(this)
        if (!session.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        presenter = MealPresenter(this)
        setContentView(R.layout.activity_dashboard)

        findViewById<TextView>(R.id.dashboardWelcomeText).text = session.fullName().ifBlank { session.email() }
        searchInput = findViewById(R.id.dashboardSearchInput)
        loading = findViewById(R.id.dashboardLoading)
        mealContainer = findViewById(R.id.dashboardMealContainer)

        setupBottomNavigation("home")
        findViewById<Button>(R.id.dashboardLogoutButton).setOnClickListener {
            session.clear()
            cartStore.clear()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { renderMeals() }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    override fun onResume() {
        super.onResume()
        updateCartLabel()
        presenter.loadMeals()
    }

    override fun showLoading(isLoading: Boolean) { loading.visibility = if (isLoading) View.VISIBLE else View.GONE }
    override fun showMeals(meals: List<Meal>) { this.meals = meals; renderMeals() }
    override fun showError(message: String) { showToast(message) }

    private fun renderMeals() {
        mealContainer.removeAllViews()
        val q = searchInput.text.toString().trim().lowercase()
        val filtered = meals.filter { q.isBlank() || it.name.lowercase().contains(q) || it.description.orEmpty().lowercase().contains(q) }
        if (filtered.isEmpty()) {
            addEmptyState("No meals found.")
            return
        }
        filtered.forEach { meal ->
            val item = layoutInflater.inflate(R.layout.item_meal_dashboard, mealContainer, false)
            item.findViewById<TextView>(R.id.mealNameText).text = meal.name
            item.findViewById<TextView>(R.id.mealPriceText).text = formatPrice(meal.price)
            item.findViewById<TextView>(R.id.mealDescriptionText).text = meal.description ?: "No description."
            item.findViewById<TextView>(R.id.mealStatusText).text = if (meal.available) "Available" else "Unavailable"
            item.findViewById<Button>(R.id.mealDetailButton).setOnClickListener {
                val intent = Intent(this, MealDetailActivity::class.java)
                intent.putExtra("id", meal.id)
                intent.putExtra("name", meal.name)
                intent.putExtra("description", meal.description)
                intent.putExtra("price", meal.price)
                intent.putExtra("available", meal.available)
                startActivity(intent)
            }
            item.findViewById<Button>(R.id.mealAddButton).apply {
                isEnabled = meal.available
                alpha = if (meal.available) 1f else 0.45f
                setOnClickListener {
                    cartStore.addMeal(meal, 1)
                    updateCartLabel()
                    showToast("Added to cart.")
                }
            }
            mealContainer.addView(item)
        }
    }

    private fun updateCartLabel() {
        val count = cartStore.count()
        findViewById<Button>(R.id.navCartButton)?.text = if (count > 0) "Cart ($count)" else "Cart"
    }

    private fun addEmptyState(message: String) {
        val empty = layoutInflater.inflate(R.layout.item_empty_state, mealContainer, false) as TextView
        empty.text = message
        mealContainer.addView(empty)
    }
}
