package com.tazer.taskorganizer.data

import androidx.room.withTransaction
import com.tazer.taskorganizer.domain.DayPart
import com.tazer.taskorganizer.domain.RoutineSpec
import java.util.UUID
import kotlinx.coroutines.flow.Flow

/** Validated input for one routine; ids are assigned by the repository. */
data class RoutineDraft(
    val title: String,
    val category: String,
    val durationMinutes: Int,
    val daysMask: Int,
    val part: DayPart,
    val fixedStartMinute: Int?,
    val priority: Int,
    val active: Boolean = true,
)

class RoutineRepository internal constructor(private val database: TazerDatabase) {
    private val dao = database.routineDao()

    fun observe(uid: String): Flow<List<Routine>> = dao.observeRoutines(requireUid(uid))

    suspend fun save(uid: String, id: String?, draft: RoutineDraft, now: Long): String {
        requireUid(uid)
        val title = draft.title.trim()
        require(title.isNotEmpty() && title.length <= 120)
        require(draft.category.trim().length <= 60)
        require(draft.durationMinutes in RoutineSpec.DURATION_RANGE)
        require(draft.daysMask in 1..RoutineSpec.EVERY_DAY)
        require(draft.fixedStartMinute == null || draft.fixedStartMinute in 0..1439)
        require(draft.priority in RoutineSpec.PRIORITY_LOW..RoutineSpec.PRIORITY_HIGH)
        return database.withTransaction {
            val current = id?.let { existing -> dao.findRoutines(uid).firstOrNull { it.id == existing } }
            val row = Routine(
                id = current?.id ?: UUID.randomUUID().toString(), ownerUid = uid, title = title,
                category = draft.category.trim(), durationMinutes = draft.durationMinutes, daysMask = draft.daysMask,
                dayPart = draft.part.name, fixedStartMinute = draft.fixedStartMinute, priority = draft.priority,
                active = draft.active, createdAt = current?.createdAt ?: now,
            )
            if (current == null) {
                require(id == null)
                dao.insertRoutine(row)
            } else {
                check(dao.updateRoutine(row) == 1)
            }
            row.id
        }
    }

    suspend fun setActive(uid: String, id: String, active: Boolean): Boolean = database.withTransaction {
        val routine = dao.findRoutines(requireUid(uid)).firstOrNull { it.id == id } ?: return@withTransaction false
        dao.updateRoutine(routine.copy(active = active)) == 1
    }

    suspend fun delete(uid: String, id: String): Boolean = dao.deleteRoutine(requireUid(uid), id) == 1

    /** Renames a category on every task and routine of the owner; task rows queue for Cloud Sync as usual. */
    suspend fun renameCategory(uid: String, from: String, to: String) = database.withTransaction {
        requireUid(uid)
        val target = to.trim()
        require(target.isNotEmpty() && target.length <= 60)
        dao.renameTaskCategory(uid, from, target)
        dao.renameCategory(uid, from, target)
    }

    private fun requireUid(uid: String) = uid.also { require(it.isNotBlank()) }
}

internal fun Routine.toSpec() = RoutineSpec(
    id, title, category, durationMinutes, daysMask, DayPart.fromName(dayPart), fixedStartMinute, priority, active,
)
