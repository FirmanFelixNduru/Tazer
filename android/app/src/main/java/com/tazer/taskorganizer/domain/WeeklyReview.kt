package com.tazer.taskorganizer.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

/** One finished focus session reduced to what the review needs. */
internal data class ReviewSession(val taskId: String, val startedAt: Long, val actualWorkMs: Long)

/** Estimate deviation of one category (or all, when [category] is empty): actual work divided by the estimate. */
internal data class CalibrationSuggestion(val category: String, val samples: Int, val factor: Double) {
    /** Average deviation as a signed percentage: +20 means the work took 20% longer than estimated. */
    val deviationPercent: Int get() = ((factor - 1) * 100).roundToInt()
}

internal data class WeeklyReview(
    val focusMs: Long,
    val targetMs: Long,
    val completedTasks: Int,
    val completedRoutines: Int,
    /** Null until at least one finished session exists in the window. */
    val bestPart: DayPart?,
    val deviationByCategory: List<CalibrationSuggestion>,
    val overall: CalibrationSuggestion?,
) {
    val progressPercent: Int get() = if (targetMs <= 0) 0 else (focusMs * 100 / targetMs).toInt().coerceIn(0, 100)
}

/** Refleksi Mingguan (v2.1.0): the last seven civil dates ending at [weekEnd]; pure over its inputs. */
internal object WeeklyReviews {
    const val DEFAULT_TARGET_MINUTES = 600
    private const val MIN_SAMPLES = 3

    fun build(
        tasks: List<StatisticsTask>,
        sessions: List<ReviewSession>,
        routineDoneByDay: Map<Long, Int>,
        weekEnd: LocalDate,
        zone: ZoneId,
        targetMinutes: Int = DEFAULT_TARGET_MINUTES,
    ): WeeklyReview {
        val weekStart = weekEnd.minusDays(6)
        fun inWindow(at: Long) = Instant.ofEpochMilli(at).atZone(zone).toLocalDate() in weekStart..weekEnd
        val windowed = sessions.filter { it.actualWorkMs > 0 && inWindow(it.startedAt) }
        val byPart = DayPart.entries.associateWith { part ->
            windowed.filter { partOf(it.startedAt, zone) == part }.sumOf { it.actualWorkMs }
        }
        val best = byPart.entries.filter { it.value > 0 }.maxWithOrNull(compareBy({ it.value }, { -it.key.ordinal }))?.key
        val actualByTask = sessions.filter { it.actualWorkMs > 0 }.groupBy { it.taskId }.mapValues { (_, list) -> list.sumOf { it.actualWorkMs } }
        val finished = tasks.filter { task -> task.completedAt?.let(::inWindow) == true }
        val samples = finished.mapNotNull { task ->
            val actual = actualByTask[task.id] ?: return@mapNotNull null
            val estimate = task.initialEstimatedMinutes.takeIf { it in 1..10_080 } ?: return@mapNotNull null
            task.course.trim() to actual / (estimate * 60_000.0)
        }
        fun suggestion(category: String, ratios: List<Double>) =
            CalibrationSuggestion(category, ratios.size, mean(ratios).coerceIn(0.75, 1.8))
        val byCategory = samples.groupBy({ it.first }, { it.second })
            .filterValues { it.size >= MIN_SAMPLES }
            .map { (category, ratios) -> suggestion(category, ratios) }
            .sortedWith(compareByDescending<CalibrationSuggestion> { it.samples }.thenBy { it.category })
        val overall = samples.takeIf { it.size >= MIN_SAMPLES }?.let { suggestion("", it.map { pair -> pair.second }) }
        val routines = (0L..6L).sumOf { routineDoneByDay[weekStart.plusDays(it).toEpochDay()] ?: 0 }
        return WeeklyReview(
            windowed.sumOf { it.actualWorkMs }, targetMinutes * 60_000L, finished.size, routines, best, byCategory, overall,
        )
    }

    fun partOf(at: Long, zone: ZoneId): DayPart {
        val local = Instant.ofEpochMilli(at).atZone(zone)
        val minute = local.hour * 60 + local.minute
        return DayPart.entries.firstOrNull { minute >= it.startMinute && minute < it.endMinute }
            ?: DayPart.NIGHT
    }

    /** The factor the Auto-Planner multiplies remaining estimates with; the identity for no suggestion. */
    fun plannerFactor(suggestion: CalibrationSuggestion?): Double = suggestion?.factor?.coerceIn(0.75, 1.8) ?: 1.0

    private fun mean(values: List<Double>) = values.sum() / values.size
}
