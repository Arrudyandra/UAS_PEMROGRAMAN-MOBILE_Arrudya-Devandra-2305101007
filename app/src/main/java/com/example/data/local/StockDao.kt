package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.model.StockItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StockDao {
  @Query("SELECT * FROM stock_items ORDER BY updatedAt DESC")
  fun getAllStockItems(): Flow<List<StockItemEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertStockItem(item: StockItemEntity)

  @Update
  suspend fun updateStockItem(item: StockItemEntity)

  @Delete
  suspend fun deleteStockItem(item: StockItemEntity)
}
