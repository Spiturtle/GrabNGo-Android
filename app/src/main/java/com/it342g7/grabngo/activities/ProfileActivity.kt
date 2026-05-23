package com.it342g7.grabngo.activities

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import com.it342g7.grabngo.R
import com.it342g7.grabngo.data.local.SessionManager
import com.it342g7.grabngo.data.model.ProfileResponse
import com.it342g7.grabngo.mvp.ProfileContract
import com.it342g7.grabngo.mvp.ProfilePresenter
import com.it342g7.grabngo.ui.initialsFrom
import com.it342g7.grabngo.ui.setupBottomNavigation
import com.it342g7.grabngo.ui.showToast

class ProfileActivity : Activity(), ProfileContract.View {
    private lateinit var presenter: ProfileContract.Presenter
    private lateinit var session: SessionManager
    private lateinit var fullNameInput: EditText
    private lateinit var currentPasswordInput: EditText
    private lateinit var newPasswordInput: EditText
    private lateinit var confirmPasswordInput: EditText
    private lateinit var loading: ProgressBar
    private lateinit var nameText: TextView
    private lateinit var avatarText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        presenter = ProfilePresenter(this)
        session = SessionManager(this)
        setContentView(R.layout.activity_profile)

        avatarText = findViewById(R.id.profileAvatarText)
        nameText = findViewById(R.id.profileNameText)
        fullNameInput = findViewById(R.id.profileFullNameInput)
        currentPasswordInput = findViewById(R.id.profileCurrentPasswordInput)
        newPasswordInput = findViewById(R.id.profileNewPasswordInput)
        confirmPasswordInput = findViewById(R.id.profileConfirmPasswordInput)
        loading = findViewById(R.id.profileLoading)

        findViewById<TextView>(R.id.profileEmailText).text = session.email()
        findViewById<TextView>(R.id.profileStudentIdText).text = "Student ID: ${session.studentId().ifBlank { "Not loaded" }}"
        fullNameInput.setText(session.fullName())
        bindProfileHeader(session.fullName())

        findViewById<Button>(R.id.profileUpdateButton).setOnClickListener {
            presenter.updateProfile(session.email(), fullNameInput.text.toString())
        }
        findViewById<Button>(R.id.profileChangePasswordButton).setOnClickListener {
            presenter.changePassword(
                session.email(),
                currentPasswordInput.text.toString(),
                newPasswordInput.text.toString(),
                confirmPasswordInput.text.toString()
            )
        }
        findViewById<Button>(R.id.profileBackButton).setOnClickListener { finish() }
        setupBottomNavigation("profile")
    }

    override fun onResume() {
        super.onResume()
        presenter.loadProfile(session.email())
    }

    override fun showLoading(isLoading: Boolean) { loading.visibility = if (isLoading) View.VISIBLE else View.GONE }

    override fun showProfile(profile: ProfileResponse) {
        val name = profile.fullName.orEmpty()
        if (name.isNotBlank()) {
            fullNameInput.setText(name)
            session.updateFullName(name)
            bindProfileHeader(name)
        }
    }

    override fun showMessage(message: String) { showToast(message) }

    private fun bindProfileHeader(name: String) {
        val displayName = name.ifBlank { session.email() }
        nameText.text = displayName
        avatarText.text = initialsFrom(displayName, session.email())
    }
}
