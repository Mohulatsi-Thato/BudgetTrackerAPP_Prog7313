package com.example.budgettracker

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.budgettracker.data.AppDatabase
import com.example.budgettracker.data.Expense
import com.example.budgettracker.databinding.ActivityAddExpenseBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AddExpenseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddExpenseBinding
    private lateinit var database: AppDatabase

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val selectedDate = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddExpenseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = AppDatabase.getDatabase(this)

        // Pre-fill date with today
        binding.etDate.setText(dateFormat.format(Date()))

        binding.etDate.setOnClickListener {
            DatePickerDialog(this, { _, year, month, day ->
                selectedDate.set(year, month, day)
                binding.etDate.setText(dateFormat.format(selectedDate.time))
            },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.etStartTime.setOnClickListener {
            TimePickerDialog(this, { _, hour, minute ->
                binding.etStartTime.setText(String.format("%02d:%02d", hour, minute))
            }, 8, 0, true).show()
        }

        binding.etEndTime.setOnClickListener {
            TimePickerDialog(this, { _, hour, minute ->
                binding.etEndTime.setText(String.format("%02d:%02d", hour, minute))
            }, 9, 0, true).show()
        }

        val categories = arrayOf("Food", "Transport", "Utilities", "Entertainment", "Health", "Shopping", "Education", "Other")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter

        binding.btnSaveExpense.setOnClickListener {
            saveExpense()
        }
    }

    private fun saveExpense() {
        val description = binding.etDescription.text.toString().trim()
        val amountStr = binding.etAmount.text.toString().trim()
        val date = binding.etDate.text.toString().trim()
        val startTime = binding.etStartTime.text.toString().trim()
        val endTime = binding.etEndTime.text.toString().trim()
        val category = binding.spinnerCategory.selectedItem.toString()

        if (description.isEmpty()) {
            binding.etDescription.error = "Please enter a description"
            return
        }
        if (amountStr.isEmpty()) {
            binding.etAmount.error = "Please enter an amount"
            return
        }
        if (startTime.isEmpty()) {
            Toast.makeText(this, "Please select a start time", Toast.LENGTH_SHORT).show()
            return
        }
        if (endTime.isEmpty()) {
            Toast.makeText(this, "Please select an end time", Toast.LENGTH_SHORT).show()
            return
        }

        val amount = amountStr.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            binding.etAmount.error = "Please enter a valid amount"
            return
        }

        val expense = Expense(
            description = description,
            amount = amount,
            date = date,
            startTime = startTime,
            endTime = endTime,
            category = category
        )

        lifecycleScope.launch {
            try {
                database.expenseDao().insertExpense(expense)
                Toast.makeText(this@AddExpenseActivity, "Expense saved!", Toast.LENGTH_SHORT).show()
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@AddExpenseActivity, "Error saving: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
