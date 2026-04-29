package com.example.budgettracker.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("budget_tracker_prefs", Context.MODE_PRIVATE)

    fun saveUserSession(userId: Long, username: String) {
        prefs.edit().apply {
            putLong("user_id", userId)
            putString("username", username)
            putBoolean("is_logged_in", true)
            apply()
        }
    }

    fun getUserId(): Long = prefs.getLong("user_id", -1)

    fun getUsername(): String? = prefs.getString("username", null)

    fun isLoggedIn(): Boolean = prefs.getBoolean("is_logged_in", false)

    fun logout() {
        prefs.edit().clear().apply()
    }
}