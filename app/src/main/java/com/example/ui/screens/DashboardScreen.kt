package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.RoutineEntity
import com.example.model.RoutineRepeatType
import com.example.ui.components.BudgetProgressBar
import com.example.ui.components.FlatCard
import com.example.ui.state.KostCareUiState
import com.example.ui.theme.StatusEmptyBg
import com.example.ui.theme.StatusEmptyText
import com.example.ui.theme.StatusLowBg
import com.example.ui.theme.StatusLowText
import com.example.ui.theme.StatusSafeBg
import com.example.ui.theme.StatusSafeText
import com.example.util.DateAndFormatUtils

@Composable
fun DashboardScreen(
  uiState: KostCareUiState,
  onAddExpenseClick: () -> Unit,
  onCheckStockClick: () -> Unit,
  onOpenFinanceClick: () -> Unit,
  onOpenBudgetDialog: () -> Unit,
  onOpenRoutinesClick: () -> Unit,
  onAddRoutineClick: () -> Unit,
  onToggleRoutine: (RoutineEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val greetingRes = when (DateAndFormatUtils.currentHourOfDay()) {
    in 4..10 -> R.string.greeting_morning
    in 11..14 -> R.string.greeting_afternoon
    in 15..18 -> R.string.greeting_evening
    else -> R.string.greeting_night
  }

  val previewRoutines = uiState.sortedRoutines.take(4)

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Hero Greeting Banner
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(148.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_dashboard_hero_1798027870078),
              contentDescription = stringResource(R.string.cd_dashboard_hero),
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop,
              alignment = Alignment.CenterEnd,
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.horizontalGradient(
                    colorStops = arrayOf(
                      0.0f to MaterialTheme.colorScheme.surface,
                      0.56f to MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                      0.82f to MaterialTheme.colorScheme.surface.copy(alpha = 0.35f),
                      1.0f to MaterialTheme.colorScheme.surface.copy(alpha = 0.05f),
                    )
                  )
                ),
            )
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 16.dp),
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                modifier = Modifier
                  .clip(RoundedCornerShape(50))
                  .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f))
                  .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Outlined.OfflinePin,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                  text = stringResource(R.string.app_name) + " · Offline",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  fontWeight = FontWeight.SemiBold,
                )
              }

              Column(modifier = Modifier.fillMaxWidth(0.7f)) {
                Text(
                  text = stringResource(greetingRes),
                  style = MaterialTheme.typography.headlineMedium,
                  color = MaterialTheme.colorScheme.onBackground,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = DateAndFormatUtils.formatFullDateDisplay(uiState.todayIso),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }

      // Monthly Expense + Budget Card
      item {
        FlatCard(
          onClick = onOpenFinanceClick,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_expense_card"),
          contentPadding = PaddingValues(18.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(38.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Outlined.AccountBalanceWallet,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(20.dp),
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = stringResource(R.string.dashboard_expense_month),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = DateAndFormatUtils.formatMonthYearDisplay(uiState.currentMonthKey),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
              contentDescription = stringResource(R.string.see_all),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = DateAndFormatUtils.formatRupiah(uiState.monthlyExpenseTotal),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )

          Spacer(modifier = Modifier.height(12.dp))

          val budget = uiState.monthlyBudgetTarget
          if (budget != null && budget > 0L) {
            BudgetProgressBar(progress = uiState.budgetProgress)
            Spacer(modifier = Modifier.height(8.dp))
            val diff = budget - uiState.monthlyExpenseTotal
            val statusText = if (diff >= 0L) {
              stringResource(
                R.string.finance_budget_remaining,
                DateAndFormatUtils.formatRupiah(diff),
                DateAndFormatUtils.formatRupiah(budget),
              )
            } else {
              stringResource(
                R.string.finance_budget_over,
                DateAndFormatUtils.formatRupiah(-diff),
              )
            }
            val statusColor = when {
              uiState.isOverBudget -> StatusEmptyText
              uiState.budgetProgress >= 0.8f -> StatusLowText
              else -> MaterialTheme.colorScheme.primary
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
                fontWeight = FontWeight.SemiBold,
              )
            }
          } else {
            Surface(
              onClick = onOpenBudgetDialog,
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("dashboard_set_budget_cta"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = stringResource(R.string.dashboard_budget_unset),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = stringResource(R.string.finance_budget_set),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }
      }

      // Stock Attention Summary Card
      item {
        val hasItems = uiState.allStockItems.isNotEmpty()
        val hasAttention = uiState.attentionStockCount > 0
        val badgeBg = when {
          uiState.emptyStockCount > 0 -> StatusEmptyBg
          uiState.lowStockCount > 0 -> StatusLowBg
          hasItems -> StatusSafeBg
          else -> MaterialTheme.colorScheme.surfaceVariant
        }
        val badgeTint = when {
          uiState.emptyStockCount > 0 -> StatusEmptyText
          uiState.lowStockCount > 0 -> StatusLowText
          hasItems -> StatusSafeText
          else -> MaterialTheme.colorScheme.onSurfaceVariant
        }
        val summaryText = when {
          !hasItems -> stringResource(R.string.dashboard_stock_empty)
          hasAttention -> stringResource(
            R.string.dashboard_stock_summary,
            uiState.emptyStockCount,
            uiState.lowStockCount,
          )
          else -> stringResource(R.string.dashboard_stock_all_safe)
        }

        FlatCard(
          onClick = onCheckStockClick,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_stock_card"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(badgeBg),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = if (hasAttention) Icons.Outlined.WarningAmber else Icons.Outlined.Inventory2,
                contentDescription = null,
                tint = badgeTint,
                modifier = Modifier.size(22.dp),
              )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.dashboard_stock_attention),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = summaryText,
                style = MaterialTheme.typography.bodySmall,
                color = if (hasAttention) badgeTint else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (hasAttention) FontWeight.Medium else FontWeight.Normal,
              )
            }
            if (hasAttention) {
              Box(
                modifier = Modifier
                  .clip(CircleShape)
                  .background(badgeBg)
                  .padding(horizontal = 12.dp, vertical = 6.dp),
              ) {
                Text(
                  text = uiState.attentionStockCount.toString(),
                  style = MaterialTheme.typography.titleMedium,
                  color = badgeTint,
                  fontWeight = FontWeight.Bold,
                )
              }
            } else {
              Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = stringResource(R.string.quick_check_stock),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      // Quick Actions Row
      item {
        Column {
          Text(
            text = stringResource(R.string.dashboard_quick_actions),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp),
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Button(
              onClick = onAddExpenseClick,
              modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("quick_action_add_expense"),
              shape = RoundedCornerShape(16.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
              elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = null,
                modifier = Modifier.size(19.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.quick_add_expense),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            OutlinedButton(
              onClick = onCheckStockClick,
              modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("quick_action_check_stock"),
              shape = RoundedCornerShape(16.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
              Icon(
                imageVector = Icons.Outlined.Inventory2,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.quick_check_stock),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      // Today's Routine Preview Section Header
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = stringResource(R.string.dashboard_today_routine),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
            if (uiState.allRoutines.isNotEmpty()) {
              Text(
                text = stringResource(
                  R.string.routine_progress_count,
                  uiState.completedRoutinesTodayCount,
                  uiState.allRoutines.size,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          TextButton(
            onClick = onOpenRoutinesClick,
            modifier = Modifier.testTag("dashboard_see_all_routines"),
          ) {
            Text(
              text = stringResource(R.string.see_all),
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      if (previewRoutines.isEmpty()) {
        item {
          FlatCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentPadding = PaddingValues(18.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier
                  .size(44.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Outlined.CheckCircle,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(22.dp),
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.dashboard_routine_empty_title),
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = stringResource(R.string.dashboard_routine_empty_desc),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedButton(
              onClick = onAddRoutineClick,
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("dashboard_add_routine_button"),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
            ) {
              Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.dashboard_add_routine),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }
      } else {
        item {
          FlatCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 4.dp),
          ) {
            previewRoutines.forEachIndexed { index, routine ->
              DashboardRoutineRow(
                routine = routine,
                todayIso = uiState.todayIso,
                onToggle = { onToggleRoutine(routine) },
              )
              if (index < previewRoutines.lastIndex) {
                HorizontalDivider(
                  modifier = Modifier.padding(horizontal = 16.dp),
                  color = MaterialTheme.colorScheme.outlineVariant,
                )
              }
            }
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(4.dp))
      }
    }
  }
}

@Composable
private fun DashboardRoutineRow(
  routine: RoutineEntity,
  todayIso: String,
  onToggle: () -> Unit,
) {
  val done = routine.isCompletedForDate(todayIso)
  val titleColor by animateColorAsState(
    targetValue = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onBackground,
    label = "dash_routine_color",
  )
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onToggle)
      .padding(horizontal = 8.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Checkbox(
      checked = done,
      onCheckedChange = { onToggle() },
      colors = CheckboxDefaults.colors(
        checkedColor = MaterialTheme.colorScheme.primary,
        uncheckedColor = MaterialTheme.colorScheme.outline,
      ),
      modifier = Modifier.testTag("dashboard_routine_checkbox_${routine.id}"),
    )
    Column(
      modifier = Modifier
        .weight(1f)
        .alpha(if (done) 0.65f else 1f),
    ) {
      Text(
        text = routine.title,
        style = MaterialTheme.typography.bodyLarge.copy(
          textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
          fontWeight = FontWeight.Medium,
        ),
        color = titleColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.Schedule,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(13.dp),
        )
        Text(
          text = routine.time,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (routine.repeatEnum == RoutineRepeatType.HARIAN) {
          Icon(
            imageVector = Icons.Outlined.Repeat,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(13.dp),
          )
          Text(
            text = routine.repeatEnum.label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }
  }
}
