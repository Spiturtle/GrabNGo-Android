package com.it342g7.grabngo.mvp

import com.it342g7.grabngo.data.model.*
import com.it342g7.grabngo.data.network.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun responseError(response: Response<*>): String {
    val body = runCatching { response.errorBody()?.string() }.getOrNull()
    return when {
        !body.isNullOrBlank() -> body
        response.message().isNotBlank() -> response.message()
        else -> "Request failed with code ${response.code()}"
    }
}

private fun <T> Call<T>.enqueueResult(onSuccess: (T) -> Unit, onError: (String) -> Unit) {
    enqueue(object : Callback<T> {
        override fun onResponse(call: Call<T>, response: Response<T>) {
            val body = response.body()
            if (response.isSuccessful && body != null) {
                onSuccess(body)
            } else if (response.isSuccessful && body == null) {
                onError("Empty response from server.")
            } else {
                onError(responseError(response))
            }
        }

        override fun onFailure(call: Call<T>, t: Throwable) {
            onError(t.message ?: "Network request failed.")
        }
    })
}

class LoginPresenter(private val view: LoginContract.View) : LoginContract.Presenter {
    override fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            view.showError("Email and password are required.")
            return
        }
        view.showLoading(true)
        ApiClient.service.login(LoginRequest(email.trim(), password)).enqueueResult({ response ->
            view.showLoading(false)
            if (response.message == "Login successful.") {
                view.navigateToDashboard(response)
            } else {
                view.showError(response.message ?: "Invalid credentials.")
            }
        }, { error ->
            view.showLoading(false)
            view.showError(error)
        })
    }
}

class RegisterPresenter(private val view: RegisterContract.View) : RegisterContract.Presenter {
    override fun register(studentId: String, fullName: String, email: String, password: String, confirmPassword: String) {
        if (studentId.isBlank() || fullName.isBlank() || email.isBlank() || password.isBlank()) {
            view.showMessage("Complete all fields.")
            return
        }
        if (!studentId.matches(Regex("""\d{2}-\d{4}-\d{3}"""))) {
            view.showMessage("Student ID must match YY-NNNN-NNN.")
            return
        }
        if (!email.contains("@")) {
            view.showMessage("Enter a valid institutional email.")
            return
        }
        if (password != confirmPassword) {
            view.showMessage("Passwords do not match.")
            return
        }
        view.showLoading(true)
        ApiClient.service.register(RegisterRequest(studentId.trim(), email.trim(), fullName.trim(), password, confirmPassword)).enqueueResult({ message ->
            view.showLoading(false)
            view.showMessage(message)
            if (message == "Account created successfully.") view.navigateToLogin()
        }, { error ->
            view.showLoading(false)
            view.showMessage(error)
        })
    }
}

class MealPresenter(private val view: MealContract.View) : MealContract.Presenter {
    override fun loadMeals() {
        view.showLoading(true)
        ApiClient.service.getAvailableMeals().enqueueResult({ meals ->
            view.showLoading(false)
            view.showMeals(meals)
        }, { error ->
            view.showLoading(false)
            view.showError(error)
        })
    }
}

class CheckoutPresenter(private val view: CheckoutContract.View) : CheckoutContract.Presenter {
    override fun placeOrders(items: List<CartItem>, customerEmail: String, customerName: String, pickupDate: String, pickupTime: String, paymentMethod: String) {
        if (items.isEmpty()) {
            view.showMessage("Cart is empty.")
            return
        }
        if (customerEmail.isBlank() || customerName.isBlank()) {
            view.showMessage("Missing user session. Log in again.")
            return
        }
        if (pickupDate.isBlank() || pickupTime.isBlank()) {
            view.showMessage("Pickup date and time are required.")
            return
        }
        val expanded = mutableListOf<CreateOrderRequest>()
        val stamp = SimpleDateFormat("yyyyMMddHHmmss", Locale.US).format(Date())
        var index = 1
        items.forEach { item ->
            repeat(item.quantity.coerceAtLeast(1)) {
                expanded.add(
                    CreateOrderRequest(
                        orderId = "GNG-$stamp-${index++}",
                        mealId = item.mealId,
                        customerEmail = customerEmail,
                        customerName = customerName,
                        pickupDate = pickupDate,
                        pickupTime = pickupTime
                    )
                )
            }
        }

        view.showLoading(true)
        val errors = mutableListOf<String>()
        var firstOrderId = ""
        val totalAmount = items.sumOf { it.price * it.quantity }
        
        fun submitAt(position: Int) {
            if (position >= expanded.size) {
                view.showLoading(false)
                if (errors.isEmpty()) {
                    view.navigateToConfirmation(firstOrderId, pickupDate, pickupTime, totalAmount)
                } else {
                    view.showMessage("Some orders failed: ${errors.joinToString("; ")}")
                }
                return
            }
            if (position == 0) firstOrderId = expanded[position].orderId
            ApiClient.service.createOrder(expanded[position]).enqueueResult({
                submitAt(position + 1)
            }, { error ->
                errors.add(error)
                submitAt(position + 1)
            })
        }
        submitAt(0)
    }
}

class OrderHistoryPresenter(private val view: OrderHistoryContract.View) : OrderHistoryContract.Presenter {
    override fun loadOrders(customerEmail: String) {
        if (customerEmail.isBlank()) {
            view.showError("Missing email. Log in again.")
            return
        }
        view.showLoading(true)
        ApiClient.service.getOrdersByCustomerEmail(customerEmail).enqueueResult({ orders ->
            view.showLoading(false)
            view.showOrders(orders)
        }, { error ->
            view.showLoading(false)
            view.showError(error)
        })
    }
}

class ProfilePresenter(private val view: ProfileContract.View) : ProfileContract.Presenter {
    override fun loadProfile(email: String) {
        view.showLoading(true)
        ApiClient.service.getProfile(email).enqueueResult({ profile ->
            view.showLoading(false)
            view.showProfile(profile)
        }, { error ->
            view.showLoading(false)
            view.showMessage(error)
        })
    }

    override fun updateProfile(email: String, fullName: String) {
        if (fullName.isBlank()) {
            view.showMessage("Full name is required.")
            return
        }
        view.showLoading(true)
        ApiClient.service.updateProfile(UpdateProfileRequest(email, fullName.trim())).enqueueResult({ message ->
            view.showLoading(false)
            view.showMessage(message)
            loadProfile(email)
        }, { error ->
            view.showLoading(false)
            view.showMessage(error)
        })
    }

    override fun changePassword(email: String, currentPassword: String, newPassword: String, confirmPassword: String) {
        if (currentPassword.isBlank() || newPassword.isBlank() || confirmPassword.isBlank()) {
            view.showMessage("Complete all password fields.")
            return
        }
        if (newPassword != confirmPassword) {
            view.showMessage("New passwords do not match.")
            return
        }
        view.showLoading(true)
        ApiClient.service.changePassword(ChangePasswordRequest(email, currentPassword, newPassword, confirmPassword)).enqueueResult({ message ->
            view.showLoading(false)
            view.showMessage(message)
        }, { error ->
            view.showLoading(false)
            view.showMessage(error)
        })
    }
}

class AdminLoginPresenter(private val view: AdminLoginContract.View) : AdminLoginContract.Presenter {
    override fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            view.showMessage("Admin email and password are required.")
            return
        }
        view.showLoading(true)
        ApiClient.service.adminLogin(AdminLoginRequest(email.trim(), password)).enqueueResult({ message ->
            view.showLoading(false)
            if (message == "Login successful.") view.navigateToAdminDashboard(email.trim()) else view.showMessage(message)
        }, { error ->
            view.showLoading(false)
            view.showMessage(error)
        })
    }
}

class AdminDashboardPresenter(private val view: AdminDashboardContract.View) : AdminDashboardContract.Presenter {
    override fun loadOrders() {
        view.showLoading(true)
        ApiClient.service.getAdminOrders().enqueueResult({ orders ->
            view.showLoading(false)
            view.showOrders(orders)
        }, { error ->
            view.showLoading(false)
            view.showMessage(error)
        })
    }

    override fun loadMeals() {
        view.showLoading(true)
        ApiClient.service.getAdminMeals().enqueueResult({ meals ->
            view.showLoading(false)
            view.showMeals(meals)
        }, { error ->
            view.showLoading(false)
            view.showMessage(error)
        })
    }

    override fun updateOrderStatus(id: Long, status: String) {
        view.showLoading(true)
        ApiClient.service.updateOrderStatus(id, UpdateOrderStatusRequest(status)).enqueueResult({
            view.showLoading(false)
            view.showMessage("Order status updated.")
            loadOrders()
        }, { error ->
            view.showLoading(false)
            view.showMessage(error)
        })
    }

    override fun createMeal(name: String, description: String, price: Double, available: Boolean) {
        if (name.isBlank()) {
            view.showMessage("Meal name is required.")
            return
        }
        view.showLoading(true)
        ApiClient.service.createMeal(MealRequest(name.trim(), description.trim(), price, available)).enqueueResult({
            view.showLoading(false)
            view.showMessage("Meal created.")
            loadMeals()
        }, { error ->
            view.showLoading(false)
            view.showMessage(error)
        })
    }

    override fun updateMeal(id: Long, name: String, description: String, price: Double, available: Boolean) {
        view.showLoading(true)
        ApiClient.service.updateMeal(id, MealRequest(name.trim(), description.trim(), price, available)).enqueueResult({
            view.showLoading(false)
            view.showMessage("Meal updated.")
            loadMeals()
        }, { error ->
            view.showLoading(false)
            view.showMessage(error)
        })
    }

    override fun deleteMeal(id: Long) {
        view.showLoading(true)
        ApiClient.service.deleteMeal(id).enqueueResult({ message ->
            view.showLoading(false)
            view.showMessage(message)
            loadMeals()
        }, { error ->
            view.showLoading(false)
            view.showMessage(error)
        })
    }
}
