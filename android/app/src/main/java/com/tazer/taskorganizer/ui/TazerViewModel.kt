package com.tazer.taskorganizer.ui

import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tazer.taskorganizer.BuildConfig
import com.tazer.taskorganizer.data.AnalysisSource
import com.tazer.taskorganizer.data.BackupPreview
import com.tazer.taskorganizer.data.BackupRepository
import com.tazer.taskorganizer.data.CourseColorStore
import com.tazer.taskorganizer.data.TaskPackage
import com.tazer.taskorganizer.data.TaskPackages
import com.tazer.taskorganizer.data.TazerBackup
import com.tazer.taskorganizer.domain.ExportBlock
import com.tazer.taskorganizer.domain.ExportEvent
import com.tazer.taskorganizer.domain.ExportSession
import com.tazer.taskorganizer.domain.IcsWriter
import com.tazer.taskorganizer.data.CalendarEvent
import com.tazer.taskorganizer.data.PlannerPreferences
import com.tazer.taskorganizer.data.PlannerSnapshot
import com.tazer.taskorganizer.data.Routine
import com.tazer.taskorganizer.data.RoutineDraft
import com.tazer.taskorganizer.data.RoutineRepository
import com.tazer.taskorganizer.data.UserKind
import com.tazer.taskorganizer.data.toSpec
import com.tazer.taskorganizer.domain.BusyMode
import com.tazer.taskorganizer.domain.BusyShift
import com.tazer.taskorganizer.domain.CalendarFeedUrl
import com.tazer.taskorganizer.domain.DayAdjustments
import com.tazer.taskorganizer.domain.DayMode
import com.tazer.taskorganizer.domain.ScheduleRule
import com.tazer.taskorganizer.data.CalendarFeedStore
import com.tazer.taskorganizer.domain.MinuteBlock
import com.tazer.taskorganizer.domain.ReminderSettings
import com.tazer.taskorganizer.data.CalendarRepository
import com.tazer.taskorganizer.data.CloudSync
import com.tazer.taskorganizer.data.FixedSchedule
import com.tazer.taskorganizer.data.FixedScheduleKind
import com.tazer.taskorganizer.data.FocusChange
import com.tazer.taskorganizer.data.IcsImportPreview
import com.tazer.taskorganizer.data.Subtask
import com.tazer.taskorganizer.data.SubtaskDraft
import com.tazer.taskorganizer.data.SubtaskRepository
import com.tazer.taskorganizer.data.Task
import com.tazer.taskorganizer.data.TaskRepository
import com.tazer.taskorganizer.data.TaskStatus
import com.tazer.taskorganizer.data.UserProfile
import com.tazer.taskorganizer.data.WorkSession
import com.tazer.taskorganizer.data.WorkSessionState
import com.tazer.taskorganizer.domain.DeadlineRisk
import com.tazer.taskorganizer.domain.OfflineAnalyzer
import com.tazer.taskorganizer.domain.PaceCalibration
import com.tazer.taskorganizer.domain.PaceSample
import com.tazer.taskorganizer.integration.Account
import com.tazer.taskorganizer.integration.AndroidIntegration
import com.tazer.taskorganizer.integration.AuthCallback
import com.tazer.taskorganizer.integration.ByokProvider
import com.tazer.taskorganizer.integration.IntegrationError
import com.tazer.taskorganizer.integration.ImageExtraction
import com.tazer.taskorganizer.integration.IntegrationException
import com.tazer.taskorganizer.integration.ScheduleScan
import com.tazer.taskorganizer.integration.compressForScan
import com.tazer.taskorganizer.domain.ScheduleDraft
import com.tazer.taskorganizer.integration.Subscription
import com.tazer.taskorganizer.integration.SubscriptionTier
import com.tazer.taskorganizer.integration.TaskAnalysisInput
import com.tazer.taskorganizer.timer.FocusLink
import com.tazer.taskorganizer.timer.FocusLinkKind
import com.tazer.taskorganizer.timer.FocusRuntime
import java.io.InputStream
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class Workspace(
    val profile: UserProfile,
    val tasks: List<Task>,
    val fixed: List<FixedSchedule>,
    val sessions: List<WorkSession>,
    val events: List<CalendarEvent>,
    val subtasks: List<Subtask> = emptyList(),
    val routines: List<Routine> = emptyList(),
)

data class TazerState(
    val uid: String? = null,
    val demo: Boolean = false,
    val subscription: Subscription? = null,
    val data: Workspace? = null,
    val risks: List<DeadlineRisk> = emptyList(),
    val focusTarget: FocusTarget? = null,
    val now: Long = System.currentTimeMillis(),
    val recovery: Boolean = false,
    val googlePending: Boolean = false,
    val busy: Boolean = false,
    val message: String? = null,
    val cloudStatus: String? = null,
    val cloudSyncing: Boolean = false,
    /** Course colour overrides for the signed-in account; missing courses use the automatic palette. */
    val courseColors: Map<String, Int> = emptyMap(),
    /** A shared task package waiting for the user to review, from a link or pasted code. */
    val pendingPackage: TaskPackage? = null,
    /** Lanjut Tanpa Akun: a device-only workspace without Supabase, AI scan or Cloud Sync. */
    val guest: Boolean = false,
    /** Transition buffer, quick profile, categories and Atur Ulang adjustments of the owner. */
    val planner: PlannerSnapshot = PlannerSnapshot(),
    val reminders: ReminderSettings = ReminderSettings(),
    /** Lagi Sibuk (v2.1.0): the last shift, so the Kembalikan button can undo it in one tap. */
    val busyUndo: BusyUndo? = null,
    /** Google Calendar feed (v2.1.0): whether an address is saved on this device, and the last sync time. */
    val calendarFeed: Boolean = false,
    val calendarFeedSyncedAt: Long = 0L,
)

/** What Kembalikan restores after Lagi Sibuk: both dates' adjustments and the focus hold of the profile. */
data class BusyUndo(
    val epochDay: Long,
    val today: DayAdjustments,
    val tomorrow: DayAdjustments,
    val previousBusyUntil: Long?,
    val moved: Int,
)

data class FocusTarget(val id: String, val requestExtension: Boolean = false)

data class TaskInput(
    val title: String,
    val course: String,
    val description: String,
    val deadlineAt: Long,
    val difficulty: Int,
    val minutes: Int,
    val source: AnalysisSource,
    val analyzerBaselineMinutes: Int? = null,
    val checklist: ChecklistChange? = null,
)

data class ChecklistChange(val original: List<SubtaskDraft>, val items: List<SubtaskDraft>)

data class AnalysisSuggestion(
    val difficulty: Int,
    val minutes: Int,
    val source: AnalysisSource,
    val analyzerBaselineMinutes: Int = minutes,
    val calibrationPercent: Int? = null,
    val subtasks: List<String> = emptyList(),
)

enum class AnalyzerMode { OFFLINE, CLOUD, BYOK }

data class ScanSuggestion(val extraction: ImageExtraction, val analysis: AnalysisSuggestion)

class TazerViewModel internal constructor(
    private val repository: TaskRepository,
    private val calendar: CalendarRepository,
    private val integration: AndroidIntegration,
    val focus: FocusRuntime,
    val demoAvailable: Boolean,
    private val subtaskRepository: SubtaskRepository? = null,
    private val cloud: CloudSync? = null,
    private val network: Flow<Boolean> = flowOf(true),
    private val colors: CourseColorStore? = null,
    private val backups: BackupRepository? = null,
    private val routineRepository: RoutineRepository? = null,
    private val planner: PlannerPreferences? = null,
    private val feeds: CalendarFeedStore? = null,
) : ViewModel() {
    private val _state = MutableStateFlow(TazerState())
    val state = _state.asStateFlow()
    val authAvailable get() = integration.enabled
    val mockAvailable get() = integration.mockEnabled
    val rememberSession get() = integration.rememberSession
    fun setRememberSession(remember: Boolean) = runAction { integration.setRememberSession(remember) }
    val subtasksAvailable get() = subtaskRepository != null

    private var ownerJob: Job? = null
    private var syncJob: Job? = null
    private var online = false
    private var restored = false
    private var pendingFocusLink: FocusLink? = null

    fun saveEvent(
        id: String?, title: String, from: Long, through: Long, minute: Int?, description: String,
        endMinute: Int? = null, colorIndex: Int? = null, onSaved: () -> Unit,
    ) = runAction {
        val uid = _state.value.uid ?: return@runAction
        if (calendar.saveEvent(uid, id, title, from, through, minute, description, endMinute, colorIndex)) {
            onSaved()
            rebuild(uid)
        } else showMessage("Acara sudah berubah. Buka ulang kalender.")
    }

    fun deleteEvent(id: String, onDeleted: () -> Unit) = runAction {
        val uid = _state.value.uid ?: return@runAction
        if (!calendar.deleteEvent(uid, id)) showMessage("Acara sudah dihapus.")
        onDeleted()
        rebuild(uid)
    }

    fun openDemo() = runAction { enter(DEMO_UID, null, true) }

    /** Lanjut Tanpa Akun (Mode Lokal): everything stays on the device and no Supabase quota is used. */
    fun openLocal() = runAction {
        planner?.saveLocalMode(true)
        enter(LOCAL_UID, null, demo = true, guest = true)
    }
    fun signIn(email: String, password: String) = runAction { enter(integration.signIn(email, password)) }
    fun signInMock(tier: SubscriptionTier) = runAction { enter(integration.signInMock(tier)) }
    fun signUp(email: String, password: String) = runAction {
        integration.signUp(email, password)
        showMessage("Periksa email untuk mengonfirmasi akun.")
    }
    fun resetPassword(email: String) = runAction {
        integration.resetPassword(email)
        showMessage("Periksa email untuk melanjutkan pemulihan kata sandi.")
    }
    fun startGoogle(launch: (Intent) -> Unit) = runAction {
        val intent = integration.googleSignInIntent()
        try {
            launch(intent)
            _state.update { it.copy(googlePending = true) }
        } catch (_: android.content.ActivityNotFoundException) {
            integration.cancelGoogleSignIn()
            throw IntegrationException(IntegrationError.BROWSER_UNAVAILABLE)
        }
    }

    fun cancelGoogle() = runAction {
        integration.cancelGoogleSignIn()
        _state.update { it.copy(googlePending = false) }
        showMessage(IntegrationError.GOOGLE_CANCELLED.message)
    }

    fun handleAuthCallback(uri: Uri?) {
        if (uri != null && integration.isAuthCallback(uri)) runAction {
            val callback = try {
                integration.handleAuthCallback(uri)
            } catch (error: IntegrationException) {
                if (error.code != IntegrationError.INVALID_CALLBACK) {
                    _state.update { it.copy(googlePending = false) }
                }
                throw error
            }
            _state.update { it.copy(googlePending = false) }
            when (callback) {
                is AuthCallback.SignedIn -> enter(callback.account)
                AuthCallback.PasswordRecovery -> _state.update { it.copy(recovery = true) }
            }
        }
    }

    fun updatePassword(password: String) = runAction { enter(integration.updatePassword(password)) }

    fun restoreSession() {
        if (restored) return
        restored = true
        runAction {
            val account = integration.restoreAccount()
            if (account == null && planner?.localMode() == true) {
                enter(LOCAL_UID, null, demo = true, guest = true)
                return@runAction
            }
            if (account == null) {
                if (_state.value.uid == null) focus.widgetOwnerUid()?.let { focus.deactivate(it) }
                return@runAction
            }
            enter(account)
            viewModelScope.launch {
                try {
                    refreshSubscription()
                } catch (failure: CancellationException) {
                    throw failure
                } catch (failure: IntegrationException) {
                    if (failure.rejectsSession() && _state.value.uid == account.uid.value) {
                        reportIntegrationFailure(failure)
                    }
                }
            }
        }
    }

    fun signOut() = runAction {
        ownerJob?.cancel()
        syncJob?.cancel()
        try {
            _state.value.uid?.let { focus.deactivate(it) }
        } finally {
            try {
                integration.signOut()
            } finally {
                planner?.saveLocalMode(false)
                pendingFocusLink = null
                _state.value = TazerState()
            }
        }
    }

    fun handleFocusLink(link: FocusLink) {
        pendingFocusLink = link
        val uid = _state.value.uid
        when {
            uid != null -> viewModelScope.launch { consumeFocusLink(uid) }
            demoAvailable && link.uid == DEMO_UID -> openDemo()
            link.uid == LOCAL_UID && planner?.localMode() == true -> restoreSession()
            else -> restoreSession()
        }
    }

    private suspend fun consumeFocusLink(uid: String) {
        val link = pendingFocusLink ?: return
        pendingFocusLink = null
        if (link.uid != uid || _state.value.uid != uid) return
        val session = repository.focusSession(uid, link.id) ?: return
        if (session.revision != link.revision || session.state in setOf(WorkSessionState.DONE, WorkSessionState.CANCELLED)) return
        _state.update { if (it.uid == uid) it.copy(focusTarget = FocusTarget(session.id, link.kind == FocusLinkKind.EXTEND)) else it }
    }

    fun openFocus(session: WorkSession) {
        _state.update { if (it.uid == session.ownerUid) it.copy(focusTarget = FocusTarget(session.id)) else it }
    }

    fun closeFocus() = _state.update { it.copy(focusTarget = null) }

    fun refreshFocus() {
        val uid = _state.value.uid ?: return
        viewModelScope.launch {
            try {
                focus.sync(uid)
            } catch (failure: CancellationException) {
                throw failure
            } catch (_: Exception) {
                if (_state.value.uid == uid) showMessage("Pengingat sesi belum dapat diselaraskan.")
            }
        }
    }

    fun refreshPlan() {
        val uid = _state.value.uid ?: return
        viewModelScope.launch { rebuild(uid) }
    }

    fun startFocus(session: WorkSession) = focusAction("Mulai sesi tidak tersedia. Periksa jadwal terbaru.") { uid ->
        focus.start(uid, session.id, session.revision)
            .also { if (it?.active == null && it?.plan != null) showMessage("Sesi dipindahkan. Buka Jadwal untuk melihat waktu baru.") }
    }

    fun finishFocus(session: WorkSession) = focusAction("Sesi sudah berubah. Periksa status terbaru.", closeWhenDone = true) { uid ->
        focus.done(uid, session.id, session.revision)
    }

    fun extendFocus(session: WorkSession, minutes: Int) = focusAction("Tambahan waktu belum dapat disimpan.", closeWhenDone = true) { uid ->
        focus.extend(uid, session.id, session.revision, minutes)
    }

    fun pauseFocus(session: WorkSession) = focusAction("Sesi tidak dapat dijeda.") { uid ->
        focus.pause(uid, session.id, session.revision)
    }

    fun resumeFocus(session: WorkSession) = focusAction("Waktu sesi belum muat sebelum batas jadwal berikutnya.") { uid ->
        focus.resume(uid, session.id, session.revision)
    }

    fun stopFocus(session: WorkSession) = focusAction("Sesi tidak dapat dihentikan.", closeWhenDone = true) { uid ->
        focus.stop(uid, session.id, session.revision)
    }

    fun deferFocus(resumeAt: Long, onSaved: () -> Unit) = focusAction(
        "Jadwal belum dapat digeser. Pilih waktu mulai yang akan datang.", closeWhenDone = true, onSaved = onSaved,
    ) { uid -> focus.defer(uid, resumeAt) }

    private fun focusAction(
        rejected: String,
        closeWhenDone: Boolean = false,
        onSaved: () -> Unit = {},
        action: suspend (String) -> FocusChange?,
    ) = runAction {
        val uid = _state.value.uid ?: return@runAction
        val result = action(uid)
        if (result == null) {
            showMessage(rejected)
            focus.sync(uid)
            return@runAction
        }
        _state.update { state ->
            if (state.uid != uid) state else state.copy(
                now = focus.now().wallMs,
                risks = result.plan?.risks ?: state.risks,
                focusTarget = result.active?.let { FocusTarget(it.id) } ?: state.focusTarget.takeUnless { closeWhenDone },
            )
        }
        onSaved()
    }

    fun showMessage(message: String?) = _state.update { it.copy(message = message) }

    fun refreshTier() = runAction { refreshSubscription() }

    fun syncNow() {
        val uid = _state.value.uid?.takeIf(CloudSync::uuid) ?: return
        val engine = cloud ?: return
        if (syncJob?.isActive == true) return
        if (!online) {
            _state.update { it.copy(cloudStatus = "Offline. Perubahan tersimpan di perangkat.") }
            return
        }
        syncJob = viewModelScope.launch {
            _state.update { if (it.uid == uid) it.copy(cloudSyncing = true, cloudStatus = "Menyinkronkan…") else it }
            try {
                val result = engine.sync(uid)
                if (_state.value.uid != uid) return@launch
                if (result.replan) rebuild(uid) else if (result.changed) focus.sync(uid)
                val text = if (result.postponed) "Sinkronisasi dilanjutkan setelah sesi fokus selesai."
                    else "Sinkron dengan cloud."
                _state.update { if (it.uid == uid && online) it.copy(cloudStatus = text) else it }
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: IntegrationException) {
                if (_state.value.uid != uid) return@launch
                if (failure.rejectsSession()) reportIntegrationFailure(failure)
                else _state.update { it.copy(cloudStatus = "Sinkronisasi tertunda. Perubahan tetap tersimpan.") }
            } catch (_: Exception) {
                _state.update { if (it.uid == uid) it.copy(cloudStatus = "Sinkronisasi tertunda. Perubahan tetap tersimpan.") else it }
            } finally {
                _state.update { if (it.uid == uid) it.copy(cloudSyncing = false) else it }
            }
        }
    }

    private suspend fun refreshSubscription() {
        val uid = _state.value.uid ?: return
        if (_state.value.demo) return
        val subscription = integration.subscription()
        _state.update { if (it.uid == uid) it.copy(subscription = subscription) else it }
    }

    fun saveTask(task: Task?, input: TaskInput, onSaved: () -> Unit) = change(onSaved) { uid ->
        val checklist = input.checklist
        if (checklist == null) return@change persistTask(uid, task, input) != null

        val subtasks = requireNotNull(subtaskRepository)
        subtasks.withTransaction {
            if (task != null) {
                val current = subtasks.observe(uid).first().filter { it.taskId == task.id }
                    .sortedBy(Subtask::position).map(Subtask::asDraft)
                if (current != checklist.original) return@withTransaction false
            }
            val taskId = persistTask(uid, task, input) ?: return@withTransaction false
            subtasks.replace(uid, taskId, checklist.items)
            true
        }
    }

    private suspend fun persistTask(uid: String, task: Task?, input: TaskInput): String? {
        if (task == null) {
            return repository.createTask(
                uid, input.title, input.course, input.description, input.deadlineAt, input.difficulty,
                input.minutes, System.currentTimeMillis(), input.source,
                analyzerBaselineMinutes = input.analyzerBaselineMinutes,
            ).id
        }
        val updated = repository.updateTask(
            uid, task.id, input.title, input.course, input.description, input.deadlineAt,
            input.difficulty, input.minutes, input.source,
        )
        return task.id.takeIf { updated }
    }

    fun setSubtaskCompleted(taskId: String, id: String, completed: Boolean) = editSubtasks { repo, uid ->
        repo.setCompleted(uid, taskId, id, completed)
    }

    fun saveSubtask(taskId: String, id: String?, title: String, onSaved: () -> Unit) = editSubtasks(onSaved) { repo, uid ->
        repo.save(uid, taskId, id, title)
    }

    fun deleteSubtask(taskId: String, id: String) = editSubtasks { repo, uid ->
        repo.delete(uid, taskId, id)
    }

    private fun editSubtasks(
        onSaved: () -> Unit = {},
        operation: suspend (SubtaskRepository, String) -> Boolean,
    ) = runAction {
        val uid = _state.value.uid ?: return@runAction
        val subtasks = subtaskRepository ?: return@runAction
        if (operation(subtasks, uid)) onSaved()
        else showMessage("Subtask tidak dapat disimpan. Periksa daftar terbaru.")
    }

    fun finishTask(task: Task) = change { uid ->
        repository.completeTask(uid, task.id, System.currentTimeMillis())
    }

    fun reopenTask(task: Task, minutes: Int) = change { uid -> repository.reopenTask(uid, task.id, minutes) }

    fun deleteTask(task: Task) = change { uid -> repository.deleteTask(uid, task.id) }

    fun saveProfile(zone: ZoneId, start: Int, end: Int, onSaved: () -> Unit) = change(onSaved) { uid ->
        repository.saveProfile(uid, zone.id, start, end, _state.value.data?.profile?.busyUntilAt)
        true
    }

    /** Saves one edited block, or one new block per repeating day; an end before the start continues past midnight. */
    fun saveFixed(
        schedule: FixedSchedule?, label: String, kind: FixedScheduleKind, days: List<Int>, start: Int, end: Int,
        onSaved: () -> Unit,
    ) = change(onSaved) { uid ->
        require(days.isNotEmpty() && (schedule == null || days.size == 1))
        days.all { day -> repository.saveFixedScheduleRange(uid, schedule?.id, label, kind, day, start, end) }
    }

    fun deleteFixed(schedule: FixedSchedule) = change { uid -> repository.deleteFixedSchedule(uid, schedule.id) }

    internal suspend fun previewIcs(ownerUid: String, open: () -> InputStream): IcsImportPreview {
        require(_state.value.uid == ownerUid)
        return calendar.previewIcs(ownerUid, open)
    }

    internal fun importIcs(preview: IcsImportPreview, close: () -> Unit) = runAction {
        val uid = _state.value.uid
        val counts = try {
            require(uid == preview.ownerUid)
            calendar.importIcs(preview.ownerUid, preview)
        } catch (failure: CancellationException) {
            throw failure
        } catch (_: IllegalArgumentException) {
            close()
            showMessage("Akun atau zona waktu telah berubah. Pilih kembali file .ics.")
            return@runAction
        } catch (_: Exception) {
            close()
            showMessage("Impor .ics belum tersimpan. Coba lagi.")
            return@runAction
        }
        close()
        showMessage("${counts.events} acara dan ${counts.weeklyBlocks} blok jadwal tetap diimpor. ${counts.duplicates} duplikat dilewati.")
        if (counts.weeklyBlocks > 0) rebuild(preview.ownerUid)
    }

    fun saveByok(provider: ByokProvider, model: String, key: String, onSaved: () -> Unit) = runAction {
        integration.saveByok(provider, model, key)
        onSaved()
    }

    fun deleteByok(onSaved: () -> Unit) = runAction {
        integration.deleteByok()
        onSaved()
    }

    suspend fun readByokSettings() = integration.byokSettings()

    fun reportIntegrationFailure(failure: IntegrationException) {
        val message = failure.message ?: "Layanan sementara tidak tersedia."
        if (failure.rejectsSession() && _state.value.uid != null && !_state.value.demo) {
            val uid = requireNotNull(_state.value.uid)
            ownerJob?.cancel()
            _state.value = TazerState(message = message)
            viewModelScope.launch {
                try {
                    focus.deactivate(uid)
                } catch (failure: CancellationException) {
                    throw failure
                } catch (_: Exception) {
                    // Session access is already cleared in the UI.
                }
            }
        } else {
            showMessage(message)
        }
    }

    /** Reads a picked image into a reviewable task. PRO uses one server slot; BYOK calls Gemini directly. */
    suspend fun scanImage(resolver: ContentResolver, uri: Uri, zone: ZoneId): ScanSuggestion {
        val tier = _state.value.subscription?.tier
        if (_state.value.demo || (tier != SubscriptionTier.PRO && tier != SubscriptionTier.BYOK)) {
            throw IntegrationException(IntegrationError.SCAN_REQUIRES_AI)
        }
        val jpeg = withContext(Dispatchers.Default) { compressForScan(resolver, uri) }
        val today = LocalDate.now(zone)
        val extraction = if (tier == SubscriptionTier.PRO) {
            integration.extractImageCloud(jpeg, today, zone).also { refreshQuietly() }
        } else {
            integration.extractImageByok(jpeg, today, zone)
        }
        return ScanSuggestion(
            extraction,
            calibrated(extraction.course, extraction.difficultyScore, extraction.estimatedMinutes, AnalysisSource.AI,
                extraction.subtasks),
        )
    }

    /** Reads a timetable photo into weekly rows for the preview sheet. PRO uses one server slot; BYOK calls Gemini. */
    suspend fun scanSchedule(resolver: ContentResolver, uri: Uri, zone: ZoneId): ScheduleScan {
        val tier = _state.value.subscription?.tier
        if (_state.value.demo || (tier != SubscriptionTier.PRO && tier != SubscriptionTier.BYOK)) {
            throw IntegrationException(IntegrationError.SCAN_REQUIRES_AI)
        }
        val jpeg = withContext(Dispatchers.Default) { compressForScan(resolver, uri) }
        val today = LocalDate.now(zone)
        return if (tier == SubscriptionTier.PRO) {
            integration.extractScheduleCloud(jpeg, today, zone).also { refreshQuietly() }
        } else {
            integration.extractScheduleByok(jpeg, today, zone)
        }
    }

    /**
     * Saves the ticked preview rows as weekly blocks, plus one-off .ics events when the user kept them, then
     * replans. Room triggers queue both for Cloud Sync.
     */
    internal fun saveScheduleDrafts(drafts: List<ScheduleDraft>, events: IcsImportPreview?, onSaved: () -> Unit) = change({
        showMessage("${drafts.size} jadwal tetap tersimpan" + (events?.let { " beserta ${it.events.size} acara" } ?: "") + ".")
        onSaved()
    }) { uid ->
        repository.addFixedSchedules(uid, drafts)
        events?.let { calendar.importIcs(uid, it.copy(weeklyBlocks = emptyList())) }
        true
    }

    private suspend fun refreshQuietly() {
        try {
            refreshSubscription()
        } catch (failure: CancellationException) {
            throw failure
        } catch (_: IntegrationException) {
            // Keep the valid result when refreshing the displayed quota is unavailable.
        }
    }

    private fun calibrated(course: String, difficulty: Int, minutes: Int, source: AnalysisSource, subtasks: List<String>): AnalysisSuggestion {
        val factor = _state.value.data?.let { PaceCalibration.factor(course, it.paceSamples()) }
        return AnalysisSuggestion(
            difficulty, PaceCalibration.adjustedMinutes(minutes, factor), source, minutes,
            factor?.let { (it * 100).roundToInt() }, subtasks,
        )
    }

    suspend fun analyze(
        mode: AnalyzerMode, title: String, course: String, description: String, deadlineAt: Long,
    ): AnalysisSuggestion {
        fun suggestion(difficulty: Int, minutes: Int, source: AnalysisSource, subtasks: List<String>) =
            calibrated(course, difficulty, minutes, source, subtasks)

        if (mode == AnalyzerMode.OFFLINE) {
            val result = OfflineAnalyzer.analyze(title, description, deadlineAt, System.currentTimeMillis())
            return suggestion(result.difficultyScore, result.estimatedMinutes, AnalysisSource.OFFLINE, result.subtasks)
        }
        val input = TaskAnalysisInput(title, course, description, Instant.ofEpochMilli(deadlineAt))
        val result = if (mode == AnalyzerMode.CLOUD) integration.analyzeCloud(input) else integration.analyzeByok(input)
        if (mode == AnalyzerMode.CLOUD) refreshQuietly()
        return suggestion(result.difficultyScore, result.estimatedMinutes, AnalysisSource.AI, result.subtasks)
    }

    fun chooseCourseColor(course: String, index: Int?) {
        val uid = _state.value.uid ?: return
        val store = colors ?: return
        val next = store.choose(uid, course, index)
        _state.update { if (it.uid == uid) it.copy(courseColors = next) else it }
    }

    /** Opens the package review for a link or code, or returns why the text cannot be imported. */
    fun reviewPackage(text: String): String? = try {
        _state.update { it.copy(pendingPackage = TaskPackages.decode(text)) }
        null
    } catch (failure: IllegalArgumentException) {
        failure.message?.takeIf { it.endsWith('.') } ?: "Kode paket tugas tidak valid."
    }

    fun dismissPackage() = _state.update { it.copy(pendingPackage = null) }

    /** Saves the reviewed package as a new task with all of its subtasks in one transaction. */
    fun importPackage(pack: TaskPackage, onSaved: () -> Unit) {
        val drafts = if (subtasksAvailable) pack.subtasks.map { SubtaskDraft(null, it, false) } else emptyList()
        saveTask(null, TaskInput(
            pack.title, pack.course, pack.description, pack.deadlineAt, pack.difficultyScore, pack.estimatedMinutes,
            AnalysisSource.OFFLINE, checklist = ChecklistChange(emptyList(), drafts).takeIf { drafts.isNotEmpty() },
        )) {
            _state.update { it.copy(pendingPackage = null) }
            showMessage("Tugas “${pack.title}” ditambahkan dari paket.")
            onSaved()
        }
    }

    /** RFC 5545 calendar of upcoming focus sessions, weekly fixed blocks, and calendar events. */
    fun exportIcs(): String {
        val workspace = requireNotNull(_state.value.data)
        val now = System.currentTimeMillis()
        val titles = workspace.tasks.associateBy { it.id }
        return IcsWriter.write(
            ZoneId.of(workspace.profile.zoneId), now,
            workspace.events.map {
                ExportEvent(it.id, it.title, it.startEpochDay, it.endEpochDay, it.startMinute, it.description, it.endMinute)
            },
            workspace.fixed.map { ExportBlock(it.id, it.label, it.dayOfWeek, it.startMinute, it.endMinute) },
            workspace.sessions.filter { it.state == WorkSessionState.PENDING && it.plannedEndAt > now }.mapNotNull { session ->
                titles[session.taskId]?.let { ExportSession(session.id, it.title, it.course, session.plannedStartAt, session.plannedEndAt) }
            },
        )
    }

    suspend fun exportBackup(): String {
        val uid = requireNotNull(_state.value.uid)
        val data = requireNotNull(backups).export(uid, _state.value.courseColors)
        return TazerBackup.encode(data, System.currentTimeMillis(), BuildConfig.VERSION_NAME)
    }

    suspend fun previewBackup(text: String): BackupPreview {
        val uid = requireNotNull(_state.value.uid)
        val data = withContext(Dispatchers.Default) { TazerBackup.decode(text) }
        return requireNotNull(backups).preview(uid, data)
    }

    fun restoreBackup(preview: BackupPreview, close: () -> Unit) = runAction {
        val uid = _state.value.uid
        if (uid != preview.ownerUid) {
            close()
            showMessage("Akun telah berubah. Pilih kembali file backup.")
            return@runAction
        }
        val counts = requireNotNull(backups).restore(uid, preview)
        val store = colors
        if (store != null) {
            val merged = preview.data.courseColors + store.read(uid)
            store.save(uid, merged)
            _state.update { if (it.uid == uid) it.copy(courseColors = merged) else it }
        }
        close()
        showMessage("Backup dipulihkan: ${counts.totalNew} item baru, ${counts.duplicates} duplikat dilewati.")
        rebuild(uid)
    }

    private fun change(onSaved: () -> Unit = {}, operation: suspend (String) -> Boolean) = runAction {
        val uid = _state.value.uid ?: return@runAction
        if (!operation(uid)) {
            showMessage("Perubahan tidak dapat disimpan. Buka ulang tugas atau jadwal.")
            return@runAction
        }
        onSaved()
        rebuild(uid)
    }

    private suspend fun enter(account: Account) {
        planner?.saveLocalMode(false)
        enter(account.uid.value, account.subscription, false)
    }

    private suspend fun enter(uid: String, subscription: Subscription?, demo: Boolean, guest: Boolean = false) {
        ownerJob?.cancel()
        syncJob?.cancel()
        online = false
        if (repository.observeProfile(uid).first() == null) {
            val zone = ZoneId.systemDefault().id.takeIf { it in ZoneId.getAvailableZoneIds() } ?: "Asia/Jakarta"
            repository.createDefaultProfile(uid, zone)
            if (demo && !guest) ensureDemoTasks(uid)
        }
        val cloudEnabled = cloud != null && CloudSync.uuid(uid)
        _state.update { it.copy(uid = uid, demo = demo, guest = guest, subscription = subscription, data = null, risks = emptyList(),
            planner = planner?.snapshot(uid, LocalDate.now().toEpochDay()) ?: PlannerSnapshot(),
            reminders = planner?.reminders() ?: ReminderSettings(),
            recovery = false, cloudSyncing = false, cloudStatus = if (cloudEnabled) "Menunggu koneksi." else null,
            courseColors = colors?.read(uid).orEmpty(),
            calendarFeed = feeds?.url(uid) != null, calendarFeedSyncedAt = feeds?.lastSyncAt(uid) ?: 0L) }
        focus.activate(uid)
        rebuild(uid)
        ownerJob = viewModelScope.launch {
            launch {
                combine(
                    combine(
                        repository.observeProfile(uid), subtaskRepository?.observe(uid) ?: flowOf(emptyList()),
                        routineRepository?.observe(uid) ?: flowOf(emptyList()),
                    ) { profile, subtasks, routines -> Triple(profile, subtasks, routines) },
                    repository.observeTasks(uid),
                    repository.observeFixedSchedules(uid), repository.observeWorkSessions(uid), calendar.observeEvents(uid),
                ) { (profile, subtasks, routines), tasks, fixed, sessions, events ->
                    profile?.let { Workspace(it, tasks, fixed, sessions, events, subtasks, routines) }
                }.collect { snapshot ->
                    _state.update { if (it.uid == uid) it.copy(data = snapshot) else it }
                    publishPlanner(uid)
                }
            }
            launch {
                while (true) {
                    val now = System.currentTimeMillis()
                    delay(60_000 - now % 60_000)
                    val refreshed = System.currentTimeMillis()
                    val current = _state.value
                    val zone = current.data?.profile?.let { ZoneId.of(it.zoneId) } ?: continue
                    _state.update { if (it.uid == uid) it.copy(now = refreshed) else it }
                    if (localDate(current.now, zone) != localDate(refreshed, zone)) rebuild(uid)
                }
            }
            launch {
                // Google Calendar feed: refresh when the app opens and then every 30 minutes while it stays open.
                delay(3_000L)
                while (true) {
                    if (_state.value.uid == uid) syncCalendarFeed(quiet = true)
                    delay(30 * 60_000L)
                }
            }
            if (cloudEnabled) {
                launch {
                    network.collect { connected ->
                        online = connected
                        if (connected) syncNow()
                        else _state.update { if (it.uid == uid) it.copy(cloudStatus = "Offline. Perubahan tersimpan di perangkat.") else it }
                    }
                }
                launch {
                    cloud.queuedChanges(uid).collect { dirty ->
                        if (dirty) {
                            delay(1_500)
                            if (_state.value.uid == uid && online) syncNow()
                        }
                    }
                }
                launch {
                    while (true) {
                        delay(5 * 60_000L)
                        if (_state.value.uid == uid && online) syncNow()
                    }
                }
            }
        }
        consumeFocusLink(uid)
    }

    private suspend fun rebuild(uid: String) {
        val now = System.currentTimeMillis()
        try {
            val plan = repository.rebuildPlan(uid, now)
            _state.update { if (it.uid == uid) it.copy(risks = plan.risks, now = now, planner = plannerSnapshot(uid)) else it }
            focus.sync(uid)
            focus.rescheduleReminders()
        } catch (failure: CancellationException) {
            throw failure
        } catch (_: Exception) {
            showMessage("Jadwal belum dapat dihitung ulang.")
        }
    }

    private suspend fun ensureDemoTasks(uid: String) {
        val tasks = repository.observeTasks(uid).first()
        if (tasks.isNotEmpty()) return
        val now = System.currentTimeMillis()
        val pending = "Makalah sistem operasi"
        val completed = "Presentasi basis data"
        for ((title, course) in listOf(pending to "Sistem Operasi", completed to "Basis Data")) {
            val deadline = now + Duration.ofDays(2).toMillis()
            val result = OfflineAnalyzer.analyze(title, "", deadline, now)
            val task = repository.createTask(uid, title, course, "", deadline, result.difficultyScore, result.estimatedMinutes, now)
            if (title == completed) repository.completeTask(uid, task.id, now)
        }
    }

    private fun runAction(action: suspend () -> Unit) {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true, message = null) }
        viewModelScope.launch {
            try {
                action()
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: IntegrationException) {
                reportIntegrationFailure(failure)
            } catch (_: IllegalArgumentException) {
                showMessage("Periksa isian sebelum menyimpan.")
            } catch (_: Exception) {
                showMessage("Terjadi masalah saat membaca atau menyimpan data.")
            } finally {
                _state.update { it.copy(busy = false) }
            }
        }
    }

    private fun plannerSnapshot(uid: String): PlannerSnapshot {
        val store = planner ?: return PlannerSnapshot()
        val profile = _state.value.data?.profile
        return store.snapshot(uid, LocalDate.now(currentZone()).toEpochDay(), profile?.activeStartMinute ?: 480, profile?.activeEndMinute ?: 1320)
    }

    private fun currentZone(): ZoneId =
        _state.value.data?.profile?.zoneId?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: ZoneId.systemDefault()

    // ---- v2.0.0 · Hari Ini planner -------------------------------------------------------------------------

    fun saveRoutine(id: String?, draft: RoutineDraft, onSaved: () -> Unit) = change(onSaved) { uid ->
        requireNotNull(routineRepository).save(uid, id, draft, System.currentTimeMillis())
        true
    }

    fun deleteRoutine(id: String, onDeleted: () -> Unit = {}) = change(onDeleted) { uid ->
        requireNotNull(routineRepository).delete(uid, id)
    }

    fun setRoutineActive(id: String, active: Boolean) = change { uid ->
        requireNotNull(routineRepository).setActive(uid, id, active)
    }

    /** Saves the transition buffer and re-slots flexible blocks right away. */
    fun saveBuffer(minutes: Int, onSaved: () -> Unit = {}) = change(onSaved) { uid ->
        requireNotNull(planner).saveBuffer(uid, minutes).also { publishPlanner(uid) }
    }

    fun saveKind(kind: UserKind) {
        val uid = _state.value.uid ?: return
        planner?.saveKind(uid, kind)
        publishPlanner(uid)
    }

    fun saveCategories(categories: List<String>) {
        val uid = _state.value.uid ?: return
        planner?.saveCategories(uid, categories)
        publishPlanner(uid)
    }

    /** Renames a category on tasks, routines, the custom list and its colour choice. */
    fun renameCategory(from: String, to: String) = change { uid ->
        val target = to.trim()
        requireNotNull(routineRepository).renameCategory(uid, from, target)
        planner?.let { store -> store.saveCategories(uid, store.categories(uid).map { if (it == from) target else it }) }
        colors?.let { store ->
            store.read(uid)[com.tazer.taskorganizer.domain.CourseColors.key(from)]?.let { index ->
                store.choose(uid, target, index)
                val next = store.choose(uid, from, null)
                _state.update { state -> if (state.uid == uid) state.copy(courseColors = next) else state }
            }
        }
        publishPlanner(uid)
        true
    }

    private fun publishPlanner(uid: String) {
        _state.update { if (it.uid == uid) it.copy(planner = plannerSnapshot(uid)) else it }
    }

    private fun updateDay(epochDay: Long, rebuildPlan: Boolean = true, change: (DayAdjustments) -> DayAdjustments) {
        val uid = _state.value.uid ?: return
        val store = planner ?: return
        store.saveDay(uid, epochDay, change(store.day(uid, epochDay)))
        publishPlanner(uid)
        if (rebuildPlan) viewModelScope.launch { rebuild(uid) }
    }

    private fun nowMinute(zone: ZoneId): Pair<Long, Int> {
        val now = Instant.ofEpochMilli(System.currentTimeMillis()).atZone(zone)
        return now.toLocalDate().toEpochDay() to now.hour * 60 + now.minute
    }

    /**
     * Atur Ulang → Ada Urusan Mendadak: a temporary block from now until [endAt]. Routines and focus work move
     * after it; fixed blocks never move. Progress of a running focus session is kept as with any interruption.
     */
    fun rescheduleUrgent(endAt: Long, onSaved: () -> Unit) {
        val zone = currentZone()
        val (today, minute) = nowMinute(zone)
        val end = Instant.ofEpochMilli(endAt).atZone(zone)
        val endMinute = if (end.toLocalDate().toEpochDay() > today) 1440 else end.hour * 60 + end.minute
        if (endMinute <= minute) {
            showMessage("Pilih jam selesai setelah sekarang.")
            return
        }
        updateDay(today, rebuildPlan = false) { it.copy(urgent = MinuteBlock(minute, endMinute), earliestMinute = endMinute) }
        deferFocus(endAt) {
            showMessage("Jadwal fleksibel digeser setelah urusan selesai.")
            onSaved()
        }
    }

    /** Atur Ulang → Mode Hari Ringan: non-critical routines and low-priority tasks move to tomorrow. */
    fun rescheduleLight(onSaved: () -> Unit) {
        val workspace = _state.value.data ?: return
        val (today, _) = nowMinute(currentZone())
        val day = LocalDate.ofEpochDay(today)
        val tomorrow = day.plusDays(1)
        val moved = workspace.routines.map { it.toSpec() }
            .filter { it.active && it.runsOn(day.dayOfWeek.value) && !it.critical && !it.runsOn(tomorrow.dayOfWeek.value) }
            .map { it.id }
        updateDay(today + 1, rebuildPlan = false) { it.copy(extraRoutines = it.extraRoutines + moved) }
        updateDay(today) { it.copy(light = true) }
        showMessage("Mode Hari Ringan aktif. Rutinitas non-kritis dan tugas prioritas rendah pindah ke besok.")
        onSaved()
    }

    /** Atur Ulang → Susun Ulang Otomatis: clears today's adjustments and re-slots what is not done from now on. */
    fun rescheduleAuto(onSaved: () -> Unit) {
        val workspace = _state.value.data ?: return
        val uid = _state.value.uid ?: return
        val (today, minute) = nowMinute(currentZone())
        val current = planner?.day(uid, today)
        val done = current?.doneRoutines.orEmpty()
        val started = current?.startedRoutines.orEmpty()
        val profile = workspace.profile
        val busy = (profile.busyUntilAt ?: 0L) > System.currentTimeMillis()
        updateDay(today, rebuildPlan = !busy) { DayAdjustments(earliestMinute = minute, doneRoutines = done, startedRoutines = started, mode = current?.mode) }
        if (busy) change { owner ->
            repository.saveProfile(owner, profile.zoneId, profile.activeStartMinute, profile.activeEndMinute, null)
            true
        }
        showMessage("Jadwal hari ini disusun ulang otomatis.")
        onSaved()
    }

    /** Geser one routine: to the next free slot after its current end, or to tomorrow. */
    fun shiftRoutine(id: String, currentEndMinute: Int, toTomorrow: Boolean) {
        val (today, _) = nowMinute(currentZone())
        if (toTomorrow) {
            updateDay(today + 1, rebuildPlan = false) { it.copy(extraRoutines = it.extraRoutines + id) }
            updateDay(today) { it.copy(skippedRoutines = it.skippedRoutines + id) }
            showMessage("Rutinitas dipindah ke besok.")
        } else {
            updateDay(today) { it.copy(routineNotBefore = it.routineNotBefore + (id to currentEndMinute.coerceAtMost(1440))) }
            showMessage("Rutinitas digeser ke slot berikutnya.")
        }
    }

    /** Geser one task: its focus work today starts after [afterAt], or tomorrow. */
    fun shiftTask(taskId: String, afterAt: Long, toTomorrow: Boolean) {
        val zone = currentZone()
        val (today, _) = nowMinute(zone)
        val at = if (toTomorrow) LocalDate.ofEpochDay(today + 1).atStartOfDay(zone).toInstant().toEpochMilli() else afterAt
        updateDay(today) { it.copy(taskNotBefore = it.taskNotBefore + (taskId to at)) }
        showMessage(if (toTomorrow) "Tugas dipindah ke besok." else "Tugas digeser ke slot berikutnya.")
    }

    fun setRoutineDone(id: String, epochDay: Long, done: Boolean) {
        updateDay(epochDay) { it.copy(doneRoutines = if (done) it.doneRoutines + id else it.doneRoutines - id) }
        _state.value.uid?.let { uid -> planner?.let { it.saveRoutineDone(uid, epochDay, it.day(uid, epochDay).doneRoutines.size) } }
        _state.value.uid?.let(::publishPlanner)
        if (done) viewModelScope.launch { focus.stopReminder("routine-$id-$epochDay") }
    }

    /** Mulai on a routine card (v2.0.2): the routine is under way, so its repeating reminders stop at once. */
    fun startRoutine(id: String, epochDay: Long) {
        updateDay(epochDay, rebuildPlan = false) { it.copy(startedRoutines = it.startedRoutines + id) }
        viewModelScope.launch { focus.stopReminder("routine-$id-$epochDay") }
    }

    /** `Mulai Sesi` on a reminder notification: stop its repeats, then refresh Hari Ini for a started routine. */
    fun startFromReminder(targetId: String) {
        viewModelScope.launch {
            focus.stopReminder(targetId)
            _state.value.uid?.let(::publishPlanner)
        }
    }

    /** Naikkan jadwal (v2.0.2): the one picked flexible block moves into a free slot of [epochDay]; fixed and events stay. */
    fun raiseSchedule(epochDay: Long, plan: com.tazer.taskorganizer.domain.RaisePlan) {
        val dayStart = LocalDate.ofEpochDay(epochDay).atStartOfDay(currentZone()).toInstant().toEpochMilli()
        updateDay(epochDay) { com.tazer.taskorganizer.domain.TimelineGaps.apply(it, plan, dayStart) }
        showMessage("Jadwal dinaikkan ke ${formatMinute(plan.newStart)}.")
    }

    /** Kembalikan: undoes Naikkan jadwal for these routines and tasks of [epochDay]. */
    fun restoreRaised(epochDay: Long, routineIds: Set<String>, taskIds: Set<String>) {
        updateDay(epochDay) { com.tazer.taskorganizer.domain.TimelineGaps.restore(it, routineIds, taskIds) }
        showMessage("Jadwal dikembalikan.")
    }

    // ---- v2.1.0 · Lagi Sibuk, Preset Hari, Refleksi Mingguan, Google Calendar -------------------------------

    /**
     * Lagi Sibuk / Jadwal Molor: one tap that pushes flexible routines and focus work after [mode]'s window and moves
     * what no longer fits to tomorrow. Fixed schedules and events never move. [undoBusy] restores the previous state.
     */
    fun busyShift(mode: BusyMode, onSaved: () -> Unit = {}) {
        val workspace = _state.value.data ?: return
        val uid = _state.value.uid ?: return
        val store = planner ?: return
        val zone = currentZone()
        val (today, minute) = nowMinute(zone)
        val day = LocalDate.ofEpochDay(today)
        val previousToday = store.day(uid, today)
        val previousTomorrow = store.day(uid, today + 1)
        val params = _state.value.planner.paramsFor(today)
        val outcome = BusyShift.apply(
            mode, day, minute, params.activeEndMinute,
            workspace.fixed.map { ScheduleRule(it.id, it.label, it.dayOfWeek, it.startMinute, it.endMinute) },
            workspace.events.map { it.toSpec() }, workspace.routines.map { it.toSpec() }, params.bufferMinutes,
            previousToday, previousTomorrow,
        )
        val resumeAt = if (outcome.busyUntilMinute >= 1440) day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        else day.atStartOfDay(zone).plusMinutes(outcome.busyUntilMinute.toLong()).toInstant().toEpochMilli()
        val undo = BusyUndo(today, previousToday, previousTomorrow, workspace.profile.busyUntilAt, outcome.movedToTomorrow.size)
        store.saveDay(uid, today + 1, outcome.tomorrow)
        store.saveDay(uid, today, outcome.today)
        publishPlanner(uid)
        deferFocus(resumeAt) {
            _state.update { it.copy(busyUndo = undo) }
            showMessage(
                if (outcome.movedToTomorrow.isEmpty()) "Jadwal fleksibel digeser. Jadwal Tetap dan Acara tetap di tempatnya."
                else "Jadwal digeser; ${outcome.movedToTomorrow.size} rutinitas pindah ke besok.",
            )
            onSaved()
        }
    }

    /** Kembalikan: undoes the last [busyShift]. */
    fun undoBusy() {
        val undo = _state.value.busyUndo ?: return
        val uid = _state.value.uid ?: return
        val store = planner ?: return
        val profile = _state.value.data?.profile ?: return
        store.saveDay(uid, undo.epochDay + 1, undo.tomorrow)
        store.saveDay(uid, undo.epochDay, undo.today)
        _state.update { it.copy(busyUndo = null) }
        publishPlanner(uid)
        change { owner ->
            repository.saveProfile(owner, profile.zoneId, profile.activeStartMinute, profile.activeEndMinute, undo.previousBusyUntil)
            true
        }
        showMessage("Jadwal dikembalikan seperti sebelum Lagi Sibuk.")
    }

    fun dismissBusyUndo() = _state.update { it.copy(busyUndo = null) }

    /** Preset Hari: [epochDay] null sets the default mode; otherwise just that date. Nothing is deleted. */
    fun setDayMode(epochDay: Long?, mode: DayMode) {
        val uid = _state.value.uid ?: return
        val store = planner ?: return
        if (epochDay == null) store.saveDefaultMode(uid, mode) else updateDay(epochDay, rebuildPlan = false) { it.copy(mode = mode) }
        publishPlanner(uid)
        viewModelScope.launch { rebuild(uid) }
    }

    /** Saran Kalibrasi: [factor] null turns the planner multiplier off. */
    fun applyCalibration(factor: Double?) {
        val uid = _state.value.uid ?: return
        planner?.saveCalibrationFactor(uid, factor ?: 1.0)
        publishPlanner(uid)
        viewModelScope.launch { rebuild(uid) }
        showMessage(if (factor == null) "Kalibrasi estimasi dimatikan." else "Kalibrasi ${(factor * 100).roundToInt()}% diterapkan ke Auto-Planner.")
    }

    /** Saves the private feed address on this device only; the address is never shown again in full. */
    fun saveCalendarFeed(raw: String, onSaved: () -> Unit = {}) {
        val uid = _state.value.uid ?: return
        if (feeds?.save(uid, raw) != true) {
            showMessage("Alamat harus berupa URL https atau webcal iCal (.ics) yang valid.")
            return
        }
        _state.update { it.copy(calendarFeed = true, calendarFeedSyncedAt = 0L) }
        onSaved()
        syncCalendarFeed()
    }

    fun removeCalendarFeed() {
        val uid = _state.value.uid ?: return
        feeds?.remove(uid)
        _state.update { it.copy(calendarFeed = false, calendarFeedSyncedAt = 0L) }
        showMessage("Langganan Google Calendar dihapus dari perangkat. Acara yang sudah diimpor tetap ada.")
    }

    /** Downloads the subscribed feed and imports it through the .ics pipeline; UID-based ids skip duplicates. */
    fun syncCalendarFeed(quiet: Boolean = false) {
        val uid = _state.value.uid ?: return
        val store = feeds ?: return
        val url = store.url(uid) ?: return
        if (_state.value.busy) return
        runAction {
            val bytes = try {
                store.download(url)
            } catch (failure: CancellationException) {
                throw failure
            } catch (_: Exception) {
                if (!quiet) showMessage("Google Calendar belum dapat dibaca dari ${CalendarFeedUrl.redact(url)}. Periksa koneksi atau alamat.")
                return@runAction
            }
            val preview = try {
                calendar.previewIcs(uid) { bytes.inputStream() }
            } catch (failure: CancellationException) {
                throw failure
            } catch (_: Exception) {
                if (!quiet) showMessage("Isi feed bukan kalender .ics yang valid.")
                return@runAction
            }
            val counts = calendar.importIcs(uid, preview)
            val now = System.currentTimeMillis()
            store.markSynced(uid, now)
            _state.update { it.copy(calendarFeedSyncedAt = now) }
            if (!quiet || counts.totalNew > 0) {
                showMessage("Google Calendar: ${counts.events} acara baru, ${counts.weeklyBlocks} blok baru, ${counts.duplicates} duplikat dilewati.")
            }
            if (counts.weeklyBlocks > 0) rebuild(uid)
        }
    }

    /** `+ Kustom (isi sendiri)... → Pakai`: keeps the new category for the next forms and sessions. */
    fun addCustomCategory(name: String) {
        val uid = _state.value.uid ?: return
        val store = planner ?: return
        val next = com.tazer.taskorganizer.domain.FormChoices.withCustomCategory(store.categories(uid), name) ?: return
        store.saveCategories(uid, next)
        publishPlanner(uid)
    }

    fun saveReminders(settings: ReminderSettings) {
        val store = planner ?: return
        store.saveReminders(settings)
        _state.update { it.copy(reminders = settings) }
        focus.rescheduleReminders()
    }

    private companion object {
        const val DEMO_UID = "tazer-demo-local"
        const val LOCAL_UID = "tazer-local-guest"
    }
}

internal fun Subtask.asDraft() = SubtaskDraft(id, title, completed)

private fun Workspace.paceSamples(): List<PaceSample> {
    val actualByTask = sessions.filter { it.state == WorkSessionState.DONE && it.startedAt != null }
        .groupingBy(WorkSession::taskId)
        .fold(0L) { total, session -> total + (session.actualWorkMs ?: 0L).coerceAtLeast(0L) }
    return tasks.filter { it.status == TaskStatus.DONE }.mapNotNull { task ->
        val actual = actualByTask[task.id] ?: return@mapNotNull null
        PaceSample(task.course, task.analyzerBaselineMinutes ?: task.initialEstimatedMinutes, actual)
    }
}

internal fun localDate(timestamp: Long, zone: ZoneId) = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()

private fun IntegrationException.rejectsSession() =
    code == IntegrationError.INVALID_AUTH || code == IntegrationError.EMAIL_UNVERIFIED
