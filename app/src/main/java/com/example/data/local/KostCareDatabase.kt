package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.model.BudgetEntity
import com.example.model.ExpenseEntity
import com.example.model.RoutineEntity
import com.example.model.StockItemEntity

@Database(
  entities = [
    StockItemEntity::class,
    RoutineEntity::class,
    ExpenseEntity::class,
    BudgetEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class KostCareDatabase : RoomDatabase() {
  abstract fun stockDao(): StockDao
  abstract fun routineDao(): RoutineDao
  abstract fun expenseDao(): ExpenseDao
  abstract fun budgetDao(): BudgetDao

  companion object {
    @Volatile
    private var INSTANCE: KostCareDatabase? = null

    fun getInstance(context: Context): KostCareDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          KostCareDatabase::class.java,
          "kostcare_local.db",
        ).fallbackToDestructiveMigration(dropAllTables = true)
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
