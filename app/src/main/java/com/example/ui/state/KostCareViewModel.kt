package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.KostCareRepository
import com.example.model.ExpenseCategory
import com.example.model.ExpenseEntity
import com.example.model.RoutineEntity
import com.example.model.RoutineRepeatType
import com.example.model.StockCategory
import com.example.model.StockFilterStatus
import com.example.model.StockItemEntity
import com.example.model.StockStatus
import com.example.util.DateAndFormatUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class KostCareViewModel(
  private val repository: KostCareRepository,
) : ViewModel() {

  private val todayIsoFlow = MutableStateFlow(DateAndFormatUtils.todayIsoDate())
  private val currentMonthKeyFlow = MutableStateFlow(DateAndFormatUtils.currentMonthKey())

  private val selectedStockCategory = MutableStateFlow<StockCategory?>(null)
  private val selectedStockStatus = MutableStateFlow(StockFilterStatus.SEMUA)
  private val selectedExpenseCategory = MutableStateFlow<ExpenseCategory?>(null)

  private val activeBudgetFlow = currentMonthKeyFlow.flatMapLatest { monthKey ->
    repository.budgetForMonth(monthKey)
  }

  private val filterAndDateFlow = combine(
    todayIsoFlow,
    currentMonthKeyFlow,
    selectedStockCategory,
    selectedStockStatus,
    selectedExpenseCategory,
  ) { todayIso, monthKey, stockCat, stockStatus, expenseCat ->
    FilterAndDateSnapshot(
      todayIso = todayIso,
      monthKey = monthKey,
      stockCategory = stockCat,
      stockStatus = stockStatus,
      expenseCategory = expenseCat,
    )
  }

  val uiState: StateFlow<KostCareUiState> =
    combine(
      filterAndDateFlow,
      repository.allStockItems,
      repository.allRoutines,
      repository.allExpenses,
      activeBudgetFlow,
    ) { snapshot, stockItems, routines, expenses, budget ->
      KostCareUiState(
        todayIso = snapshot.todayIso,
        currentMonthKey = snapshot.monthKey,
        allStockItems = stockItems,
        selectedStockCategory = snapshot.stockCategory,
        selectedStockStatus = snapshot.stockStatus,
        allRoutines = routines,
        allExpenses = expenses,
        selectedExpenseCategory = snapshot.expenseCategory,
        monthlyBudgetTarget = budget?.targetAmount,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = KostCareUiState(
        todayIso = todayIsoFlow.value,
        currentMonthKey = currentMonthKeyFlow.value,
      ),
    )

  init {
    refreshCurrentDateAndResetRoutines()
  }

  /**
   * Called on app startup and resume so daily repeating routines automatically reset
   * when the local calendar date rolls over to a new day.
   */
  fun refreshCurrentDateAndResetRoutines() {
    val latestToday = DateAndFormatUtils.todayIsoDate()
    val latestMonth = DateAndFormatUtils.currentMonthKey()
    todayIsoFlow.value = latestToday
    currentMonthKeyFlow.value = latestMonth
    viewModelScope.launch {
      repository.resetExpiredDailyRoutines(latestToday)
    }
  }

  // --- Stock Filters & CRUD ---
  fun selectStockCategory(category: StockCategory?) {
    selectedStockCategory.value = category
  }

  fun selectStockStatus(status: StockFilterStatus) {
    selectedStockStatus.value = status
  }

  fun resetStockFilters() {
    selectedStockCategory.value = null
    selectedStockStatus.value = StockFilterStatus.SEMUA
  }

  fun applyNeedToBuyStockFilter() {
    selectedStockCategory.value = null
    selectedStockStatus.value = StockFilterStatus.PERLU_DIBELI
  }

  fun saveStockItem(
    existing: StockItemEntity?,
    name: String,
    category: StockCategory,
    status: StockStatus,
    quantityNote: String,
  ) {
    val cleanName = name.trim()
    if (cleanName.isEmpty()) return
    val cleanQty = quantityNote.trim()
    viewModelScope.launch {
      if (existing == null) {
        repository.insertStockItem(
          StockItemEntity(
            name = cleanName,
            category = category.name,
            status = status.name,
            quantityNote = cleanQty,
            updatedAt = System.currentTimeMillis(),
          )
        )
      } else {
        repository.updateStockItem(
          existing.copy(
            name = cleanName,
            category = category.name,
            status = status.name,
            quantityNote = cleanQty,
            updatedAt = System.currentTimeMillis(),
          )
        )
      }
    }
  }

  fun cycleStockStatus(item: StockItemEntity) {
    viewModelScope.launch {
      repository.updateStockItem(
        item.copy(
          status = item.statusEnum.nextStatus().name,
          updatedAt = System.currentTimeMillis(),
        )
      )
    }
  }

  fun deleteStockItem(item: StockItemEntity) {
    viewModelScope.launch {
      repository.deleteStockItem(item)
    }
  }

  fun restoreStockItem(item: StockItemEntity) {
    viewModelScope.launch {
      repository.insertStockItem(item)
    }
  }

  // --- Routine CRUD & Toggle ---
  fun saveRoutine(
    existing: RoutineEntity?,
    title: String,
    time: String,
    repeatType: RoutineRepeatType,
  ) {
    val cleanTitle = title.trim()
    if (cleanTitle.isEmpty()) return
    viewModelScope.launch {
      if (existing == null) {
        repository.insertRoutine(
          RoutineEntity(
            title = cleanTitle,
            time = time,
            repeatType = repeatType.name,
            isCompleted = false,
            lastCompletedDate = "",
            createdAt = System.currentTimeMillis(),
          )
        )
      } else {
        val keepCompleted =
          when (repeatType) {
            RoutineRepeatType.HARIAN -> existing.isCompletedForDate(todayIsoFlow.value)
            RoutineRepeatType.SEKALI -> existing.isCompleted
          }
        repository.updateRoutine(
          existing.copy(
            title = cleanTitle,
            time = time,
            repeatType = repeatType.name,
            isCompleted = keepCompleted,
            lastCompletedDate = if (keepCompleted) todayIsoFlow.value else "",
          )
        )
      }
    }
  }

  fun toggleRoutineCompleted(routine: RoutineEntity) {
    val today = DateAndFormatUtils.todayIsoDate()
    todayIsoFlow.value = today
    val currentlyDone = routine.isCompletedForDate(today)
    val nowDone = !currentlyDone
    viewModelScope.launch {
      repository.updateRoutine(
        routine.copy(
          isCompleted = nowDone,
          lastCompletedDate = if (nowDone) today else "",
        )
      )
    }
  }

  fun deleteRoutine(routine: RoutineEntity) {
    viewModelScope.launch {
      repository.deleteRoutine(routine)
    }
  }

  fun restoreRoutine(routine: RoutineEntity) {
    viewModelScope.launch {
      repository.insertRoutine(routine)
    }
  }

  // --- Expense Filters, CRUD & Monthly Budget ---
  fun selectExpenseCategory(category: ExpenseCategory?) {
    selectedExpenseCategory.value = category
  }

  fun addExpense(
    amount: Long,
    category: ExpenseCategory,
    note: String,
    date: String,
  ) {
    if (amount <= 0L) return
    viewModelScope.launch {
      repository.insertExpense(
        ExpenseEntity(
          amount = amount,
          category = category.name,
          note = note.trim(),
          date = date,
          createdAt = System.currentTimeMillis(),
        )
      )
    }
  }

  fun deleteExpense(expense: ExpenseEntity) {
    viewModelScope.launch {
      repository.deleteExpense(expense)
    }
  }

  fun restoreExpense(expense: ExpenseEntity) {
    viewModelScope.launch {
      repository.insertExpense(expense)
    }
  }

  fun saveMonthlyBudget(targetAmount: Long) {
    if (targetAmount <= 0L) return
    val monthKey = currentMonthKeyFlow.value
    viewModelScope.launch {
      repository.saveMonthlyBudget(monthKey, targetAmount)
    }
  }

  fun removeMonthlyBudget() {
    val monthKey = currentMonthKeyFlow.value
    viewModelScope.launch {
      repository.removeMonthlyBudget(monthKey)
    }
  }

  private data class FilterAndDateSnapshot(
    val todayIso: String,
    val monthKey: String,
    val stockCategory: StockCategory?,
    val stockStatus: StockFilterStatus,
    val expenseCategory: ExpenseCategory?,
  )

  class Factory(private val repository: KostCareRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      if (modelClass.isAssignableFrom(KostCareViewModel::class.java)) {
        return KostCareViewModel(repository) as T
      }
      throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}
