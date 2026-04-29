package com.example.budgettracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budget_goals")
data class BudgetGoals(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    var minGoal: Double,  // Changed from val to var
    var maxGoal: Double,  // Changed from val to var
    val month: String
)