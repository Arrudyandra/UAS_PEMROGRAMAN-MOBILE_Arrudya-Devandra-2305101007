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
import androidx.compose.material.icons.outlined.FilterAltOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.example.model.StockCategory
import com.example.model.StockFilterStatus
import com.example.model.StockItemEntity
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FlatCard
import com.example.ui.components.ScreenHeader
import com.example.ui.components.StatusPillButton
import com.example.ui.components.visual
import com.example.ui.state.KostCareUiState
import com.example.ui.theme.StatusEmptyBg
import com.example.ui.theme.StatusEmptyText
import com.example.ui.theme.StatusLowBg
import com.example.ui.theme.StatusLowText
import com.example.ui.theme.StatusSafeBg
import com.example.ui.theme.StatusSafeText

@Composable
fun StockScreen(
  uiState: KostCareUiState,
  onSelectCategory: (StockCategory?) -> Unit,
  onSelectStatus: (StockFilterStatus) -> Unit,
  onResetFilters: () -> Unit,
  onAddClick: () -> Unit,
  onEditClick: (StockItemEntity) -> Unit,
  onCycleStatus: (StockItemEntity) -> Unit,
  onDeleteClick: (StockItemEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val hasActiveFilter =
    uiState.selectedStockCategory != null || uiState.selectedStockStatus != StockFilterStatus.SEMUA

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
          title = stringResource(R.string.stock_title),
          subtitle = stringResource(R.string.stock_subtitle),
          trailing = if (uiState.allStockItems.isNotEmpty() && uiState.attentionStockCount > 0) {
            {
              Surface(
                shape = RoundedCornerShape(50),
                color = if (uiState.emptyStockCount > 0) StatusEmptyBg else StatusLowBg,
              ) {
                Text(
                  text = "${uiState.attentionStockCount} perlu beli",
                  style = MaterialTheme.typography.labelMedium,
                  color = if (uiState.emptyStockCount > 0) StatusEmptyText else StatusLowText,
                  fontWeight = FontWeight.SemiBold,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
              }
            }
          } else null,
        )
      }

      if (uiState.allStockItems.isNotEmpty()) {
        // Status Filter Row
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              StockFilterStatus.entries.forEach { status ->
                val selected = uiState.selectedStockStatus == status
                val (selectedBg, selectedText) = when (status) {
                  StockFilterStatus.AMAN -> StatusSafeBg to StatusSafeText
                  StockFilterStatus.MENIPIS -> StatusLowBg to StatusLowText
                  StockFilterStatus.HABIS -> StatusEmptyBg to StatusEmptyText
                  StockFilterStatus.PERLU_DIBELI -> StatusLowBg to StatusLowText
                  StockFilterStatus.SEMUA ->
                    MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                }
                FilterChip(
                  selected = selected,
                  onClick = { onSelectStatus(status) },
                  label = {
                    val count = when (status) {
                      StockFilterStatus.SEMUA -> uiState.allStockItems.size
                      StockFilterStatus.PERLU_DIBELI -> uiState.attentionStockCount
                      StockFilterStatus.HABIS -> uiState.emptyStockCount
                      StockFilterStatus.MENIPIS -> uiState.lowStockCount
                      StockFilterStatus.AMAN ->
                        uiState.allStockItems.count { it.statusEnum.name == "AMAN" }
                    }
                    Text("${status.label} ($count)")
                  },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = selectedBg,
                    selectedLabelColor = selectedText,
                  ),
                  border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                    selectedBorderColor = selectedText.copy(alpha = 0.6f),
                  ),
                  modifier = Modifier.testTag("stock_filter_status_${status.name.lowercase()}"),
                )
              }
            }

            // Category Filter Row
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilterChip(
                selected = uiState.selectedStockCategory == null,
                onClick = { onSelectCategory(null) },
                label = { Text(stringResource(R.string.filter_all)) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                border = FilterChipDefaults.filterChipBorder(
                  enabled = true,
                  selected = uiState.selectedStockCategory == null,
                  borderColor = MaterialTheme.colorScheme.outlineVariant,
                  selectedBorderColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier.testTag("stock_filter_cat_all"),
              )
              StockCategory.entries.forEach { category ->
                val selected = uiState.selectedStockCategory == category
                val visual = category.visual()
                FilterChip(
                  selected = selected,
                  onClick = {
                    onSelectCategory(if (selected) null else category)
                  },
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
                  modifier = Modifier.testTag("stock_filter_cat_${category.name.lowercase()}"),
                )
              }
            }

            Text(
              text = stringResource(R.string.stock_tap_status_hint),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 2.dp),
            )
          }
        }
      }

      if (uiState.allStockItems.isEmpty()) {
        item {
          EmptyStateView(
            illustrationRes = R.drawable.img_empty_stock_1798027870913,
            contentDescription = stringResource(R.string.cd_empty_stock),
            title = stringResource(R.string.stock_empty_title),
            description = stringResource(R.string.stock_empty_desc),
            actionLabel = stringResource(R.string.stock_add_button),
            actionTestTag = "stock_empty_add_button",
            onAction = onAddClick,
            modifier = Modifier.padding(top = 12.dp),
          )
        }
      } else if (uiState.filteredStockItems.isEmpty() && hasActiveFilter) {
        item {
          FlatCard(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 8.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentPadding = PaddingValues(24.dp),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Icon(
                imageVector = Icons.Outlined.FilterAltOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(36.dp),
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = stringResource(R.string.stock_empty_filter_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = stringResource(R.string.stock_empty_filter_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(12.dp))
              TextButton(
                onClick = onResetFilters,
                modifier = Modifier.testTag("stock_reset_filter_button"),
              ) {
                Text(
                  text = stringResource(R.string.action_reset_filter),
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      } else {
        items(items = uiState.filteredStockItems, key = { it.id }) { item ->
          StockItemCard(
            item = item,
            onCycleStatus = { onCycleStatus(item) },
            onEdit = { onEditClick(item) },
            onDelete = { onDeleteClick(item) },
          )
        }
      }
    }
  }
}

@Composable
private fun StockItemCard(
  item: StockItemEntity,
  onCycleStatus: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  FlatCard(
    onClick = onEdit,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("stock_item_card_${item.id}"),
    contentPadding = PaddingValues(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      CategoryIconBadge(visual = item.categoryEnum.visual())
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = item.name,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        val meta = if (item.quantityNote.isNotBlank()) {
          "${item.categoryEnum.label} · ${item.quantityNote}"
        } else {
          item.categoryEnum.label
        }
        Text(
          text = meta,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.width(4.dp))
      StatusPillButton(
        status = item.statusEnum,
        onClick = onCycleStatus,
        modifier = Modifier.testTag("stock_status_toggle_${item.id}"),
      )
    }
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 2.dp),
      horizontalArrangement = Arrangement.End,
    ) {
      IconButton(
        onClick = onEdit,
        modifier = Modifier.testTag("stock_edit_${item.id}"),
      ) {
        Icon(
          imageVector = Icons.Outlined.Edit,
          contentDescription = stringResource(R.string.cd_edit_item, item.name),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(18.dp),
        )
      }
      IconButton(
        onClick = onDelete,
        modifier = Modifier.testTag("stock_delete_${item.id}"),
      ) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = stringResource(R.string.cd_delete_item, item.name),
          tint = MaterialTheme.colorScheme.error,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}
