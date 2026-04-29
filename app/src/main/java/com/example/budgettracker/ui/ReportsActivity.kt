package com.example.budgettracker

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.budgettracker.adapters.ReportAdapter
import com.example.budgettracker.data.AppDatabase
import com.example.budgettracker.data.BudgetGoals
import com.example.budgettracker.databinding.ActivityReportsBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ReportsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReportsBinding
    private lateinit var database: AppDatabase
    private lateinit var reportAdapter: ReportAdapter

    private var selectedDate = Calendar.getInstance()
    private val dateFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
    private val displayFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    private val fullDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = AppDatabase.getDatabase(this)

        setupSpinner()
        setupRecyclerView()
        loadBudgetGoals()

        binding.btnSelectDate.setOnClickListener {
            showDatePicker()
        }

        binding.btnGenerateReport.setOnClickListener {
            generateReport()
        }

        binding.btnSaveGoals.setOnClickListener {
            saveBudgetGoals()
        }
    }

    private fun setupSpinner() {
        val periods = arrayOf("Monthly", "Yearly")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, periods)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerPeriod.adapter = adapter
    }

    private fun setupRecyclerView() {
        reportAdapter = ReportAdapter(emptyList())
        binding.recyclerViewReports.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewReports.adapter = reportAdapter
    }

    private fun showDatePicker() {
        DatePickerDialog(
            this,
            { _, year, month, _ ->
                selectedDate.set(year, month, 1)
                binding.btnSelectDate.text = "Selected: ${displayFormat.format(selectedDate.time)}"
            },
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun generateReport() {
        val period = binding.spinnerPeriod.selectedItem.toString()

        lifecycleScope.launch {
            try {
                // Build correct start and end dates
                val cal = Calendar.getInstance()
                cal.time = selectedDate.time

                val startDate: String
                val endDate: String

                if (period == "Monthly") {
                    cal.set(Calendar.DAY_OF_MONTH, 1)
                    startDate = fullDateFormat.format(cal.time)
                    cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
                    endDate = fullDateFormat.format(cal.time)
                } else {
                    val year = cal.get(Calendar.YEAR)
                    startDate = "$year-01-01"
                    endDate = "$year-12-31"
                }

                // First check if ANY expenses exist at all
                val allExpenses = database.expenseDao().getAllExpenses()
                if (allExpenses.isEmpty()) {
                    Toast.makeText(
                        this@ReportsActivity,
                        "No expenses saved yet. Add some expenses first.",
                        Toast.LENGTH_LONG
                    ).show()
                    return@launch
                }

                val categoryTotals = database.expenseDao()
                    .getCategoryTotalsBetweenDates(startDate, endDate)

                val pairList = categoryTotals.map { Pair(it.category, it.total) }
                reportAdapter.updateList(pairList)

                val totalAmount = categoryTotals.sumOf { it.total }
                binding.tvTotalAmount.text = String.format("Total Spent: R %.2f", totalAmount)

                val monthKey = dateFormat.format(selectedDate.time)
                val goals = database.budgetGoalsDao().getGoalsForMonth(monthKey)

                if (goals != null) {
                    when {
                        totalAmount < goals.minGoal -> {
                            binding.tvMinMaxGoals.text =
                                "✓ Below minimum goal of R${goals.minGoal}! Saved R${String.format("%.2f", goals.minGoal - totalAmount)}"
                            binding.tvMinMaxGoals.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
                        }
                        totalAmount > goals.maxGoal -> {
                            binding.tvMinMaxGoals.text =
                                "⚠ Exceeded max goal of R${goals.maxGoal}! Overspent by R${String.format("%.2f", totalAmount - goals.maxGoal)}"
                            binding.tvMinMaxGoals.setTextColor(android.graphics.Color.parseColor("#F44336"))
                        }
                        else -> {
                            binding.tvMinMaxGoals.text =
                                "✓ Within budget range: R${goals.minGoal} - R${goals.maxGoal}"
                            binding.tvMinMaxGoals.setTextColor(android.graphics.Color.parseColor("#2196F3"))
                        }
                    }
                } else {
                    binding.tvMinMaxGoals.text = "Set monthly goals using the fields above"
                    binding.tvMinMaxGoals.setTextColor(android.graphics.Color.parseColor("#000000"))
                }

                if (categoryTotals.isEmpty()) {
                    Toast.makeText(
                        this@ReportsActivity,
                        "No expenses found for $startDate to $endDate",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@ReportsActivity,
                    "Error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun loadBudgetGoals() {
        lifecycleScope.launch {
            try {
                val currentMonth = dateFormat.format(Date())
                val goals = database.budgetGoalsDao().getGoalsForMonth(currentMonth)
                if (goals != null) {
                    binding.etMinGoal.setText(goals.minGoal.toString())
                    binding.etMaxGoal.setText(goals.maxGoal.toString())
                }
            } catch (e: Exception) {
                // silent
            }
        }
    }

    private fun saveBudgetGoals() {
        val minGoalStr = binding.etMinGoal.text.toString()
        val maxGoalStr = binding.etMaxGoal.text.toString()

        if (minGoalStr.isEmpty() || maxGoalStr.isEmpty()) {
            Toast.makeText(this, "Please enter both min and max goals", Toast.LENGTH_SHORT).show()
            return
        }

        val minGoal = minGoalStr.toDoubleOrNull()
        val maxGoal = maxGoalStr.toDoubleOrNull()

        if (minGoal == null || maxGoal == null) {
            Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show()
            return
        }

        if (minGoal >= maxGoal) {
            Toast.makeText(this, "Min goal must be less than max goal", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val currentMonth = dateFormat.format(Date())
                val existingGoals = database.budgetGoalsDao().getGoalsForMonth(currentMonth)

                if (existingGoals != null) {
                    val updatedGoals = existingGoals.copy(minGoal = minGoal, maxGoal = maxGoal)
                    database.budgetGoalsDao().updateBudgetGoals(updatedGoals)
                    Toast.makeText(this@ReportsActivity, "Goals updated!", Toast.LENGTH_SHORT).show()
                } else {
                    val goals = BudgetGoals(minGoal = minGoal, maxGoal = maxGoal, month = currentMonth)
                    database.budgetGoalsDao().insertBudgetGoals(goals)
                    Toast.makeText(this@ReportsActivity, "Goals saved!", Toast.LENGTH_SHORT).show()
                }

                generateReport()

            } catch (e: Exception) {
                Toast.makeText(this@ReportsActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}