package com.tazer.taskorganizer.domain

import java.time.LocalDate
import java.time.YearMonth

/** Agenda types of the Kalender legend and badges (v2.0.1), in dot order. */
enum class AgendaKind(val label: String, val legend: String) {
    FIXED("Jadwal Tetap", "Tetap"), EVENT("Acara", "Acara"), ROUTINE("Rutinitas", "Rutinitas"), TASK("Tugas", "Tugas")
}

/** Kalender view mode: `Bulan` (grid with dots plus the selected date) or `Agenda` (the whole month as a list). */
enum class CalendarView(val label: String) { MONTH("Bulan"), AGENDA("Agenda") }

/** One agenda line; minutes are local minutes of [date], null for all-day items. */
data class AgendaEntry(
    val key: String, val date: LocalDate, val kind: AgendaKind, val title: String,
    val startMinute: Int?, val endMinute: Int?, val detail: String? = null,
)

/** Pure helpers of the Kalender screen (v2.0.1). */
object CalendarMonth {
    const val MAX_DOTS = 3

    /** Sunday-first grid of [month]: leading blanks, every day, then blanks to finish the last week. */
    fun cells(month: YearMonth): List<LocalDate?> {
        val lead = month.atDay(1).dayOfWeek.value % 7
        val filled = List<LocalDate?>(lead) { null } + List(month.lengthOfMonth()) { month.atDay(it + 1) }
        return filled + List((7 - filled.size % 7) % 7) { null }
    }

    /** At most three dots per cell, one per kind present, in legend order. */
    fun dots(kinds: Collection<AgendaKind>): List<AgendaKind> = kinds.distinct().sorted().take(MAX_DOTS)

    /** Chronological order: date, all-day first, then start minute, kind, title and key. */
    fun chronological(entries: Collection<AgendaEntry>): List<AgendaEntry> = entries.sortedWith(
        compareBy<AgendaEntry> { it.date }.thenBy { it.startMinute != null }.thenBy { it.startMinute ?: 0 }
            .thenBy { it.kind }.thenBy { it.title }.thenBy { it.key },
    )

    /** Every entry of [month] in order (Agenda mode). */
    fun monthAgenda(month: YearMonth, entries: Collection<AgendaEntry>): List<AgendaEntry> =
        chronological(entries.filter { YearMonth.from(it.date) == month })

    /** `08:25 – 15:40`, `09:00`, or `Seharian`. */
    fun timeLabel(entry: AgendaEntry): String {
        val start = entry.startMinute ?: return "Seharian"
        val end = entry.endMinute
        return if (end == null || end <= start) clock(start) else "${clock(start)} – ${clock(end)}"
    }

    private fun clock(minute: Int) = String.format(java.util.Locale.ROOT, "%02d:%02d", minute / 60, minute % 60)
}
