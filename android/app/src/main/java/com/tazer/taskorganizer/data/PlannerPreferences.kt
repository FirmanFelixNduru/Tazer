package com.tazer.taskorganizer.data

import android.content.Context
import android.content.SharedPreferences
import com.tazer.taskorganizer.domain.DailyPlanner
import com.tazer.taskorganizer.domain.DayAdjustments
import com.tazer.taskorganizer.domain.MinuteBlock
import com.tazer.taskorganizer.domain.ReminderSettings
import com.tazer.taskorganizer.domain.ReminderSchedule
import com.tazer.taskorganizer.domain.ReminderSound
import org.json.JSONArray
import org.json.JSONObject

/** Quick profile for new users; it only seeds the suggested categories. */
enum class UserKind(val label: String, val categories: List<String>) {
    STUDENT("Mahasiswa", listOf("Kuliah", "Organisasi", "Pribadi", "Olahraga", "Keluarga")),
    WORKER("Pekerja", listOf("Kerja", "Rapat", "Pribadi", "Olahraga", "Keluarga")),
    GENERAL("Umum", listOf("Pribadi", "Rumah", "Olahraga", "Keluarga", "Belajar"));

    companion object {
        fun fromName(value: String?) = entries.firstOrNull { it.name == value }
    }
}

/** Planner choices of one owner, read as one snapshot by the UI. */
data class PlannerSnapshot(
    val bufferMinutes: Int = DailyPlanner.DEFAULT_BUFFER_MINUTES,
    val kind: UserKind? = null,
    val categories: List<String> = emptyList(),
    val days: Map<Long, DayAdjustments> = emptyMap(),
) {
    fun day(epochDay: Long) = days[epochDay] ?: DayAdjustments()
}

/**
 * Device-local planner state (docs/DATA_AND_API_CONTRACT.md#preferensi-lokal-v200): the transition buffer, quick
 * profile, custom categories and per-date Atur Ulang adjustments per owner, plus device-wide reminder settings.
 * Missing keys after an upgrade from 1.9.1 fall back to the defaults.
 */
class PlannerPreferences(context: Context) {
    private val preferences: SharedPreferences =
        context.applicationContext.getSharedPreferences("tazer_planner", Context.MODE_PRIVATE)

    fun snapshot(uid: String, today: Long): PlannerSnapshot = PlannerSnapshot(
        bufferMinutes(uid), UserKind.fromName(preferences.getString("kind_$uid", null)), categories(uid),
        (today - 1..today + 8).associateWith { day(uid, it) }.filterValues { !it.isEmpty },
    )

    fun bufferMinutes(uid: String): Int =
        preferences.getInt("buffer_$uid", DailyPlanner.DEFAULT_BUFFER_MINUTES).coerceIn(DailyPlanner.BUFFER_RANGE)

    fun saveBuffer(uid: String, minutes: Int): Boolean {
        require(minutes in DailyPlanner.BUFFER_RANGE)
        return preferences.edit().putInt("buffer_$uid", minutes).commit()
    }

    fun saveKind(uid: String, kind: UserKind): Boolean = preferences.edit().putString("kind_$uid", kind.name).commit()

    fun categories(uid: String): List<String> = runCatching {
        val array = JSONArray(preferences.getString("categories_$uid", "[]"))
        List(array.length()) { array.getString(it) }
    }.getOrDefault(emptyList())

    fun saveCategories(uid: String, categories: List<String>): Boolean {
        val clean = categories.map(String::trim).filter { it.isNotEmpty() && it.length <= 60 }.distinct()
        return preferences.edit().putString("categories_$uid", JSONArray(clean).toString()).commit()
    }

    fun day(uid: String, epochDay: Long): DayAdjustments =
        preferences.getString("day_${uid}_$epochDay", null)?.let { runCatching { decodeDay(JSONObject(it)) }.getOrNull() }
            ?: DayAdjustments()

    /** Saves the adjustments of one date and drops dates older than yesterday. */
    fun saveDay(uid: String, epochDay: Long, adjustments: DayAdjustments): Boolean {
        val editor = preferences.edit()
        val prefix = "day_${uid}_"
        for (key in preferences.all.keys) {
            val day = key.removePrefix(prefix).takeIf { key.startsWith(prefix) }?.toLongOrNull() ?: continue
            if (day < epochDay - 1) editor.remove(key)
        }
        if (adjustments.isEmpty) editor.remove(prefix + epochDay) else editor.putString(prefix + epochDay, encodeDay(adjustments).toString())
        return editor.commit()
    }

    /** Lanjut Tanpa Akun: the device keeps reopening the local workspace until the user signs out of it. */
    fun localMode(): Boolean = preferences.getBoolean("local_mode", false)

    fun saveLocalMode(enabled: Boolean) = preferences.edit().putBoolean("local_mode", enabled).commit()

    fun reminders(): ReminderSettings = ReminderSettings(
        preferences.getBoolean("reminder_enabled", false),
        preferences.getInt("reminder_lead", 10).coerceIn(ReminderSchedule.CUSTOM_RANGE),
        // 0 is Never (v2.0.2); v2.0.1 values stay 1–180.
        preferences.getInt("reminder_interval", 5).let { if (it == ReminderSchedule.NEVER) it else it.coerceIn(ReminderSchedule.CUSTOM_RANGE) },
        ReminderSound.fromName(preferences.getString("reminder_sound", null)),
    )

    fun saveReminders(settings: ReminderSettings): Boolean {
        require(settings.leadMinutes in ReminderSchedule.CUSTOM_RANGE &&
            (settings.intervalMinutes == ReminderSchedule.NEVER || settings.intervalMinutes in ReminderSchedule.CUSTOM_RANGE))
        return preferences.edit()
            .putBoolean("reminder_enabled", settings.enabled)
            .putInt("reminder_lead", settings.leadMinutes)
            .putInt("reminder_interval", settings.intervalMinutes)
            .putString("reminder_sound", settings.sound.name)
            .commit()
    }

    fun dismissedReminders(): Set<String> = preferences.getStringSet("reminder_dismissed", emptySet()).orEmpty().toSet()

    fun saveDismissedReminders(ids: Set<String>) = preferences.edit().putStringSet("reminder_dismissed", ids).commit()

    fun reminderHandledAt(): Long = preferences.getLong("reminder_handled_at", 0L)

    fun saveReminderHandledAt(at: Long) = preferences.edit().putLong("reminder_handled_at", at).commit()

    internal companion object {
        fun encodeDay(day: DayAdjustments): JSONObject = JSONObject().apply {
            day.urgent?.let { put("urgent", JSONArray(listOf(it.start, it.end))) }
            put("light", day.light)
            day.earliestMinute?.let { put("earliest", it) }
            put("skipped", JSONArray(day.skippedRoutines.sorted()))
            put("extra", JSONArray(day.extraRoutines.sorted()))
            put("done", JSONArray(day.doneRoutines.sorted()))
            put("routineNotBefore", JSONObject(day.routineNotBefore.toSortedMap() as Map<*, *>))
            put("taskNotBefore", JSONObject(day.taskNotBefore.toSortedMap() as Map<*, *>))
            put("raisedRoutines", JSONObject(day.raisedRoutines.toSortedMap() as Map<*, *>))
            put("raisedTasks", JSONObject(day.raisedTasks.toSortedMap() as Map<*, *>))
            put("started", JSONArray(day.startedRoutines.sorted()))
        }

        fun decodeDay(json: JSONObject): DayAdjustments {
            fun strings(name: String) = json.optJSONArray(name)?.let { array -> List(array.length()) { array.getString(it) }.toSet() }.orEmpty()
            fun <T> map(name: String, read: (JSONObject, String) -> T) = json.optJSONObject(name)?.let { obj ->
                obj.keys().asSequence().associateWith { read(obj, it) }
            }.orEmpty()
            val urgent = json.optJSONArray("urgent")?.takeIf { it.length() == 2 }?.let { MinuteBlock(it.getInt(0), it.getInt(1)) }
            return DayAdjustments(
                urgent = urgent?.takeIf { it.start in 0..<it.end && it.end <= 1440 },
                light = json.optBoolean("light", false),
                earliestMinute = if (json.has("earliest")) json.getInt("earliest").coerceIn(0, 1440) else null,
                skippedRoutines = strings("skipped"),
                extraRoutines = strings("extra"),
                routineNotBefore = map("routineNotBefore") { obj, key -> obj.getInt(key).coerceIn(0, 1440) },
                taskNotBefore = map("taskNotBefore") { obj, key -> obj.getLong(key) },
                doneRoutines = strings("done"),
                raisedRoutines = map("raisedRoutines") { obj, key -> obj.getInt(key).coerceIn(0, 1440) },
                raisedTasks = map("raisedTasks") { obj, key -> obj.getLong(key) },
                startedRoutines = strings("started"),
            )
        }
    }
}
