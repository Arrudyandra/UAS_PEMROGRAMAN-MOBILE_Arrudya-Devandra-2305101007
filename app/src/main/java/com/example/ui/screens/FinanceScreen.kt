package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ExpenseCategory
import com.example.model.ExpenseEntity
import com.example.ui.components.BudgetProgressBar
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FlatCard
import com.example.ui.components.ScreenHeader
import com.example.ui.components.visual
import com.example.ui.state.KostCareUiState
import com.example.ui.theme.StatusEmptyText
import com.example.ui.theme.StatusLowText
import com.example.util.DateAndFormatUtils

@Composable
fun FinanceScreen(
  uiState: KostCareUiState,
  onSelectCategory: (ExpenseCategory?) -> Unit,
  onAddExpenseClick: () -> Unit,
  onOpenBudgetDialog: () -> Unit,
  onDeleteExpense: (ExpenseEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val todayLabel = stringResource(R.string.date_today)
  val yesterdayLabel = stringResource(R.string.date_yesterday)

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        ScreenHeader(
          title = stringResource(R.string.finance_title),
          subtitle = stringResource(R.string.finance_subtitle),
        )
      }

      // Monthly & Daily Totals Card
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          FlatCard(
            modifier = Modifier.weight(1.25f),
            containerColor = MaterialTheme.colorScheme.primary,
            borderColor = MaterialTheme.colorScheme.primary,
            contentPadding = PaddingValues(16.dp),
          ) {
            Text(
              text = stringResource(R.string.finance_month_total),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = DateAndFormatUtils.formatRupiah(uiState.monthlyExpenseTotal),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onPrimary,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = DateAndFormatUtils.formatMonthYearDisplay(uiState.currentMonthKey),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
            )
          }

          FlatCard(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
          ) {
            Text(
              text = stringResource(R.string.finance_today_total),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = DateAndFormatUtils.formatRupiah(uiState.todayExpenseTotal),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onBackground,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = DateAndFormatUtils.formatShortDateDisplay(uiState.todayIso),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Monthly Budget Target Card
      item {
        val target = uiState.monthlyBudgetTarget
        FlatCard(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("finance_budget_card"),
          contentPadding = PaddingValues(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 16.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = Icons.Outlined.Savings,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.finance_budget_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            TextButton(
              onClick = onOpenBudgetDialog,
              modifier = Modifier.testTag("finance_budget_edit_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = stringResource(R.string.cd_open_budget),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = stringResource(
                  if (target == null) R.string.finance_budget_set else R.string.finance_budget_edit
                ),
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }

          Column(modifier = Modifier.padding(end = 8.dp)) {
            if (target != null && target > 0L) {
              BudgetProgressBar(progress = uiState.budgetProgress)
              Spacer(modifier = Modifier.height(8.dp))
              val diff = target - uiState.monthlyExpenseTotal
              val statusColor = when {
                uiState.isOverBudget -> StatusEmptyText
                uiState.budgetProgress >= 0.8f -> StatusLowText
                else -> MaterialTheme.colorScheme.primary
              }
              val statusText = if (diff >= 0L) {
                stringResource(
                  R.string.finance_budget_remaining,
                  DateAndFormatUtils.formatRupiah(diff),
                  DateAndFormatUtils.formatRupiah(target),
                )
              } else {
                stringResource(
                  R.string.finance_budget_over,
                  DateAndFormatUtils.formatRupiah(-diff),
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = statusText,
                  style = MaterialTheme.typography.bodySmall,
                  color = statusColor,
                  fontWeight = FontWeight.Medium,
                  modifier = Modifier.weight(1f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${(uiState.budgetProgress * 100).toInt()}%",
                  style = MaterialTheme.typography.labelMedium,
                  color = statusColor,
                  fontWeight = FontWeight.Bold,
                )
              }
            } else {
              Text(
                text = stringResource(R.string.finance_budget_empty),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      if (uiState.allExpenses.isNotEmpty()) {
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = uiState.selectedExpenseCategory == null,
              onClick = { onSelectCategory(null) },
              label = { Text(stringResource(R.string.filter_all)) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
              ),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = uiState.selectedExpenseCategory == null,
                borderColor = MaterialTheme.colorScheme.outlineVariant,
                selectedBorderColor = MaterialTheme.colorScheme.primary,
              ),
              modifier = Modifier.testTag("finance_filter_all"),
            )
            ExpenseCategory.entries.forEach { category ->
              val selected = uiState.selectedExpenseCategory == category
              val visual = category.visual()
              FilterChip(
                selected = selected,
                onClick = { onSelectCategory(if (selected) null else category) },
                label = { Text(category.label) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = visual.background,
                  selectedLabelColor = visual.content,
                ),
                border = FilterChipDefaults.filterChipBorder(
                  enabled = true,
                  selected = selected,
                  borderColor = MaterialTheme.colorScheme.outlineVariant,
                  selectedBorderColor = visual.content.copy(alpha = 0.6f),
                ),
                modifier = Modifier.testTag("finance_filter_${category.name.lowercase()}"),
              )
            }
          }
        }

        item {
          Text(
            text = stringResource(R.string.finance_history_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 4.dp),
          )
        }
      }

      if (uiState.allExpenses.isEmpty()) {
        item {
          EmptyStateView(
            illustrationRes = R.drawable.img_empty_finance_1798027871539,
            contentDescription = stringResource(R.string.cd_empty_finance),
            title = stringResource(R.string.finance_empty_title),
            description = stringResource(R.string.finance_empty_desc),
            actionLabel = stringResource(R.string.finance_add_button),
            actionTestTag = "finance_empty_add_button",
            onAction = onAddExpenseClick,
            modifier = Modifier.padding(top = 8.dp),
          )
        }
      } else if (uiState.groupedExpenses.isEmpty()) {
        item {
          FlatCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentPadding = PaddingValues(24.dp),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = stringResource(R.string.finance_empty_filter_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = stringResource(R.string.finance_empty_filter_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(10.dp))
              TextButton(onClick = { onSelectCategory(null) }) {
                Text(
                  text = stringResource(R.string.action_reset_filter),
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      } else {
        items(items = uiState.groupedExpenses, key = { it.first }) { (dateIso, dayExpenses) ->
          val dayTotal = dayExpenses.sumOf { it.amount }
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = DateAndFormatUtils.formatDateGroupLabel(dateIso, todayLabel, yesterdayLabel),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = DateAndFormatUtils.formatRupiah(dayTotal),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold,
              )
            }
            FlatCard(
              modifier = Modifier.fillMaxWidth(),
              contentPadding = PaddingValues(vertical = 4.dp),
            ) {
              dayExpenses.forEachIndexed { index, expense ->
                ExpenseRow(
                  expense = expense,
                  onDelete = { onDeleteExpense(expense) },
                )
                if (index < dayExpenses.lastIndex) {
                  HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ExpenseRow(
  expense: ExpenseEntity,
  onDelete: () -> Unit,
) {
  val visual = expense.categoryEnum.visual()
  val title = if (expense.note.isNotBlank()) expense.note else expense.categoryEnum.label
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
      .testTag("expense_row_${expense.id}"),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    CategoryIconBadge(visual = visual)
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onBackground,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = expense.categoryEnum.label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = "-${DateAndFormatUtils.formatRupiah(expense.amount)}",
      style = MaterialTheme.typography.titleSmall,
      color = StatusEmptyText,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1,
    )
    IconButton(
      onClick = onDelete,
      modifier = Modifier.testTag("expense_delete_${expense.id}"),
    ) {
      Icon(
        imageVector = Icons.Outlined.DeleteOutline,
        contentDescription = stringResource(R.string.cd_delete_item, title),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}
