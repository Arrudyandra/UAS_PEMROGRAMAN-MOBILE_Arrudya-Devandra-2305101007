package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stock_items")
data class StockItemEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val name: String,
  val category: String,
  val status: String,
  val quantityNote: String = "",
  val updatedAt: Long = System.currentTimeMillis(),
) {
  val categoryEnum: StockCategory
    get() = StockCategory.fromName(category)

  val statusEnum: StockStatus
    get() = StockStatus.fromName(status)
}
