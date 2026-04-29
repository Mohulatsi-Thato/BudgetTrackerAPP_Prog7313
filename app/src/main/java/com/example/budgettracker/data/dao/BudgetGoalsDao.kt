package com.example.budgettracker.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface BudgetGoalsDao {
    @Insert
    suspend fun insertBudgetGoals(budgetGoals: BudgetGoals): Long

    @Update
    suspend fun updateBudgetGoals(budgetGoals: BudgetGoals)

    @Query("SELECT * FROM budget_goals WHERE month = :month")
    suspend fun getGoalsForMonth(month: String): BudgetGoals?

    @Query("DELETE FROM budget_goals WHERE month = :month")
    suspend fun deleteGoalsForMonth(month: String)
}