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
    /**
     * Then again every this many minutes, past the start, until Mulai Sesi, Selesai, Geser or the safety stop
     * (v2.0.2). [ReminderSchedule.NEVER] (0) reminds once at the lead time only.
     */
    val intervalMinutes: Int = 5,
    val sound: ReminderSound = ReminderSound.DEFAULT,
) {
    val never get() = intervalMinutes == ReminderSchedule.NEVER

    /** The live summary on the Notifikasi & Pengingat group header. */
    val summary get() = when {
        !enabled -> "Pengingat mati"
        never -> "Pengingat 1x (Never)"
        else -> "Ulangi tiap $intervalMinutes mnt"
    } + " · ${sound.label}"
}

/**
 * Something on the four-layer timeline that can be reminded about. [repeatUntil] is the exclusive end of the
 * repeats after [startAt]; it equals [startAt] for blocks that cannot be started (Jadwal Tetap, Acara).
 * [revision] is the focus session revision a task reminder opens with Mulai Sesi.
 */
data class ReminderTarget(
    val id: String, val title: String, val kind: String, val startAt: Long,
    val repeatUntil: Long = startAt, val revision: Long? = null,
)

object ReminderSchedule {
    /** Interval value for `Never (Sekali saja / Tidak berulang)`. */
    const val NEVER = 0
    val INTERVAL_PRESETS = listOf(5, 10, 15, 20, 30, 60)
    val LEAD_PRESETS = listOf(5, 10, 15, 30)
    val CUSTOM_RANGE = 1..180
    /** Safety stop for repeats past the start: the end of the block plus this, and never past the end of its day. */
    const val GRACE_AFTER_END_MINUTES = 120
    private const val MINUTE_MS = 60_000L

    /** Parses a custom minute value; anything outside 1–180 is rejected. */
    fun parseMinutes(text: String): Int? = text.trim().toIntOrNull()?.takeIf { it in CUSTOM_RANGE }

    /**
     * Safety stop for a startable block: [endAt] + [GRACE_AFTER_END_MINUTES], capped at [dayEndAt] (the next local
     * midnight of its start), so an old reminder never carries over to another day.
     */
    fun repeatUntil(startAt: Long, endAt: Long, dayEndAt: Long): Long =
        minOf(maxOf(endAt, startAt) + GRACE_AFTER_END_MINUTES * MINUTE_MS, dayEndAt).coerceAtLeast(startAt)

    /**
     * Fire times for one start. Never: start − lead only. Otherwise start − lead, then every interval before the
     * start, exactly at the start, and every interval after it while before [repeatUntil] (v2.0.2).
     */
    fun fireTimes(startAt: Long, leadMinutes: Int, intervalMinutes: Int, repeatUntil: Long = startAt): List<Long> {
        val first = startAt - leadMinutes.coerceIn(CUSTOM_RANGE) * MINUTE_MS
        if (intervalMinutes == NEVER) return listOf(first)
        val step = intervalMinutes.coerceIn(CUSTOM_RANGE) * MINUTE_MS
        val before = generateSequence(first) { it + step }.takeWhile { it < startAt }
        val after = generateSequence(startAt + step) { it + step }.takeWhile { it < repeatUntil }
        return (before + startAt + after).toList()
    }

    private fun ReminderTarget.fireTimes(settings: ReminderSettings) =
        fireTimes(startAt, settings.leadMinutes, settings.intervalMinutes, repeatUntil)

    /** The earliest fire time after [now] for targets that are not dismissed, or null when nothing is left. */
    fun nextFire(targets: List<ReminderTarget>, settings: ReminderSettings, now: Long, dismissed: Set<String>): Long? {
        if (!settings.enabled) return null
        return targets.asSequence().filter { it.id !in dismissed }
            .mapNotNull { target -> target.fireTimes(settings).firstOrNull { it > now } }
            .minOrNull()
    }

    /**
     * Targets with a fire time in (from, until]; a late or batched alarm still delivers each target once, but not
     * after its start (or its repeats) is more than a minute over.
     */
    fun due(
        targets: List<ReminderTarget>, settings: ReminderSettings, from: Long, until: Long, dismissed: Set<String>,
    ): List<ReminderTarget> {
        if (!settings.enabled || until <= from) return emptyList()
        return targets.filter { target ->
            val times = target.fireTimes(settings)
            target.id !in dismissed && until < maxOf(target.startAt, times.last()) + MINUTE_MS && times.any { it in (from + 1)..until }
        }.sortedWith(compareBy({ it.startAt }, { it.id }))
    }

    /** Notification text: before, at, or after the start (`Sudah lewat 5 mnt dari jam mulai (14:00)`). */
    fun message(target: ReminderTarget, now: Long, time: String): String {
        val late = (now - target.startAt) / MINUTE_MS
        return when {
            now < target.startAt -> "${target.kind} mulai $time · ${(target.startAt - now + MINUTE_MS - 1) / MINUTE_MS} menit lagi"
            late < 1 || target.repeatUntil <= target.startAt -> "Waktunya mulai: ${target.kind} $time"
            else -> "Sudah lewat $late mnt dari jam mulai ($time) · Ketuk Mulai Sesi untuk menghentikan pengingat"
        }
    }
}
