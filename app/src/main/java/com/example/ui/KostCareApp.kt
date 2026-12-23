package com.example.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.model.RoutineEntity
import com.example.model.StockItemEntity
import com.example.ui.components.BudgetTargetDialog
import com.example.ui.components.ExpenseFormBottomSheet
import com.example.ui.components.RoutineFormBottomSheet
import com.example.ui.components.StockFormBottomSheet
import com.example.ui.navigation.BottomNavTab
import com.example.ui.navigation.KostCareRoutes
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FinanceScreen
import com.example.ui.screens.RoutineScreen
import com.example.ui.screens.StockScreen
import com.example.ui.state.KostCareViewModel
import com.example.util.DateAndFormatUtils
import kotlinx.coroutines.launch

@Composable
fun KostCareApp(viewModel: KostCareViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: KostCareRoutes.HOME

  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  // Refresh current date & auto-reset expired daily routines every time the app resumes
  val lifecycleOwner = LocalLifecycleOwner.current
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refreshCurrentDateAndResetRoutines()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  // Modal sheet & dialog states
  var showStockSheet by remember { mutableStateOf(false) }
  var editingStockItem by remember { mutableStateOf<StockItemEntity?>(null) }

  var showRoutineSheet by remember { mutableStateOf(false) }
  var editingRoutine by remember { mutableStateOf<RoutineEntity?>(null) }

  var showExpenseSheet by remember { mutableStateOf(false) }
  var showBudgetDialog by remember { mutableStateOf(false) }

  val undoLabel = stringResource(R.string.action_undo)
  val stockDeletedTemplate = stringResource(R.string.stock_deleted_msg)
  val routineDeletedTemplate = stringResource(R.string.routine_deleted_msg)
  val financeDeletedTemplate = stringResource(R.string.finance_deleted_msg)

  fun navigateToTab(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  fun handleDeleteStock(item: StockItemEntity) {
    viewModel.deleteStockItem(item)
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      val result = snackbarHostState.showSnackbar(
        message = stockDeletedTemplate.format(item.name),
        actionLabel = undoLabel,
        duration = SnackbarDuration.Short,
      )
      if (result == SnackbarResult.ActionPerformed) {
        viewModel.restoreStockItem(item)
      }
    }
  }

  fun handleDeleteRoutine(routine: RoutineEntity) {
    viewModel.deleteRoutine(routine)
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      val result = snackbarHostState.showSnackbar(
        message = routineDeletedTemplate.format(routine.title),
        actionLabel = undoLabel,
        duration = SnackbarDuration.Short,
      )
      if (result == SnackbarResult.ActionPerformed) {
        viewModel.restoreRoutine(routine)
      }
    }
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    floatingActionButton = {
      when (currentRoute) {
        KostCareRoutes.STOCK -> {
          FloatingActionButton(
            onClick = {
              editingStockItem = null
              showStockSheet = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(16.dp),
            elevation = FloatingActionButtonDefaults.elevation(
              defaultElevation = 2.dp,
              pressedElevation = 4.dp,
            ),
            modifier = Modifier.testTag("fab_add_stock"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = stringResource(R.string.stock_add_button),
            )
          }
        }
        KostCareRoutes.ROUTINE -> {
          FloatingActionButton(
            onClick = {
              editingRoutine = null
              showRoutineSheet = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(16.dp),
            elevation = FloatingActionButtonDefaults.elevation(
              defaultElevation = 2.dp,
              pressedElevation = 4.dp,
            ),
            modifier = Modifier.testTag("fab_add_routine"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = stringResource(R.string.routine_add_button),
            )
          }
        }
        KostCareRoutes.FINANCE -> {
          FloatingActionButton(
            onClick = { showExpenseSheet = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(16.dp),
            elevation = FloatingActionButtonDefaults.elevation(
              defaultElevation = 2.dp,
              pressedElevation = 4.dp,
            ),
            modifier = Modifier.testTag("fab_add_expense"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = stringResource(R.string.finance_add_button),
            )
          }
        }
      }
    },
    bottomBar = {
      androidx.compose.foundation.layout.Column {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
        NavigationBar(
          containerColor = MaterialTheme.colorScheme.surface,
          tonalElevation = 0.dp,
        ) {
          BottomNavTab.entries.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationBarItem(
              selected = selected,
              onClick = { navigateToTab(tab.route) },
              icon = {
                Icon(
                  imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = stringResource(tab.labelRes),
                )
              },
              label = {
                Text(
                  text = stringResource(tab.labelRes),
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                  maxLines = 1,
                )
              },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
              ),
              modifier = Modifier.testTag(tab.testTag),
            )
          }
        }
      }
    },
  ) { innerPadding ->
    NavHost(
      navController = navController,
      startDestination = KostCareRoutes.HOME,
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      enterTransition = { fadeIn(animationSpec = tween(180)) as EnterTransition },
      exitTransition = { fadeOut(animationSpec = tween(150)) as ExitTransition },
    ) {
      composable(KostCareRoutes.HOME) {
        DashboardScreen(
          uiState = uiState,
          onAddExpenseClick = { showExpenseSheet = true },
          onCheckStockClick = {
            if (uiState.attentionStockCount > 0) {
              viewModel.applyNeedToBuyStockFilter()
            } else {
              viewModel.resetStockFilters()
            }
            navigateToTab(KostCareRoutes.STOCK)
          },
          onOpenFinanceClick = { navigateToTab(KostCareRoutes.FINANCE) },
          onOpenBudgetDialog = { showBudgetDialog = true },
          onOpenRoutinesClick = { navigateToTab(KostCareRoutes.ROUTINE) },
          onAddRoutineClick = {
            editingRoutine = null
            showRoutineSheet = true
          },
          onToggleRoutine = { viewModel.toggleRoutineCompleted(it) },
        )
      }

      composable(KostCareRoutes.STOCK) {
        StockScreen(
          uiState = uiState,
          onSelectCategory = { viewModel.selectStockCategory(it) },
          onSelectStatus = { viewModel.selectStockStatus(it) },
          onResetFilters = { viewModel.resetStockFilters() },
          onAddClick = {
            editingStockItem = null
            showStockSheet = true
          },
          onEditClick = { item ->
            editingStockItem = item
            showStockSheet = true
          },
          onCycleStatus = { viewModel.cycleStockStatus(it) },
          onDeleteClick = { handleDeleteStock(it) },
        )
      }

      composable(KostCareRoutes.ROUTINE) {
        RoutineScreen(
          uiState = uiState,
          onAddClick = {
            editingRoutine = null
            showRoutineSheet = true
          },
          onEditClick = { routine ->
            editingRoutine = routine
            showRoutineSheet = true
          },
          onToggleCompleted = { viewModel.toggleRoutineCompleted(it) },
          onDeleteClick = { handleDeleteRoutine(it) },
        )
      }

      composable(KostCareRoutes.FINANCE) {
        FinanceScreen(
          uiState = uiState,
          onSelectCategory = { viewModel.selectExpenseCategory(it) },
          onAddExpenseClick = { showExpenseSheet = true },
          onOpenBudgetDialog = { showBudgetDialog = true },
          onDeleteExpense = { expense ->
            viewModel.deleteExpense(expense)
            scope.launch {
              snackbarHostState.currentSnackbarData?.dismiss()
              val result = snackbarHostState.showSnackbar(
                message = financeDeletedTemplate.format(
                  DateAndFormatUtils.formatRupiah(expense.amount)
                ),
                actionLabel = undoLabel,
                duration = SnackbarDuration.Short,
              )
              if (result == SnackbarResult.ActionPerformed) {
                viewModel.restoreExpense(expense)
              }
            }
          },
        )
      }
    }
  }

  // Sheets & Dialogs
  if (showStockSheet) {
    StockFormBottomSheet(
      existingItem = editingStockItem,
      onDismiss = { showStockSheet = false },
      onSave = { name, category, status, quantityNote ->
        viewModel.saveStockItem(editingStockItem, name, category, status, quantityNote)
      },
      onDelete = { handleDeleteStock(it) },
    )
  }

  if (showRoutineSheet) {
    RoutineFormBottomSheet(
      existingRoutine = editingRoutine,
      onDismiss = { showRoutineSheet = false },
      onSave = { title, time, repeatType ->
        viewModel.saveRoutine(editingRoutine, title, time, repeatType)
      },
      onDelete = { handleDeleteRoutine(it) },
    )
  }

  if (showExpenseSheet) {
    ExpenseFormBottomSheet(
      onDismiss = { showExpenseSheet = false },
      onSave = { amount, category, note, date ->
        viewModel.addExpense(amount, category, note, date)
      },
    )
  }

  if (showBudgetDialog) {
    BudgetTargetDialog(
      currentTarget = uiState.monthlyBudgetTarget,
      onDismiss = { showBudgetDialog = false },
      onSave = { viewModel.saveMonthlyBudget(it) },
      onRemove = { viewModel.removeMonthlyBudget() },
    )
  }
}
