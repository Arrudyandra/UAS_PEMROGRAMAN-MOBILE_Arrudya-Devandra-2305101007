package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ExpenseCategory
import com.example.model.RoutineEntity
import com.example.model.RoutineRepeatType
import com.example.model.StockCategory
import com.example.model.StockItemEntity
import com.example.model.StockStatus
import com.example.util.DateAndFormatUtils

@Composable
private fun kostFieldColors() = OutlinedTextFieldDefaults.colors(
  focusedBorderColor = MaterialTheme.colorScheme.primary,
  unfocusedBorderColor = MaterialTheme.colorScheme.outline,
  focusedLabelColor = MaterialTheme.colorScheme.primary,
  cursorColor = MaterialTheme.colorScheme.primary,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockFormBottomSheet(
  existingItem: StockItemEntity?,
  onDismiss: () -> Unit,
  onSave: (name: String, category: StockCategory, status: StockStatus, quantityNote: String) -> Unit,
  onDelete: ((StockItemEntity) -> Unit)? = null,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var name by remember(existingItem) { mutableStateOf(existingItem?.name ?: "") }
  var quantityNote by remember(existingItem) { mutableStateOf(existingItem?.quantityNote ?: "") }
  var selectedCategory by remember(existingItem) {
    mutableStateOf(existingItem?.categoryEnum ?: StockCategory.MAKAN)
  }
  var selectedStatus by remember(existingItem) {
    mutableStateOf(existingItem?.statusEnum ?: StockStatus.AMAN)
  }
  var nameError by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(
            if (existingItem == null) R.string.stock_add_title else R.string.stock_edit_title
          ),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (existingItem != null && onDelete != null) {
          TextButton(
            onClick = {
              onDelete(existingItem)
              onDismiss()
            },
            modifier = Modifier.testTag("stock_form_delete_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = stringResource(R.string.action_delete),
              color = MaterialTheme.colorScheme.error,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      OutlinedTextField(
        value = name,
        onValueChange = {
          name = it
          if (nameError && it.isNotBlank()) nameError = false
        },
        label = { Text(stringResource(R.string.stock_name_label)) },
        placeholder = { Text(stringResource(R.string.stock_name_hint)) },
        isError = nameError,
        supportingText = if (nameError) {
          { Text(stringResource(R.string.stock_error_name)) }
        } else {
          null
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        shape = RoundedCornerShape(14.dp),
        colors = kostFieldColors(),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("stock_name_input"),
      )

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = quantityNote,
        onValueChange = { quantityNote = it },
        label = { Text(stringResource(R.string.stock_qty_label)) },
        placeholder = { Text(stringResource(R.string.stock_qty_hint)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        shape = RoundedCornerShape(14.dp),
        colors = kostFieldColors(),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("stock_qty_input"),
      )

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = stringResource(R.string.stock_category_label),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        StockCategory.entries.forEach { category ->
          val selected = selectedCategory == category
          FilterChip(
            selected = selected,
            onClick = { selectedCategory = category },
            label = { Text(category.label) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = selected,
              borderColor = MaterialTheme.colorScheme.outlineVariant,
              selectedBorderColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier.testTag("stock_cat_chip_${category.name.lowercase()}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = stringResource(R.string.stock_status_label),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        StockStatus.entries.sortedBy { it.sortOrder }.reversed().forEach { status ->
          val selected = selectedStatus == status
          val (statusBg, statusText) = status.colors()
          FilterChip(
            selected = selected,
            onClick = { selectedStatus = status },
            label = {
              Text(
                text = status.label,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = statusBg,
              selectedLabelColor = statusText,
            ),
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = selected,
              borderColor = MaterialTheme.colorScheme.outlineVariant,
              selectedBorderColor = statusText,
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("stock_status_chip_${status.name.lowercase()}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier
            .weight(1f)
            .height(50.dp),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Text(stringResource(R.string.action_cancel), color = MaterialTheme.colorScheme.onSurface)
        }
        Button(
          onClick = {
            if (name.isBlank()) {
              nameError = true
            } else {
              onSave(name, selectedCategory, selectedStatus, quantityNote)
              onDismiss()
            }
          },
          modifier = Modifier
            .weight(1f)
            .height(50.dp)
            .testTag("stock_save_button"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        ) {
          Text(stringResource(R.string.action_save), style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineFormBottomSheet(
  existingRoutine: RoutineEntity?,
  onDismiss: () -> Unit,
  onSave: (title: String, time: String, repeatType: RoutineRepeatType) -> Unit,
  onDelete: ((RoutineEntity) -> Unit)? = null,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var title by remember(existingRoutine) { mutableStateOf(existingRoutine?.title ?: "") }
  var time by remember(existingRoutine) {
    mutableStateOf(existingRoutine?.time ?: "07:00")
  }
  var repeatType by remember(existingRoutine) {
    mutableStateOf(existingRoutine?.repeatEnum ?: RoutineRepeatType.HARIAN)
  }
  var titleError by remember { mutableStateOf(false) }
  var showTimePicker by remember { mutableStateOf(false) }

  if (showTimePicker) {
    val (initHour, initMinute) = DateAndFormatUtils.parseTime(time)
    val timePickerState = rememberTimePickerState(
      initialHour = initHour,
      initialMinute = initMinute,
      is24Hour = true,
    )
    AlertDialog(
      onDismissRequest = { showTimePicker = false },
      containerColor = MaterialTheme.colorScheme.surface,
      title = {
        Text(
          text = stringResource(R.string.routine_pick_time),
          style = MaterialTheme.typography.titleLarge,
        )
      },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          TimePicker(state = timePickerState)
        }
      },
      confirmButton = {
        Button(
          onClick = {
            time = DateAndFormatUtils.formatTime(timePickerState.hour, timePickerState.minute)
            showTimePicker = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        ) {
          Text(stringResource(R.string.action_save))
        }
      },
      dismissButton = {
        TextButton(onClick = { showTimePicker = false }) {
          Text(stringResource(R.string.action_cancel))
        }
      },
    )
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(
            if (existingRoutine == null) R.string.routine_add_title else R.string.routine_edit_title
          ),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (existingRoutine != null && onDelete != null) {
          TextButton(
            onClick = {
              onDelete(existingRoutine)
              onDismiss()
            },
            modifier = Modifier.testTag("routine_form_delete_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = stringResource(R.string.action_delete),
              color = MaterialTheme.colorScheme.error,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      OutlinedTextField(
        value = title,
        onValueChange = {
          title = it
          if (titleError && it.isNotBlank()) titleError = false
        },
        label = { Text(stringResource(R.string.routine_name_label)) },
        placeholder = { Text(stringResource(R.string.routine_name_hint)) },
        isError = titleError,
        supportingText = if (titleError) {
          { Text(stringResource(R.string.routine_error_name)) }
        } else {
          null
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        shape = RoundedCornerShape(14.dp),
        colors = kostFieldColors(),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("routine_name_input"),
      )

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = stringResource(R.string.routine_time_label),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(8.dp))
      OutlinedButton(
        onClick = { showTimePicker = true },
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("routine_time_picker_button"),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Icon(
          imageVector = Icons.Outlined.Schedule,
          contentDescription = stringResource(R.string.cd_pick_time),
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = "$time WIB",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
          text = stringResource(R.string.routine_pick_time),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = stringResource(R.string.routine_repeat_label),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        RoutineRepeatType.entries.forEach { type ->
          val selected = repeatType == type
          FilterChip(
            selected = selected,
            onClick = { repeatType = type },
            label = {
              Text(
                text = type.label,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = selected,
              borderColor = MaterialTheme.colorScheme.outlineVariant,
              selectedBorderColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("routine_repeat_chip_${type.name.lowercase()}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.routine_reset_info),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(22.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier
            .weight(1f)
            .height(50.dp),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Text(stringResource(R.string.action_cancel), color = MaterialTheme.colorScheme.onSurface)
        }
        Button(
          onClick = {
            if (title.isBlank()) {
              titleError = true
            } else {
              onSave(title, time, repeatType)
              onDismiss()
            }
          },
          modifier = Modifier
            .weight(1f)
            .height(50.dp)
            .testTag("routine_save_button"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        ) {
          Text(stringResource(R.string.action_save), style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseFormBottomSheet(
  onDismiss: () -> Unit,
  onSave: (amount: Long, category: ExpenseCategory, note: String, date: String) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var formattedAmount by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(ExpenseCategory.MAKAN) }
  var note by remember { mutableStateOf("") }
  var selectedDate by remember { mutableStateOf(DateAndFormatUtils.todayIsoDate()) }
  var amountError by remember { mutableStateOf(false) }
  var showDatePicker by remember { mutableStateOf(false) }

  if (showDatePicker) {
    val datePickerState = rememberDatePickerState(
      initialSelectedDateMillis = DateAndFormatUtils.isoDateToUtcMillis(selectedDate),
    )
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        Button(
          onClick = {
            datePickerState.selectedDateMillis?.let { millis ->
              selectedDate = DateAndFormatUtils.utcMillisToIsoDate(millis)
            }
            showDatePicker = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        ) {
          Text(stringResource(R.string.action_save))
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) {
          Text(stringResource(R.string.action_cancel))
        }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
    ) {
      Text(
        text = stringResource(R.string.finance_add_title),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Spacer(modifier = Modifier.height(16.dp))

      OutlinedTextField(
        value = formattedAmount,
        onValueChange = { raw ->
          formattedAmount = DateAndFormatUtils.formatDigitsWithDots(raw)
          if (amountError && DateAndFormatUtils.parseRupiahInput(formattedAmount) > 0L) {
            amountError = false
          }
        },
        label = { Text(stringResource(R.string.finance_amount_label)) },
        placeholder = { Text(stringResource(R.string.finance_amount_hint)) },
        prefix = {
          Text(
            text = "Rp ",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
        },
        isError = amountError,
        supportingText = if (amountError) {
          { Text(stringResource(R.string.finance_error_amount)) }
        } else {
          null
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(14.dp),
        colors = kostFieldColors(),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("expense_amount_input"),
      )

      Spacer(modifier = Modifier.height(8.dp))

      val quickAmounts = listOf(10_000L to "10rb", 20_000L to "20rb", 50_000L to "50rb", 100_000L to "100rb")
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        quickAmounts.forEach { (value, label) ->
          FilterChip(
            selected = DateAndFormatUtils.parseRupiahInput(formattedAmount) == value,
            onClick = {
              formattedAmount = DateAndFormatUtils.formatDigitsWithDots(value.toString())
              amountError = false
            },
            label = { Text(label) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = DateAndFormatUtils.parseRupiahInput(formattedAmount) == value,
              borderColor = MaterialTheme.colorScheme.outlineVariant,
              selectedBorderColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier.weight(1f),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = stringResource(R.string.finance_category_label),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ExpenseCategory.entries.forEach { category ->
          val selected = selectedCategory == category
          val visual = category.visual()
          FilterChip(
            selected = selected,
            onClick = { selectedCategory = category },
            label = { Text(category.label) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = visual.background,
              selectedLabelColor = visual.content,
            ),
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = selected,
              borderColor = MaterialTheme.colorScheme.outlineVariant,
              selectedBorderColor = visual.content,
            ),
            modifier = Modifier.testTag("expense_cat_chip_${category.name.lowercase()}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = note,
        onValueChange = { note = it },
        label = { Text(stringResource(R.string.finance_note_label)) },
        placeholder = { Text(stringResource(R.string.finance_note_hint)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        shape = RoundedCornerShape(14.dp),
        colors = kostFieldColors(),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("expense_note_input"),
      )

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = stringResource(R.string.finance_date_label),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(8.dp))
      OutlinedButton(
        onClick = { showDatePicker = true },
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("expense_date_picker_button"),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Icon(
          imageVector = Icons.Outlined.CalendarToday,
          contentDescription = stringResource(R.string.cd_pick_date),
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = DateAndFormatUtils.formatFullDateDisplay(selectedDate),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.weight(1f))
      }

      Spacer(modifier = Modifier.height(22.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier
            .weight(1f)
            .height(50.dp),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Text(stringResource(R.string.action_cancel), color = MaterialTheme.colorScheme.onSurface)
        }
        Button(
          onClick = {
            val parsedAmount = DateAndFormatUtils.parseRupiahInput(formattedAmount)
            if (parsedAmount <= 0L) {
              amountError = true
            } else {
              onSave(parsedAmount, selectedCategory, note, selectedDate)
              onDismiss()
            }
          },
          modifier = Modifier
            .weight(1f)
            .height(50.dp)
            .testTag("expense_save_button"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        ) {
          Text(stringResource(R.string.action_save), style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@Composable
fun BudgetTargetDialog(
  currentTarget: Long?,
  onDismiss: () -> Unit,
  onSave: (Long) -> Unit,
  onRemove: () -> Unit,
) {
  var formattedInput by remember(currentTarget) {
    mutableStateOf(
      if (currentTarget != null && currentTarget > 0L) {
        DateAndFormatUtils.formatDigitsWithDots(currentTarget.toString())
      } else {
        ""
      }
    )
  }
  var hasError by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(22.dp),
    title = {
      Text(
        text = stringResource(R.string.finance_budget_dialog_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
    },
    text = {
      Column {
        OutlinedTextField(
          value = formattedInput,
          onValueChange = { raw ->
            formattedInput = DateAndFormatUtils.formatDigitsWithDots(raw)
            if (hasError && DateAndFormatUtils.parseRupiahInput(formattedInput) > 0L) {
              hasError = false
            }
          },
          placeholder = { Text(stringResource(R.string.finance_budget_dialog_hint)) },
          prefix = {
            Text(
              text = "Rp ",
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.SemiBold,
            )
          },
          isError = hasError,
          supportingText = if (hasError) {
            { Text(stringResource(R.string.finance_budget_error)) }
          } else {
            null
          },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          shape = RoundedCornerShape(14.dp),
          colors = kostFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("budget_target_input"),
        )
        if (currentTarget != null && currentTarget > 0L) {
          Spacer(modifier = Modifier.height(6.dp))
          TextButton(
            onClick = {
              onRemove()
              onDismiss()
            },
            modifier = Modifier.testTag("budget_remove_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = stringResource(R.string.finance_budget_remove),
              color = MaterialTheme.colorScheme.error,
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val target = DateAndFormatUtils.parseRupiahInput(formattedInput)
          if (target <= 0L) {
            hasError = true
          } else {
            onSave(target)
            onDismiss()
          }
        },
        modifier = Modifier.testTag("budget_save_button"),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
      ) {
        Text(stringResource(R.string.action_save))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(R.string.action_cancel))
      }
    },
  )
}
