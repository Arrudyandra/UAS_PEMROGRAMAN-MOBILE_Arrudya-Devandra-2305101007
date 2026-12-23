package com.example.ui.state

import com.example.model.ExpenseCategory
import com.example.model.ExpenseEntity
import com.example.model.RoutineEntity
import com.example.model.StockCategory
import com.example.model.StockFilterStatus
import com.example.model.StockItemEntity

data class KostCareUiState(
  val todayIso: String = "",
  val currentMonthKey: String = "",
  val allStockItems: List<StockItemEntity> = emptyList(),
  val selectedStockCategory: StockCategory? = null,
  val selectedStockStatus: StockFilterStatus = StockFilterStatus.SEMUA,
  val allRoutines: List<RoutineEntity> = emptyList(),
  val allExpenses: List<ExpenseEntity> = emptyList(),
  val selectedExpenseCategory: ExpenseCategory? = null,
  val monthlyBudgetTarget: Long? = null,
) {
  val filteredStockItems: List<StockItemEntity>
    get() =
      allStockItems
        .filter { item ->
          val categoryMatch =
            selectedStockCategory == null || item.categoryEnum == selectedStockCategory
          val statusMatch =
            when (selectedStockStatus) {
              StockFilterStatus.SEMUA -> true
              StockFilterStatus.PERLU_DIBELI ->
                item.statusEnum.name == "HABIS" || item.statusEnum.name == "MENIPIS"
              StockFilterStatus.HABIS -> item.statusEnum.name == "HABIS"
              StockFilterStatus.MENIPIS -> item.statusEnum.name == "MENIPIS"
              StockFilterStatus.AMAN -> item.statusEnum.name == "AMAN"
            }
          categoryMatch && statusMatch
        }
        .sortedWith(
          compareBy<StockItemEntity> { it.statusEnum.sortOrder }
            .thenBy { it.name.lowercase() }
        )

  val emptyStockCount: Int
    get() = allStockItems.count { it.statusEnum.name == "HABIS" }

  val lowStockCount: Int
    get() = allStockItems.count { it.statusEnum.name == "MENIPIS" }

  val attentionStockCount: Int
    get() = emptyStockCount + lowStockCount

  val sortedRoutines: List<RoutineEntity>
    get() =
      allRoutines.sortedWith(
        compareBy<RoutineEntity> { it.isCompletedForDate(todayIso) }
          .thenBy { it.time }
          .thenBy { it.createdAt }
      )

  val completedRoutinesTodayCount: Int
    get() = allRoutines.count { it.isCompletedForDate(todayIso) }

  val monthExpenses: List<ExpenseEntity>
    get() = allExpenses.filter { it.date.startsWith(currentMonthKey) }

  val monthlyExpenseTotal: Long
    get() = monthExpenses.sumOf { it.amount }

  val todayExpenseTotal: Long
    get() = allExpenses.filter { it.date == todayIso }.sumOf { it.amount }

  val filteredExpenses: List<ExpenseEntity>
    get() =
      allExpenses
        .filter { expense ->
          selectedExpenseCategory == null || expense.categoryEnum == selectedExpenseCategory
        }
        .sortedWith(compareByDescending<ExpenseEntity> { it.date }.thenByDescending { it.createdAt })

  val groupedExpenses: List<Pair<String, List<ExpenseEntity>>>
    get() = filteredExpenses.groupBy { it.date }.entries.map { it.key to it.value }

  val budgetProgress: Float
    get() {
      val target = monthlyBudgetTarget ?: return 0f
      if (target <= 0L) return 0f
      return (monthlyExpenseTotal.toFloat() / target.toFloat()).coerceAtLeast(0f)
    }

  val isOverBudget: Boolean
    get() = monthlyBudgetTarget != null && monthlyBudgetTarget > 0L && monthlyExpenseTotal > monthlyBudgetTarget
}
