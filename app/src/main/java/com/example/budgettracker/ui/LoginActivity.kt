package com.example.budgettracker

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.budgettracker.data.AppDatabase
import com.example.budgettracker.data.User
import com.example.budgettracker.utils.SessionManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var etRegisterUsername: EditText
    private lateinit var etRegisterPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var btnRegister: Button
    private lateinit var tvToggleMode: TextView
    private lateinit var loginModeLayout: android.widget.LinearLayout
    private lateinit var registerModeLayout: android.widget.LinearLayout

    private lateinit var sessionManager: SessionManager
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Initialize views
        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        etRegisterUsername = findViewById(R.id.etRegisterUsername)
        etRegisterPassword = findViewById(R.id.etRegisterPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnLogin = findViewById(R.id.btnLogin)
        btnRegister = findViewById(R.id.btnRegister)
        tvToggleMode = findViewById(R.id.tvToggleMode)
        loginModeLayout = findViewById(R.id.loginModeLayout)
        registerModeLayout = findViewById(R.id.registerModeLayout)

        sessionManager = SessionManager(this)
        database = AppDatabase.getDatabase(this)

        // Check if already logged in
        if (sessionManager.isLoggedIn()) {
            navigateToMain()
            return
        }

        setupClickListeners()
    }

    private fun setupClickListeners() {
        btnLogin.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter username and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            performLogin(username, password)
        }

        btnRegister.setOnClickListener {
            val username = etRegisterUsername.text.toString().trim()
            val password = etRegisterPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter username and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            performRegistration(username, password)
        }

        tvToggleMode.setOnClickListener {
            val isLoginMode = loginModeLayout.visibility == android.view.View.VISIBLE
            if (isLoginMode) {
                loginModeLayout.visibility = android.view.View.GONE
                registerModeLayout.visibility = android.view.View.VISIBLE
                tvToggleMode.text = "Already have an account? Login"
            } else {
                loginModeLayout.visibility = android.view.View.VISIBLE
                registerModeLayout.visibility = android.view.View.GONE
                tvToggleMode.text = "Don't have an account? Register"
            }
        }
    }

    private fun performLogin(username: String, password: String) {
        lifecycleScope.launch {
            val user = database.userDao().login(username, password)
            if (user != null) {
                sessionManager.saveUserSession(user.id, user.username)
                Toast.makeText(this@LoginActivity, "Login successful", Toast.LENGTH_SHORT).show()
                navigateToMain()
            } else {
                Toast.makeText(this@LoginActivity, "Invalid username or password", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun performRegistration(username: String, password: String) {
        lifecycleScope.launch {
            val exists = database.userDao().isUsernameTaken(username) > 0
            if (exists) {
                Toast.makeText(this@LoginActivity, "Username already taken", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val user = User(username = username, password = password)
            database.userDao().insertUser(user)
            Toast.makeText(this@LoginActivity, "Registration successful! Please login.", Toast.LENGTH_SHORT).show()

            // Switch back to login mode
            loginModeLayout.visibility = android.view.View.VISIBLE
            registerModeLayout.visibility = android.view.View.GONE
            tvToggleMode.text = "Don't have an account? Register"

            // Clear fields
            etUsername.setText("")
            etPassword.setText("")
            etRegisterUsername.setText("")
            etRegisterPassword.setText("")
            etConfirmPassword.setText("")
        }
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}