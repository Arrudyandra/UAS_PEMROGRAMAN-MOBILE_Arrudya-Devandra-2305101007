package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class ExpenseEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val amount: Long,
  val category: String,
  val note: String = "",
  val date: String,
  val createdAt: Long = System.currentTimeMillis(),
) {
  val categoryEnum: ExpenseCategory
    get() = ExpenseCategory.fromName(category)
}
