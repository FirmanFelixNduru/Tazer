package com.tazer.taskorganizer.timer

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import androidx.core.app.NotificationCompat
import com.tazer.taskorganizer.MainActivity
import com.tazer.taskorganizer.R
import com.tazer.taskorganizer.data.PlannerPreferences
import com.tazer.taskorganizer.data.TazerDatabase
import com.tazer.taskorganizer.data.WorkSessionState
import com.tazer.taskorganizer.data.toSpec
import com.tazer.taskorganizer.domain.DailyPlanner
import com.tazer.taskorganizer.domain.ReminderSchedule
import com.tazer.taskorganizer.domain.ReminderSound
import com.tazer.taskorganizer.domain.ReminderTarget
import com.tazer.taskorganizer.domain.ScheduleRule
import com.tazer.taskorganizer.domain.Scheduler
import com.tazer.taskorganizer.widget.FocusWidget
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeout

/**
 * Repeating reminders for upcoming items on the Hari Ini timeline (docs/DATA_AND_API_CONTRACT.md#pengingat-v200).
 * One alarm is armed for the next fire time; each delivery re-arms the chain. Without exact-alarm access Android
 * may batch the alarm by a few minutes, and without notification permission nothing is posted.
 */
internal object ReminderAlarms {
    const val ACTION_FIRE = "com.tazer.taskorganizer.reminder.FIRE"
    const val ACTION_DISMISS = "com.tazer.taskorganizer.reminder.DISMISS"
    const val ACTION_DONE = "com.tazer.taskorganizer.reminder.DONE"
    /** Mulai Sesi (v2.0.2): stops the repeats of one item; a routine is marked started for its date. */
    const val ACTION_START = "com.tazer.taskorganizer.reminder.START"
    /** Extra on the MainActivity intent of `Mulai Sesi`: the reminder target to stop. */
    const val EXTRA_START_TARGET = "com.tazer.taskorganizer.reminder.START_TARGET"
    const val EXTRA_TARGET = "target"
    private const val REQUEST_ALARM = 4200
    private const val NOTIFICATION_BASE = 4300
    private const val START_REQUEST_OFFSET = 20_000
    private const val HORIZON_MS = 24 * 60 * 60_000L
    private const val TAG = "TazerReminders"
    private val lock = Mutex()

    /** Raw resource for each bundled sound; the default and silent sounds have none. */
    fun soundResource(sound: ReminderSound): Int? = when (sound) {
        ReminderSound.CHIME -> R.raw.reminder_chime
        ReminderSound.BELL -> R.raw.reminder_bell
        ReminderSound.PULSE -> R.raw.reminder_pulse
        ReminderSound.MARIMBA -> R.raw.reminder_marimba
        ReminderSound.DEFAULT, ReminderSound.SILENT -> null
    }

    fun soundUri(context: Context, sound: ReminderSound): Uri? = when (sound) {
        ReminderSound.DEFAULT -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        ReminderSound.SILENT -> null
        else -> Uri.parse("android.resource://${context.packageName}/${soundResource(sound)}")
    }

    /** Creates one channel per sound, because Android 8.0+ fixes a channel's sound when it is first created. */
    fun ensureChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        manager.createNotificationChannels(ReminderSound.entries.map { sound ->
            NotificationChannel(sound.channelId, "Pengingat · ${sound.label}", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Pengingat berkala sebelum kegiatan dimulai"
                setSound(soundUri(context, sound), if (sound.silent) null else attributes)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 220, 120, 220)
            }
        })
    }

    fun canPost(context: Context): Boolean {
        val manager = context.getSystemService(NotificationManager::class.java)
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        return granted && manager.areNotificationsEnabled()
    }

    /**
     * Items of the active owner within 24 hours: fixed blocks, timed events, routines and focus sessions. Routines
     * and focus work that are not started, done or moved stay a target past their start until the safety stop
     * ([ReminderSchedule.repeatUntil]); fixed blocks and events end at their start.
     */
    suspend fun targets(context: Context, now: Long): List<ReminderTarget> {
        val runtime = FocusRuntime.get(context)
        val uid = runtime.widgetOwnerUid() ?: return emptyList()
        val repository = runtime.taskRepository
        val profile = repository.observeProfile(uid).first() ?: return emptyList()
        val zone = runCatching { ZoneId.of(profile.zoneId) }.getOrDefault(ZoneId.systemDefault())
        val database = TazerDatabase.getInstance(context)
        val dao = database.routineDao()
        val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        val snapshot = runtime.plannerPreferences.snapshot(uid, today.toEpochDay(), profile.activeStartMinute, profile.activeEndMinute)
        val rules = database.tazerDao().findFixedSchedules(uid).map { ScheduleRule(it.id, it.label, it.dayOfWeek, it.startMinute, it.endMinute) }
        val events = dao.findEvents(uid).map { it.toSpec() }
        val routines = dao.findRoutines(uid).map { it.toSpec() }
        val titles = repository.observeTasks(uid).first().associate { it.id to it.title }
        val layered = (0L..1L).flatMap { offset ->
            val day = today.plusDays(offset)
            val adjustments = snapshot.day(day.toEpochDay())
            val layers = DailyPlanner.dayLayers(day, rules, events, routines, snapshot.effectiveBuffer(day.toEpochDay()), adjustments, snapshot.paramsFor(day.toEpochDay()).deferLowRoutines)
            fun start(minute: Int) = Scheduler.localBlock(day, zone, minute, minOf(minute + 1, 1440))?.startAt
            val epoch = day.toEpochDay()
            val dayEnd = day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
            layers.fixed.mapNotNull { (rule, block) -> start(block.start)?.let { ReminderTarget("fixed-${rule.id}-$epoch", rule.label, "Jadwal Tetap", it) } } +
                layers.events.mapNotNull { (event, block) -> start(block.start)?.let { ReminderTarget("event-${event.id}-$epoch", event.title, "Acara", it) } } +
                layers.routines.placed.filter { it.routine.id !in adjustments.doneRoutines && it.routine.id !in adjustments.startedRoutines }.mapNotNull { placed ->
                    start(placed.block.start)?.let {
                        val end = Scheduler.localBlock(day, zone, placed.block.start, placed.block.end)?.endAt ?: it
                        ReminderTarget("routine-${placed.routine.id}-$epoch", placed.routine.title, "Rutinitas", it,
                            ReminderSchedule.repeatUntil(it, end, dayEnd))
                    }
                }
        }
        val sessions = repository.observeWorkSessions(uid).first().filter { it.state == WorkSessionState.PENDING }.mapNotNull { session ->
            val dayEnd = Instant.ofEpochMilli(session.plannedStartAt).atZone(zone).toLocalDate().plusDays(1)
                .atStartOfDay(zone).toInstant().toEpochMilli()
            titles[session.taskId]?.let {
                ReminderTarget("task-${session.id}", it, "Tugas", session.plannedStartAt,
                    ReminderSchedule.repeatUntil(session.plannedStartAt, session.plannedEndAt, dayEnd), session.revision)
            }
        }
        return (layered + sessions).filter { maxOf(it.startAt, it.repeatUntil) > now && it.startAt <= now + HORIZON_MS }
    }

    /** Re-arms the single reminder alarm from the saved settings. Safe to call repeatedly. */
    suspend fun reschedule(context: Context, now: Long = System.currentTimeMillis()) = lock.withLock {
        val preferences = PlannerPreferences(context)
        val settings = preferences.reminders()
        val manager = context.getSystemService(AlarmManager::class.java)
        val targets = if (settings.enabled) targets(context, now) else emptyList()
        // Forget dismissals of items that are no longer upcoming.
        val dismissed = preferences.dismissedReminders()
        val live = dismissed.filterTo(mutableSetOf()) { id -> targets.any { it.id == id } }
        if (live != dismissed) preferences.saveDismissedReminders(live)
        if (preferences.reminderHandledAt() < now - HORIZON_MS || preferences.reminderHandledAt() > now) preferences.saveReminderHandledAt(now)
        val at = ReminderSchedule.nextFire(targets, settings, now, live)
        if (at == null) {
            alarm(context, PendingIntent.FLAG_NO_CREATE)?.let { manager.cancel(it); it.cancel() }
            return@withLock null
        }
        val operation = requireNotNull(alarm(context, PendingIntent.FLAG_UPDATE_CURRENT))
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || manager.canScheduleExactAlarms()) {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, operation)
                return@withLock at
            }
        } catch (denied: SecurityException) {
            Log.i(TAG, "Exact alarm access changed during scheduling", denied)
        }
        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, operation)
        at
    }

    /** Posts every reminder that fell due since the last delivery, then re-arms the chain. */
    suspend fun deliver(context: Context, now: Long = System.currentTimeMillis()) {
        val preferences = PlannerPreferences(context)
        val settings = preferences.reminders()
        val from = preferences.reminderHandledAt().coerceAtLeast(now - HORIZON_MS)
        val due = ReminderSchedule.due(targets(context, from), settings, from, now, preferences.dismissedReminders())
        preferences.saveReminderHandledAt(now)
        if (due.isNotEmpty() && canPost(context)) {
            ensureChannels(context)
            due.forEach { post(context, it, settings.sound, now) }
        }
    }

    private fun post(context: Context, target: ReminderTarget, sound: ReminderSound, now: Long) {
        val zone = ZoneId.systemDefault()
        val time = DateTimeFormatter.ofPattern("HH:mm").format(Instant.ofEpochMilli(target.startAt).atZone(zone))
        val id = NOTIFICATION_BASE + (target.id.hashCode() and 0x3FFF)
        val open = Intent(context, MainActivity::class.java).setAction(FocusWidget.ACTION_OPEN_SCHEDULE)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val builder = NotificationCompat.Builder(context, sound.channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setContentTitle(target.title)
            .setContentText(ReminderSchedule.message(target, now, time))
            .setStyle(NotificationCompat.BigTextStyle().bigText(ReminderSchedule.message(target, now, time)))
            .setContentIntent(PendingIntent.getActivity(context, id, open, PendingIntent.FLAG_IMMUTABLE))
            .setAutoCancel(true)
            .setTimeoutAfter((maxOf(target.startAt, target.repeatUntil) - now).coerceAtLeast(5 * 60_000L))
        startIntent(context, target)?.let { start ->
            builder.addAction(0, "Mulai Sesi", PendingIntent.getActivity(context, id + START_REQUEST_OFFSET, start,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
        }
        if (target.id.startsWith("routine-")) builder.addAction(0, "Selesai", action(context, ACTION_DONE, target.id, id))
        builder.addAction(0, "Tutup", action(context, ACTION_DISMISS, target.id, id))
        try {
            context.getSystemService(NotificationManager::class.java).notify(id, builder.build())
        } catch (denied: SecurityException) {
            Log.i(TAG, "Notification permission changed before posting", denied)
        }
    }

    /**
     * `Mulai Sesi` opens Tazer: a task on its focus timer, a routine on Hari Ini. MainActivity then stops the repeats
     * with [ACTION_START]. Fixed blocks and events cannot be started and get no such action.
     */
    private fun startIntent(context: Context, target: ReminderTarget): Intent? {
        if (target.repeatUntil <= target.startAt) return null
        val intent = when {
            target.id.startsWith("task-") -> {
                val runtime = FocusRuntime.get(context)
                val uid = runtime.widgetOwnerUid() ?: return null
                runtime.widgetFocusIntent(FocusLink(uid, target.id.removePrefix("task-"), target.revision ?: return null, FocusLinkKind.REMINDER))
            }
            target.id.startsWith("routine-") -> Intent(context, MainActivity::class.java).setAction(FocusWidget.ACTION_OPEN_SCHEDULE)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            else -> return null
        }
        return intent.putExtra(EXTRA_START_TARGET, target.id)
    }

    /**
     * Stops the repeats of one item at once: Tutup and Mulai Sesi dismiss it, Selesai also marks a routine done and
     * Mulai Sesi marks a routine started for that date.
     */
    suspend fun handleAction(context: Context, action: String, targetId: String) {
        val preferences = PlannerPreferences(context)
        preferences.saveDismissedReminders(preferences.dismissedReminders() + targetId)
        context.getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_BASE + (targetId.hashCode() and 0x3FFF))
        if (action == ACTION_DONE || action == ACTION_START) {
            val parts = Regex("routine-(.+)-(-?\\d+)").matchEntire(targetId)?.groupValues
            val uid = FocusRuntime.get(context).widgetOwnerUid()
            if (parts != null && uid != null) {
                val day = parts[2].toLong()
                val current = preferences.day(uid, day)
                preferences.saveDay(uid, day, if (action == ACTION_DONE) current.copy(doneRoutines = current.doneRoutines + parts[1])
                    else current.copy(startedRoutines = current.startedRoutines + parts[1]))
            }
        }
        reschedule(context)
    }

    private fun action(context: Context, action: String, targetId: String, request: Int) = PendingIntent.getBroadcast(
        context, request * 2 + if (action == ACTION_DONE) 1 else 0,
        Intent(context, ReminderReceiver::class.java).setAction(action).putExtra(EXTRA_TARGET, targetId),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun alarm(context: Context, flags: Int): PendingIntent? = PendingIntent.getBroadcast(
        context, REQUEST_ALARM, Intent(context, ReminderReceiver::class.java).setAction(ACTION_FIRE),
        flags or PendingIntent.FLAG_IMMUTABLE,
    )

    internal fun scheduled(context: Context): Boolean = alarm(context, PendingIntent.FLAG_NO_CREATE) != null
}

/** Plays one reminder sound for the ▶ preview and always releases the player or ringtone. */
internal class ReminderPreview(private val context: Context) {
    private var player: MediaPlayer? = null
    private var ringtone: android.media.Ringtone? = null

    fun play(sound: ReminderSound) {
        stop()
        val resource = ReminderAlarms.soundResource(sound)
        when {
            resource != null -> player = MediaPlayer.create(context, resource)?.apply {
                setOnCompletionListener { stop() }
                start()
            }
            sound == ReminderSound.DEFAULT -> ringtone = RingtoneManager.getRingtone(context, ReminderAlarms.soundUri(context, sound))?.apply {
                audioAttributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
                play()
            }
            else -> context.getSystemService(Vibrator::class.java)?.takeIf { it.hasVibrator() }
                ?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 220, 120, 220), -1))
        }
    }

    fun stop() {
        player?.let { runCatching { it.stop() }; it.release() }
        player = null
        ringtone?.stop()
        ringtone = null
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val pending = goAsync()
        val application = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                withTimeout(9_000L) {
                    when (action) {
                        ReminderAlarms.ACTION_FIRE -> {
                            ReminderAlarms.deliver(application)
                            ReminderAlarms.reschedule(application)
                        }
                        ReminderAlarms.ACTION_DISMISS, ReminderAlarms.ACTION_DONE, ReminderAlarms.ACTION_START ->
                            intent.getStringExtra(ReminderAlarms.EXTRA_TARGET)?.let { ReminderAlarms.handleAction(application, action, it) }
                    }
                }
            } catch (cancelled: CancellationException) {
                Log.w("TazerReminders", "Reminder broadcast interrupted", cancelled)
                throw cancelled
            } catch (e: RuntimeException) {
                Log.w("TazerReminders", "Could not process reminder broadcast", e)
            } finally {
                pending.finish()
            }
        }
    }
}
