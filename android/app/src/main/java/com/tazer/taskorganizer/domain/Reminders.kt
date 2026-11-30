package com.tazer.taskorganizer.domain

/**
 * Reminder sounds. Android 8.0+ locks a channel's sound once it exists, so every sound has its own channel and
 * a reminder is posted to the channel of the sound the user picked.
 */
enum class ReminderSound(val label: String, val channelId: String, val silent: Boolean = false) {
    DEFAULT("Default Sistem", "tazer_reminder_default"),
    CHIME("Chime Lembut", "tazer_reminder_chime"),
    BELL("Bell Klasik", "tazer_reminder_bell"),
    PULSE("Pulse Modern", "tazer_reminder_pulse"),
    MARIMBA("Marimba Ceria", "tazer_reminder_marimba"),
    SILENT("Hening / Getar Saja", "tazer_reminder_silent", silent = true);

    companion object {
        fun fromName(value: String?) = entries.firstOrNull { it.name == value } ?: DEFAULT
        fun fromChannel(channelId: String) = entries.firstOrNull { it.channelId == channelId }
    }
}

data class ReminderSettings(
    val enabled: Boolean = false,
    /** First reminder this many minutes before the start. */
    val leadMinutes: Int = 10,
    /** Then again every this many minutes until the start, a dismissal, or Selesai. */
    val intervalMinutes: Int = 5,
    val sound: ReminderSound = ReminderSound.DEFAULT,
)

/** Something upcoming on the four-layer timeline that can be reminded about. */
data class ReminderTarget(val id: String, val title: String, val kind: String, val startAt: Long)

object ReminderSchedule {
    val INTERVAL_PRESETS = listOf(5, 10, 15, 20, 30, 60)
    val LEAD_PRESETS = listOf(5, 10, 15, 30)
    val CUSTOM_RANGE = 1..180
    private const val MINUTE_MS = 60_000L

    /** Parses a custom minute value; anything outside 1–180 is rejected. */
    fun parseMinutes(text: String): Int? = text.trim().toIntOrNull()?.takeIf { it in CUSTOM_RANGE }

    /** Fire times for one start: start − lead, then every interval, strictly before the start. */
    fun fireTimes(startAt: Long, leadMinutes: Int, intervalMinutes: Int): List<Long> {
        val lead = leadMinutes.coerceIn(CUSTOM_RANGE) * MINUTE_MS
        val step = intervalMinutes.coerceIn(CUSTOM_RANGE) * MINUTE_MS
        return generateSequence(startAt - lead) { it + step }.takeWhile { it < startAt }.toList()
    }

    /** The earliest fire time after [now] for targets that are not dismissed, or null when nothing is left. */
    fun nextFire(targets: List<ReminderTarget>, settings: ReminderSettings, now: Long, dismissed: Set<String>): Long? {
        if (!settings.enabled) return null
        return targets.asSequence().filter { it.id !in dismissed && it.startAt > now }
            .mapNotNull { target -> fireTimes(target.startAt, settings.leadMinutes, settings.intervalMinutes).firstOrNull { it > now } }
            .minOrNull()
    }

    /** Targets with a fire time in (from, until]; a late or batched alarm still delivers each target once. */
    fun due(
        targets: List<ReminderTarget>, settings: ReminderSettings, from: Long, until: Long, dismissed: Set<String>,
    ): List<ReminderTarget> {
        if (!settings.enabled || until <= from) return emptyList()
        return targets.filter { target ->
            target.id !in dismissed && target.startAt > until - MINUTE_MS &&
                fireTimes(target.startAt, settings.leadMinutes, settings.intervalMinutes).any { it in (from + 1)..until }
        }.sortedWith(compareBy({ it.startAt }, { it.id }))
    }
}
