package com.it342g7.grabngo.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import com.it342g7.grabngo.R
import com.it342g7.grabngo.data.local.SessionManager
import com.it342g7.grabngo.data.model.Meal
import com.it342g7.grabngo.data.model.Order
import com.it342g7.grabngo.mvp.AdminDashboardContract
import com.it342g7.grabngo.mvp.AdminDashboardPresenter
import com.it342g7.grabngo.ui.formatPrice
import com.it342g7.grabngo.ui.showToast

class AdminDashboardActivity : Activity(), AdminDashboardContract.View {
    private lateinit var presenter: AdminDashboardContract.Presenter
    private lateinit var session: SessionManager
    private lateinit var loading: ProgressBar
    private lateinit var orderContainer: LinearLayout
    private lateinit var mealContainer: LinearLayout
    private val statuses = listOf("PENDING", "PREPARING", "READY", "COMPLETED", "CANCELLED")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = SessionManager(this)
        presenter = AdminDashboardPresenter(this)
        setContentView(R.layout.activity_admin_dashboard)

        loading = findViewById(R.id.adminDashboardLoading)
        orderContainer = findViewById(R.id.adminOrderContainer)
        mealContainer = findViewById(R.id.adminMealContainer)

        findViewById<Button>(R.id.adminRefreshOrdersButton).setOnClickListener { presenter.loadOrders() }
        findViewById<Button>(R.id.adminRefreshMealsButton).setOnClickListener { presenter.loadMeals() }
        findViewById<Button>(R.id.adminLogoutButton).setOnClickListener {
            session.clear()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        presenter.loadOrders()
        presenter.loadMeals()
    }

    override fun showLoading(isLoading: Boolean) { loading.visibility = if (isLoading) View.VISIBLE else View.GONE }
    override fun showMessage(message: String) { showToast(message) }
    override fun showOrders(orders: List<Order>) { renderOrders(orders) }
    override fun showMeals(meals: List<Meal>) { renderMeals(meals) }

    private fun renderOrders(orders: List<Order>) {
        orderContainer.removeAllViews()
        if (orders.isEmpty()) {
            addEmptyState(orderContainer, "No orders available.")
            return
        }
        orders.sortedByDescending { it.id ?: 0L }.forEach { order ->
            val view = layoutInflater.inflate(R.layout.item_admin_order, orderContainer, false)
            view.findViewById<TextView>(R.id.adminOrderTitleText).text = "Order ${order.orderId ?: order.id ?: ""}"
            view.findViewById<TextView>(R.id.adminOrderStudentText).text = "Student: ${order.customerName ?: "Unknown"}"
            view.findViewById<TextView>(R.id.adminOrderEmailText).text = "Email: ${order.customerEmail.orEmpty()}"
            view.findViewById<TextView>(R.id.adminOrderMealText).text = "Meal: ${order.mealName ?: "Unknown"} - ${formatPrice(order.mealPrice)}"
            view.findViewById<TextView>(R.id.adminOrderPickupText).text = "Pickup: ${order.pickupDate.orEmpty()} ${order.pickupTime.orEmpty()}"
            val spinner = view.findViewById<Spinner>(R.id.adminOrderStatusSpinner)
            val index = statuses.indexOf(order.status ?: "PENDING").takeIf { it >= 0 } ?: 0
            spinner.setSelection(index)
            view.findViewById<Button>(R.id.adminOrderUpdateButton).setOnClickListener {
                val id = order.id
                if (id != null) presenter.updateOrderStatus(id, spinner.selectedItem.toString()) else showToast("Missing order ID.")
            }
            orderContainer.addView(view)
        }
    }

    private fun renderMeals(meals: List<Meal>) {
        mealContainer.removeAllViews()
        mealContainer.addView(newMealForm())
        if (meals.isEmpty()) {
            addEmptyState(mealContainer, "No meals available.")
            return
        }
        meals.forEach { meal ->
            val view = layoutInflater.inflate(R.layout.item_admin_meal, mealContainer, false)
            val nameInput = view.findViewById<EditText>(R.id.adminMealNameInput)
            val descriptionInput = view.findViewById<EditText>(R.id.adminMealDescriptionInput)
            val priceInput = view.findViewById<EditText>(R.id.adminMealPriceInput)
            val availableInput = view.findViewById<CheckBox>(R.id.adminMealAvailableInput)

            view.findViewById<TextView>(R.id.adminMealTitleText).text = "Meal #${meal.id}"
            nameInput.setText(meal.name)
            descriptionInput.setText(meal.description.orEmpty())
            priceInput.setText(meal.price.toString())
            availableInput.isChecked = meal.available

            view.findViewById<Button>(R.id.adminMealUpdateButton).setOnClickListener {
                presenter.updateMeal(
                    meal.id,
                    nameInput.text.toString(),
                    descriptionInput.text.toString(),
                    priceInput.text.toString().toDoubleOrNull() ?: 0.0,
                    availableInput.isChecked
                )
            }
            view.findViewById<Button>(R.id.adminMealDeleteButton).setOnClickListener { presenter.deleteMeal(meal.id) }
            mealContainer.addView(view)
        }
    }

    private fun newMealForm(): View {
        val view = layoutInflater.inflate(R.layout.item_admin_new_meal, mealContainer, false)
        val nameInput = view.findViewById<EditText>(R.id.adminNewMealNameInput)
        val descriptionInput = view.findViewById<EditText>(R.id.adminNewMealDescriptionInput)
        val priceInput = view.findViewById<EditText>(R.id.adminNewMealPriceInput)
        val availableInput = view.findViewById<CheckBox>(R.id.adminNewMealAvailableInput)
        view.findViewById<Button>(R.id.adminNewMealCreateButton).setOnClickListener {
            presenter.createMeal(
                nameInput.text.toString(),
                descriptionInput.text.toString(),
                priceInput.text.toString().toDoubleOrNull() ?: 0.0,
                availableInput.isChecked
            )
        }
        return view
    }

    private fun addEmptyState(container: LinearLayout, message: String) {
        val empty = layoutInflater.inflate(R.layout.item_empty_state, container, false) as TextView
        empty.text = message
        container.addView(empty)
    }
}
