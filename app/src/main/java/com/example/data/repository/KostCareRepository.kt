package com.example.data.repository

import com.example.data.local.BudgetDao
import com.example.data.local.ExpenseDao
import com.example.data.local.RoutineDao
import com.example.data.local.StockDao
import com.example.model.BudgetEntity
import com.example.model.ExpenseEntity
import com.example.model.RoutineEntity
import com.example.model.StockItemEntity
import kotlinx.coroutines.flow.Flow

class KostCareRepository(
  private val stockDao: StockDao,
  private val routineDao: RoutineDao,
  private val expenseDao: ExpenseDao,
  private val budgetDao: BudgetDao,
) {
  val allStockItems: Flow<List<StockItemEntity>> = stockDao.getAllStockItems()
  val allRoutines: Flow<List<RoutineEntity>> = routineDao.getAllRoutines()
  val allExpenses: Flow<List<ExpenseEntity>> = expenseDao.getAllExpenses()

  fun budgetForMonth(monthKey: String): Flow<BudgetEntity?> =
    budgetDao.getBudgetForMonth(monthKey)

  suspend fun insertStockItem(item: StockItemEntity) = stockDao.insertStockItem(item)
  suspend fun updateStockItem(item: StockItemEntity) = stockDao.updateStockItem(item)
  suspend fun deleteStockItem(item: StockItemEntity) = stockDao.deleteStockItem(item)

  suspend fun insertRoutine(routine: RoutineEntity) = routineDao.insertRoutine(routine)
  suspend fun updateRoutine(routine: RoutineEntity) = routineDao.updateRoutine(routine)
  suspend fun deleteRoutine(routine: RoutineEntity) = routineDao.deleteRoutine(routine)
  suspend fun resetExpiredDailyRoutines(todayIso: String) =
    routineDao.resetExpiredDailyRoutines(todayIso)

  suspend fun insertExpense(expense: ExpenseEntity) = expenseDao.insertExpense(expense)
  suspend fun deleteExpense(expense: ExpenseEntity) = expenseDao.deleteExpense(expense)

  suspend fun saveMonthlyBudget(monthKey: String, targetAmount: Long) {
    budgetDao.upsertBudget(
      BudgetEntity(
        monthKey = monthKey,
        targetAmount = targetAmount,
        updatedAt = System.currentTimeMillis(),
      )
    )
  }

  suspend fun removeMonthlyBudget(monthKey: String) {
    budgetDao.deleteBudgetForMonth(monthKey)
  }
}
