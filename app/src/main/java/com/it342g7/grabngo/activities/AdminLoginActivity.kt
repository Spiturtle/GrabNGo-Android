package com.it342g7.grabngo.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import com.it342g7.grabngo.R
import com.it342g7.grabngo.data.local.SessionManager
import com.it342g7.grabngo.mvp.AdminLoginContract
import com.it342g7.grabngo.mvp.AdminLoginPresenter
import com.it342g7.grabngo.ui.showToast

class AdminLoginActivity : Activity(), AdminLoginContract.View {
    private lateinit var presenter: AdminLoginContract.Presenter
    private lateinit var session: SessionManager
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loading: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        presenter = AdminLoginPresenter(this)
        session = SessionManager(this)
        setContentView(R.layout.activity_admin_login)

        emailInput = findViewById(R.id.adminEmailInput)
        passwordInput = findViewById(R.id.adminPasswordInput)
        loading = findViewById(R.id.adminLoginLoading)

        findViewById<Button>(R.id.adminLoginSubmitButton).setOnClickListener {
            presenter.login(emailInput.text.toString(), passwordInput.text.toString())
        }
        findViewById<Button>(R.id.adminBackButton).setOnClickListener { finish() }
    }

    override fun showLoading(isLoading: Boolean) { loading.visibility = if (isLoading) View.VISIBLE else View.GONE }
    override fun showMessage(message: String) { showToast(message) }
    override fun navigateToAdminDashboard(email: String) {
        session.saveAdminSession(email)
        startActivity(Intent(this, AdminDashboardActivity::class.java))
        finish()
    }
}
