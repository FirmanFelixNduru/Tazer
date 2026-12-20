package com.tazer.taskorganizer.domain

/**
 * Preset Hari (v2.1.0): a quick profile that adjusts the Auto-Planner for one date, or for every date without its
 * own choice. Nothing is deleted; the numbers below are derived from the user's own manual settings each time.
 */
enum class DayMode(val label: String, val hint: String) {
    WORKDAY("Hari Kerja / Kuliah", "Seimbang, mengikuti jam aktif dan jeda Anda."),
    WEEKEND("Akhir Pekan / Santai", "Mulai lebih siang, jeda lebih lega, fokus 25/5."),
    DEADLINE("Mode Kejar Deadline", "Jam aktif diperluas, jeda rapat, rutinitas prioritas rendah ditunda."),
    CUSTOM("Kustom", "Mengikuti setelan manual Anda.");

    companion object {
        val DEFAULT = WORKDAY
        fun fromName(value: String?) = entries.firstOrNull { it.name == value }
    }
}

/** What a [DayMode] resolves to for the planner. */
data class DayModeParams(
    val activeStartMinute: Int,
    val activeEndMinute: Int,
    val bufferMinutes: Int,
    /** Null keeps the user's own focus preset. */
    val preset: FocusPreset?,
    /** Routines of the lowest priority are deferred out of the day. */
    val deferLowRoutines: Boolean,
)

object DayModes {
    private const val LATEST_END = 23 * 60 + 30
    private const val EARLIEST_START = 5 * 60
    private const val MIN_WINDOW = 120

    fun resolve(mode: DayMode, userStart: Int, userEnd: Int, userBuffer: Int): DayModeParams {
        val buffer = userBuffer.coerceIn(DailyPlanner.BUFFER_RANGE)
        return when (mode) {
            DayMode.WORKDAY, DayMode.CUSTOM -> DayModeParams(userStart, userEnd, buffer, null, false)
            DayMode.WEEKEND -> {
                val start = (userStart + 120).coerceAtMost(11 * 60).coerceAtMost(userEnd - MIN_WINDOW).coerceAtLeast(userStart)
                DayModeParams(
                    start, userEnd, (buffer + 10).coerceAtLeast(15).coerceAtMost(DailyPlanner.BUFFER_RANGE.last),
                    FocusPreset(FocusPresetMode.POMODORO), false,
                )
            }
            DayMode.DEADLINE -> DayModeParams(
                (userStart - 60).coerceAtLeast(EARLIEST_START).coerceAtMost(userStart),
                (userEnd + 120).coerceAtMost(LATEST_END).coerceAtLeast(userEnd),
                minOf(buffer, 5), null, true,
            )
        }
    }

    /** The mode in effect for a date: its own choice, else the default. */
    fun effective(own: DayMode?, default: DayMode?): DayMode = own ?: default ?: DayMode.DEFAULT
}
