package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.model.BudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
  @Query("SELECT * FROM budgets WHERE monthKey = :monthKey LIMIT 1")
  fun getBudgetForMonth(monthKey: String): Flow<BudgetEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertBudget(budget: BudgetEntity)

  @Query("DELETE FROM budgets WHERE monthKey = :monthKey")
  suspend fun deleteBudgetForMonth(monthKey: String)
}
