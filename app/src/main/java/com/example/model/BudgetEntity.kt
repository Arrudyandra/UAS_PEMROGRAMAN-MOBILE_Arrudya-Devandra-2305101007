package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class BudgetEntity(
  @PrimaryKey val monthKey: String,
  val targetAmount: Long,
  val updatedAt: Long = System.currentTimeMillis(),
)
