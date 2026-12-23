package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.model.RoutineEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineDao {
  @Query("SELECT * FROM routines ORDER BY time ASC, createdAt ASC")
  fun getAllRoutines(): Flow<List<RoutineEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertRoutine(routine: RoutineEntity)

  @Update
  suspend fun updateRoutine(routine: RoutineEntity)

  @Delete
  suspend fun deleteRoutine(routine: RoutineEntity)

  @Query(
    "UPDATE routines SET isCompleted = 0, lastCompletedDate = '' " +
      "WHERE repeatType = 'HARIAN' AND isCompleted = 1 AND lastCompletedDate != :todayIso"
  )
  suspend fun resetExpiredDailyRoutines(todayIso: String)
}
