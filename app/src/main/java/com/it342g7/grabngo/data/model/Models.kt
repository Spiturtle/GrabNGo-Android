package com.it342g7.grabngo.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val institutionalEmail: String,
    val password: String
)

data class LoginResponse(
    val message: String? = null,
    val institutionalEmail: String? = null,
    val fullName: String? = null,
    val studentId: String? = null,
    val role: String? = null
)

data class RegisterRequest(
    val studentId: String,
    val institutionalEmail: String,
    val fullName: String,
    val password: String,
    val confirmPassword: String
)

data class ChangePasswordRequest(
    val institutionalEmail: String,
    val currentPassword: String,
    val newPassword: String,
    val confirmPassword: String
)

data class UpdateProfileRequest(
    val institutionalEmail: String,
    val fullName: String
)

data class ProfileResponse(
    val studentId: String? = null,
    val institutionalEmail: String? = null,
    val fullName: String? = null,
    val role: String? = null
)

data class AdminLoginRequest(
    val email: String,
    val password: String
)

data class Meal(
    val id: Long = 0L,
    val name: String = "",
    val description: String? = null,
    val price: Double = 0.0,
    val available: Boolean = true
)

data class MealRequest(
    val name: String,
    val description: String,
    val price: Double,
    val available: Boolean
)

data class CreateOrderRequest(
    val orderId: String,
    val mealId: Long,
    val customerEmail: String,
    val customerName: String,
    val pickupDate: String,
    val pickupTime: String
)

data class Order(
    val id: Long? = null,
    val orderId: String? = null,
    val mealId: Long? = null,
    val mealName: String? = null,
    val mealPrice: Double? = null,
    val customerEmail: String? = null,
    val customerName: String? = null,
    val pickupTime: String? = null,
    val pickupDate: String? = null,
    val status: String? = null,
    val orderedAt: String? = null
)

data class UpdateOrderStatusRequest(
    val status: String
)

data class CartItem(
    val mealId: Long,
    val name: String,
    val description: String?,
    val price: Double,
    val available: Boolean,
    var quantity: Int = 1
)
