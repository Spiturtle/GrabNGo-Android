package com.it342g7.grabngo.activities

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import com.it342g7.grabngo.R
import com.it342g7.grabngo.mvp.RegisterContract
import com.it342g7.grabngo.mvp.RegisterPresenter
import com.it342g7.grabngo.ui.showToast

class RegisterActivity : Activity(), RegisterContract.View {
    private lateinit var presenter: RegisterContract.Presenter
    private lateinit var studentIdInput: EditText
    private lateinit var fullNameInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var confirmInput: EditText
    private lateinit var loading: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        presenter = RegisterPresenter(this)
        setContentView(R.layout.activity_register)

        studentIdInput = findViewById(R.id.registerStudentIdInput)
        fullNameInput = findViewById(R.id.registerFullNameInput)
        emailInput = findViewById(R.id.registerEmailInput)
        passwordInput = findViewById(R.id.registerPasswordInput)
        confirmInput = findViewById(R.id.registerConfirmInput)
        loading = findViewById(R.id.registerLoading)

        findViewById<Button>(R.id.registerSubmitButton).setOnClickListener {
            presenter.register(
                studentIdInput.text.toString(),
                fullNameInput.text.toString(),
                emailInput.text.toString(),
                passwordInput.text.toString(),
                confirmInput.text.toString()
            )
        }
        findViewById<Button>(R.id.registerBackButton).setOnClickListener { finish() }
    }

    override fun showLoading(isLoading: Boolean) { loading.visibility = if (isLoading) View.VISIBLE else View.GONE }
    override fun showMessage(message: String) { showToast(message) }
    override fun navigateToLogin() { finish() }
}
