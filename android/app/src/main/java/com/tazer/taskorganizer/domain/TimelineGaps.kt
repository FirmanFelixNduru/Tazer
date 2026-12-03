package com.tazer.taskorganizer.domain

import java.time.LocalDate

/** How the Hari Ini timeline shows the space between two blocks (v2.0.1). */
enum class GapKind {
    /** The next block starts before the previous one ends. */
    OVERLAP,
    /** A short, calm `Jeda N mnt` line: the transition buffer plus less than [TimelineGaps.FREE_MIN_MINUTES]. */
    BUFFER,
    /** Real free time: a dashed `Waktu luang` card; `↑ Naikkan jadwal?` whenever a flexible block can fill it. */
    FREE,
}

/** A flexible block (routine or focus work) of the selected date, in local minutes of that date. */
data class FlexibleBlock(val id: String, val routine: Boolean, val startMinute: Int, val durationMinutes: Int = 0)

/**
 * Naikkan jadwal: routines take their new start minute and focus work gets a not-before at [newStart] (minutes of
 * the date). v2.0.2 fills one free slot with the one block the user picked.
 */
data class RaisePlan(val newStart: Int, val routines: Map<String, Int>, val tasks: Map<String, Int>)

/**
 * One free slot of the Hari Ini timeline (v2.0.2): the gap [gapStart, gapEnd) between two blocks and the [target]
 * start a raised block takes (`gapStart + buffer`, never before now on today). [usable] is what is left for it.
 */
data class FreeSlot(val gapStart: Int, val gapEnd: Int, val target: Int) {
    val usable get() = gapEnd - target
}

/** Classification of timeline gaps and the Naikkan jadwal / Kembalikan plan (docs/SCHEDULER_SPEC.md#naikkan-jadwal-dua-langkah-v202). */
object TimelineGaps {
    /** Free time shorter than this stays a plain `Jeda` line, so scheduler alignment never reads as free time. */
    const val FREE_MIN_MINUTES = 10

    /** Kembalikan marker in [DayAdjustments.raisedTasks]: the task had no not-before before the raise. */
    const val NO_PREVIOUS_HOLD = Long.MIN_VALUE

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
     * The earliest start Naikkan jadwal may use on [day] (v2.0.3): 0 on a later date, the current minute
     * [nowMinute] (floored, never rounded up) today, and null on a past date where every gap is over.
     */
    fun earliestMinute(day: LocalDate, today: LocalDate, nowMinute: Int): Int? = when {
        day < today -> null
        day == today -> nowMinute.coerceIn(0, 1440)
        else -> 0
    }

    /**
     * The slot a raise would fill in the gap [gapStart, gapEnd): it starts at `gapStart + buffer`, or at
     * [earliestMinute] (now on today) when that is later, so a raise inside a running gap starts now. Null when
     * nothing usable is left (`usable <= 0`): on today that is exactly when now has reached [gapEnd].
     */
    fun slot(gapStart: Int, gapEnd: Int, bufferMinutes: Int, earliestMinute: Int = 0): FreeSlot? {
        val target = maxOf(gapStart + bufferMinutes.coerceAtLeast(0), earliestMinute)
        return FreeSlot(gapStart, gapEnd, target).takeIf { it.usable > 0 }
    }

    /**
     * Everything Naikkan jadwal can offer for [slot]: the flexible blocks of the date that start after the gap,
     * whatever block (Jadwal Tetap, Acara, Rutinitas or Tugas) comes right after it. One entry per routine or task,
     * in timeline order. A free slot shows `↑ Naikkan jadwal?` exactly when this is not empty.
     */
    fun candidates(slot: FreeSlot, blocks: List<FlexibleBlock>): List<FlexibleBlock> = blocks
        .filter { it.startMinute >= slot.gapEnd }
        .sortedWith(compareBy({ it.startMinute }, { !it.routine }, { it.id }))
        .distinctBy { it.routine to it.id }

    /**
     * `↑ Naikkan jadwal?` for the gap [gapStart, gapEnd) (v2.0.3): the slot and its candidates, or null when the
     * button is hidden. [earliestMinute] comes from [earliestMinute]: null on a past date; on today the button
     * stays while now is inside the gap, however little is left, and goes once now reaches [gapEnd].
     */
    fun offer(
        gapStart: Int, gapEnd: Int, bufferMinutes: Int, earliestMinute: Int?, blocks: List<FlexibleBlock>,
    ): Pair<FreeSlot, List<FlexibleBlock>>? {
        if (earliestMinute == null) return null
        val slot = slot(gapStart, gapEnd, bufferMinutes, earliestMinute) ?: return null
        return candidates(slot, blocks).takeIf { it.isNotEmpty() }?.let { slot to it }
    }

    /**
     * Free time left in a running gap (v2.0.3): `gapEnd - max(gapStart + buffer, now)` while [nowMinute] is inside
     * [gapStart, gapEnd), for `Sisa X mnt` on the card; null before the gap starts, after it ends, or off today.
     */
    fun remaining(gapStart: Int, gapEnd: Int, bufferMinutes: Int, nowMinute: Int?): Int? =
        if (nowMinute == null || nowMinute < gapStart || nowMinute >= gapEnd) null
        else (gapEnd - maxOf(gapStart + bufferMinutes.coerceAtLeast(0), nowMinute)).coerceAtLeast(0)

    /** Minutes by which [durationMinutes] overflows [slot]; 0 means `✓ Muat`. */
    fun overBy(slot: FreeSlot, durationMinutes: Int) = (durationMinutes - slot.usable).coerceAtLeast(0)

    /** The badge of a candidate row: `✓ Muat` or `⚠ Lebih +X mnt`. */
    fun fitLabel(slot: FreeSlot, durationMinutes: Int) = overBy(slot, durationMinutes).let { if (it == 0) "✓ Muat" else "⚠ Lebih +$it mnt" }

    /** Naikkan jadwal for one picked [block]: it starts at the slot target, even when it overflows the slot. */
    fun place(slot: FreeSlot, block: FlexibleBlock): RaisePlan = RaisePlan(
        slot.target,
        if (block.routine) mapOf(block.id to slot.target) else emptyMap(),
        if (block.routine) emptyMap() else mapOf(block.id to slot.target),
    )

    /**
     * Applies [plan] to one date: routines take their raised start; a task gets the earlier not-before instant
     * ([dayStartMs] + minute) and keeps its previous one (or [NO_PREVIOUS_HOLD]) for Kembalikan. A task already held
     * at or before that instant is left alone. Fixed schedules and events are never part of a plan.
     */
    fun apply(day: DayAdjustments, plan: RaisePlan, dayStartMs: Long): DayAdjustments {
        val tasks = plan.tasks.mapNotNull { (id, minute) ->
            val held = day.taskNotBefore[id]
            val at = dayStartMs + minute * Scheduler.MINUTE_MS
            if (held == null || held > at) Triple(id, held ?: NO_PREVIOUS_HOLD, at) else null
        }
        return day.copy(
            raisedRoutines = day.raisedRoutines + plan.routines,
            taskNotBefore = day.taskNotBefore + tasks.associate { (id, _, at) -> id to at },
            raisedTasks = day.raisedTasks + tasks.associate { (id, held, _) -> id to (day.raisedTasks[id] ?: held) },
        )
    }

    /** Kembalikan: the given routines and tasks go back to where the planner put them before the raise. */
    fun restore(day: DayAdjustments, routineIds: Set<String>, taskIds: Set<String>): DayAdjustments {
        val back = day.raisedTasks.filterKeys { it in taskIds }
        return day.copy(
            raisedRoutines = day.raisedRoutines - routineIds,
            taskNotBefore = day.taskNotBefore - back.filterValues { it == NO_PREVIOUS_HOLD }.keys +
                back.filterValues { it != NO_PREVIOUS_HOLD },
            raisedTasks = day.raisedTasks - taskIds,
        )
    }

    /** `1 j 55 m`, `45 m`. */
    fun format(minutes: Int) = if (minutes >= 60) "${minutes / 60} j ${minutes % 60} m" else "$minutes m"
}
