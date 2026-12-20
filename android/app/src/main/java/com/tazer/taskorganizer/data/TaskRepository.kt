package com.tazer.taskorganizer.data

import com.tazer.taskorganizer.domain.ScheduleDraft
import androidx.room.withTransaction
import com.tazer.taskorganizer.domain.DailyPlanner
import com.tazer.taskorganizer.domain.FocusClock
import com.tazer.taskorganizer.domain.FocusMoment
import com.tazer.taskorganizer.domain.FocusPreset
import com.tazer.taskorganizer.domain.PlannedWork
import com.tazer.taskorganizer.domain.SchedulePlan
import com.tazer.taskorganizer.domain.ScheduleRule
import com.tazer.taskorganizer.domain.Scheduler
import com.tazer.taskorganizer.domain.SchedulingTask
import com.tazer.taskorganizer.domain.TimeBlock
import com.tazer.taskorganizer.domain.continuousWorkMs
import com.tazer.taskorganizer.domain.focusAvailableMs
import com.tazer.taskorganizer.domain.focusDurationMs
import com.tazer.taskorganizer.domain.remainingAfterInterruption
import java.time.ZoneId
import java.util.UUID
import kotlinx.coroutines.flow.Flow

/** Layers 2–3 and Atur Ulang inputs that the task layer must respect (docs/SCHEDULER_SPEC.md#auto-planner-4-lapisan). */
data class PlannerLayers(
    val blocks: List<TimeBlock> = emptyList(),
    val bufferMinutes: Int = 0,
    val notBefore: Map<String, Long> = emptyMap(),
    /** Preset Hari (v2.1.0): hours and focus preset in effect for today; null keeps the profile's own. */
    val activeStartMinute: Int? = null,
    val activeEndMinute: Int? = null,
    val preset: FocusPreset? = null,
    /** Saran Kalibrasi (v2.1.0): multiplier on remaining estimates, 1.0 when off. */
    val calibrationFactor: Double = 1.0,
)

class TaskRepository(
    private val database: TazerDatabase,
    private val layers: suspend (UserProfile, List<SchedulingTask>, Long) -> PlannerLayers = { _, _, _ -> PlannerLayers() },
    private val focusPreset: (String) -> FocusPreset = { FocusPreset.DEFAULT },
) {
    private val dao = database.tazerDao()

    fun observeProfile(uid: String): Flow<UserProfile?> = dao.observeProfile(requireUid(uid))

    internal suspend fun createDefaultProfile(uid: String, zoneId: String) = database.withTransaction {
        if (dao.findProfile(uid) != null) return@withTransaction
        // A synthetic default must not win over the profile already stored in the cloud.
        val db = database.openHelper.writableDatabase
        db.execSQL("UPDATE SyncDevice SET applying=1 WHERE id=0")
        try {
            saveProfile(uid, zoneId, 480, 1320)
        } finally {
            db.execSQL("UPDATE SyncDevice SET applying=0 WHERE id=0")
        }
    }

    suspend fun saveProfile(
        uid: String,
        zoneId: String,
        activeStartMinute: Int,
        activeEndMinute: Int,
        busyUntilAt: Long? = null,
    ) {
        requireUid(uid)
        require(zoneId in ZoneId.getAvailableZoneIds())
        requireMinuteRange(activeStartMinute, activeEndMinute)
        dao.saveProfile(UserProfile(uid, zoneId, activeStartMinute, activeEndMinute, busyUntilAt))
    }

    fun observeTasks(uid: String): Flow<List<Task>> = dao.observeTasks(requireUid(uid))

    suspend fun createTask(
        uid: String,
        title: String,
        course: String,
        description: String,
        deadlineAt: Long,
        difficultyScore: Int,
        estimatedMinutes: Int,
        createdAt: Long,
        analysisSource: AnalysisSource = AnalysisSource.OFFLINE,
        analyzerBaselineMinutes: Int? = null,
    ): Task {
        requireUid(uid)
        val trimmedTitle = title.trim()
        val trimmedCourse = course.trim()
        val trimmedDescription = description.trim()
        requireTaskFields(trimmedTitle, trimmedCourse, trimmedDescription, difficultyScore, estimatedMinutes)
        require(analyzerBaselineMinutes == null || analyzerBaselineMinutes in 1..10080)
        val task = Task(
            id = newId(),
            ownerUid = uid,
            title = trimmedTitle,
            course = trimmedCourse,
            description = trimmedDescription,
            deadlineAt = deadlineAt,
            difficultyScore = difficultyScore,
            initialEstimatedMinutes = estimatedMinutes,
            remainingMinutes = estimatedMinutes,
            analysisSource = analysisSource,
            status = TaskStatus.PENDING,
            createdAt = createdAt,
            completedAt = null,
            analyzerBaselineMinutes = analyzerBaselineMinutes,
        )
        dao.insertTask(task)
        return task
    }

    suspend fun updateTask(
        uid: String,
        id: String,
        title: String,
        course: String,
        description: String,
        deadlineAt: Long,
        difficultyScore: Int,
        remainingMinutes: Int,
        analysisSource: AnalysisSource,
    ): Boolean {
        requireUid(uid)
        val trimmedTitle = title.trim()
        val trimmedCourse = course.trim()
        val trimmedDescription = description.trim()
        requireTaskFields(trimmedTitle, trimmedCourse, trimmedDescription, difficultyScore, remainingMinutes)
        return dao.updateTask(
            uid, id, trimmedTitle, trimmedCourse, trimmedDescription,
            deadlineAt, difficultyScore, remainingMinutes, analysisSource,
        ) == 1
    }

    suspend fun deleteTask(uid: String, id: String): Boolean =
        dao.deleteTask(requireUid(uid), id) == 1

    suspend fun reopenTask(uid: String, id: String, remainingMinutes: Int): Boolean {
        requireUid(uid)
        require(remainingMinutes in 1..10080)
        return dao.reopenTask(uid, id, remainingMinutes) == 1
    }

    suspend fun completeTask(uid: String, taskId: String, completedAt: Long): Boolean {
        requireUid(uid)
        return database.withTransaction {
            val completed = dao.completeTask(uid, taskId, completedAt) == 1
            if (completed) dao.cancelPendingSessions(uid, taskId)
            completed
        }
    }

    fun observeFixedSchedules(uid: String): Flow<List<FixedSchedule>> =
        dao.observeFixedSchedules(requireUid(uid))

    /** Saves reviewed import rows as weekly blocks in one transaction, so a failure saves none of them. */
    suspend fun addFixedSchedules(uid: String, drafts: List<ScheduleDraft>): Int = database.withTransaction {
        requireUid(uid)
        drafts.forEach { addFixedSchedule(uid, it.title, FixedScheduleKind.ROUTINE, it.day, it.startMinute, it.endMinute) }
        drafts.size
    }

    suspend fun addFixedSchedule(
        uid: String,
        label: String,
        kind: FixedScheduleKind,
        dayOfWeek: Int,
        startMinute: Int,
        endMinute: Int,
    ): FixedSchedule {
        requireUid(uid)
        requireFixedSchedule(label, dayOfWeek, startMinute, endMinute)
        val schedule = FixedSchedule(newId(), uid, label.trim(), kind, dayOfWeek, startMinute, endMinute)
        dao.insertFixedSchedule(schedule)
        return schedule
    }

    suspend fun updateFixedSchedule(
        uid: String,
        id: String,
        label: String,
        kind: FixedScheduleKind,
        dayOfWeek: Int,
        startMinute: Int,
        endMinute: Int,
    ): Boolean {
        requireUid(uid)
        requireFixedSchedule(label, dayOfWeek, startMinute, endMinute)
        return dao.updateFixedSchedule(uid, id, label.trim(), kind, dayOfWeek, startMinute, endMinute) == 1
    }

    suspend fun saveFixedScheduleRange(
        uid: String,
        id: String?,
        label: String,
        kind: FixedScheduleKind,
        dayOfWeek: Int,
        startMinute: Int,
        endMinute: Int,
    ): Boolean {
        requireUid(uid)
        require(startMinute in 0..1439 && endMinute in 0..1440 && startMinute != endMinute)
        val firstEnd = if (endMinute < startMinute) 1440 else endMinute
        return database.withTransaction {
            if (id == null) {
                addFixedSchedule(uid, label, kind, dayOfWeek, startMinute, firstEnd)
            } else if (!updateFixedSchedule(uid, id, label, kind, dayOfWeek, startMinute, firstEnd)) {
                return@withTransaction false
            }
            if (endMinute in 1..<startMinute) {
                val nextDay = dayOfWeek % 7 + 1
                addFixedSchedule(uid, label, kind, nextDay, 0, endMinute)
            }
            true
        }
    }

    suspend fun deleteFixedSchedule(uid: String, scheduleId: String): Boolean =
        dao.deleteFixedSchedule(requireUid(uid), scheduleId) == 1

    fun observeWorkSessions(uid: String): Flow<List<WorkSession>> =
        dao.observeWorkSessions(requireUid(uid))

    suspend fun activeFocus(uid: String): WorkSession? = dao.findActiveFocus(requireUid(uid))

    suspend fun focusSession(uid: String, id: String): WorkSession? =
        dao.findFocusSession(requireUid(uid), id)

    suspend fun pendingFocus(uid: String): List<WorkSession> = dao.findPendingSessions(requireUid(uid))

    suspend fun startFocus(uid: String, id: String, revision: Long, now: FocusMoment): FocusChange? =
        database.withTransaction {
            val session = focusSession(uid, id)?.takeIf {
                it.state == WorkSessionState.PENDING && it.revision == revision && now.wallMs >= it.plannedStartAt
            } ?: return@withTransaction null
            if (dao.hasActiveSession(uid)) return@withTransaction null
            val task = dao.findTask(uid, session.taskId)?.takeUnless { it.status == TaskStatus.DONE }
                ?: return@withTransaction null
            val profile = dao.findProfile(uid) ?: return@withTransaction null
            val preset = focusPreset(uid)
            val rules = scheduleRules(uid)
            val breakBlock = breakReservation(uid, now.wallMs, preset, now)
            val durationMs = if (now.wallMs < session.plannedEndAt && breakBlock == null &&
                (profile.busyUntilAt ?: now.wallMs) <= now.wallMs
            ) {
                profile.focusDurationAt(now.wallMs, task, rules, preset, plannedMinutes = session.plannedMinutes)
            } else 0L
            if (durationMs == 0L) {
                return@withTransaction FocusChange(null, applyPlan(profile, now.wallMs, rules, breakBlock, preset))
            }
            val running = session.startTimer(WorkSessionState.RUNNING, durationMs, now)
            saveFocus(session, running)
            check(dao.updateFocusTask(uid, task.id, task.remainingMinutes) == 1)
            val end = now.wallMs + durationMs
            val plan = if (end != session.plannedEndAt) {
                val reserved = TimeBlock(now.wallMs, end + preset.breakMs)
                applyPlan(profile, now.wallMs, rules, reserved, preset, running)
            } else null
            FocusChange(running, plan)
        }

    suspend fun checkFocus(uid: String, id: String, revision: Long, now: FocusMoment): FocusChange? =
        database.withTransaction {
            val session = matchActiveFocus(uid, id, revision) ?: return@withTransaction null
            if (session.state in setOf(WorkSessionState.OVERTIME, WorkSessionState.PAUSED) ||
                !session.clock().isSameBoot(now)
            ) return@withTransaction null
            checkpointFocus(session, now)
        }

    suspend fun finishFocus(uid: String, id: String, revision: Long, now: FocusMoment): FocusChange? =
        database.withTransaction {
            val session = matchActiveFocus(uid, id, revision) ?: return@withTransaction null
            if (session.state != WorkSessionState.PAUSED && !session.clock().isSameBoot(now)) return@withTransaction null
            closeFocus(session, now)
            check(dao.completeTask(uid, session.taskId, now.wallMs) == 1)
            FocusChange(null, replanFocus(uid, now))
        }

    suspend fun extendFocus(
        uid: String,
        id: String,
        revision: Long,
        additionalMinutes: Int,
        now: FocusMoment,
    ): FocusChange? = database.withTransaction {
        val session = matchActiveFocus(uid, id, revision) ?: return@withTransaction null
        if (session.state == WorkSessionState.PAUSED || !session.clock().isSameBoot(now) ||
            additionalMinutes !in 1..10080
        ) return@withTransaction null
        val task = requireNotNull(dao.findTask(uid, session.taskId)).copy(remainingMinutes = additionalMinutes)
        val profile = requireNotNull(dao.findProfile(uid))
        val preset = focusPreset(uid)
        val rules = scheduleRules(uid)
        val continuous = continuousWorkAt(session, now, preset)
        val durationMs = if ((profile.busyUntilAt ?: now.wallMs) <= now.wallMs) {
            profile.focusDurationAt(now.wallMs, task, rules, preset, continuous = continuous)
        } else 0L

        closeFocus(session, now)
        check(dao.updateFocusTask(uid, task.id, additionalMinutes) == 1)
        invalidatePendingFocus(uid)
        if (durationMs == 0L) return@withTransaction FocusChange(null, replanFocus(uid, now))
        val minutes = (durationMs / Scheduler.MINUTE_MS).toInt()
        val end = now.wallMs + durationMs
        val extended = PlannedWork(task.id, now.wallMs, end, minutes).toPendingSession(uid)
            .startTimer(WorkSessionState.EXTENDED, durationMs, now, continuous)
        dao.insertSession(extended)
        val reserved = TimeBlock(now.wallMs, end + preset.breakMs)
        FocusChange(extended, applyPlan(profile, now.wallMs, rules, reserved, preset, extended))
    }

    suspend fun pauseFocus(uid: String, id: String, revision: Long, now: FocusMoment): FocusChange? =
        database.withTransaction {
            val session = matchActiveFocus(uid, id, revision) ?: return@withTransaction null
            val clock = session.clock()
            val remaining = clock.remainingAt(now) ?: return@withTransaction null
            val paused = session.copy(
                state = WorkSessionState.PAUSED,
                pausedRemainingMs = remaining,
                pausedFromState = if (remaining <= 0L) WorkSessionState.OVERTIME else session.state,
                cutoffElapsedMs = null,
                lastObservedWorkMs = clock.workAt(now),
                lastObservedAt = now.wallMs,
                revision = session.revision + 1,
            )
            saveFocus(session, paused)
            FocusChange(paused)
        }

    suspend fun resumeFocus(uid: String, id: String, revision: Long, now: FocusMoment): FocusChange? =
        database.withTransaction {
            val session = matchActiveFocus(uid, id, revision)
                ?.takeIf { it.state == WorkSessionState.PAUSED } ?: return@withTransaction null
            val remaining = requireNotNull(session.pausedRemainingMs)
            val clock = session.clock()
            val preset = focusPreset(uid)
            val continuous = if (clock.breakTaken(now, preset)) 0L else continuousWorkAt(session, now, preset)
            val resumed = session.copy(
                state = requireNotNull(session.pausedFromState),
                timerBootId = now.bootId,
                activeSinceElapsedMs = now.elapsedMs,
                cutoffElapsedMs = now.elapsedMs + remaining,
                pausedRemainingMs = null,
                pausedFromState = null,
                workBeforeSegmentMs = clock.workAt(now),
                continuousWorkBeforeSegmentMs = continuous,
                lastObservedAt = now.wallMs,
                revision = session.revision + 1,
            )
            val plan = if (remaining > 0L) {
                val profile = requireNotNull(dao.findProfile(uid))
                val task = requireNotNull(dao.findTask(uid, session.taskId))
                val rules = scheduleRules(uid)
                // A narrower preset applies to new work, while a paused countdown keeps its original budget.
                val committedWorkMs = (session.continuousWorkBeforeSegmentMs ?: 0L) +
                    session.plannedMinutes * Scheduler.MINUTE_MS
                val available = focusAvailableMs(
                    now.wallMs, task.deadlineAt, rules, ZoneId.of(profile.zoneId),
                    profile.activeStartMinute, profile.activeEndMinute, continuous,
                    maxOf(preset.workMinutes * Scheduler.MINUTE_MS, committedWorkMs),
                )
                if ((profile.busyUntilAt ?: now.wallMs) > now.wallMs || remaining > available) {
                    return@withTransaction null
                }
                val reserved = TimeBlock(now.wallMs, now.wallMs + remaining + preset.breakMs)
                applyPlan(profile, now.wallMs, rules, reserved, preset, resumed)
            } else null
            saveFocus(session, resumed)
            FocusChange(resumed, plan)
        }

    suspend fun stopFocus(uid: String, id: String, revision: Long, now: FocusMoment): FocusChange? =
        database.withTransaction {
            val session = matchActiveFocus(uid, id, revision)
                ?.takeIf { it.state == WorkSessionState.PAUSED } ?: return@withTransaction null
            interruptFocus(session, now)
            FocusChange(null, replanFocus(uid, now))
        }

    suspend fun deferFocus(uid: String, resumeAt: Long, now: FocusMoment): FocusChange? =
        database.withTransaction {
            requireUid(uid)
            if (resumeAt < now.wallMs) return@withTransaction null
            val profile = dao.findProfile(uid) ?: return@withTransaction null
            val session = dao.findActiveFocus(uid)
            if (session != null) interruptFocus(session, now)
            if (session != null || profile.busyUntilAt != resumeAt) {
                dao.saveProfile(profile.copy(busyUntilAt = resumeAt))
                invalidatePendingFocus(uid)
            }
            FocusChange(null, replanFocus(uid, now))
        }

    suspend fun recoverFocus(uid: String, now: FocusMoment): FocusChange? = database.withTransaction {
        val session = activeFocus(uid) ?: return@withTransaction null
        if (session.state == WorkSessionState.PAUSED) return@withTransaction FocusChange(session)
        if (session.clock().isSameBoot(now)) return@withTransaction checkpointFocus(session, now)
        interruptFocus(session, now)
        FocusChange(null, replanFocus(uid, now))
    }

    internal suspend fun interruptRunningFocus(uid: String, now: FocusMoment) = database.withTransaction {
        val session = activeFocus(uid)?.takeUnless { it.state == WorkSessionState.PAUSED }
            ?: return@withTransaction
        interruptFocus(session, now)
        replanFocus(uid, now)
        Unit
    }

    suspend fun rebuildPlan(uid: String, now: Long): SchedulePlan {
        requireUid(uid)
        return database.withTransaction {
            val profile = dao.findProfile(uid)
                ?: return@withTransaction SchedulePlan(emptyList(), emptyList())
            if (dao.hasActiveSession(uid)) {
                return@withTransaction SchedulePlan(pendingFocus(uid).map { it.toPlannedWork() }, emptyList())
            }
            val preset = focusPreset(uid)
            applyPlan(profile, now, scheduleRules(uid), breakReservation(uid, now, preset), preset)
        }
    }

    private suspend fun matchActiveFocus(uid: String, id: String, revision: Long): WorkSession? =
        activeFocus(uid)?.takeIf { it.id == id && it.revision == revision }

    private suspend fun checkpointFocus(session: WorkSession, now: FocusMoment): FocusChange {
        val clock = session.clock()
        val crossedCutoff = session.state != WorkSessionState.OVERTIME && clock.cutoffReached(now)
        val workMs = clock.workAt(now)
        val updated = session.copy(
            state = if (crossedCutoff) WorkSessionState.OVERTIME else session.state,
            lastObservedWorkMs = workMs,
            lastObservedAt = if (workMs != session.lastObservedWorkMs) now.wallMs else session.lastObservedAt,
            revision = session.revision + if (crossedCutoff) 1 else 0,
        )
        if (updated != session) saveFocus(session, updated)
        return FocusChange(updated)
    }

    private suspend fun closeFocus(session: WorkSession, now: FocusMoment): Long {
        val clock = session.clock()
        val workMs = clock.workAt(now)
        val sameBoot = clock.isSameBoot(now)
        val endedAt = if (sameBoot && session.state != WorkSessionState.PAUSED) now.wallMs else
            minOf(now.wallMs, session.lastObservedAt ?: (session.startedAt ?: session.plannedStartAt) + workMs)
        val cutoffRevision = if (session.state != WorkSessionState.OVERTIME && clock.cutoffReached(now)) 1 else 0
        val closed = session.copy(
            state = WorkSessionState.DONE,
            endedAt = endedAt,
            actualWorkMs = workMs,
            lastObservedWorkMs = workMs,
            pausedRemainingMs = null,
            pausedFromState = null,
            revision = session.revision + cutoffRevision + 1,
        )
        saveFocus(session, closed)
        return workMs
    }

    private suspend fun interruptFocus(session: WorkSession, now: FocusMoment) {
        val task = requireNotNull(dao.findTask(session.ownerUid, session.taskId))
        val workMs = closeFocus(session, now)
        val remaining = remainingAfterInterruption(task.remainingMinutes, workMs)
        check(dao.updateFocusTask(task.ownerUid, task.id, remaining) == 1)
    }

    private suspend fun saveFocus(previous: WorkSession, updated: WorkSession) {
        check(dao.updateFocus(
            previous.ownerUid, previous.id, previous.revision, updated.state, updated.startedAt,
            updated.endedAt, updated.actualWorkMs, updated.timerBootId, updated.activeSinceElapsedMs,
            updated.cutoffElapsedMs, updated.lastObservedWorkMs, updated.revision,
            updated.pausedRemainingMs, updated.pausedFromState, updated.workBeforeSegmentMs,
            updated.continuousWorkBeforeSegmentMs, updated.lastObservedAt,
        ) == 1)
    }

    private fun WorkSession.clock() = FocusClock(
        timerBootId, activeSinceElapsedMs, cutoffElapsedMs, lastObservedWorkMs,
        workBeforeSegmentMs ?: 0L, state == WorkSessionState.PAUSED,
    )

    private suspend fun continuousWorkAt(session: WorkSession, now: FocusMoment, preset: FocusPreset): Long {
        val clock = session.clock()
        val segmentWork = clock.segmentWorkAt(now)
        session.continuousWorkBeforeSegmentMs?.let { return it + segmentWork }
        // A migrated active row still has v2 history on this boot.
        val previous = dao.findFinishedFocusOnBoot(session.ownerUid, now.bootId).asSequence().map {
            val start = requireNotNull(it.activeSinceElapsedMs)
            TimeBlock(start, start + requireNotNull(it.actualWorkMs))
        }
        return continuousWorkMs(requireNotNull(session.activeSinceElapsedMs), segmentWork, previous, preset)
    }

    private fun WorkSession.startTimer(
        state: WorkSessionState,
        durationMs: Long,
        now: FocusMoment,
        continuousWorkBeforeSegmentMs: Long = 0L,
    ) = copy(
        state = state,
        startedAt = now.wallMs,
        timerBootId = now.bootId,
        activeSinceElapsedMs = now.elapsedMs,
        cutoffElapsedMs = now.elapsedMs + durationMs,
        lastObservedWorkMs = 0L,
        continuousWorkBeforeSegmentMs = continuousWorkBeforeSegmentMs,
        lastObservedAt = now.wallMs,
        revision = revision + 1,
    )

    private fun UserProfile.focusDurationAt(
        now: Long,
        task: Task,
        rules: List<ScheduleRule>,
        preset: FocusPreset,
        plannedMinutes: Int? = null,
        continuous: Long = 0L,
    ) = focusDurationMs(
        now, task.toSchedulingTask(), rules, ZoneId.of(zoneId), activeStartMinute, activeEndMinute,
        plannedMinutes, continuous, preset,
    )

    private suspend fun breakReservation(
        uid: String, now: Long, preset: FocusPreset, moment: FocusMoment? = null,
    ): TimeBlock? {
        val endedAt = dao.findLatestFocusEnd(uid, now, moment?.elapsedMs, moment?.bootId) ?: return null
        val end = endedAt + preset.breakMs
        return TimeBlock(now, end).takeIf { end > now }
    }

    private suspend fun replanFocus(uid: String, now: FocusMoment): SchedulePlan {
        val preset = focusPreset(uid)
        return applyPlan(
            requireNotNull(dao.findProfile(uid)), now.wallMs, scheduleRules(uid),
            breakReservation(uid, now.wallMs, preset, now), preset,
        )
    }

    private suspend fun scheduleRules(uid: String): List<ScheduleRule> = dao.findFixedSchedules(uid).map {
        ScheduleRule(it.id, it.label, it.dayOfWeek, it.startMinute, it.endMinute)
    }

    private suspend fun applyPlan(
        profile: UserProfile,
        now: Long,
        rules: List<ScheduleRule>,
        reserved: TimeBlock?,
        preset: FocusPreset,
        retained: WorkSession? = null,
    ): SchedulePlan {
        val uid = profile.ownerUid
        val open = database.routineDao().openSubtasks(uid).associate { it.taskId to it.open }
        val tasks = dao.findOpenTasks(uid).map { task ->
            val schedulingTask = task.toSchedulingTask().copy(openSubtasks = open[task.id] ?: 0)
            if (retained != null && task.id == retained.taskId) {
                schedulingTask.copy(remainingMinutes = task.remainingMinutes - retained.plannedMinutes)
            } else schedulingTask
        }
        val planner = layers(profile, tasks, now)
        val factor = planner.calibrationFactor
        val calibrated = if (factor == 1.0) tasks else tasks.map { task ->
            task.copy(remainingMinutes = (task.remainingMinutes * factor).toInt().coerceAtLeast(minOf(task.remainingMinutes, 1)))
        }
        val plan = DailyPlanner.planTasks(
            tasks = calibrated,
            rules = rules,
            zone = ZoneId.of(profile.zoneId),
            activeStartMinute = planner.activeStartMinute ?: profile.activeStartMinute,
            activeEndMinute = planner.activeEndMinute ?: profile.activeEndMinute,
            now = now,
            busyUntilAt = profile.busyUntilAt,
            reserved = listOfNotNull(reserved),
            preset = planner.preset ?: preset,
            layerBlocks = planner.blocks,
            bufferMinutes = planner.bufferMinutes,
            notBefore = planner.notBefore,
        )
        val unmatched = plan.sessions.toMutableSet()
        val staleIds = pendingFocus(uid).filterNot { unmatched.remove(it.toPlannedWork()) }.map { it.id }
        // Stay below SQLite's bind limit even when many old drafts need cancellation.
        for (ids in staleIds.chunked(900)) dao.cancelStaleSessions(uid, ids)
        val newSessions = plan.sessions.filter { it in unmatched }.map { it.toPendingSession(uid) }
        if (newSessions.isNotEmpty()) dao.insertSessions(newSessions)
        return plan
    }

    private suspend fun invalidatePendingFocus(uid: String) {
        for (ids in pendingFocus(uid).map { it.id }.chunked(900)) dao.cancelStaleSessions(uid, ids)
    }

    private fun Task.toSchedulingTask() = SchedulingTask(id, deadlineAt, createdAt, remainingMinutes, difficultyScore)

    suspend fun addPlannedSession(
        uid: String,
        taskId: String,
        plannedStartAt: Long,
        plannedMinutes: Int,
    ): WorkSession? {
        requireUid(uid)
        require(plannedMinutes in 1..focusPreset(uid).workMinutes)
        val durationMs = plannedMinutes * 60_000L
        require(plannedStartAt <= Long.MAX_VALUE - durationMs)
        return database.withTransaction {
            val task = dao.findTask(uid, taskId)
            if (task == null || task.status == TaskStatus.DONE) return@withTransaction null
            val session = PlannedWork(taskId, plannedStartAt, plannedStartAt + durationMs, plannedMinutes)
                .toPendingSession(uid)
            dao.insertSession(session)
            session
        }
    }

    private fun WorkSession.toPlannedWork() = PlannedWork(taskId, plannedStartAt, plannedEndAt, plannedMinutes)

    private fun PlannedWork.toPendingSession(uid: String) = WorkSession(
        id = newId(),
        taskId = taskId,
        ownerUid = uid,
        state = WorkSessionState.PENDING,
        plannedStartAt = startAt,
        plannedEndAt = endAt,
        plannedMinutes = minutes,
        startedAt = null,
        endedAt = null,
        actualWorkMs = null,
        timerBootId = null,
        activeSinceElapsedMs = null,
        cutoffElapsedMs = null,
        lastObservedWorkMs = null,
        revision = 0,
    )

    private fun requireTaskFields(
        title: String,
        course: String,
        description: String,
        difficultyScore: Int,
        remainingMinutes: Int,
    ) {
        require(title.length in 1..120)
        require(course.length in 1..120)
        require(description.length <= 4000)
        require(difficultyScore in 1..5)
        require(remainingMinutes in 1..10080)
    }

    private fun requireFixedSchedule(label: String, dayOfWeek: Int, startMinute: Int, endMinute: Int) {
        require(label.isNotBlank())
        require(dayOfWeek in 1..7)
        requireMinuteRange(startMinute, endMinute)
    }

    private fun requireUid(uid: String): String {
        require(uid.isNotBlank())
        return uid
    }

    private fun requireMinuteRange(start: Int, end: Int) {
        require(start in 0..1439 && end in (start + 1)..1440)
    }

    private fun newId(): String = UUID.randomUUID().toString()
}
