package com.tazer.taskorganizer.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
internal interface RoutineDao {
    @Query("SELECT * FROM Routine WHERE ownerUid = :uid ORDER BY createdAt, id")
    fun observeRoutines(uid: String): Flow<List<Routine>>

    @Query("SELECT * FROM Routine WHERE ownerUid = :uid ORDER BY createdAt, id")
    suspend fun findRoutines(uid: String): List<Routine>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRoutine(routine: Routine)

    @Update
    suspend fun updateRoutine(routine: Routine): Int

    @Query("DELETE FROM Routine WHERE ownerUid = :uid AND id = :id")
    suspend fun deleteRoutine(uid: String, id: String): Int

    @Query("UPDATE Routine SET category = :to WHERE ownerUid = :uid AND category = :from")
    suspend fun renameCategory(uid: String, from: String, to: String): Int

    @Query("SELECT * FROM CalendarEvent WHERE ownerUid = :uid")
    suspend fun findEvents(uid: String): List<CalendarEvent>

    @Query("SELECT taskId, COUNT(*) AS open FROM Subtask WHERE ownerUid = :uid AND completed = 0 GROUP BY taskId")
    suspend fun openSubtasks(uid: String): List<OpenSubtasks>

    @Query("UPDATE Task SET course = :to WHERE ownerUid = :uid AND course = :from")
    suspend fun renameTaskCategory(uid: String, from: String, to: String): Int
}

internal data class OpenSubtasks(val taskId: String, val open: Int)
