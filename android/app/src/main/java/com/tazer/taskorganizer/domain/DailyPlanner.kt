package com.tazer.taskorganizer.domain

import java.time.LocalDate
import java.time.ZoneId

/** The four layers of the Hari Ini timeline (docs/SCHEDULER_SPEC.md#auto-planner-4-lapisan), plus the urgent block. */
enum class PlannerLayer(val label: String) {
    FIXED("Jadwal Tetap"), EVENT("Acara"), ROUTINE("Rutinitas"), TASK("Tugas"), URGENT("Urusan mendadak")
}

/** Preferred part of the day for an auto-slotted routine. Minutes are local minutes of the day. */
enum class DayPart(val label: String, val startMinute: Int, val endMinute: Int) {
    MORNING("Pagi", 5 * 60, 11 * 60),
    AFTERNOON("Siang", 11 * 60, 15 * 60),
    EVENING("Sore", 15 * 60, 18 * 60 + 30),
    NIGHT("Malam", 18 * 60 + 30, 23 * 60);

    companion object {
        fun fromName(value: String?) = entries.firstOrNull { it.name == value } ?: MORNING
    }
}

/** Half-open interval [start, end) in local minutes of one day. */
data class MinuteBlock(val start: Int, val end: Int) {
    val minutes get() = end - start
    fun overlaps(other: MinuteBlock) = start < other.end && other.start < end
}

data class RoutineSpec(
    val id: String,
    val title: String,
    val category: String,
    val durationMinutes: Int,
    /** Bit (dayOfWeek - 1) is set for each ISO day the routine repeats on. */
    val daysMask: Int,
    val part: DayPart,
    /** A locked start such as 16:30; null lets the planner pick a slot inside [part]. */
    val fixedStartMinute: Int?,
    val priority: Int,
    val active: Boolean,
) {
    fun runsOn(dayOfWeek: Int) = daysMask and (1 shl (dayOfWeek - 1)) != 0
    val critical get() = priority >= PRIORITY_HIGH

    companion object {
        const val PRIORITY_LOW = 1
        const val PRIORITY_MEDIUM = 2
        const val PRIORITY_HIGH = 3
        const val EVERY_DAY = 0b111_1111
        val DURATION_RANGE = 5..720
    }
}

/** A calendar event reduced to what the planner needs; a null start minute is an all-day event. */
data class EventSpec(
    val id: String, val title: String, val startEpochDay: Long, val endEpochDay: Long,
    val startMinute: Int?, val endMinute: Int?,
)

/**
 * The user's adjustments for one date: the Atur Ulang modes and the per-card Geser action.
 * Everything here is local to the device and keyed by the date it applies to.
 */
data class DayAdjustments(
    /** Ada Urusan Mendadak: a temporary block the flexible layers move around. */
    val urgent: MinuteBlock? = null,
    /** Mode Hari Ringan: non-critical routines and low-priority tasks move to the next day. */
    val light: Boolean = false,
    /** Susun Ulang Otomatis / urgent: flexible routines not yet done start no earlier than this minute. */
    val earliestMinute: Int? = null,
    /** Routines moved off this date with Geser → Besok. */
    val skippedRoutines: Set<String> = emptySet(),
    /** Routines moved onto this date from the previous day. */
    val extraRoutines: Set<String> = emptySet(),
    /** Geser → slot berikutnya: the routine starts no earlier than this minute. */
    val routineNotBefore: Map<String, Int> = emptyMap(),
    /** Geser for a task: its focus work on this date starts no earlier than this instant. */
    val taskNotBefore: Map<String, Long> = emptyMap(),
    val doneRoutines: Set<String> = emptySet(),
    /** Naikkan jadwal (v2.0.1): flexible routines pulled into the free time before them, as id → new start minute. */
    val raisedRoutines: Map<String, Int> = emptyMap(),
    /**
     * Naikkan jadwal for focus work: task id → its previous not-before instant for Kembalikan, or
     * [TimelineGaps.NO_PREVIOUS_HOLD] when it had none.
     */
    val raisedTasks: Map<String, Long> = emptyMap(),
    /** Mulai on a routine card or `Mulai Sesi` on its reminder (v2.0.2): its repeating reminders stop. */
    val startedRoutines: Set<String> = emptySet(),
    /** Preset Hari (v2.1.0): this date's own day mode; null follows the default mode. */
    val mode: DayMode? = null,
) {
    val isEmpty get() = this == DayAdjustments()
}

data class PlacedRoutine(
    val routine: RoutineSpec, val block: MinuteBlock, val pinned: Boolean, val displaced: Boolean, val raised: Boolean = false,
)

data class RoutineDay(
    val placed: List<PlacedRoutine>,
    /** No slot of the duration was left today; the UI offers Pindah ke besok. */
    val unplaced: List<RoutineSpec>,
    /** Moved to tomorrow by Mode Hari Ringan. */
    val deferred: List<RoutineSpec>,
)

/** Layers 1–3 of one date in local minutes; layer 4 (focus work) comes from [DailyPlanner.planTasks]. */
data class DayLayers(
    val day: LocalDate,
    val fixed: List<Pair<ScheduleRule, MinuteBlock>>,
    val events: List<Pair<EventSpec, MinuteBlock>>,
    val allDayEvents: List<EventSpec>,
    val urgent: MinuteBlock?,
    val routines: RoutineDay,
)

object DailyPlanner {
    const val DEFAULT_BUFFER_MINUTES = 10
    val BUFFER_PRESETS = listOf(0, 5, 10, 15, 20, 30, 45, 60)
    val BUFFER_RANGE = 0..180
    private const val DAY_END = 1440
    private const val DEFAULT_EVENT_MINUTES = 60
    private const val HORIZON_DAYS = 8L

    /** Minute blocks of the fixed schedule (layer 1) on [day]; these never move. */
    fun fixedBlocks(rules: List<ScheduleRule>, dayOfWeek: Int): List<Pair<ScheduleRule, MinuteBlock>> = rules
        .filter { it.dayOfWeek == dayOfWeek && it.startMinute in 0..<it.endMinute && it.endMinute <= DAY_END }
        .map { it to MinuteBlock(it.startMinute, it.endMinute) }
        .sortedWith(compareBy({ it.second.start }, { it.second.end }, { it.first.id }))

    /** The part of a timed event (layer 2) that falls on [day]; all-day events reserve nothing. */
    fun eventBlock(event: EventSpec, day: LocalDate): MinuteBlock? {
        val epoch = day.toEpochDay()
        val start = event.startMinute ?: return null
        if (epoch !in event.startEpochDay..event.endEpochDay) return null
        val from = if (epoch == event.startEpochDay) start.coerceIn(0, DAY_END) else 0
        val until = when {
            epoch != event.endEpochDay -> DAY_END
            event.endMinute != null && (event.endEpochDay != event.startEpochDay || event.endMinute > start) -> event.endMinute
            event.endEpochDay == event.startEpochDay -> minOf(start + DEFAULT_EVENT_MINUTES, DAY_END)
            else -> return null
        }.coerceIn(0, DAY_END)
        return MinuteBlock(from, until).takeIf { it.start < it.end }
    }

    /**
     * Layer 3: places the routines of one date around the hard blocks (fixed, events, urgent). Pinned routines go
     * first at their locked start; the rest follow priority, then part of the day, then title and id, and take the
     * first gap of their length inside their part, falling back to the whole 05:00–23:00 day. Every flexible block
     * keeps [bufferMinutes] of transition from its neighbours. The result is deterministic for the same input.
     */
    fun placeRoutines(
        dayOfWeek: Int,
        hard: List<MinuteBlock>,
        routines: List<RoutineSpec>,
        bufferMinutes: Int,
        adjustments: DayAdjustments = DayAdjustments(),
        deferLow: Boolean = false,
    ): RoutineDay {
        val buffer = bufferMinutes.coerceIn(BUFFER_RANGE)
        val today = routines.filter {
            it.active && (it.runsOn(dayOfWeek) || it.id in adjustments.extraRoutines) && it.id !in adjustments.skippedRoutines
        }
        val deferred = when {
            adjustments.light -> today.filter { !it.critical && it.id !in adjustments.doneRoutines }
            deferLow -> today.filter { it.priority <= RoutineSpec.PRIORITY_LOW && it.fixedStartMinute == null && it.id !in adjustments.doneRoutines && it.id !in adjustments.startedRoutines }
            else -> emptyList()
        }
        val ordered = (today - deferred.toSet()).sortedWith(
            compareByDescending<RoutineSpec> { it.fixedStartMinute != null }
                .thenByDescending { it.id in adjustments.raisedRoutines }
                .thenByDescending { it.priority }
                .thenBy { it.part.ordinal }
                .thenBy { it.fixedStartMinute ?: 0 }
                .thenBy { it.title }
                .thenBy { it.id },
        )
        val occupied = hard.filter { it.start < it.end }.toMutableList()
        val placed = mutableListOf<PlacedRoutine>()
        val unplaced = mutableListOf<RoutineSpec>()
        for (routine in ordered) {
            val duration = routine.durationMinutes.coerceIn(RoutineSpec.DURATION_RANGE)
            val shifted = adjustments.routineNotBefore[routine.id] ?: 0
            val pinned = routine.fixedStartMinute
            // Naikkan jadwal (v2.0.2): a raised routine takes exactly the start the user confirmed, even when it runs
            // past the free slot (the timeline then shows `Melebihi slot`); fixed blocks and events never move.
            val raised = adjustments.raisedRoutines[routine.id]?.takeIf { pinned == null }?.coerceIn(0, DAY_END)
                ?.let { start -> MinuteBlock(start, start + duration).takeIf { it.end <= DAY_END } }
            val block = raised ?: if (pinned != null) {
                val desired = maxOf(pinned, shifted)
                val exact = MinuteBlock(desired, desired + duration)
                if (exact.end <= DAY_END && fits(exact, occupied, buffer)) exact
                else fitBlock(desired, DAY_END, duration, occupied, buffer)
            } else {
                val done = routine.id in adjustments.doneRoutines
                val notBefore = maxOf(shifted, if (done) 0 else adjustments.earliestMinute ?: 0)
                fitBlock(maxOf(routine.part.startMinute, notBefore), routine.part.endMinute, duration, occupied, buffer)
                    ?: fitBlock(maxOf(DayPart.MORNING.startMinute, notBefore), DayPart.NIGHT.endMinute, duration, occupied, buffer)
            }
            if (block == null) {
                unplaced += routine
            } else {
                occupied += block
                placed += PlacedRoutine(routine, block, pinned != null, pinned != null && block.start != pinned, raised != null)
            }
        }
        return RoutineDay(placed.sortedWith(compareBy({ it.block.start }, { it.routine.id })), unplaced, deferred)
    }

    /** Layers 1–3 of [day]. The same call feeds the Hari Ini timeline and the task layer, so both always agree. */
    fun dayLayers(
        day: LocalDate,
        rules: List<ScheduleRule>,
        events: List<EventSpec>,
        routines: List<RoutineSpec>,
        bufferMinutes: Int,
        adjustments: DayAdjustments = DayAdjustments(),
        deferLow: Boolean = false,
    ): DayLayers {
        val fixed = fixedBlocks(rules, day.dayOfWeek.value)
        val timed = events.mapNotNull { event -> eventBlock(event, day)?.let { event to it } }
            .sortedWith(compareBy({ it.second.start }, { it.first.id }))
        val allDay = events.filter { it.startMinute == null && day.toEpochDay() in it.startEpochDay..it.endEpochDay }
            .sortedBy { it.id }
        val hard = fixed.map { it.second } + timed.map { it.second } + listOfNotNull(adjustments.urgent)
        return DayLayers(day, fixed, timed, allDay, adjustments.urgent,
            placeRoutines(day.dayOfWeek.value, hard, routines, bufferMinutes, adjustments, deferLow))
    }

    /**
     * Blocks that focus work (layer 4) must avoid from [now] over the scheduler horizon: timed events, urgent blocks
     * and placed routines. Fixed blocks reach the scheduler as rules and are padded in [planTasks].
     */
    fun reservedBlocks(
        now: Long,
        zone: ZoneId,
        rules: List<ScheduleRule>,
        events: List<EventSpec>,
        routines: List<RoutineSpec>,
        bufferMinutes: Int,
        adjustments: Map<Long, DayAdjustments>,
        deferLow: Boolean = false,
    ): List<TimeBlock> {
        val first = java.time.Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        return (-1L..HORIZON_DAYS).flatMap { offset ->
            val day = first.plusDays(offset)
            val layers = dayLayers(day, rules, events, routines, bufferMinutes, adjustments[day.toEpochDay()] ?: DayAdjustments(), deferLow)
            (layers.events.map { it.second } + listOfNotNull(layers.urgent) + layers.routines.placed.map { it.block })
                .mapNotNull { Scheduler.localBlock(day, zone, it.start, it.end) }
        }
    }

    /**
     * Mode Hari Ringan for tasks: work whose deadline is after the end of tomorrow waits until tomorrow, so today
     * keeps only urgent work. Explicit Geser targets of today win when they are later.
     */
    fun taskNotBefore(
        tasks: List<SchedulingTask>,
        today: LocalDate,
        zone: ZoneId,
        adjustments: DayAdjustments,
    ): Map<String, Long> {
        val tomorrow = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val afterTomorrow = today.plusDays(2).atStartOfDay(zone).toInstant().toEpochMilli()
        val light = if (adjustments.light) tasks.filter { it.deadlineAt > afterTomorrow }.associate { it.id to tomorrow } else emptyMap()
        return (light.keys + adjustments.taskNotBefore.keys).associateWith { id ->
            maxOf(light[id] ?: Long.MIN_VALUE, adjustments.taskNotBefore[id] ?: Long.MIN_VALUE)
        }
    }

    /**
     * Layer 4: the weighted scheduler fills what is left. Fixed blocks and [layerBlocks] are padded by the transition
     * buffer; tasks with a not-before instant are planned after the free ones, in ascending order, so their
     * sessions never take a slot before the instant the user chose. With no buffer, layers or Geser targets this is
     * exactly [Scheduler.plan].
     */
    fun planTasks(
        tasks: List<SchedulingTask>,
        rules: List<ScheduleRule>,
        zone: ZoneId,
        activeStartMinute: Int,
        activeEndMinute: Int,
        now: Long,
        busyUntilAt: Long? = null,
        reserved: List<TimeBlock> = emptyList(),
        preset: FocusPreset = FocusPreset.DEFAULT,
        layerBlocks: List<TimeBlock> = emptyList(),
        bufferMinutes: Int = 0,
        notBefore: Map<String, Long> = emptyMap(),
    ): SchedulePlan {
        val bufferMs = bufferMinutes.coerceIn(BUFFER_RANGE) * Scheduler.MINUTE_MS
        val first = java.time.Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        val fixed = if (bufferMs == 0L) emptyList() else (-1L..HORIZON_DAYS).flatMap { offset ->
            Scheduler.fixedBlocksForDay(rules, first.plusDays(offset), zone).map { it.second }
        }
        val padded = (fixed + layerBlocks).map { TimeBlock(it.startAt - bufferMs, it.endAt + bufferMs) }
        val groups = tasks.groupBy { task -> notBefore[task.id]?.takeIf { it > now } }
        val sessions = mutableListOf<PlannedWork>()
        val risks = mutableListOf<DeadlineRisk>()
        for (start in groups.keys.sortedWith(nullsFirst(naturalOrder()))) {
            val taken = sessions.map { TimeBlock(it.startAt, it.endAt + preset.breakMs) }
            val plan = Scheduler.plan(
                groups.getValue(start), rules, zone, activeStartMinute, activeEndMinute, now,
                busyUntilAt = listOfNotNull(busyUntilAt, start).maxOrNull(),
                reserved = reserved + padded + taken, preset = preset,
            )
            sessions += plan.sessions
            risks += plan.risks
        }
        return SchedulePlan(sessions.sortedWith(compareBy({ it.startAt }, { it.taskId })), risks)
    }

    private fun fits(block: MinuteBlock, occupied: List<MinuteBlock>, buffer: Int) =
        occupied.none { MinuteBlock(it.start - buffer, it.end + buffer).overlaps(block) }

    /** The earliest start in [from, until) where [duration] fits with [buffer] around every occupied block. */
    internal fun firstFit(from: Int, until: Int, duration: Int, occupied: List<MinuteBlock>, buffer: Int): Int? {
        var cursor = from
        for (block in occupied.sortedBy { it.start }) {
            val start = block.start - buffer
            val end = block.end + buffer
            if (cursor + duration <= start) break
            if (cursor < end) cursor = end
        }
        return cursor.takeIf { it + duration <= minOf(until, DAY_END) && it >= 0 }
    }

    private fun fitBlock(from: Int, until: Int, duration: Int, occupied: List<MinuteBlock>, buffer: Int): MinuteBlock? =
        firstFit(from, until, duration, occupied, buffer)?.let { MinuteBlock(it, it + duration) }
}
