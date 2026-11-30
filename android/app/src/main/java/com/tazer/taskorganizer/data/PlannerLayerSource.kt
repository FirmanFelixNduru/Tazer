package com.tazer.taskorganizer.data

import com.tazer.taskorganizer.domain.DailyPlanner
import com.tazer.taskorganizer.domain.EventSpec
import com.tazer.taskorganizer.domain.ScheduleRule
import com.tazer.taskorganizer.domain.SchedulingTask
import java.time.Instant
import java.time.ZoneId

/** Reads routines, events and the local Atur Ulang state so the task layer plans around layers 1–3. */
internal class PlannerLayerSource(private val database: TazerDatabase, private val preferences: PlannerPreferences) {
    suspend fun layers(profile: UserProfile, tasks: List<SchedulingTask>, now: Long): PlannerLayers {
        val uid = profile.ownerUid
        val zone = ZoneId.of(profile.zoneId)
        val dao = database.routineDao()
        val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        val snapshot = preferences.snapshot(uid, today.toEpochDay())
        val rules = database.tazerDao().findFixedSchedules(uid).map {
            ScheduleRule(it.id, it.label, it.dayOfWeek, it.startMinute, it.endMinute)
        }
        val blocks = DailyPlanner.reservedBlocks(
            now, zone, rules, dao.findEvents(uid).map(CalendarEvent::toSpec), dao.findRoutines(uid).map(Routine::toSpec),
            snapshot.bufferMinutes, snapshot.days,
        )
        val notBefore = DailyPlanner.taskNotBefore(tasks, today, zone, snapshot.day(today.toEpochDay()))
        return PlannerLayers(blocks, snapshot.bufferMinutes, notBefore)
    }
}

internal fun CalendarEvent.toSpec() = EventSpec(id, title, startEpochDay, endEpochDay, startMinute, endMinute)
