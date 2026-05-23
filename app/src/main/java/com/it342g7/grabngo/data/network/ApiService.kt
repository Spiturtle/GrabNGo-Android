package com.it342g7.grabngo.data.network

import com.it342g7.grabngo.data.model.*
import retrofit2.Call
import retrofit2.http.*

interface ApiService {
    @POST("api/auth/login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @POST("api/auth/register")
    fun register(@Body request: RegisterRequest): Call<String>

    @POST("api/auth/change-password")
    fun changePassword(@Body request: ChangePasswordRequest): Call<String>

    @POST("api/auth/update-profile")
    fun updateProfile(@Body request: UpdateProfileRequest): Call<String>

    @GET("api/auth/profile")
    fun getProfile(@Query("institutionalEmail") institutionalEmail: String): Call<ProfileResponse>

    @GET("api/meals")
    fun getAvailableMeals(): Call<List<Meal>>

    @POST("api/orders")
    fun createOrder(@Body request: CreateOrderRequest): Call<Order>

    @GET("api/orders")
    fun getOrdersByCustomerEmail(@Query("customerEmail") customerEmail: String): Call<List<Order>>

    @POST("api/admin/login")
    fun adminLogin(@Body request: AdminLoginRequest): Call<String>

    @GET("api/admin/orders")
    fun getAdminOrders(): Call<List<Order>>

    @PUT("api/admin/orders/{id}/status")
    fun updateOrderStatus(
        @Path("id") id: Long,
        @Body request: UpdateOrderStatusRequest
    ): Call<Order>

    @GET("api/admin/meals")
    fun getAdminMeals(): Call<List<Meal>>

    @POST("api/admin/meals")
    fun createMeal(@Body request: MealRequest): Call<Meal>

    @PUT("api/admin/meals/{id}")
    fun updateMeal(
        @Path("id") id: Long,
        @Body request: MealRequest
    ): Call<Meal>

    @DELETE("api/admin/meals/{id}")
    fun deleteMeal(@Path("id") id: Long): Call<String>
}
