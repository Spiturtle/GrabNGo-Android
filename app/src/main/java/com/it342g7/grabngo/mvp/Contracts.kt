package com.it342g7.grabngo.mvp

import com.it342g7.grabngo.data.model.*

object LoginContract {
    interface View {
        fun showLoading(isLoading: Boolean)
        fun showError(message: String)
        fun navigateToDashboard(response: LoginResponse)
    }

    interface Presenter {
        fun login(email: String, password: String)
    }
}

object RegisterContract {
    interface View {
        fun showLoading(isLoading: Boolean)
        fun showMessage(message: String)
        fun navigateToLogin()
    }

    interface Presenter {
        fun register(studentId: String, fullName: String, email: String, password: String, confirmPassword: String)
    }
}

object MealContract {
    interface View {
        fun showLoading(isLoading: Boolean)
        fun showMeals(meals: List<Meal>)
        fun showError(message: String)
    }

    interface Presenter {
        fun loadMeals()
    }
}

object CheckoutContract {
    interface View {
        fun showLoading(isLoading: Boolean)
        fun showMessage(message: String)
        fun navigateToConfirmation(orderId: String, pickupDate: String, pickupTime: String, totalAmount: Double)
    }

    interface Presenter {
        fun placeOrders(items: List<CartItem>, customerEmail: String, customerName: String, pickupDate: String, pickupTime: String, paymentMethod: String)
    }
}

object OrderHistoryContract {
    interface View {
        fun showLoading(isLoading: Boolean)
        fun showOrders(orders: List<Order>)
        fun showError(message: String)
    }

    interface Presenter {
        fun loadOrders(customerEmail: String)
    }
}

object ProfileContract {
    interface View {
        fun showLoading(isLoading: Boolean)
        fun showProfile(profile: ProfileResponse)
        fun showMessage(message: String)
    }

    interface Presenter {
        fun loadProfile(email: String)
        fun updateProfile(email: String, fullName: String)
        fun changePassword(email: String, currentPassword: String, newPassword: String, confirmPassword: String)
    }
}

object AdminLoginContract {
    interface View {
        fun showLoading(isLoading: Boolean)
        fun showMessage(message: String)
        fun navigateToAdminDashboard(email: String)
    }

    interface Presenter {
        fun login(email: String, password: String)
    }
}

object AdminDashboardContract {
    interface View {
        fun showLoading(isLoading: Boolean)
        fun showOrders(orders: List<Order>)
        fun showMeals(meals: List<Meal>)
        fun showMessage(message: String)
    }

    interface Presenter {
        fun loadOrders()
        fun loadMeals()
        fun updateOrderStatus(id: Long, status: String)
        fun createMeal(name: String, description: String, price: Double, available: Boolean)
        fun updateMeal(id: Long, name: String, description: String, price: Double, available: Boolean)
        fun deleteMeal(id: Long)
    }
}
