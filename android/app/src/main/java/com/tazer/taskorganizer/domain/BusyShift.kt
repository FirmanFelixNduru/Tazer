package com.tazer.taskorganizer.domain

import java.time.LocalDate

/** Lagi Sibuk / Jadwal Molor (v2.1.0): the one-tap shifts offered on Hari Ini and in the focus timer. */
enum class BusyMode(val label: String, val minutes: Int?) {
    PLUS_15("+15 mnt", 15), PLUS_30("+30 mnt", 30), PLUS_60("+60 mnt", 60),
    REST_OF_DAY("Sibuk sisa hari ini (pindahkan sisa ke besok)", null),
}

/**
 * Result of one Lagi Sibuk tap. [busyUntilMinute] is the minute of today until which focus work waits (1440 = the rest
 * of the day, so the task layer resumes tomorrow). [movedToTomorrow] are routines that no longer fit today.
 */
data class BusyOutcome(
    val today: DayAdjustments,
    val tomorrow: DayAdjustments,
    val busyUntilMinute: Int,
    val movedToTomorrow: Set<String>,
)

object BusyShift {
    /**
     * Pure and deterministic. Fixed schedules and events are never touched: only the urgent block, the earliest
     * start of flexible routines and the move-to-tomorrow sets change. A flexible routine that is not done or started
     * and no longer fits before [activeEndMinute] (or has no slot at all) goes to tomorrow.
     */
    fun apply(
        mode: BusyMode,
        day: LocalDate,
        nowMinute: Int,
        activeEndMinute: Int,
        rules: List<ScheduleRule>,
        events: List<EventSpec>,
        routines: List<RoutineSpec>,
        bufferMinutes: Int,
        today: DayAdjustments,
        tomorrow: DayAdjustments,
    ): BusyOutcome {
        val now = nowMinute.coerceIn(0, 1439)
        val end = (now + (mode.minutes ?: (1440 - now))).coerceAtMost(1440)
        val urgent = today.urgent?.let { MinuteBlock(minOf(it.start, now), maxOf(it.end, end)) } ?: MinuteBlock(now, end)
        val draft = today.copy(urgent = urgent, earliestMinute = maxOf(today.earliestMinute ?: 0, urgent.end))
        val layers = DailyPlanner.dayLayers(day, rules, events, routines, bufferMinutes, draft)
        val movable = { id: String -> id !in draft.doneRoutines && id !in draft.startedRoutines }
        val moved = if (mode == BusyMode.REST_OF_DAY) {
            (layers.routines.placed.map { it.routine.id } + layers.routines.unplaced.map { it.id }).filter(movable)
        } else {
            layers.routines.placed.filter { it.block.end > activeEndMinute }.map { it.routine.id }.filter(movable) +
                layers.routines.unplaced.map { it.id }.filter(movable)
        }.toSet()
        return BusyOutcome(
            today = draft.copy(skippedRoutines = draft.skippedRoutines + moved, extraRoutines = draft.extraRoutines - moved),
            tomorrow = tomorrow.copy(extraRoutines = tomorrow.extraRoutines + moved),
            busyUntilMinute = end,
            movedToTomorrow = moved,
        )
    }
}
