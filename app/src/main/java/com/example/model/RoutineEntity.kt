package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "routines")
data class RoutineEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val title: String,
  val time: String,
  val repeatType: String,
  val isCompleted: Boolean = false,
  val lastCompletedDate: String = "",
  val createdAt: Long = System.currentTimeMillis(),
) {
  val repeatEnum: RoutineRepeatType
    get() = RoutineRepeatType.fromName(repeatType)

  /**
   * Daily routines are treated as completed only when completed on [todayIso].
   * One-time routines remain completed until explicitly unchecked or deleted.
   */
  fun isCompletedForDate(todayIso: String): Boolean =
    when (repeatEnum) {
      RoutineRepeatType.HARIAN -> isCompleted && lastCompletedDate == todayIso
      RoutineRepeatType.SEKALI -> isCompleted
    }
}
