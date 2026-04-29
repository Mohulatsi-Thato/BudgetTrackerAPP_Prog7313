package com.example.budgettracker

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettracker.adapters.ExpenseAdapter
import com.example.budgettracker.data.AppDatabase
import com.example.budgettracker.utils.SessionManager
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var fabAddExpense: FloatingActionButton
    private lateinit var btnViewReports: android.widget.Button
    private lateinit var btnLogout: android.widget.Button

    private lateinit var sessionManager: SessionManager
    private lateinit var database: AppDatabase
    private lateinit var expenseAdapter: ExpenseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views
        recyclerView = findViewById(R.id.recyclerViewExpenses)
        fabAddExpense = findViewById(R.id.fabAddExpense)
        btnViewReports = findViewById(R.id.btnViewReports)
        btnLogout = findViewById(R.id.btnLogout)

        sessionManager = SessionManager(this)
        database = AppDatabase.getDatabase(this)

        // Check if user is logged in
        if (!sessionManager.isLoggedIn()) {
            navigateToLogin()
            return
        }

        setupRecyclerView()
        loadExpenses()

        // FAB to add new expense
        fabAddExpense.setOnClickListener {
            val intent = Intent(this, AddExpenseActivity::class.java)
            startActivity(intent)
        }

        // View Reports button
        btnViewReports.setOnClickListener {
            val intent = Intent(this, ReportsActivity::class.java)
            startActivity(intent)
        }

        // Logout button
        btnLogout.setOnClickListener {
            sessionManager.logout()
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
            navigateToLogin()
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh the expense list when returning to this activity
        loadExpenses()
    }

    private fun setupRecyclerView() {
        expenseAdapter = ExpenseAdapter { expense ->
            // Show expense details when clicked
            showExpenseDetails(expense)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = expenseAdapter
    }

    private fun loadExpenses() {
        lifecycleScope.launch {
            val expenses = database.expenseDao().getAllExpenses()
            expenseAdapter.submitList(expenses)
        }
    }

    private fun showExpenseDetails(expense: com.example.budgettracker.data.Expense) {
        // Show dialog with expense details
        val message = buildString {
            append("Description: ${expense.description}\n")
            append("Category: ${expense.category}\n")
            append("Amount: R${expense.amount}\n")
            append("Date: ${expense.date}\n")
            append("Time: ${expense.startTime} - ${expense.endTime}\n")
            if (expense.photoPath != null) {
                append("Has photo: Yes")
            } else {
                append("Has photo: No")
            }
        }

        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}