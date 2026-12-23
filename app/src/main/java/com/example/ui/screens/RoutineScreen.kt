package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.RoutineEntity
import com.example.model.RoutineRepeatType
import com.example.ui.components.BudgetProgressBar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FlatCard
import com.example.ui.components.ScreenHeader
import com.example.ui.state.KostCareUiState
import com.example.ui.theme.StatusSafeBg
import com.example.ui.theme.StatusSafeText

@Composable
fun RoutineScreen(
  uiState: KostCareUiState,
  onAddClick: () -> Unit,
  onEditClick: (RoutineEntity) -> Unit,
  onToggleCompleted: (RoutineEntity) -> Unit,
  onDeleteClick: (RoutineEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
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
          title = stringResource(R.string.routine_title),
          subtitle = stringResource(R.string.routine_subtitle),
        )
      }

      if (uiState.allRoutines.isNotEmpty()) {
        item {
          val total = uiState.allRoutines.size
          val done = uiState.completedRoutinesTodayCount
          val ratio = if (total > 0) done.toFloat() / total.toFloat() else 0f
          val allDone = total > 0 && done == total

          FlatCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = if (allDone) StatusSafeBg else MaterialTheme.colorScheme.surface,
            borderColor = if (allDone) StatusSafeText.copy(alpha = 0.25f) else MaterialTheme.colorScheme.outlineVariant,
            contentPadding = PaddingValues(18.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = stringResource(R.string.routine_progress_title),
                  style = MaterialTheme.typography.titleSmall,
                  color = if (allDone) StatusSafeText else MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = if (allDone) {
                    stringResource(R.string.routine_all_done)
                  } else {
                    stringResource(R.string.routine_remaining, total - done)
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = if (allDone) StatusSafeText else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = stringResource(R.string.routine_progress_count, done, total),
                style = MaterialTheme.typography.titleMedium,
                color = if (allDone) StatusSafeText else MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
            }
            Spacer(modifier = Modifier.height(12.dp))
            BudgetProgressBar(
              progress = ratio.coerceAtMost(1f),
              trackColor = if (allDone) StatusSafeText.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Outlined.AutoMode,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.routine_reset_info),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      if (uiState.allRoutines.isEmpty()) {
        item {
          EmptyStateView(
            illustrationRes = R.drawable.img_empty_routine_1798027870395,
            contentDescription = stringResource(R.string.cd_empty_routine),
            title = stringResource(R.string.routine_empty_title),
            description = stringResource(R.string.routine_empty_desc),
            actionLabel = stringResource(R.string.routine_add_button),
            actionTestTag = "routine_empty_add_button",
            onAction = onAddClick,
            modifier = Modifier.padding(top = 12.dp),
          )
        }
      } else {
        items(items = uiState.sortedRoutines, key = { it.id }) { routine ->
          RoutineItemCard(
            routine = routine,
            todayIso = uiState.todayIso,
            onToggle = { onToggleCompleted(routine) },
            onEdit = { onEditClick(routine) },
            onDelete = { onDeleteClick(routine) },
          )
        }
      }
    }
  }
}

@Composable
private fun RoutineItemCard(
  routine: RoutineEntity,
  todayIso: String,
  onToggle: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val done = routine.isCompletedForDate(todayIso)
  val titleColor by animateColorAsState(
    targetValue = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onBackground,
    label = "routine_title_color",
  )
  val cardBg by animateColorAsState(
    targetValue = if (done) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surface,
    label = "routine_card_bg",
  )

  FlatCard(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("routine_item_card_${routine.id}"),
    containerColor = cardBg,
    contentPadding = PaddingValues(start = 6.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clickable(onClick = onToggle),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Checkbox(
        checked = done,
        onCheckedChange = { onToggle() },
        colors = CheckboxDefaults.colors(
          checkedColor = MaterialTheme.colorScheme.primary,
          uncheckedColor = MaterialTheme.colorScheme.outline,
        ),
        modifier = Modifier.testTag("routine_checkbox_${routine.id}"),
      )

      Column(
        modifier = Modifier
          .weight(1f)
          .alpha(if (done) 0.65f else 1f),
      ) {
        Text(
          text = routine.title,
          style = MaterialTheme.typography.titleMedium.copy(
            textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
          ),
          color = titleColor,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Outlined.Schedule,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(13.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "${routine.time} WIB",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          val isDaily = routine.repeatEnum == RoutineRepeatType.HARIAN
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (isDaily) {
              MaterialTheme.colorScheme.primaryContainer
            } else {
              MaterialTheme.colorScheme.secondaryContainer
            },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = if (isDaily) Icons.Outlined.Repeat else Icons.Outlined.Event,
                contentDescription = null,
                tint = if (isDaily) {
                  MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                  MaterialTheme.colorScheme.onSecondaryContainer
                },
                modifier = Modifier.size(13.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = routine.repeatEnum.label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isDaily) {
                  MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                  MaterialTheme.colorScheme.onSecondaryContainer
                },
              )
            }
          }
        }
      }

      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
          onClick = onEdit,
          modifier = Modifier.testTag("routine_edit_${routine.id}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = stringResource(R.string.cd_edit_item, routine.title),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
        IconButton(
          onClick = onDelete,
          modifier = Modifier.testTag("routine_delete_${routine.id}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = stringResource(R.string.cd_delete_item, routine.title),
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
