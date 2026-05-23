package com.it342g7.grabngo.activities

import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import com.it342g7.grabngo.R
import com.it342g7.grabngo.data.local.CartStore
import com.it342g7.grabngo.data.local.SessionManager
import com.it342g7.grabngo.mvp.CheckoutContract
import com.it342g7.grabngo.mvp.CheckoutPresenter
import com.it342g7.grabngo.ui.formatPrice
import com.it342g7.grabngo.ui.showToast
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CheckoutActivity : Activity(), CheckoutContract.View {
    private lateinit var presenter: CheckoutContract.Presenter
    private lateinit var session: SessionManager
    private lateinit var cartStore: CartStore
    private lateinit var dateInput: EditText
    private lateinit var timeInput: EditText
    private lateinit var paymentSpinner: Spinner
    private lateinit var loading: ProgressBar
    private lateinit var summaryContainer: LinearLayout
    private lateinit var totalText: TextView

    private val calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        presenter = CheckoutPresenter(this)
        session = SessionManager(this)
        cartStore = CartStore(this)
        setContentView(R.layout.activity_checkout)

        summaryContainer = findViewById(R.id.checkoutSummaryContainer)
        totalText = findViewById(R.id.checkoutTotalText)
        dateInput = findViewById(R.id.checkoutDateInput)
        timeInput = findViewById(R.id.checkoutTimeInput)
        paymentSpinner = findViewById(R.id.checkoutPaymentSpinner)
        loading = findViewById(R.id.checkoutLoading)

        updateDateLabel()
        updateTimeLabel()
        renderSummary()

        dateInput.setOnClickListener { showDatePicker() }
        timeInput.setOnClickListener { showTimePicker() }

        findViewById<Button>(R.id.checkoutConfirmButton).setOnClickListener {
            val payment = paymentSpinner.selectedItem.toString()
            session.saveLastPaymentMethod(payment)
            presenter.placeOrders(
                cartStore.getItems(),
                session.email(),
                session.fullName().ifBlank { session.email() },
                dateInput.text.toString(),
                timeInput.text.toString(),
                payment
            )
        }
        findViewById<Button>(R.id.checkoutBackButton).setOnClickListener { finish() }
    }

    private fun showDatePicker() {
        val dialog = DatePickerDialog(
            this,
            { _, year, month, day ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, day)
                updateDateLabel()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        dialog.datePicker.minDate = System.currentTimeMillis() - 1000
        dialog.show()
    }

    private fun showTimePicker() {
        TimePickerDialog(
            this,
            { _, hour, minute ->
                calendar.set(Calendar.HOUR_OF_DAY, hour)
                calendar.set(Calendar.MINUTE, minute)
                updateTimeLabel()
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false
        ).show()
    }

    private fun updateDateLabel() {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        dateInput.setText(format.format(calendar.time))
    }

    private fun updateTimeLabel() {
        val format = SimpleDateFormat("h:mm a", Locale.US)
        timeInput.setText(format.format(calendar.time))
    }

    private fun renderSummary() {
        summaryContainer.removeAllViews()
        val items = cartStore.getItems()
        if (items.isEmpty()) {
            val empty = layoutInflater.inflate(R.layout.item_empty_state, summaryContainer, false) as TextView
            empty.text = "Your cart is empty."
            summaryContainer.addView(empty)
        } else {
            items.forEach { item ->
                val row = layoutInflater.inflate(R.layout.item_checkout_summary, summaryContainer, false)
                row.findViewById<TextView>(R.id.checkoutLineNameText).text = "${item.quantity}x ${item.name}"
                row.findViewById<TextView>(R.id.checkoutLinePriceText).text = formatPrice(item.price * item.quantity)
                summaryContainer.addView(row)
            }
        }
        totalText.text = "Total: ${formatPrice(cartStore.total())}"
    }

    override fun showLoading(isLoading: Boolean) { loading.visibility = if (isLoading) View.VISIBLE else View.GONE }
    override fun showMessage(message: String) { showToast(message) }
    override fun navigateToConfirmation(orderId: String, pickupDate: String, pickupTime: String, totalAmount: Double) {
        val intent = Intent(this, OrderConfirmationActivity::class.java)
        intent.putExtra("orderId", orderId)
        intent.putExtra("pickupDate", pickupDate)
        intent.putExtra("pickupTime", pickupTime)
        intent.putExtra("totalAmount", totalAmount)
        startActivity(intent)
        finish()
    }
}
