package com.tazer.taskorganizer.domain

/** How the Hari Ini timeline shows the space between two blocks (v2.0.1). */
enum class GapKind {
    /** The next block starts before the previous one ends. */
    OVERLAP,
    /** A short, calm `Jeda N mnt` line: the transition buffer plus less than [TimelineGaps.FREE_MIN_MINUTES]. */
    BUFFER,
    /** Real free time: a dashed `Waktu luang` card with `↑ Naikkan jadwal?`. */
    FREE,
}

/** A flexible block after a free gap, in local minutes of its date. */
data class FlexibleBlock(val id: String, val routine: Boolean, val startMinute: Int)

/**
 * Naikkan jadwal: every flexible block of the chain moves earlier by the same amount, so the first one starts at
 * [newStart] (the end of the previous block plus the transition buffer) and their order and gaps stay the same.
 */
data class RaisePlan(val newStart: Int, val routines: Map<String, Int>, val tasks: Map<String, Int>)

/** Classification of timeline gaps and the Naikkan jadwal / Kembalikan plan (docs/SCHEDULER_SPEC.md#waktu-luang-dan-naikkan-jadwal-v201). */
object TimelineGaps {
    /** Free time shorter than this stays a plain `Jeda` line, so scheduler alignment never reads as free time. */
    const val FREE_MIN_MINUTES = 10

    /**
     * [gapMinutes] between two blocks against the expected [jedaMinutes] (the transition buffer, or the focus break
     * between two focus sessions).
     */
    fun kind(gapMinutes: Int, jedaMinutes: Int): GapKind = when {
        gapMinutes < 0 -> GapKind.OVERLAP
        freeMinutes(gapMinutes, jedaMinutes) >= FREE_MIN_MINUTES -> GapKind.FREE
        else -> GapKind.BUFFER
    }

    /** Waktu luang left after the jeda is kept: `Waktu luang 1 j 55 m` for a 2 j 5 m gap with a 10 minute jeda. */
    fun freeMinutes(gapMinutes: Int, jedaMinutes: Int) = (gapMinutes - jedaMinutes.coerceAtLeast(0)).coerceAtLeast(0)

    /**
     * The raise for the flexible [chain] after a free gap whose previous block ends at [previousEnd]. The first block
     * moves to `previousEnd + buffer` (never before [earliestMinute], such as now on today). Returns null when nothing
     * would move by at least [FREE_MIN_MINUTES]. Fixed schedules and events are never part of a chain.
     */
    fun raise(previousEnd: Int, bufferMinutes: Int, chain: List<FlexibleBlock>, earliestMinute: Int = 0): RaisePlan? {
        val first = chain.firstOrNull() ?: return null
        val target = maxOf(previousEnd + bufferMinutes.coerceAtLeast(0), earliestMinute)
        val delta = first.startMinute - target
        if (delta < FREE_MIN_MINUTES) return null
        val (routines, tasks) = chain.partition { it.routine }
        return RaisePlan(
            target,
            routines.associate { it.id to it.startMinute - delta },
            tasks.associate { it.id to it.startMinute - delta },
        )
    }

    /**
     * Applies [plan] to one date: routines take their raised start; a task held back by Geser gets the earlier
     * not-before instant ([dayStartMs] + minute) and keeps its previous one for Kembalikan. Tasks that are not held
     * back already sit as early as the scheduler allows and follow the raised routines on the next replan.
     */
    fun apply(day: DayAdjustments, plan: RaisePlan, dayStartMs: Long): DayAdjustments {
        val tasks = plan.tasks.mapNotNull { (id, minute) ->
            val held = day.taskNotBefore[id] ?: return@mapNotNull null
            val at = dayStartMs + minute * Scheduler.MINUTE_MS
            if (held > at) Triple(id, held, at) else null
        }
        return day.copy(
            raisedRoutines = day.raisedRoutines + plan.routines,
            taskNotBefore = day.taskNotBefore + tasks.associate { (id, _, at) -> id to at },
            raisedTasks = day.raisedTasks + tasks.associate { (id, held, _) -> id to (day.raisedTasks[id] ?: held) },
        )
    }

    /** Kembalikan: the given routines and tasks go back to where the planner put them before the raise. */
    fun restore(day: DayAdjustments, routineIds: Set<String>, taskIds: Set<String>): DayAdjustments = day.copy(
        raisedRoutines = day.raisedRoutines - routineIds,
        taskNotBefore = day.taskNotBefore + day.raisedTasks.filterKeys { it in taskIds },
        raisedTasks = day.raisedTasks - taskIds,
    )

    /** `1 j 55 m`, `45 m`. */
    fun format(minutes: Int) = if (minutes >= 60) "${minutes / 60} j ${minutes % 60} m" else "$minutes m"
}
