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
import com.it342g7.grabngo.data.model.LoginResponse
import com.it342g7.grabngo.mvp.LoginContract
import com.it342g7.grabngo.mvp.LoginPresenter
import com.it342g7.grabngo.ui.showToast

class LoginActivity : Activity(), LoginContract.View {
    private lateinit var presenter: LoginContract.Presenter
    private lateinit var session: SessionManager
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loading: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = SessionManager(this)
        if (session.isLoggedIn()) {
            startActivity(Intent(this, if (session.isAdmin()) AdminDashboardActivity::class.java else DashboardActivity::class.java))
            finish()
            return
        }
        presenter = LoginPresenter(this)
        setContentView(R.layout.activity_login)

        emailInput = findViewById(R.id.loginEmailInput)
        passwordInput = findViewById(R.id.loginPasswordInput)
        loading = findViewById(R.id.loginLoading)

        findViewById<Button>(R.id.loginButton).setOnClickListener {
            presenter.login(emailInput.text.toString(), passwordInput.text.toString())
        }
        findViewById<Button>(R.id.registerButton).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
        findViewById<Button>(R.id.adminLoginButton).setOnClickListener {
            startActivity(Intent(this, AdminLoginActivity::class.java))
        }
    }

    override fun showLoading(isLoading: Boolean) {
        loading.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    override fun showError(message: String) { showToast(message) }

    override fun navigateToDashboard(response: LoginResponse) {
        session.saveStudentSession(response)
        startActivity(Intent(this, if (session.isAdmin()) AdminDashboardActivity::class.java else DashboardActivity::class.java))
        finish()
    }
}
