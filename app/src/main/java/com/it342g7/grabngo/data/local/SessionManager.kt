package com.it342g7.grabngo.data.local

import android.content.Context
import com.it342g7.grabngo.data.model.LoginResponse

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("grabngo_session", Context.MODE_PRIVATE)

    fun saveStudentSession(response: LoginResponse) {
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, true)
            .putBoolean(KEY_ADMIN, response.role?.equals("ADMIN", ignoreCase = true) == true)
            .putString(KEY_EMAIL, response.institutionalEmail.orEmpty())
            .putString(KEY_FULL_NAME, response.fullName.orEmpty())
            .putString(KEY_STUDENT_ID, response.studentId.orEmpty())
            .putString(KEY_ROLE, response.role.orEmpty())
            .apply()
    }

    fun saveAdminSession(email: String) {
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, true)
            .putBoolean(KEY_ADMIN, true)
            .putString(KEY_EMAIL, email)
            .putString(KEY_FULL_NAME, "Cafeteria Admin")
            .putString(KEY_ROLE, "ADMIN")
            .apply()
    }

    fun updateFullName(fullName: String) {
        prefs.edit().putString(KEY_FULL_NAME, fullName).apply()
    }

    fun saveLastPaymentMethod(paymentMethod: String) {
        prefs.edit().putString(KEY_LAST_PAYMENT_METHOD, paymentMethod).apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_LOGGED_IN, false)
    fun isAdmin(): Boolean = prefs.getBoolean(KEY_ADMIN, false)
    fun email(): String = prefs.getString(KEY_EMAIL, "") ?: ""
    fun fullName(): String = prefs.getString(KEY_FULL_NAME, "") ?: ""
    fun studentId(): String = prefs.getString(KEY_STUDENT_ID, "") ?: ""
    fun role(): String = prefs.getString(KEY_ROLE, "") ?: ""
    fun lastPaymentMethod(): String = prefs.getString(KEY_LAST_PAYMENT_METHOD, "Cash") ?: "Cash"

    companion object {
        private const val KEY_LOGGED_IN = "logged_in"
        private const val KEY_ADMIN = "admin"
        private const val KEY_EMAIL = "email"
        private const val KEY_FULL_NAME = "full_name"
        private const val KEY_STUDENT_ID = "student_id"
        private const val KEY_ROLE = "role"
        private const val KEY_LAST_PAYMENT_METHOD = "last_payment_method"
    }
}
