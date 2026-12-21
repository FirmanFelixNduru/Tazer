package com.tazer.taskorganizer.ui

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import com.tazer.taskorganizer.data.CourseColorStore
import com.tazer.taskorganizer.data.SubtaskDraft
import com.tazer.taskorganizer.data.TazerBackup
import com.tazer.taskorganizer.domain.CourseColors
import com.tazer.taskorganizer.domain.IcsParser
import org.junit.Assert.assertFalse
import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.graphics.Bitmap
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.tazer.taskorganizer.data.AnalysisSource
import com.tazer.taskorganizer.data.SubtaskRepository
import com.tazer.taskorganizer.domain.BriefingKind
import com.tazer.taskorganizer.domain.BriefingSettings
import com.tazer.taskorganizer.integration.AndroidIntegration
import com.tazer.taskorganizer.timer.BriefingPreferences
import com.tazer.taskorganizer.timer.DailyBriefingAlarms
import java.io.FileOutputStream
import java.time.LocalDateTime
import org.junit.Assume.assumeTrue
import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.tazer.taskorganizer.MainActivity
import com.tazer.taskorganizer.BuildConfig
import com.tazer.taskorganizer.data.CalendarRepository
import com.tazer.taskorganizer.data.TaskRepository
import com.tazer.taskorganizer.data.TazerDatabase
import java.io.File
import com.tazer.taskorganizer.data.WorkSession
import com.tazer.taskorganizer.data.WorkSessionState
import com.tazer.taskorganizer.domain.FocusPresetMode
import com.tazer.taskorganizer.timer.FocusRuntime
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReleaseUiTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val automation = instrumentation.uiAutomation
    private var activity: Activity? = null

    private fun launch() {
        // Start from the 1.9.1 look and the demo login: blue accent, no saved local workspace.
        ThemePreference(context).saveAccent(TazerAccent.BLUE)
        com.tazer.taskorganizer.data.PlannerPreferences(context).saveLocalMode(false)
        activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        openWorkspace("Masuk sebagai demo")
    }

    /** Signs in through [login] when needed, then opens the Tugas tab (Hari Ini is the home tab since 2.0.0). */
    private fun openWorkspace(login: String) {
        waitFor("Workspace did not open") {
            findText("Belum Selesai") != null || navigationSelected("Hari Ini") || (clickText(login) && false)
        }
        waitFor("Tugas tab unavailable") { findText("Belum Selesai") != null || (openTab("Tugas") && false) }
    }

    /** Taps a bottom-bar tab; layer tags on Hari Ini can share the label, so the lowest node wins. */
    private fun openTab(label: String): Boolean {
        if (Build.VERSION.SDK_INT >= 34) automation.clearCache()
        return nodes { it.text?.toString() == label }.maxByOrNull { bounds(it).top }?.let(::tapNode) == true
    }

    private fun finish() {
        activity?.let { current -> instrumentation.runOnMainSync { current.finish() } }
        activity = null
    }

    @Test
    fun settingsShowsInstalledVersionAndUpdateCheckReturnsAStatus() {
        try {
            launch()
            openSettingsGroup("Tentang & Pembaruan", "Pembaruan aplikasi")
            waitFor("Installed version missing") { findText("Versi terpasang ${BuildConfig.VERSION_NAME}") != null || gentleScroll() }
            waitFor("Update check could not be tapped") { clickVisible("Cek Update") }
            waitFor("Update check did not return a result") {
                if (Build.VERSION.SDK_INT >= 34) automation.clearCache()
                nodes {
                    val value = it.text?.toString().orEmpty()
                    value.startsWith("Pembaruan belum bisa diperiksa.") || value == "Rilis publik belum tersedia." ||
                        value == "Aplikasi sudah versi terbaru." || value == "Batas permintaan GitHub tercapai. Coba lagi nanti." ||
                        value.startsWith("Versi ") && value.endsWith(" tersedia")
                }.isNotEmpty()
            }
        } finally {
            finish()
        }
    }

    @Test
    fun googleSignInIsReachableOnLoginScreen() {
        if (BuildConfig.SUPABASE_URL.isEmpty()) return
        try {
            activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
            waitFor("Google sign-in is missing or disabled") {
                var node = findText("Continue with Google")
                while (node != null && !node.isClickable) node = node.up
                node?.isEnabled == true
            }
        } finally {
            finish()
        }
    }

    @Test
    fun loginOffersSignInSignUpGoogleAndRendersNeumorphicInLightAndDark() {
        if (BuildConfig.SUPABASE_URL.isEmpty()) return
        val preference = ThemePreference(context)
        val original = preference.read()
        val integration = AndroidIntegration(context)
        val remembered = integration.rememberSession
        try {
            for (mode in listOf(TazerThemeMode.LIGHT, TazerThemeMode.DARK)) {
                preference.save(mode)
                activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
                waitFor("Login screen did not open") { findText("Welcome Back") != null }
                for (label in listOf("Sign in to continue", "Email", "Password", "Remember Me", "Forgot Password?",
                    "Sign In", "Sign Up", "OR CONTINUE WITH", "Continue with Google")) {
                    waitFor("$label missing on login") { nodes { hasText(it, label) }.isNotEmpty() }
                }
                assertEquals("Only Google is offered as a social login", 0,
                    nodes { hasText(it, "Discord") || hasText(it, "Facebook") }.size)
                val signIn = requireNotNull(findText("Sign In"))
                val signUp = requireNotNull(findText("Sign Up"))
                assertTrue("Sign Up sits directly below Sign In", bounds(signUp).top > bounds(signIn).bottom)
                val screenshot = requireNotNull(automation.takeScreenshot())
                try {
                    val canvas = screenshot.getPixel(4, screenshot.height / 2)
                    val expected = if (mode == TazerThemeMode.LIGHT) 0xFFEDF2FB.toInt() else 0xFF141923.toInt()
                    assertTrue("Canvas follows the ${mode.label} token", listOf(16, 8, 0).all { shift ->
                        kotlin.math.abs((expected shr shift and 0xFF) - (canvas shr shift and 0xFF)) <= 24
                    })
                    var button: AccessibilityNodeInfo? = signIn
                    while (button != null && !button.isClickable) button = button.up
                    val pill = bounds(requireNotNull(button))
                    val fill = screenshot.getPixel(pill.left + pill.width() / 5, pill.centerY())
                    assertTrue("Sign In is a royal-blue gradient", (fill and 0xFF) > (fill shr 16 and 0xFF) + 60)
                } finally { screenshot.recycle() }
                if (mode == TazerThemeMode.LIGHT) {
                    waitFor("Remember Me unavailable") { clickText("Remember Me") }
                    waitFor("Remember Me did not turn off") { !AndroidIntegration(context).rememberSession }
                    waitFor("Remember Me unavailable") { clickText("Remember Me") }
                    waitFor("Remember Me did not turn back on") { AndroidIntegration(context).rememberSession }
                    waitFor("Theme toggle unavailable") { clickText("Ganti ke tema gelap") }
                    waitFor("Theme toggle did not save Dark") { ThemePreference(context).read() == TazerThemeMode.DARK }
                }
                finish()
            }
        } finally {
            finish()
            preference.save(original)
            runBlocking { integration.setRememberSession(remembered) }
        }
    }

    @Test
    fun themeChoicesPersistAcrossActivityRestart() {
        val preference = ThemePreference(context)
        val original = preference.read()
        try {
            launch()
            for (mode in TazerThemeMode.entries) {
                openSettingsGroup("Tampilan & Personalisasi", "Tema")
                waitFor("Theme choice ${mode.label} unavailable") { clickText(mode.label) }
                waitFor("Theme choice was not saved") { ThemePreference(context).read() == mode }
                finish()
                launch()
                openSettingsGroup("Tampilan & Personalisasi", "Tema")
                waitFor("${mode.label} was not selected after restart") { isChoiceSelected(mode.label) }
                assertEquals(mode, ThemePreference(context).read())
            }
        } finally {
            finish()
            preference.save(original)
        }
    }

    @Test
    fun statisticsUsesRoomHistoryAndRendersInLightAndDark() = runBlocking {
        val database = TazerDatabase.getInstance(context)
        val tasks = TaskRepository(database)
        val preference = ThemePreference(context)
        val original = preference.read()
        val course = "Statistik QA " + UUID.randomUUID().toString().take(8)
        var taskId: String? = null
        try {
            launch() // Establishes the existing demo owner and profile.
            val now = System.currentTimeMillis()
            val ended = now - 5 * 60_000L
            val started = ended - 40 * 60_000L
            val task = tasks.createTask(UID, course, course, "", now + 60_000L, 2, 30, started)
            taskId = task.id
            database.tazerDao().insertSession(WorkSession(
                UUID.randomUUID().toString(), task.id, UID, WorkSessionState.DONE, started, ended, 40,
                started, ended, ended - started, null, null, null, null, 0L,
            ))
            assertTrue(tasks.completeTask(UID, task.id, ended))
            for (mode in listOf(TazerThemeMode.LIGHT, TazerThemeMode.DARK)) {
                finish()
                preference.save(mode)
                launch()
                waitFor("Statistics navigation unavailable") { clickText("Statistik") }
                waitFor("Weekly chart did not open") {
                    if (Build.VERSION.SDK_INT >= 34) automation.clearCache()
                    findText("Fokus harian") != null
                }
                val screenshot = requireNotNull(automation.takeScreenshot())
                try {
                    // The neumorphic canvas: #EDF2FB in Light, #141923 in Dark.
                    assertEquals(if (mode == TazerThemeMode.LIGHT) 0xFFEDF2FB.toInt() else 0xFF141923.toInt(),
                        screenshot.getPixel(4, screenshot.height / 8))
                    // The floating bottom bar is raised: light highlight above-left, cool shade below-right.
                    val bar = bottomBar()
                    val highlight = screenshot.getPixel(bar.left + 24, bar.top - 14)
                    val shade = screenshot.getPixel(bar.right - 24, bar.bottom + 14)
                    fun luma(color: Int) = (color shr 16 and 0xFF) * 3 + (color shr 8 and 0xFF) * 6 + (color and 0xFF)
                    assertTrue("Neumorphic shadows render in ${mode.label}", luma(shade) + 12 < luma(highlight))
                } finally { screenshot.recycle() }
                waitFor("Estimate accuracy for the Room fixture is missing") {
                    find { it.text?.toString()?.startsWith("Akurasi estimasi") == true } != null || scrollUp()
                }
                waitFor("Room focus course is missing from statistics") { findText(course) != null || scrollUp() }
            }
        } finally {
            taskId?.let { tasks.deleteTask(UID, it) }
            finish()
            preference.save(original)
        }
    }

    @Test
    fun focusPresetPersistsWithDndPermissionFallback() = runBlocking {
        launch()
        val focus = FocusRuntime.get(context)
        val previous = focus.focusSettings()
        val policyAccess = focus.hasDndAccess()
        if (policyAccess) setDndTestAccess(false)
        try {
            openSettingsGroup("Jadwal & Auto-Planner", "Pengaturan fokus")
            waitFor("Focus settings button unavailable") { clickVisible("Pengaturan fokus") }
            waitFor("Focus settings dialog did not open") { findText("Durasi fokus dan jeda") != null }
            val pomodoro = "Pomodoro · 25 mnt fokus, 5 mnt jeda"
            waitFor("Pomodoro could not be selected") { clickText(pomodoro) }
            if (findText("Buka akses Jangan Ganggu") == null) {
                waitFor("DND opt-in unavailable") { clickText("Jangan Ganggu saat fokus") || scrollUp() }
            }
            waitFor("DND permission explanation missing") {
                if (Build.VERSION.SDK_INT >= 34) automation.clearCache()
                findText("Buka akses Jangan Ganggu") != null || scrollUp()
            }
            assertEquals(android.provider.Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS, focus.dndSettingsIntent().action)
            waitFor("Focus preference could not be saved") { clickText("Simpan") }
            waitFor("Focus preferences were not applied") {
                focus.focusSettings().preset.mode == FocusPresetMode.POMODORO && focus.focusSettings().dndEnabled
            }
            finish()
            launch()
            assertEquals(25, focus.focusSettings().preset.workMinutes)
            assertEquals(5, focus.focusSettings().preset.breakMinutes)
            assertTrue(focus.focusSettings().dndEnabled)
            waitFor("Schedule navigation unavailable") { openTab("Hari Ini") }
            waitFor("Schedule did not show the selected rhythm") {
                if (Build.VERSION.SDK_INT >= 34) automation.clearCache()
                findText("Pomodoro · 25 mnt fokus · 5 mnt jeda") != null
            }
        } finally {
            focus.saveFocusSettings(previous)
            if (policyAccess) setDndTestAccess(true)
            finish()
        }
    }

    private fun setDndTestAccess(granted: Boolean) {
        val command = if (granted) "allow_dnd" else "disallow_dnd"
        android.os.ParcelFileDescriptor.AutoCloseInputStream(
            automation.executeShellCommand("cmd notification $command ${context.packageName}"),
        ).use { it.readBytes() }
    }

    @Test
    fun taskDeadlineSpinnerChangesAndAppliesTime() {
        try {
            launch()
            waitFor("Add task unavailable") { clickText("Tambah tugas") }
            waitFor("Deadline time control unavailable") {
                val control = find { it.contentDescription?.toString()?.startsWith("Pilih jam ") == true }
                control != null && bounds(control).bottom <= context.resources.displayMetrics.heightPixels * .8f || scrollUp()
            }
            val before = requireNotNull(find { it.contentDescription?.toString()?.startsWith("Pilih jam ") == true })
                .contentDescription.toString()
            assertTrue(clickVisible(before))
            waitFor("Time dialog missing") { findText("Pilih jam") != null }
            waitFor("Native hour and minute wheels missing") { nodes { it.className?.toString() == "android.widget.NumberPicker" }.size == 2 }
            val wheels = nodes { it.className?.toString() == "android.widget.NumberPicker" }.sortedBy { bounds(it).left }
            // Tap below each wheel's center, the native increment region.
            wheels.forEach { wheel ->
                val rect = bounds(wheel)
                tap(rect.exactCenterX(), rect.top + rect.height() * .82f)
                SystemClock.sleep(500)
            }
            waitFor("Apply time unavailable") { clickText("Terapkan") }
            waitFor("Updated deadline time was not applied") {
                val after = find { it.contentDescription?.toString()?.startsWith("Pilih jam ") == true }?.contentDescription?.toString()
                after != null && after != before
            }
            assertNotEquals(before, requireNotNull(find { it.contentDescription?.toString()?.startsWith("Pilih jam ") == true }).contentDescription.toString())
        } finally { finish() }
    }

    @Test
    fun calendarShowsDotsForSingleAndMultiDayEventsAndListsThemInAgenda() = runBlocking {
        val database = TazerDatabase.getInstance(context)
        val tasks = TaskRepository(database)
        val calendar = CalendarRepository(database)
        val token = UUID.randomUUID().toString().take(8)
        val singleTitle = "Single $token"
        val spanTitle = "Span $token"
        var fixtureIds: List<String> = emptyList()
        try {
            launch()
            val profile = requireNotNull(tasks.observeProfile(UID).first())
            val today = LocalDate.now(ZoneId.of(profile.zoneId))
            val monday = today.withDayOfMonth(1).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY))
            assertTrue(calendar.saveEvent(UID, null, singleTitle, monday.toEpochDay(), monday.toEpochDay(), null, ""))
            assertTrue(calendar.saveEvent(UID, null, spanTitle, monday.plusDays(1).toEpochDay(), monday.plusDays(3).toEpochDay(), null, ""))
            fixtureIds = calendar.observeEvents(UID).first().filter { it.title == singleTitle || it.title == spanTitle }.map { it.id }
            assertEquals(2, fixtureIds.size)
            waitFor("Calendar unavailable") { openTab("Kalender") }
            // Month mode: every covered date carries a dot (counted in its description), never a clipped text pill.
            for (offset in 0L..3L) {
                val label = DayFormat.format(monday.plusDays(offset))
                waitFor("Dot for $label missing") {
                    nodes { it.contentDescription?.toString()?.startsWith(label) == true &&
                        it.contentDescription?.toString()?.contains(" agenda") == true }.isNotEmpty()
                }
            }
            assertTrue(nodes { it.viewIdResourceName == "calendar-event-pill" || it.viewIdResourceName == "calendar-event-span" }.isEmpty())
            // The selected date lists its agenda below the grid.
            val mondayLabel = DayFormat.format(monday)
            waitFor("Monday cell unavailable") {
                nodes { it.contentDescription?.toString()?.startsWith(mondayLabel) == true }.firstOrNull()?.let(::tapNode) == true
            }
            waitFor("Selected date agenda missing $singleTitle") { findText(singleTitle) != null || gentleScroll() }
            // Agenda mode: the whole month in order; the multi-day event shows once per day it covers.
            waitFor("Agenda mode unavailable") { clickText("Agenda") || gentleScroll(upward = true) }
            waitFor("Agenda row for the multi-day event missing") {
                nodes { it.text?.toString()?.endsWith("· $spanTitle") == true }.isNotEmpty() || gentleScroll()
            }
            val span = requireNotNull(nodes { it.text?.toString()?.endsWith("· $spanTitle") == true }.firstOrNull())
            assertTrue("Agenda row should open its event", tapNode(span))
            waitFor("Event editor did not open") { findText("Edit acara") != null }
        } finally {
            finish()
            // Include partially-created fixtures if an assertion fails during setup.
            calendar.observeEvents(UID).first().filter { it.id in fixtureIds || it.title == singleTitle || it.title == spanTitle }
                .forEach { calendar.deleteEvent(UID, it.id) }
        }
    }

    @Test
    fun hariIniPlusIsTheOnlyScheduleDoorAndKalenderStaysClean() {
        try {
            launch()
            waitFor("Hari Ini unavailable") { openTab("Hari Ini") && navigationSelected("Hari Ini") }
            assertEquals("Focus settings must not repeat on Hari Ini", null, findText("Pengaturan fokus"))
            waitFor("Hari Ini + button unavailable") { clickText("Tambah ke jadwal") }
            waitFor("Hari Ini + menu missing") {
                findText("TAMBAH JADWAL") != null && listOf("Jadwal Rutinitas", "Acara", "Jadwal Tetap").all { label ->
                    nodes { it.viewIdResourceName == "add-option-$label" }.isNotEmpty()
                }
            }
            waitFor("Routine page did not open") { clickText("Jadwal Rutinitas") && findText("Tambah rutinitas") != null }
            waitFor("Back unavailable") { clickText("Kembali") }
            openScheduleOption("Acara")
            waitFor("Events page did not open") { findText("Judul acara") != null }
            assertEquals("The events page is manual only", null, findText("Tambah Jadwal Tetap"))
            assertEquals(null, findText("Impor .csv"))
            waitFor("Back unavailable") { clickText("Kembali") }
            openScheduleOption("Jadwal Tetap")
            waitFor("Fixed page dropdown missing") { clickText("Tambah Jadwal Tetap") }
            for (option in listOf("Input Manual", "Impor .ics", "Impor .csv", "Impor .xlsx (Excel)", "Foto / Screenshot Jadwal")) {
                waitFor("Dropdown option $option missing") { nodes { hasText(it, option) }.isNotEmpty() }
            }
            for (icon in listOf("Ikon file CSV", "Ikon spreadsheet Excel")) {
                waitFor("Vector icon $icon missing") { nodes { it.contentDescription?.toString()?.contains(icon) == true }.isNotEmpty() }
            }
            assertEquals("CSV and Excel must be drawn icons, not text badges", 0, nodes {
                it.text?.toString() in setOf("CSV", "XLS", "XLSX")
            }.size)
            automation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK)
            waitFor("Back unavailable") { clickText("Kembali") }

            // Kalender has no + at all; Tugas keeps its own + for tasks only.
            waitFor("Calendar unavailable") { openTab("Kalender") && navigationSelected("Kalender") }
            waitFor("Calendar bar missing") { findText("Agenda") != null }
            assertEquals("Kalender must not show a duplicate +", null, find { it.contentDescription?.toString() == "Tambah ke jadwal" })
            assertEquals(null, find { it.viewIdResourceName == "add-fab" })
            assertEquals("Calendar no longer imports weekly schedules", null, findText("Impor .ics"))
            waitFor("Tugas unavailable") { openTab("Tugas") && navigationSelected("Tugas") }
            waitFor("Tugas + missing") { find { it.contentDescription?.toString() == "Tambah tugas" } != null }

            openSettingsGroup("Jadwal & Auto-Planner", "Pengaturan fokus")
            var focusButtons = 0
            repeat(12) {
                assertEquals("Settings no longer manages weekly schedules", null, findText("Tambah jadwal tetap"))
                focusButtons = maxOf(focusButtons, nodes { it.text?.toString() == "Pengaturan fokus" }.size)
                if (findText("Jam aktif") != null) return@repeat
                gentleScroll()
            }
            assertEquals("Focus settings appear exactly once in Settings", 1, focusButtons)
        } finally {
            finish()
        }
    }

    @Test
    fun settingsGroupsStartClosedWithLiveSummariesAndOpenOneByOne() {
        try {
            launch()
            waitFor("Settings unavailable") { findText("Tampilan & Personalisasi") != null || (clickText("Pengaturan") && false) }
            val groups = listOf("Tampilan & Personalisasi", "Jadwal & Auto-Planner", "Notifikasi & Pengingat", "Akun & Sinkronisasi",
                "Tentang & Pembaruan")
            waitFor("All five groups must fit on one screen") { groups.all { findText(it) != null } }
            val screen = context.resources.displayMetrics.heightPixels
            assertTrue(groups.all { bounds(requireNotNull(findText(it))).bottom < screen })
            assertEquals("Groups start closed", null, findText("Tema"))
            waitFor("Live summaries missing") {
                nodes { it.text?.toString()?.contains("Aksen ") == true }.isNotEmpty() &&
                    nodes { it.text?.toString()?.startsWith("Jeda ") == true }.isNotEmpty() &&
                    nodes { it.text?.toString() == "Tazer v${BuildConfig.VERSION_NAME} · Cek Update GitHub Releases" }.isNotEmpty()
            }
            openSettingsGroup("Tampilan & Personalisasi", "Tema")
            waitFor("Group state missing") { Build.VERSION.SDK_INT < 30 || find { it.stateDescription?.toString() == "Terbuka" } != null }
            waitFor("Close unavailable") { clickVisible("Tampilan & Personalisasi") }
            waitFor("Group did not close") { findText("Tema") == null }
        } finally {
            finish()
        }
    }

    @Test
    fun fourTabBarGearBackAndPrimaryActionsUseTheRoyalBlueFillInLightAndDark() {
        val preference = ThemePreference(context)
        val original = preference.read()
        fun isRoyalBlue(color: Int) = (color and 0xFF) > 200 && (color shr 16 and 0xFF) < 90 && (color shr 8 and 0xFF) < 140
        fun fillAt(node: AccessibilityNodeInfo): Int {
            val rect = bounds(node)
            val shot = requireNotNull(automation.takeScreenshot())
            try { return shot.getPixel(rect.left + 8, rect.centerY()) } finally { shot.recycle() }
        }
        fun clickable(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
            var current = node
            while (current != null && !current.isClickable) current = current.up
            return current
        }
        try {
            for (mode in listOf(TazerThemeMode.LIGHT, TazerThemeMode.DARK)) {
                preference.save(mode)
                launch()
                val bar = bottomBar()
                val tabs = nodes { it.text?.toString() in setOf("Hari Ini", "Tugas", "Kalender", "Statistik", "Pengaturan") && bounds(it).top >= bar.top }
                    .sortedBy { bounds(it).left }.map { it.text.toString() }
                assertEquals("Bottom bar keeps four tabs", listOf("Hari Ini", "Tugas", "Kalender", "Statistik"), tabs)
                val gear = requireNotNull(find { it.contentDescription?.toString() == "Pengaturan" })
                val minimum = 48 * context.resources.displayMetrics.density - 1
                assertTrue("Gear target is 48 dp", bounds(gear).width() >= minimum && bounds(gear).height() >= minimum)
                assertTrue("Gear uses the royal-blue fill in ${mode.label}", isRoyalBlue(fillAt(gear)))
                waitFor("Gear did not open Settings") { clickText("Pengaturan") && findText("Tampilan & Personalisasi") != null }
                if (mode == TazerThemeMode.LIGHT) {
                    openSettingsGroup("Tampilan & Personalisasi", "Tema")
                    waitFor("Theme segments missing") { findText("System") != null }
                    assertEquals(null, findText("System Default"))
                }
                val back = requireNotNull(find { it.contentDescription?.toString() == "Kembali" })
                assertTrue("Back uses the royal-blue fill in ${mode.label}", isRoyalBlue(fillAt(back)))
                waitFor("Back did not return to Tugas") { clickText("Kembali") && findText("Belum Selesai") != null }
                waitFor("Add task unavailable") { clickText("Tambah tugas") }
                waitFor("Editor did not open") { findText("Deadline") != null || gentleScroll() }
                val time = waitForNode("Deadline time button missing") { clickable(find { it.contentDescription?.toString()?.startsWith("Pilih jam") == true }) }
                assertTrue("Deadline time is royal blue in ${mode.label}", isRoyalBlue(fillAt(time)))
                val date = waitForNode("Deadline date button missing") {
                    clickable(find { Regex("^\\p{L}{3}, \\d{1,2} ").containsMatchIn(it.text?.toString().orEmpty()) })
                }
                assertTrue("Deadline date is royal blue in ${mode.label}", isRoyalBlue(fillAt(date)))
                val importButton = waitForNode("Impor Paket Tugas missing") { clickable(findText("Impor Paket Tugas")) ?: run { gentleScroll(upward = true); null } }
                assertTrue("Impor Paket Tugas is royal blue in ${mode.label}", isRoyalBlue(fillAt(importButton)))
                finish()
            }
        } finally {
            finish()
            preference.save(original)
        }
    }

    @Test
    fun editingASavedEventShowsItsFormAndSavedCardWithoutCrashing() = runBlocking {
        val calendar = CalendarRepository(TazerDatabase.getInstance(context))
        val title = "Acara ubah " + UUID.randomUUID().toString().take(6)
        try {
            launch()
            val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
            assertTrue(calendar.saveEvent(UID, null, title, today, today, 9 * 60, "", 10 * 60, 2))
            openScheduleOption("Acara")
            // Editing a saved event puts its form and its saved card on the same list.
            waitFor("Event edit action missing", 30_000L) { clickVisible("Edit $title") }
            // The form and the saved card for the same event share one page; their list keys must differ.
            waitFor("Events page did not open for $title") { findText("Simpan Acara") != null || gentleScroll() || gentleScroll(upward = true) }
            waitFor("Saved card missing for $title") { findText("Hapus $title") != null || gentleScroll() }
            assertEquals("Edited page still on screen", true, findText("Acara") != null)
        } finally {
            calendar.observeEvents(UID).first().filter { it.title == title }.forEach { calendar.deleteEvent(UID, it.id) }
            finish()
        }
    }

    @Test
    fun eventsPageSavesAManualEventWithEndTimeAndColour() = runBlocking {
        val calendar = CalendarRepository(TazerDatabase.getInstance(context))
        val title = "Acara " + UUID.randomUUID().toString().take(6)
        try {
            launch()
            openScheduleOption("Acara")
            setText("Judul acara", title)
            waitFor("Colour choice unavailable") { clickVisible("Warna Biru") }
            waitFor("Save unavailable") { clickVisible("Simpan Acara") }
            waitFor("Event was not saved") { runBlocking { calendar.observeEvents(UID).first().any { it.title == title } } }
            val saved = calendar.observeEvents(UID).first().first { it.title == title }
            assertEquals(Triple(9 * 60, 10 * 60, 1), Triple(saved.startMinute, saved.endMinute, saved.colorIndex))
            waitFor("Saved list missing the event") { findText(title) != null || gentleScroll() }
        } finally {
            calendar.observeEvents(UID).first().filter { it.title == title }.forEach { calendar.deleteEvent(UID, it.id) }
            finish()
        }
    }

    @Test
    fun fixedPageManualInputSavesOneBlockPerRepeatingDay() = runBlocking {
        val dao = TazerDatabase.getInstance(context).tazerDao()
        val title = "Manual " + UUID.randomUUID().toString().take(6)
        try {
            openFixedPage()
            waitFor("Dropdown unavailable") { clickText("Tambah Jadwal Tetap") }
            waitFor("Manual option unavailable") { clickText("Input Manual") }
            setText("Nama jadwal (kuliah, kerja, dll.)", title)
            waitFor("Wednesday chip unavailable") { clickVisible("Rabu") }
            waitFor("Save unavailable") { clickVisible("Simpan Jadwal") }
            waitFor("Two weekly blocks were not saved") { runBlocking { dao.findFixedSchedules(UID).count { it.label == title } == 2 } }
            assertEquals(setOf(1, 3), dao.findFixedSchedules(UID).filter { it.label == title }.map { it.dayOfWeek }.toSet())
        } finally {
            dao.findFixedSchedules(UID).filter { it.label == title }.forEach { dao.deleteFixedSchedule(UID, it.id) }
            finish()
        }
    }

    @Test
    fun icsCsvAndXlsxImportsShareOnePreviewWithDuplicatesAndClashes() = runBlocking {
        val database = TazerDatabase.getInstance(context)
        val calendar = CalendarRepository(database)
        val dao = database.tazerDao()
        val tag = UUID.randomUUID().toString().take(6)
        val ics = File(context.cacheDir, "fixed-$tag.ics").apply {
            writeText("BEGIN:VCALENDAR\r\nVERSION:2.0\r\nBEGIN:VEVENT\r\nUID:$tag-event\r\nDTSTART;VALUE=DATE:20261126\r\n" +
                "SUMMARY:Ics acara $tag\r\nEND:VEVENT\r\nBEGIN:VEVENT\r\nUID:$tag-weekly\r\nDTSTART:20261126T090000\r\n" +
                "DTEND:20261126T100000\r\nSUMMARY:Ics kuliah $tag\r\nRRULE:FREQ=WEEKLY\r\nEND:VEVENT\r\nEND:VCALENDAR\r\n")
        }
        val csv = File(context.cacheDir, "fixed-$tag.csv").apply {
            writeText("Mata Kuliah;Hari;Jam;Ruang\nCsv basis $tag;Senin;08:00-09:40;B-201\nCsv basis $tag;Senin;08:00-09:40;B-201\n" +
                "Csv algo $tag;Senin;09:00-10:30;Lab 2\n")
        }
        val xlsx = File(context.cacheDir, "fixed-$tag.xlsx").apply {
            java.util.zip.ZipOutputStream(outputStream()).use { zip ->
                zip.putNextEntry(java.util.zip.ZipEntry("xl/worksheets/sheet1.xml"))
                zip.write(("<worksheet><sheetData>" +
                    "<row r=\"1\"><c r=\"A1\" t=\"inlineStr\"><is><t>Nama</t></is></c><c r=\"B1\" t=\"inlineStr\"><is><t>Hari</t></is></c>" +
                    "<c r=\"C1\" t=\"inlineStr\"><is><t>Mulai</t></is></c><c r=\"D1\" t=\"inlineStr\"><is><t>Selesai</t></is></c></row>" +
                    "<row r=\"2\"><c r=\"A2\" t=\"inlineStr\"><is><t>Xlsx statistik $tag</t></is></c><c r=\"B2\" t=\"inlineStr\"><is><t>Sabtu</t></is></c>" +
                    "<c r=\"C2\"><v>0.3125</v></c><c r=\"D2\"><v>0.38194444444444442</v></c></row>" +
                    "</sheetData></worksheet>").toByteArray())
                zip.closeEntry()
            }
        }
        fun pick(file: File): Instrumentation.ActivityMonitor = instrumentation.addMonitor(
            IntentFilter(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); addDataType("*/*") },
            Instrumentation.ActivityResult(Activity.RESULT_OK, Intent().setData(Uri.fromFile(file))), true,
        )
        fun importFrom(option: String, file: File, check: () -> Unit, saveLabel: String) {
            val monitor = pick(file)
            try {
                waitFor("Dropdown unavailable") { clickText("Tambah Jadwal Tetap") }
                waitFor("$option unavailable") { clickText(option) }
                waitFor("Picker for $option not requested") { monitor.hits > 0 }
                waitFor("Unified preview for $option missing") { nodes { it.text?.toString()?.startsWith("Pratinjau impor") == true }.isNotEmpty() }
                check()
                waitFor("$saveLabel unavailable") { clickVisible(saveLabel) }
                waitFor("Preview did not close") { nodes { it.text?.toString()?.startsWith("Pratinjau impor") == true }.isEmpty() }
            } finally {
                instrumentation.removeMonitor(monitor)
            }
        }
        try {
            openFixedPage()
            importFrom("Impor .ics", ics, {
                waitFor("ICS row missing") { findText("Ics kuliah $tag") != null }
                waitFor("Events toggle missing") { findText("Juga impor 1 acara sekali ke Kalender") != null }
            }, "Simpan 1 Jadwal Terpilih")
            waitFor("ICS rows not saved") { runBlocking { dao.findFixedSchedules(UID).any { it.label == "Ics kuliah $tag" } } }
            assertEquals(1, calendar.observeEvents(UID).first().count { it.title == "Ics acara $tag" })

            importFrom("Impor .csv", csv, {
                waitFor("Duplicate summary missing") { nodes { it.text?.toString()?.contains("1 duplikat dilewati") == true }.isNotEmpty() }
                waitFor("Clash warning missing") { nodes { it.text?.toString()?.startsWith("Bentrok dengan") == true }.isNotEmpty() }
                waitFor("Duplicate row label missing") { findText("Sudah tersimpan, dilewati") != null }
            }, "Simpan 2 Jadwal Terpilih")
            waitFor("CSV rows not saved") { runBlocking { dao.findFixedSchedules(UID).count { it.label.startsWith("Csv ") && it.label.endsWith(tag) } == 2 } }

            importFrom("Impor .xlsx (Excel)", xlsx, {
                waitFor("XLSX row missing") { findText("Xlsx statistik $tag") != null && findText("Sabtu · 07:30 – 09:10") != null }
            }, "Simpan 1 Jadwal Terpilih")
            waitFor("XLSX row not saved") { runBlocking { dao.findFixedSchedules(UID).any { it.label == "Xlsx statistik $tag" && it.startMinute == 450 } } }

            importFrom("Impor .csv", csv, {
                waitFor("Re-import should mark every row as saved") { nodes { it.text?.toString()?.contains("3 duplikat dilewati") == true }.isNotEmpty() }
            }, "Batal")
            assertEquals(2, dao.findFixedSchedules(UID).count { it.label.startsWith("Csv ") && it.label.endsWith(tag) })
        } finally {
            dao.findFixedSchedules(UID).filter { it.label.endsWith(tag) }.forEach { dao.deleteFixedSchedule(UID, it.id) }
            calendar.observeEvents(UID).first().filter { it.title.endsWith(tag) }.forEach { calendar.deleteEvent(UID, it.id) }
            listOf(ics, csv, xlsx).forEach(File::delete)
            finish()
        }
    }

    @Test
    fun timetablePhotoFillsTheSamePreviewFromTheMockBackend() = runBlocking {
        assumeTrue("Needs the loopback mock backend", AndroidIntegration(context).mockEnabled)
        val dao = TazerDatabase.getInstance(context).tazerDao()
        val image = File(context.cacheDir, "scan").apply { mkdirs() }.resolve("krs-test.png")
        FileOutputStream(image).use { output ->
            Bitmap.createBitmap(1400, 900, Bitmap.Config.ARGB_8888).apply { eraseColor(android.graphics.Color.WHITE) }
                .compress(Bitmap.CompressFormat.PNG, 100, output)
        }
        val picked = FileProvider.getUriForFile(context, "${context.packageName}.scan", image)
        var monitor: Instrumentation.ActivityMonitor? = null
        try {
            activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
            openWorkspace("PRO")
            dao.findFixedSchedules(MOCK_PRO).forEach { dao.deleteFixedSchedule(MOCK_PRO, it.id) }
            openScheduleOption("Jadwal Tetap")
            monitor = instrumentation.addMonitor(IntentFilter(MediaStore.ACTION_PICK_IMAGES).apply { addDataType("image/*") },
                Instrumentation.ActivityResult(Activity.RESULT_OK, Intent().setData(picked)), true)
            waitFor("Dropdown unavailable") { clickText("Tambah Jadwal Tetap") }
            waitFor("Photo option unavailable") { clickText("Foto / Screenshot Jadwal") }
            waitFor("Gallery choice unavailable") { clickText("Galeri / Screenshot") }
            waitFor("Photo preview missing") { findText("Pratinjau impor Foto") != null && findText("3 jadwal terbaca") != null }
            waitFor("Save unavailable") { clickText("Simpan 3 Jadwal Terpilih") }
            waitFor("Photo rows not saved") { runBlocking { dao.findFixedSchedules(MOCK_PRO).size == 3 } }
            assertEquals(setOf(1, 3, 4), dao.findFixedSchedules(MOCK_PRO).map { it.dayOfWeek }.toSet())
        } finally {
            monitor?.let(instrumentation::removeMonitor)
            dao.findFixedSchedules(MOCK_PRO).forEach { dao.deleteFixedSchedule(MOCK_PRO, it.id) }
            image.delete()
            finish()
        }
    }

    private fun openFixedPage() {
        launch()
        openScheduleOption("Jadwal Tetap")
        waitFor("Fixed page did not open") { findText("Tambah Jadwal Tetap") != null }
    }

    /**
     * v2.0.2: `↑ Naikkan jadwal?` before a Jadwal Tetap, the two-step sheets (Muat / Lebih, Tidak / Ya), the raised
     * block with Kembalikan, and Never in Notifikasi & Pengingat, in Light and Dark. Screenshots go to the debug
     * app's files dir (`v202/`) for the release composite.
     */
    @Test
    fun naikkanJadwalTwoStepSheetsAndNeverReminderInLightAndDark() = runBlocking {
        val database = TazerDatabase.getInstance(context)
        val tasks = TaskRepository(database)
        val routines = com.tazer.taskorganizer.data.RoutineRepository(database)
        val preferences = com.tazer.taskorganizer.data.PlannerPreferences(context)
        val theme = ThemePreference(context)
        val originalMode = theme.read()
        val originalReminders = preferences.reminders()
        val shots = File(context.getExternalFilesDir(null), "v202").apply { mkdirs() }
        fun shot(name: String) {
            automation.waitForIdle(400, 5_000)
            SystemClock.sleep(500)
            val bitmap = requireNotNull(automation.takeScreenshot())
            try { FileOutputStream(File(shots, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) } } finally { bitmap.recycle() }
        }
        val fixedIds = mutableListOf<String>()
        val routineIds = mutableListOf<String>()
        var tomorrow: LocalDate? = null
        try {
            for ((pass, mode) in listOf("light" to TazerThemeMode.LIGHT, "dark" to TazerThemeMode.DARK)) {
                theme.save(mode)
                preferences.saveReminders(originalReminders.copy(enabled = true, leadMinutes = 10,
                    intervalMinutes = if (pass == "light") 5 else com.tazer.taskorganizer.domain.ReminderSchedule.NEVER))
                launch()
                ThemePreference(context).saveAccent(TazerAccent.ORANGE)
                if (tomorrow == null) {
                    val profile = requireNotNull(tasks.observeProfile(UID).first())
                    val day = LocalDate.now(ZoneId.of(profile.zoneId)).plusDays(1)
                    tomorrow = day
                    val dow = day.dayOfWeek.value
                    fixedIds += tasks.addFixedSchedule(UID, "Rekayasa Perangkat Lunak", com.tazer.taskorganizer.data.FixedScheduleKind.ROUTINE, dow, 10 * 60, 13 * 60 + 50).id
                    fixedIds += tasks.addFixedSchedule(UID, "Praktikum Jarkom", com.tazer.taskorganizer.data.FixedScheduleKind.ROUTINE, dow, 15 * 60, 16 * 60 + 30).id
                    val now = System.currentTimeMillis()
                    for ((title, category, minutes) in listOf(Triple("Gym Sore", "Olahraga", 60), Triple("Baca Buku", "Pribadi", 30),
                        Triple("Latihan Presentasi", "Kuliah", 90))) {
                        routineIds += routines.save(UID, null, com.tazer.taskorganizer.data.RoutineDraft(title, category, minutes,
                            1 shl (dow - 1), com.tazer.taskorganizer.domain.DayPart.NIGHT, null,
                            com.tazer.taskorganizer.domain.RoutineSpec.PRIORITY_MEDIUM), now)
                    }
                }
                // Relaunch so the orange accent and the seeded day are read fresh.
                finish()
                activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
                openWorkspace("Masuk sebagai demo")
                waitFor("Hari Ini unavailable") { openTab("Hari Ini") && navigationSelected("Hari Ini") }
                waitFor("Tomorrow unavailable") {
                    findText("Rekayasa Perangkat Lunak") != null || run {
                        // The tile right of the selected (centred) date is tomorrow.
                        val dates = scheduleDates().sortedBy { bounds(it).left }
                        val center = dates.indexOfFirst { it.contentDescription?.toString() == centeredScheduleDate() }
                        dates.getOrNull(center + 1)?.let(::tapNode)
                        SystemClock.sleep(600)
                        false
                    }
                }
                // 13:50–15:00 sits right before Praktikum (Jadwal Tetap) and still offers the raise.
                val raise = waitForNode("Naikkan jadwal? missing before the Jadwal Tetap") {
                    find { it.contentDescription?.toString() == "Naikkan jadwal? Waktu luang 1 j 0 m" } ?: run { gentleScroll(); null }
                }
                shot("$pass-1-free-before-fixed")
                assertTrue(tapNode(raise))
                waitFor("Picker did not open") { findText("Naikkan Jadwal") != null && findText("✓ Muat") != null && findText("⚠ Lebih +30 mnt") != null }
                shot("$pass-2-picker")
                waitFor("Overflowing pick unavailable") {
                    find { it.contentDescription?.toString()?.startsWith("Pilih Latihan Presentasi") == true }?.let(::tapNode) == true
                }
                waitFor("Overflow confirm did not open") {
                    findText("Ingin menaikkan jadwal?") != null && nodes { it.text?.toString()?.startsWith("Durasi jadwal ini (90 menit) melebihi") == true }.isNotEmpty() &&
                        findText("Ya") != null
                }
                shot("$pass-3-confirm-over")
                waitFor("Tidak unavailable") { clickText("Tidak") }
                waitFor("Fitting pick unavailable") {
                    find { it.contentDescription?.toString()?.startsWith("Pilih Gym Sore") == true }?.let(::tapNode) == true
                }
                waitFor("Fit confirm did not open") { nodes { it.text?.toString()?.startsWith("Jadwal ini muat di waktu luang (60 menit)") == true }.isNotEmpty() }
                shot("$pass-4-confirm-fit")
                waitFor("Tidak unavailable") { clickText("Tidak") }
                waitFor("Overflowing pick unavailable") {
                    find { it.contentDescription?.toString()?.startsWith("Pilih Latihan Presentasi") == true }?.let(::tapNode) == true
                }
                waitFor("Ya unavailable") { clickText("Ya") }
                waitFor("Raised block missing", 20_000L) { (findText("Dinaikkan ↑") != null && findText("⚠ Melebihi slot") != null) || run { gentleScroll(); false } }
                assertTrue(findText("Kembalikan jadwal yang dinaikkan") != null)
                // Let the snackbar go and lift the raised card above the + button before the screenshot.
                waitFor("Snackbar stayed", timeoutMs = 15_000) { findText("Jadwal dinaikkan ke 14:00.") == null }
                gentleScroll()
                shot("$pass-5-raised")
                waitFor("Kembalikan unavailable", 20_000L) { clickText("Kembalikan jadwal yang dinaikkan") || run { gentleScroll(upward = true); false } }
                waitFor("Kembalikan did not restore") { findText("Dinaikkan ↑") == null }

                openSettingsGroup("Notifikasi & Pengingat", "Interval pengingat")
                waitFor("Reminder behaviour text missing") { nodes { it.text?.toString().orEmpty().let { t -> t.contains("meskipun melewati jam mulai") || t.startsWith("Mode Never") } }.isNotEmpty() || gentleScroll() }
                if (pass == "light") {
                    assertTrue(findText("Ulangi tiap 5 mnt · ${originalReminders.sound.label} · Briefing pagi & malam") != null ||
                        nodes { it.text?.toString()?.startsWith("Ulangi tiap 5 mnt") == true }.isNotEmpty())
                    waitFor("Interval dropdown unavailable") { clickVisible("Setiap 5 menit") }
                    waitFor("Never option missing") { findText("Never (Sekali saja / Tidak berulang)") != null }
                    shot("$pass-6-settings-never-option")
                    instrumentation.uiAutomation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK)
                } else {
                    assertTrue(nodes { it.text?.toString()?.startsWith("Pengingat 1x (Never)") == true }.isNotEmpty())
                    waitFor("Never selection missing") { findText("Never (Sekali saja / Tidak berulang)") != null || gentleScroll() }
                    shot("$pass-6-settings-never-selected")
                }
                finish()
            }
        } finally {
            fixedIds.forEach { tasks.deleteFixedSchedule(UID, it) }
            routineIds.forEach { routines.delete(UID, it) }
            tomorrow?.let { preferences.saveDay(UID, it.toEpochDay(), com.tazer.taskorganizer.domain.DayAdjustments()) }
            preferences.saveReminders(originalReminders)
            theme.save(originalMode)
            ThemePreference(context).saveAccent(TazerAccent.BLUE)
            finish()
        }
    }

    /**
     * v2.0.3: on today a running Waktu luang keeps `↑ Naikkan jadwal?` with `Sisa X mnt`, the raise starts now and
     * Kembalikan undoes it, while a Waktu luang that already ended shows no button. Light and Dark screenshots go
     * to the debug app's files dir (`v203/`) for the release composite.
     */
    @Test
    fun runningFreeTimeKeepsNaikkanJadwalAndEndedFreeTimeDropsItInLightAndDark() = runBlocking {
        val database = TazerDatabase.getInstance(context)
        val tasks = TaskRepository(database)
        val routines = com.tazer.taskorganizer.data.RoutineRepository(database)
        val preferences = com.tazer.taskorganizer.data.PlannerPreferences(context)
        val theme = ThemePreference(context)
        val originalMode = theme.read()
        val shots = File(context.getExternalFilesDir(null), "v203").apply { mkdirs() }
        fun shot(name: String) {
            automation.waitForIdle(400, 5_000)
            SystemClock.sleep(500)
            val bitmap = requireNotNull(automation.takeScreenshot())
            try { FileOutputStream(File(shots, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) } } finally { bitmap.recycle() }
        }
        val fixedIds = mutableListOf<String>()
        val routineIds = mutableListOf<String>()
        var today: LocalDate? = null
        try {
            for ((pass, mode) in listOf("light" to TazerThemeMode.LIGHT, "dark" to TazerThemeMode.DARK)) {
                theme.save(mode)
                launch()
                if (today == null) {
                    val zone = ZoneId.of(requireNotNull(tasks.observeProfile(UID).first()).zoneId)
                    val now = java.time.ZonedDateTime.now(zone)
                    val n = now.hour * 60 + now.minute
                    // The raised routine must still fit before 23:00 and the ended gap needs room after 05:00.
                    assumeTrue("Needs 06:30–21:30 local time, now $now", n in 6 * 60 + 30..21 * 60 + 30)
                    assumeTrue(preferences.bufferMinutes(UID) <= 15)
                    today = now.toLocalDate()
                    val dow = now.dayOfWeek.value
                    // Ended gap n-70..n-40 (Waktu luang 20 m), running gap n-15..n+20 (Waktu luang 25 m).
                    for ((label, start, end) in listOf(Triple("Kuliah Pagi", 5 * 60, n - 70), Triple("Rapat Himpunan", n - 40, n - 15),
                        Triple("Praktikum Sore", n + 20, n + 30))) {
                        fixedIds += tasks.addFixedSchedule(UID, label, com.tazer.taskorganizer.data.FixedScheduleKind.ROUTINE, dow, start, end).id
                    }
                    routineIds += routines.save(UID, null, com.tazer.taskorganizer.data.RoutineDraft("Latihan Presentasi", "Kuliah", 45,
                        1 shl (dow - 1), com.tazer.taskorganizer.domain.DayPart.NIGHT, null,
                        com.tazer.taskorganizer.domain.RoutineSpec.PRIORITY_MEDIUM), System.currentTimeMillis())
                }
                finish()
                activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
                openWorkspace("Masuk sebagai demo")
                waitFor("Hari Ini unavailable") { openTab("Hari Ini") && navigationSelected("Hari Ini") }
                val raise = waitForNode("Naikkan jadwal? missing in the running Waktu luang") {
                    find { it.contentDescription?.toString() == "Naikkan jadwal? Waktu luang 25 m" } ?: run { gentleScroll(); null }
                }
                assertTrue(nodes { it.text?.toString()?.startsWith("Sisa ") == true && it.text.toString().contains("sebelum Praktikum Sore") }.isNotEmpty())
                // The ended gap still reads as Waktu luang but offers no raise.
                waitFor("Ended Waktu luang missing") { findText("Waktu luang 20 m") != null || gentleScroll(upward = true) }
                assertTrue(find { it.contentDescription?.toString() == "Naikkan jadwal? Waktu luang 20 m" } == null)
                assertTrue(nodes { it.text?.toString()?.startsWith("Efektif 20 mnt · sebelum Rapat Himpunan") == true }.isNotEmpty())
                shot("$pass-1-running-and-ended")
                assertTrue(tapNode(waitForNode("Running raise unavailable") { find { it.contentDescription?.toString() == "Naikkan jadwal? Waktu luang 25 m" } ?: raise }))
                waitFor("Picker did not open") { findText("Naikkan Jadwal") != null && nodes { it.text?.toString()?.startsWith("⚠ Lebih +") == true }.isNotEmpty() }
                shot("$pass-2-picker-now")
                waitFor("Pick unavailable") {
                    find { it.contentDescription?.toString()?.startsWith("Pilih Latihan Presentasi") == true }?.let(::tapNode) == true
                }
                waitFor("Overflow confirm did not open") {
                    findText("Ingin menaikkan jadwal?") != null && nodes { it.text?.toString()?.startsWith("Durasi jadwal ini (45 menit) melebihi") == true }.isNotEmpty()
                }
                shot("$pass-3-confirm-now")
                waitFor("Ya unavailable") { clickText("Ya") }
                waitFor("Raised block missing") { findText("Dinaikkan ↑") != null }
                assertTrue(findText("Kembalikan jadwal yang dinaikkan") != null)
                waitFor("Snackbar stayed", timeoutMs = 15_000) { nodes { it.text?.toString()?.startsWith("Jadwal dinaikkan ke ") == true }.isEmpty() }
                shot("$pass-4-raised-now")
                waitFor("Kembalikan unavailable", 20_000L) { clickText("Kembalikan jadwal yang dinaikkan") || run { gentleScroll(upward = true); false } }
                waitFor("Kembalikan did not restore") { findText("Dinaikkan ↑") == null }
                finish()
            }
        } finally {
            fixedIds.forEach { tasks.deleteFixedSchedule(UID, it) }
            routineIds.forEach { routines.delete(UID, it) }
            today?.let { preferences.saveDay(UID, it.toEpochDay(), com.tazer.taskorganizer.domain.DayAdjustments()) }
            theme.save(originalMode)
            finish()
        }
    }

    /** Hari Ini's + is the one door for every schedule type (v2.0.1). */
    private fun openScheduleOption(label: String) {
        // Only Hari Ini carries the schedule +, so it doubles as the tab check.
        waitFor("Hari Ini unavailable") { findText("Tambah ke jadwal") != null || (openTab("Hari Ini") && false) }
        waitFor("Hari Ini + button unavailable") { clickText("Tambah ke jadwal") }
        waitFor("$label option unavailable") {
            nodes { it.viewIdResourceName == "add-option-$label" }.firstOrNull()?.let(::tapNode) == true
        }
    }

    /** Opens Pengaturan and expands one of its five groups until [marker] shows. */
    private fun openSettingsGroup(title: String, marker: String) {
        waitFor("Settings unavailable") { findText("Tampilan & Personalisasi") != null || (clickText("Pengaturan") && false) }
        if (findText(marker) == null) {
            waitFor("Settings group $title unavailable") { clickVisible(title) }
            // Let the group expand before scrolling, or the marker right under the header scrolls away.
            val settle = SystemClock.elapsedRealtime() + 3_000
            while (findText(marker) == null && SystemClock.elapsedRealtime() < settle) SystemClock.sleep(150)
        }
        waitFor("Settings group $title did not open") { findText(marker) != null || gentleScroll() }
    }

    /**
     * v2.1.0/v2.1.1: Atur Hari (Lagi Sibuk with Kembalikan, Mode), Refleksi Mingguan inside Statistik and Integrasi Kalender in Light and Dark.
     * Screenshots go to the debug app's files dir (`v210/`) for the release composite.
     */
    @Test
    fun v210FeaturesLightAndDark() = runBlocking {
        val preferences = com.tazer.taskorganizer.data.PlannerPreferences(context)
        val theme = ThemePreference(context)
        val originalMode = theme.read()
        val shots = File(context.getExternalFilesDir(null), "v210").apply { mkdirs() }
        fun shot(name: String) {
            automation.waitForIdle(400, 5_000)
            SystemClock.sleep(500)
            val bitmap = requireNotNull(automation.takeScreenshot())
            try { FileOutputStream(File(shots, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) } } finally { bitmap.recycle() }
        }
        fun back() = instrumentation.uiAutomation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK)
        try {
            for ((pass, mode) in listOf("light" to TazerThemeMode.LIGHT, "dark" to TazerThemeMode.DARK)) {
                theme.save(mode)
                launch()
                waitFor("Hari Ini unavailable") { openTab("Hari Ini") && navigationSelected("Hari Ini") }
                waitFor("Atur Hari control missing") { findText("Atur Hari") != null }
                // v2.1.1: the v2.1.0 chip strip is gone; Mode and Lagi Sibuk live behind the single Atur Hari entry.
                assertTrue("Chip strip must be removed", findText("Lagi Sibuk, geser jadwal molor") == null && findText("Buka Refleksi Mingguan") == null)
                shot("$pass-1-today-header")
                waitFor("Atur Hari unavailable") { clickText("Atur Hari") }
                waitFor("Atur Hari sheet missing") { findText("Lagi Sibuk, +30 mnt") != null }
                shot("$pass-2-atur-hari")
                waitFor("+30 unavailable") { clickText("Lagi Sibuk, +30 mnt") }
                waitFor("Kembalikan missing after busy shift", 20_000L) { findText("Kembalikan jadwal sebelum Lagi Sibuk") != null }
                shot("$pass-3-busy-undo")
                waitFor("Kembalikan unavailable") { clickText("Kembalikan jadwal sebelum Lagi Sibuk") }
                waitFor("Kembalikan did not clear") { findText("Kembalikan jadwal sebelum Lagi Sibuk") == null }
                waitFor("Atur Hari for mode unavailable") { clickText("Atur Hari") }
                waitFor("Mode list missing") { findText("Akhir Pekan / Santai") != null }
                shot("$pass-4-daymode")
                waitFor("Weekend unavailable") { clickText("Akhir Pekan / Santai") }
                waitFor("Weekend caption missing") {
                    nodes { it.contentDescription?.toString()?.startsWith("Atur Hari. Mode Akhir Pekan") == true }.isNotEmpty()
                }
                shot("$pass-4b-weekend-caption")
                // Refleksi Mingguan is now the first card of Statistik.
                waitFor("Statistik unavailable") { clickText("Statistik") }
                waitFor("Refleksi card missing") { findText("Refleksi Mingguan") != null }
                assertTrue("Jam Produktif Terbaik card", nodes { it.text?.toString()?.startsWith("Jam Produktif Terbaik") == true }.isNotEmpty() || gentleScroll())
                shot("$pass-5-statistik-refleksi")
                waitFor("Hari Ini unavailable") { openTab("Hari Ini") }
                waitFor("Settings unavailable") { clickText("Pengaturan") }
                waitFor("Settings group missing") { findText("Tampilan & Personalisasi") != null }
                assertTrue("Settings must no longer hold Refleksi Mingguan", findText("Refleksi Mingguan") == null)
                waitFor("Integrasi Kalender unavailable") { clickVisible("Integrasi Kalender") }
                waitFor("Calendar group missing") { findText("Google Calendar (gratis)") != null || gentleScroll() }
                shot("$pass-6-calendar-integration")
                finish()
                // Keep the dark pass on the default mode so its Hari Ini header is the baseline too.
                val resetToday = LocalDate.now(java.time.ZoneId.systemDefault()).toEpochDay()
                for (day in resetToday - 1..resetToday + 2) preferences.saveDay(UID, day, com.tazer.taskorganizer.domain.DayAdjustments())
                preferences.saveDefaultMode(UID, com.tazer.taskorganizer.domain.DayMode.DEFAULT)
            }
        } finally {
            val zone = java.time.ZoneId.systemDefault()
            val today = LocalDate.now(zone).toEpochDay()
            for (day in today - 1..today + 2) preferences.saveDay(UID, day, com.tazer.taskorganizer.domain.DayAdjustments())
            preferences.saveDefaultMode(UID, com.tazer.taskorganizer.domain.DayMode.DEFAULT)
            theme.save(originalMode)
            finish()
        }
    }

    @Test
    fun scheduleSwipeOnlySelectsDatesOnTheStrip() {
        try {
            launch()
            waitFor("Schedule unavailable") { openTab("Hari Ini") }
            waitFor("Date strip and timeline did not load") {
                scheduleDates().size >= 3 && findText("Jam") != null && centeredScheduleDate() != null
            }
            assertTrue(findText("Pekan sebelumnya") == null && findText("Pekan berikutnya") == null)
            val initial = requireNotNull(centeredScheduleDate())
            val dateBounds = scheduleDates().map(::bounds)
            val strip = Rect(dateBounds.first()).apply { dateBounds.drop(1).forEach { union(it) } }
            val inset = strip.width() * .12f
            val timelineHeader = bounds(requireNotNull(findText("Jam")))
            val outside = timelineHeader.bottom.toFloat() + context.resources.displayMetrics.density * 40
            swipe(strip.right - inset, outside, strip.left + inset, outside)
            automation.waitForIdle(350, 5_000)
            var afterTimelineSwipe: String? = null
            waitFor("Date strip did not return after the timeline swipe") {
                afterTimelineSwipe = centeredScheduleDate()
                afterTimelineSwipe != null
            }
            assertEquals(initial, afterTimelineSwipe)
            val y = strip.exactCenterY()
            swipe(strip.right - inset, y, strip.left + inset, y)
            automation.waitForIdle(350, 5_000)
            waitFor("Date strip did not settle on a new day") {
                centeredScheduleDate()?.let { it != initial } == true && findText("Jam") != null
            }
            val updatedHeader = bounds(requireNotNull(findText("Jam")))
            assertEquals(timelineHeader.left, updatedHeader.left)
            assertEquals(timelineHeader.right, updatedHeader.right)
            assertTrue(clickText("Hari Ini"))
            waitFor("Hari Ini did not restore the initial date") { centeredScheduleDate() == initial }
        } finally { finish() }
    }

    @Test
    fun calendarBarIsOneCardAndDateCellsAreSymmetric() = runBlocking {
        try {
            launch()
            val profile = requireNotNull(TaskRepository(TazerDatabase.getInstance(context)).observeProfile(UID).first())
            val date = LocalDate.now(ZoneId.of(profile.zoneId))
            val month = DateTimeFormatter.ofPattern("MMMM yyyy", Indonesian).format(date)
            waitFor("Calendar unavailable") { openTab("Kalender") }
            waitFor("Calendar bar did not load") { findText(month) != null && findText("Hari Ini") != null && findText("Agenda") != null }
            val bar = bounds(requireNotNull(nodes { it.viewIdResourceName == "calendar-bar" }.firstOrNull()))
            val monthTitle = bounds(requireNotNull(nodes { it.viewIdResourceName == "calendar-month-picker" }.firstOrNull()))
            val today = bounds(requireNotNull(nodes { it.viewIdResourceName == "calendar-today" }.firstOrNull()))
            assertTrue("Month and Hari Ini share the bar's top row", kotlin.math.abs(monthTitle.centerY() - today.centerY()) <= 4)
            assertTrue("Controls live inside one card", bar.contains(monthTitle) && bar.contains(today))
            for (legend in listOf("Tetap", "Acara", "Rutinitas", "Tugas")) assertTrue("Legend $legend missing", findText(legend) != null)
            assertEquals("Kalender has no + of its own", null, find { it.contentDescription?.toString() == "Tambah ke jadwal" })
            assertEquals(null, find { it.contentDescription?.toString() == "Tambah tugas" })
            // The clickable cell widens its touch target to 48 dp; its described child keeps the drawn cell bounds.
            assertTrue(nodes { it.viewIdResourceName == "calendar-date-cell" }.size >= 28)
            val cells = nodes { DateDescription.containsMatchIn(it.contentDescription?.toString().orEmpty()) && !it.isClickable }.map(::bounds)
            val row = cells.groupBy { it.top }.values.first { it.size == 7 }.sortedBy { it.left }
            assertTrue("Equal cell heights", row.all { it.height() == row.first().height() })
            assertTrue("Equal cell widths", row.all { kotlin.math.abs(it.width() - row.first().width()) <= 2 })
            val gaps = row.zipWithNext().map { (left, right) -> right.left - left.right }
            assertTrue("Even spacing $gaps", gaps.all { kotlin.math.abs(it - gaps.first()) <= 2 })
            assertTrue("Date cells hold no text pills", nodes { it.viewIdResourceName == "calendar-event-pill" }.isEmpty())
        } finally { finish() }
    }

    @Test
    fun taskCardIconsAreAccessibleAndKeepTheirActions() = runBlocking {
        val tasks = TaskRepository(TazerDatabase.getInstance(context))
        val title = "Aksi tugas QA " + UUID.randomUUID().toString().take(8)
        var taskId: String? = null
        try {
            launch()
            val now = System.currentTimeMillis()
            taskId = tasks.createTask(UID, title, "QA", "", now + 172_800_000L, 3, 30, now).id
            val labels = listOf("Edit tugas $title", "Tandai selesai $title", "Hapus tugas $title")
            waitFor("Task icon labels missing") { labels.all { actionFor(it) != null } || gentleScroll() }
            val minimum = 48 * context.resources.displayMetrics.density
            // Bounds are clipped at the screen edge, so bring the whole action row into view before measuring.
            waitFor("Task actions are smaller than 48 dp") {
                labels.all { label -> actionFor(label)?.let(::bounds)?.let { it.width() >= minimum - 1 && it.height() >= minimum - 1 } == true } ||
                    gentleScroll()
            }
            assertTrue("Edit action was rejected",
                requireNotNull(actionFor(labels[0])).performAction(AccessibilityNodeInfo.ACTION_CLICK))
            waitFor("Editor did not open for $title") {
                // UiAutomation can retain the old Compose task list after navigation on API 37.
                if (Build.VERSION.SDK_INT >= 34) automation.clearCache()
                findText("Edit tugas") != null && find { it.isEditable && it.text?.toString() == title } != null
            }
            waitFor("Edit back button did not accept a tap") { clickText("Kembali") }
            waitFor("Complete action not available") { clickText(labels[1]) || gentleScroll() }
            waitFor("Archive tab did not open") { clickText("Selesai") }
            waitFor("Completed task or archive delete action missing") {
                (findText("Buka kembali") != null && clickText(labels[2])) || gentleScroll()
            }
            waitFor("Archive delete confirmation did not open") { findText("Hapus tugas?") != null }
            waitFor("Archive delete confirmation did not accept a tap") { clickText("Hapus") }
            waitFor("Task stayed in archive after delete") {
                findText("Belum Selesai") != null && findText(title) == null && actionFor(labels[2]) == null
            }
        } finally {
            taskId?.let { tasks.deleteTask(UID, it) }
            finish()
        }
    }

    private fun scheduleDates() = nodes {
        it.contentDescription?.let(DateDescription::containsMatchIn) == true
    }

    private fun centeredScheduleDate(): String? {
        val screenCenter = context.resources.displayMetrics.widthPixels / 2
        return scheduleDates().minByOrNull { kotlin.math.abs(bounds(it).centerX() - screenCenter) }
            ?.contentDescription?.toString()
    }

    private fun actionFor(text: String): AccessibilityNodeInfo? {
        var node = findText(text)
        while (node != null && !node.isClickable) node = node.up
        return node
    }

    private fun swipe(x1: Float, y1: Float, x2: Float, y2: Float) {
        val coordinates = listOf(x1, y1, x2, y2).joinToString(" ") { it.toInt().toString() }
        android.os.ParcelFileDescriptor.AutoCloseInputStream(
            automation.executeShellCommand("input swipe $coordinates 360"),
        ).use { it.readBytes() }
    }

    @Test
    fun galleryScanPrefillsTheNewTaskFormForReviewBeforeSaving() = runBlocking {
        assumeTrue("Needs the loopback mock backend", AndroidIntegration(context).mockEnabled)
        val title = "Laporan praktikum basis data"
        val tasks = TaskRepository(TazerDatabase.getInstance(context))
        val image = File(context.cacheDir, "scan").apply { mkdirs() }.resolve("ui-test.png")
        FileOutputStream(image).use { output ->
            Bitmap.createBitmap(1600, 900, Bitmap.Config.ARGB_8888).apply { eraseColor(android.graphics.Color.WHITE) }
                .compress(Bitmap.CompressFormat.PNG, 100, output)
        }
        val picked = FileProvider.getUriForFile(context, "${context.packageName}.scan", image)
        // An action-only filter also matches action-less intents, so add the image type and register after launch.
        val filter = IntentFilter(MediaStore.ACTION_PICK_IMAGES).apply { addDataType("image/*") }
        var monitor: Instrumentation.ActivityMonitor? = null
        try {
            activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
            openWorkspace("PRO")
            monitor = instrumentation.addMonitor(
                filter, Instrumentation.ActivityResult(Activity.RESULT_OK, Intent().setData(picked)), true,
            )
            waitFor("Add task unavailable") { clickText("Tambah tugas") }
            waitFor("Scan button missing") { clickText("Scan Foto / Screenshot") }
            waitFor("Gallery choice missing") { clickText("Galeri / Screenshot") }
            waitFor("Photo picker was not requested") { requireNotNull(monitor).hits > 0 }
            waitFor("Scan did not prefill the title") { findText(title) != null }
            for (expected in listOf("Basis Data", "Form terisi dari gambar", "• Jam deadline tidak terlihat, diatur ke 23:59.",
                "23:59", "Baca modul normalisasi", "Gambar diagram ERD")) {
                waitFor("Prefilled value missing: $expected") { findText(expected) != null || scrollUp() }
            }
            assertTrue("A scan must not save before review", tasks.observeTasks(MOCK_PRO).first().none { it.title == title })
            waitFor("Save button unavailable") { clickVisible("Simpan tugas") }
            waitFor("Reviewed task was not saved") { runBlocking { tasks.observeTasks(MOCK_PRO).first().any { it.title == title } } }
            val saved = tasks.observeTasks(MOCK_PRO).first().first { it.title == title }
            val zone = ZoneId.of(requireNotNull(tasks.observeProfile(MOCK_PRO).first()).zoneId)
            assertEquals("Basis Data", saved.course)
            assertEquals(LocalDateTime.of(2026, 12, 4, 23, 59).atZone(zone).toInstant().toEpochMilli(), saved.deadlineAt)
            assertEquals(3, saved.difficultyScore)
            assertEquals(AnalysisSource.AI, saved.analysisSource)
            assertEquals(3, SubtaskRepository(TazerDatabase.getInstance(context)).observe(MOCK_PRO).first()
                .count { it.taskId == saved.id })
        } finally {
            monitor?.let(instrumentation::removeMonitor)
            tasks.observeTasks(MOCK_PRO).first().filter { it.title == title }.forEach { tasks.deleteTask(MOCK_PRO, it.id) }
            image.delete()
            finish()
        }
    }

    @Test
    fun scanExplainsWhyItNeedsProOrByokOnOtherAccounts() {
        try {
            launch()
            waitFor("Add task unavailable") { clickText("Tambah tugas") }
            waitFor("Scan availability is not explained") {
                findText("Tersedia untuk akun PRO atau BYOK Gemini. Gambar hanya diproses saat kamu memindainya.") != null
            }
            waitFor("Scan button missing") { clickText("Scan Foto / Screenshot") }
            waitFor("Non-PRO scan message missing") { findText("Scan foto tersedia untuk akun PRO atau BYOK Gemini.") != null }
            assertEquals(null, findText("Galeri / Screenshot"))
        } finally {
            finish()
        }
    }

    @Test
    fun dailyBriefingSettingsUseSpinnersPersistAndScheduleAlarms() = runBlocking {
        val preferences = BriefingPreferences(context)
        val original = preferences.read()
        grantNotificationsOrSkip()
        preferences.save(BriefingSettings())
        DailyBriefingAlarms.reschedule(context)
        try {
            launch()
            openSettingsGroup("Notifikasi & Pengingat", "Smart Daily Briefing")
            waitFor("Daily Briefing section missing") { findText("Smart Daily Briefing") != null }
            assertTrue(!DailyBriefingAlarms.scheduled(context, BriefingKind.MORNING))
            waitFor("Morning switch unavailable") { tapSwitch("Briefing pagi") || gentleScroll() }
            waitFor("Morning briefing was not saved and scheduled") {
                preferences.read().morningEnabled && DailyBriefingAlarms.scheduled(context, BriefingKind.MORNING)
            }
            val exact = FocusRuntime.get(context).canScheduleExactAlarms()
            waitFor("Exact alarm hint must show only without exact access") {
                (findText("Izinkan alarm tepat waktu") != null) == !exact
            }
            waitFor("Morning time button missing") { clickVisible("Pilih jam 07:00") }
            waitFor("Spinner time picker did not open") {
                findText("Pilih jam") != null && nodes { it.className == "android.widget.NumberPicker" }.size == 2
            }
            // Let the dialog finish its enter animation so the wheel bounds are final before tapping.
            SystemClock.sleep(700)
            if (Build.VERSION.SDK_INT >= 34) automation.clearCache()
            // The left wheel is the hour; tapping below its centre increments it like a user would.
            val hour = bounds(nodes { it.className?.toString() == "android.widget.NumberPicker" }.minBy { bounds(it).left })
            tap(hour.exactCenterX(), hour.top + hour.height() * .82f)
            SystemClock.sleep(500)
            waitFor("Apply unavailable") { clickText("Terapkan") }
            waitFor("Morning time was not saved") { preferences.read().morningMinute == 8 * 60 }

            finish()
            launch()
            openSettingsGroup("Notifikasi & Pengingat", "Smart Daily Briefing")
            waitFor("Saved morning time missing after restart") { findText("Pilih jam 08:00") != null || gentleScroll() }
            waitFor("Saved morning time missing after restart (visible)") { findText("Pilih jam 08:00") != null }
            assertTrue("Morning switch lost its state", switchChecked("Briefing pagi"))
            waitFor("Evening switch unavailable") { tapSwitch("Review malam") || gentleScroll() }
            waitFor("Evening review was not scheduled") {
                preferences.read().eveningEnabled && DailyBriefingAlarms.scheduled(context, BriefingKind.EVENING)
            }
            assertEquals(21 * 60, preferences.read().eveningMinute)
            waitFor("Morning switch unavailable") { tapSwitch("Briefing pagi") || gentleScroll() }
            waitFor("Disabled briefing alarm was not cancelled") {
                !preferences.read().morningEnabled && !DailyBriefingAlarms.scheduled(context, BriefingKind.MORNING)
            }
        } finally {
            finish()
            preferences.save(original)
            DailyBriefingAlarms.reschedule(context)
        }
    }

    @Test
    fun briefingNotificationsUseTheirOwnChannelAndOpenScheduleOrStatistics() = runBlocking {
        val preferences = BriefingPreferences(context)
        val original = preferences.read()
        val manager = context.getSystemService(NotificationManager::class.java)
        grantNotificationsOrSkip()
        try {
            launch() // Establishes the demo owner used by the background briefing.
            preferences.save(BriefingSettings(morningEnabled = true, eveningEnabled = true))
            for (kind in BriefingKind.entries) DailyBriefingAlarms.deliver(context, kind)
            val posted = manager.activeNotifications.filter { it.id == 4100 || it.id == 4101 }.associateBy { it.id }
            assertEquals(setOf(4100, 4101), posted.keys)
            posted.values.forEach { assertEquals("daily_briefing", it.notification.channelId) }
            val morning = requireNotNull(posted[4100]).notification
            assertTrue(morning.extras.getString(Notification.EXTRA_TITLE).orEmpty().startsWith("Hari ini"))
            for (id in listOf("focus_timer", "focus_reminders_v2", "focus_overtime_v2")) {
                assertTrue("Focus channel $id changed", manager.getNotificationChannel(id) != null)
            }

            requireNotNull(posted[4101]).notification.contentIntent.send()
            waitFor("Evening review did not open Statistics") { navigationSelected("Statistik") }
            SystemClock.sleep(500)
            morning.contentIntent.send()
            waitFor("Morning briefing did not open today's schedule") { navigationSelected("Hari Ini") }

            preferences.save(BriefingSettings())
            manager.cancel(4100)
            // cancel() is asynchronous; wait until the old briefing is gone before checking the disabled path.
            waitFor("Morning briefing was not cleared") { manager.activeNotifications.none { it.id == 4100 } }
            DailyBriefingAlarms.deliver(context, BriefingKind.MORNING)
            SystemClock.sleep(500)
            assertTrue("A disabled briefing must not post", manager.activeNotifications.none { it.id == 4100 })
        } finally {
            manager.cancel(4100)
            manager.cancel(4101)
            finish()
            preferences.save(original)
            DailyBriefingAlarms.reschedule(context)
        }
    }

    @Test
    fun searchAndFiltersNarrowBothTabsAndResetClearly() = runBlocking {
        val tasks = TaskRepository(TazerDatabase.getInstance(context))
        val tag = UUID.randomUUID().toString().take(6)
        val now = System.currentTimeMillis()
        val ids = mutableListOf<String>()
        try {
            launch()
            ids += tasks.createTask(UID, "Cari $tag laporan", "Kimia $tag", "Titrasi asam", now + 86_400_000, 4, 60, now).id
            ids += tasks.createTask(UID, "Cari $tag esai", "Sastra $tag", "Puisi lama", now + 86_400_000, 2, 30, now).id
            ids += tasks.createTask(UID, "Cari $tag kuis", "Kimia $tag", "Stoikiometri", now + 86_400_000, 1, 20, now).id
                .also { assertTrue(tasks.completeTask(UID, it, now)) }
            waitFor("Search field missing") { find { it.contentDescription?.toString() == "Cari tugas" } != null }
            setText("Cari tugas", "titrasi $tag")
            waitFor("Search did not narrow the active tab") {
                findText("Cari $tag laporan") != null && findText("Cari $tag esai") == null
            }
            setText("Cari tugas", tag)
            assertEquals("Difficulty chips moved into the Filter panel", null, findText("Kesulitan"))
            waitFor("Filter button missing") { clickText("Filter") }
            waitFor("Filter panel missing") { findText("Filter tugas") != null }
            waitFor("Live count missing") { findText("Tampilkan 2 Tugas") != null }
            waitFor("Course chip missing") { clickVisible("Kategori Sastra $tag") }
            waitFor("Live count did not follow the course") { findText("Tampilkan 1 Tugas") != null }
            waitFor("Apply unavailable") { clickText("Tampilkan 1 Tugas") }
            waitFor("Filter panel did not close") { findText("Filter tugas") == null }
            waitFor("Course filter did not apply") { findText("Cari $tag esai") != null && findText("Cari $tag laporan") == null }
            waitFor("Active filter badge missing") { findText("Filter tugas") != null || (clickVisible("Filter, 1 aktif") && false) }
            waitFor("Difficulty chip missing") { clickVisible("Kesulitan 5") }
            waitFor("Live count did not drop to zero") { findText("Tampilkan 0 Tugas") != null }
            waitFor("Apply unavailable") { clickText("Tampilkan 0 Tugas") }
            waitFor("Filter panel did not close") { findText("Filter tugas") == null }
            waitFor("Informative empty state missing") { findText("Tidak ada tugas aktif yang cocok") != null }
            waitFor("Filter button missing") { findText("Filter tugas") != null || (clickVisible("Filter, 2 aktif") && false) }
            waitFor("Panel Reset unavailable") { clickText("Reset") }
            waitFor("Reset kept the search and cleared the filters") { findText("Tampilkan 2 Tugas") != null }
            waitFor("Apply unavailable") { clickText("Tampilkan 2 Tugas") }
            waitFor("Reset did not restore the list") { findText("Cari $tag laporan") != null && findText("Cari $tag esai") != null }
            waitFor("Done tab unavailable") { clickText("Selesai") }
            setText("Cari tugas", "stoikiometri $tag")
            waitFor("Search did not work on the done tab") { findText("Cari $tag kuis") != null }
            setText("Cari tugas", "titrasi $tag")
            waitFor("Done tab empty state missing") { findText("Tidak ada tugas selesai yang cocok") != null }
        } finally {
            ids.forEach { tasks.deleteTask(UID, it) }
            finish()
        }
    }

    @Test
    fun courseChipsKeepTheirPaletteColourInLightAndDarkAndHonourOverrides() = runBlocking {
        val tasks = TaskRepository(TazerDatabase.getInstance(context))
        val preference = ThemePreference(context)
        val original = preference.read()
        val store = CourseColorStore(context)
        val originalColors = store.read(UID)
        val course = "Warna " + UUID.randomUUID().toString().take(6)
        val now = System.currentTimeMillis()
        var taskId: String? = null
        try {
            taskId = tasks.createTask(UID, "Uji warna $course", course, "", now + 86_400_000, 3, 30, now).id
            val override = (CourseColors.automaticIndex(course) + 3) % CourseColors.palette.size
            for ((mode, chosen) in listOf(TazerThemeMode.LIGHT to null, TazerThemeMode.DARK to null,
                TazerThemeMode.LIGHT to override, TazerThemeMode.DARK to override)) {
                finish()
                preference.save(mode)
                store.save(UID, if (chosen == null) emptyMap() else mapOf(CourseColors.key(course) to chosen))
                launch()
                val swatch = CourseColors.palette[chosen ?: CourseColors.automaticIndex(course)]
                val expected = swatch.tone(mode == TazerThemeMode.DARK).container.toInt()
                waitFor("Course chip for $course did not show its colour in $mode") {
                    // The task card's chip sits below the white filter chip that carries the same label.
                    val chip = nodes { it.text?.toString() == course }.maxByOrNull { bounds(it).top } ?: return@waitFor scrollUp()
                    val rect = bounds(chip)
                    val shot = automation.takeScreenshot() ?: return@waitFor false
                    try {
                        // The label's start padding sits on the chip container, between the dot and the text.
                    sameColor(expected, shot.getPixel(rect.left + 2, rect.centerY()))
                    } finally {
                        shot.recycle()
                    }
                }
            }
        } finally {
            taskId?.let { tasks.deleteTask(UID, it) }
            store.save(UID, originalColors)
            finish()
            preference.save(original)
        }
    }

    @Test
    fun icsAndBackupExportThroughSafAndRestoreMergesWithPreview() = runBlocking {
        val database = TazerDatabase.getInstance(context)
        val tasks = TaskRepository(database)
        val tag = UUID.randomUUID().toString().take(6)
        val now = System.currentTimeMillis()
        val ics = File(context.cacheDir, "export-$tag.ics")
        val backup = File(context.cacheDir, "backup-$tag.json")
        val created = mutableListOf<String>()
        fun monitor(action: String, type: String, file: File) = instrumentation.addMonitor(
            IntentFilter(action).apply { addCategory(Intent.CATEGORY_OPENABLE); addDataType(type) },
            Instrumentation.ActivityResult(Activity.RESULT_OK, Intent().setData(Uri.fromFile(file))), true,
        )
        var monitors = emptyList<Instrumentation.ActivityMonitor>()
        try {
            launch()
            created += tasks.createTask(UID, "Ekspor $tag", "Backup $tag", "", now + 86_400_000, 2, 30, now).id
            monitors = listOf(
                monitor(Intent.ACTION_CREATE_DOCUMENT, "text/calendar", ics),
                monitor(Intent.ACTION_CREATE_DOCUMENT, "application/json", backup),
                monitor(Intent.ACTION_OPEN_DOCUMENT, "*/*", backup),
            )
            openSettingsGroup("Akun & Sinkronisasi", "Data & backup")
            waitFor("ICS export unavailable", 30_000L) { clickVisible("Ekspor .ics") }
            waitFor("ICS file was not written") { ics.length() > 0 }
            val calendar = ics.readText()
            assertTrue(calendar.startsWith("BEGIN:VCALENDAR\r\n") && calendar.trimEnd().endsWith("END:VCALENDAR"))
            assertEquals(0, IcsParser.parse(ics.inputStream(), ZoneId.systemDefault()).invalid)

            waitFor("Backup export unavailable") { clickVisible("Ekspor Backup JSON") }
            waitFor("Backup file was not written") { backup.length() > 0 && runCatching { TazerBackup.decode(backup.readText()) }.isSuccess }
            val exported = backup.readText()
            assertFalse("backup leaks the account id", exported.contains(UID))
            assertTrue(TazerBackup.decode(exported).tasks.any { it.title == "Ekspor $tag" })

            // A friend's backup: one new task plus the rows this account already has.
            val data = TazerBackup.decode(exported)
            val extra = data.tasks.first { it.title == "Ekspor $tag" }.copy(id = UUID.randomUUID().toString(), title = "Pulih $tag")
            backup.writeText(TazerBackup.encode(data.copy(tasks = data.tasks + extra), now, "test"))
            waitFor("Backup import unavailable") { clickVisible("Impor Backup JSON") }
            waitFor("Backup preview missing") { findText("Pratinjau backup") != null && findText("1 tugas baru") != null }
            waitFor("Restore unavailable") { clickText("Pulihkan") }
            waitFor("Restored task missing") {
                runBlocking { tasks.observeTasks(UID).first().any { it.title == "Pulih $tag" } }
            }
            created += tasks.observeTasks(UID).first().filter { it.title == "Pulih $tag" }.map { it.id }
            waitFor("Backup import unavailable for duplicate check") { clickVisible("Impor Backup JSON") }
            waitFor("Duplicate preview missing") { findText("0 tugas baru") != null }
            waitFor("Close unavailable") { clickText("Tutup") }
            assertEquals(1, tasks.observeTasks(UID).first().count { it.title == "Pulih $tag" })
        } finally {
            monitors.forEach(instrumentation::removeMonitor)
            created.forEach { tasks.deleteTask(UID, it) }
            ics.delete()
            backup.delete()
            finish()
        }
    }

    @Test
    fun sharedTaskPackageImportsWithAllSubtasksAfterPreview() = runBlocking {
        val database = TazerDatabase.getInstance(context)
        val tasks = TaskRepository(database)
        val subtasks = SubtaskRepository(database)
        val tag = UUID.randomUUID().toString().take(6)
        val now = System.currentTimeMillis()
        var shared: String? = null
        val chooser = object : Instrumentation.ActivityMonitor() {
            override fun onStartActivity(intent: Intent): Instrumentation.ActivityResult? {
                if (intent.action != Intent.ACTION_CHOOSER) return null
                @Suppress("DEPRECATION")
                shared = (intent.getParcelableExtra<Intent>(Intent.EXTRA_INTENT))?.getStringExtra(Intent.EXTRA_TEXT)
                return Instrumentation.ActivityResult(Activity.RESULT_CANCELED, null)
            }
        }
        var sourceId: String? = null
        try {
            launch()
            sourceId = tasks.createTask(UID, "Paket $tag", "Kelompok $tag", "Bagi tugas presentasi", now + 3 * 86_400_000L, 4, 90, now).id
            subtasks.replace(UID, requireNotNull(sourceId), listOf("Riset materi", "Buat slide", "Latihan presentasi")
                .map { SubtaskDraft(null, it, false) })
            instrumentation.addMonitor(chooser)
            waitFor("Share action missing") { clickVisible("Bagikan tugas Paket $tag") }
            waitFor("Share sheet was not requested") { shared != null }
            val text = requireNotNull(shared)
            assertTrue(text.contains("Kategori: Kelompok $tag") && text.contains("3. Latihan presentasi"))
            assertFalse(text.contains(UID))
            tasks.deleteTask(UID, requireNotNull(sourceId))
            sourceId = null

            val link = Regex("tazer://import-task\\?d=[A-Za-z0-9_-]+").find(text)!!.value
            // The debug build registers its own scheme, so the shared tazer:// link is opened as tazer-debug://.
            val opened = link.replaceFirst("tazer://", BuildConfig.LINK_SCHEME + "://")
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(opened)).setPackage(context.packageName)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP))
            waitFor("Package preview missing") { findText("Pratinjau paket tugas") != null && findText("Paket $tag") != null }
            for (expected in listOf("Kelompok $tag", "Kesulitan 4/5 · Estimasi 90 menit", "Subtask (3)", "2. Buat slide")) {
                waitFor("Preview lacks $expected") { findText(expected) != null }
            }
            assertTrue("Nothing may save before confirmation", tasks.observeTasks(UID).first().none { it.title == "Paket $tag" })
            waitFor("Save unavailable") { clickText("Simpan tugas") }
            waitFor("Imported task missing") { runBlocking { tasks.observeTasks(UID).first().any { it.title == "Paket $tag" } } }
            val imported = tasks.observeTasks(UID).first().first { it.title == "Paket $tag" }
            sourceId = imported.id
            assertEquals(Triple("Kelompok $tag", 4, 90), Triple(imported.course, imported.difficultyScore, imported.initialEstimatedMinutes))
            assertEquals(listOf("Riset materi", "Buat slide", "Latihan presentasi"),
                subtasks.observe(UID).first().filter { it.taskId == imported.id }.sortedBy { it.position }.map { it.title })

            waitFor("Add task unavailable") { clickText("Tambah tugas") }
            waitFor("Package import button missing") { clickVisible("Impor Paket Tugas") }
            waitFor("Paste dialog missing") { findText("Teks atau kode paket") != null }
            setText("Teks atau kode paket", "bukan kode")
            waitFor("Preview button unavailable") { clickText("Pratinjau") }
            waitFor("Invalid code message missing") { findText("Kode paket tugas tidak ditemukan.") != null }
        } finally {
            instrumentation.removeMonitor(chooser)
            sourceId?.let { tasks.deleteTask(UID, it) }
            finish()
        }
    }

    @Test
    fun releaseNotesRenderWithoutMarkdownSymbols() {
        try {
            launch()
            val markdown = "## Tazer **1.7.0**\n\n- **Pencarian.** Cari tugas di dua tab.\n* Warna per mata kuliah\n\nPasang APK di atas v1.6.0."
            instrumentation.runOnMainSync {
                (activity as ComponentActivity).setContent { MaterialTheme { Column { ReleaseNotesView(markdown) } } }
            }
            waitFor("Release notes did not render") { findText("Tazer 1.7.0") != null }
            assertTrue(nodes { it.text?.toString()?.contains("Pencarian. Cari tugas di dua tab.") == true }.isNotEmpty())
            assertTrue(findText("Warna per mata kuliah") != null)
            assertTrue(nodes { node -> listOf("##", "**", "- ", "* ").any { node.text?.toString()?.startsWith(it) == true } ||
                node.text?.toString()?.contains("**") == true }.isEmpty())
        } finally {
            finish()
        }
    }

    /** v2.2.2: the date strip is click-to-select only; scrolling it browses without changing the active day. */
    @Test
    fun dateStripScrollNeverSelectsADayButTapDoes() {
        try {
            launch()
            val start = LocalDate.of(2026, 6, 10)
            val format = DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.FULL).withLocale(Indonesian)
            instrumentation.runOnMainSync {
                (activity as ComponentActivity).setContent {
                    MaterialTheme {
                        val dayState = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(start) }
                        val day = dayState.value
                        Column {
                            androidx.compose.material3.Text("aktif=$day")
                            DateSpinner(day, start, { dayState.value = it })
                        }
                    }
                }
            }
            waitFor("Strip did not render") { findText("aktif=$start") != null }
            val strip = waitForNode("Strip missing") { find { it.contentDescription?.toString() == "Pilih tanggal" } }
            val r = bounds(strip)
            // Stay clear of the screen edges: a swipe starting within ~24 dp of an edge is the system back gesture on
            // gesture-navigation phones, which would finish the activity instead of scrolling the strip.
            val near = r.left + r.width() * 0.2f
            val far = r.right - r.width() * 0.2f
            repeat(3) {
                swipe(far, r.exactCenterY(), near, r.exactCenterY())
                swipe(near, r.exactCenterY(), far, r.exactCenterY())
            }
            swipe(far, r.exactCenterY(), near, r.exactCenterY())
            SystemClock.sleep(1_200)
            assertTrue("Scrolling the strip must not change the active day", findText("aktif=$start") != null)
            // Compose date cells expose a click action but not isClickable on every device, so tap the cell's centre directly.
            val cell = nodes { it.contentDescription?.toString()?.let { d -> d != "Pilih tanggal" && d.contains(" ") && d.first().isLetter() && d.contains("20") } == true }
                .firstOrNull { it.contentDescription?.toString()?.startsWith(format.format(start)) != true && bounds(it).width() > 0 && bounds(it).left >= r.left && bounds(it).right <= r.right }
            assertTrue("A visible date to tap", cell != null)
            val c = bounds(cell!!)
            tap(c.exactCenterX(), c.exactCenterY())
            waitFor("Tap must change the active day") { find { it.text?.toString()?.startsWith("aktif=") == true && it.text?.toString() != "aktif=$start" } != null }
        } finally {
            finish()
        }
    }

    /**
     * v2.2.3: the strip's month label always names the month at the strip's centre (Des -> Jan, Jan -> Des, Nov and
     * far scrolls), scrolling never changes the active day, and only a tapped date, the month picker or Hari Ini does.
     */
    @Test
    fun dateStripMonthLabelFollowsScrollAcrossMonthsWithoutSelecting() {
        try {
            launch()
            val start = LocalDate.of(2026, 12, 21)
            instrumentation.runOnMainSync {
                (activity as ComponentActivity).setContent {
                    MaterialTheme {
                        val dayState = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(start) }
                        val day = dayState.value
                        Column {
                            androidx.compose.material3.Text("aktif=$day")
                            DateSpinner(day, start, { dayState.value = it })
                        }
                    }
                }
            }
            waitFor("Strip did not render") { findText("aktif=$start") != null && centeredStripDate() == start }
            val r = bounds(waitForNode("Strip missing") { find { it.contentDescription?.toString() == "Pilih tanggal" } })
            // 20%..80% of the strip, clear of the system back gesture at the screen edges.
            val near = r.left + r.width() * .2f
            val far = r.right - r.width() * .2f
            val y = r.exactCenterY()
            fun settle(where: String) {
                automation.waitForIdle(400, 5_000)
                waitFor("$where: label must match the centred date") {
                    centeredStripDate()?.let { findText(monthYear(it)) } != null
                }
                assertTrue("$where: scrolling must not change the active day", findText("aktif=$start") != null)
            }
            fun scrollTo(month: LocalDate, forward: Boolean) {
                repeat(25) {
                    if (centeredStripDate()?.let { it.year == month.year && it.month == month.month } == true) return
                    if (forward) swipe(far, y, near, y) else swipe(near, y, far, y)
                    settle("Towards ${monthYear(month)}")
                }
                throw AssertionError("Strip never reached ${monthYear(month)}, centred on ${centeredStripDate()}")
            }
            settle("Initial")
            assertTrue(findText("Desember 2026") != null)
            scrollTo(LocalDate.of(2027, 1, 1), forward = true)
            assertTrue("Des -> Jan must show the new year", findText("Januari 2027") != null && findText("Desember 2026") == null)
            scrollTo(LocalDate.of(2026, 12, 1), forward = false)
            scrollTo(LocalDate.of(2026, 11, 1), forward = false)
            assertTrue(findText("November 2026") != null)
            // Hari Ini recentres even though the active day never changed.
            assertTrue(clickText("Hari Ini"))
            waitFor("Hari Ini must recentre the strip and its label") { centeredStripDate() == start && findText("Desember 2026") != null }
            scrollTo(LocalDate.of(2027, 2, 1), forward = true)

            val target = requireNotNull(stripDates().filter { (_, b) -> b.left >= r.left && b.right <= r.right }
                .filter { (date, _) -> date.month == java.time.Month.FEBRUARY }
                .maxByOrNull { (_, b) -> kotlin.math.abs(b.centerX() - r.centerX()) }) { "No February date to tap" }
            tap(target.second.exactCenterX(), target.second.exactCenterY())
            waitFor("Tapping ${target.first} must select exactly it and keep the label in step") {
                findText("aktif=${target.first}") != null && centeredStripDate() == target.first && findText(monthYear(target.first)) != null
            }

            // The picker opens on the browsed month and lands strip, label and active day on the chosen one.
            assertTrue(clickText(monthYear(target.first)))
            waitFor("Month picker did not open") { findText("Pilih bulan") != null && findText("2027") != null }
            val expected = LocalDate.of(2027, 9, target.first.dayOfMonth)
            assertTrue(clickText("Sep"))
            waitFor("Picker must land on $expected") {
                findText("Pilih bulan") == null && findText("aktif=$expected") != null && centeredStripDate() == expected && findText("September 2027") != null
            }
            assertTrue(clickText("Hari Ini"))
            waitFor("Hari Ini must return to $start") {
                findText("aktif=$start") != null && centeredStripDate() == start && findText("Desember 2026") != null
            }
        } finally {
            finish()
        }
    }

    /** Every visible strip cell as its date and screen bounds. */
    private fun stripDates(): List<Pair<LocalDate, Rect>> {
        val format = DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.FULL).withLocale(Indonesian)
        return scheduleDates().mapNotNull { node ->
            val text = node.contentDescription.toString().removeSuffix(", hari ini")
            runCatching { LocalDate.parse(text, format) }.getOrNull()?.let { it to bounds(node) }
        }
    }

    private fun centeredStripDate(): LocalDate? {
        val centre = context.resources.displayMetrics.widthPixels / 2
        return stripDates().minByOrNull { (_, b) -> kotlin.math.abs(b.centerX() - centre) }?.first
    }

    private fun monthYear(date: LocalDate) = DateTimeFormatter.ofPattern("MMMM yyyy", Indonesian).format(date)

    private fun setText(label: String, value: String) {
        waitFor("Text field $label missing") {
            val field = find { (it.contentDescription?.toString() == label || hasText(it, label)) && it.isEditable }
                ?: generateSequence(find { it.text?.toString() == label || it.contentDescription?.toString() == label }) { it.up }
                    .firstOrNull { it.isEditable }
            field?.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, android.os.Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, value)
            }) == true
        }
    }

    /** A slow drag that scrolls about a quarter screen without a fling, so mid-page targets are not skipped. */
    private fun gentleScroll(upward: Boolean = false): Boolean {
        val display = context.resources.displayMetrics
        val x = display.widthPixels / 2f
        val down = SystemClock.uptimeMillis()
        for (i in 0..20) {
            val action = when (i) { 0 -> MotionEvent.ACTION_DOWN; 20 -> MotionEvent.ACTION_UP; else -> MotionEvent.ACTION_MOVE }
            val travel = .25f * minOf(i, 18) / 18
            val y = display.heightPixels * if (upward) .45f + travel else .70f - travel
            val event = MotionEvent.obtain(down, down + i * 40L, action, x, y, 0)
            try { automation.injectInputEvent(event, true) } finally { event.recycle() }
        }
        SystemClock.sleep(300)
        return false
    }

    private fun sameColor(expected: Int, actual: Int) = listOf(16, 8, 0).all { shift ->
        kotlin.math.abs((expected shr shift and 0xFF) - (actual shr shift and 0xFF)) <= 6
    }

    private fun switchNode(label: String) = nodes {
        it.isCheckable && (it.text?.toString()?.contains(label) == true || hasText(it, label))
    }.firstOrNull()
    private fun navigationSelected(label: String): Boolean {
        if (Build.VERSION.SDK_INT >= 34) automation.clearCache() // Selection changes do not always refresh cached nodes.
        return nodes { it.text?.toString() == label }.any { node -> generateSequence(node) { it.up }.any { it.isSelected } }
    }
    /** Scrolls until the target is on screen, then clicks it through accessibility, independent of position. */
    private fun clickVisible(text: String, upward: Boolean = false): Boolean {
        var node = find { it.text?.toString() == text || it.contentDescription?.toString() == text } ?: return gentleScroll(upward)
        while (!node.isClickable) node = node.up ?: return false
        return node.isEnabled && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }
    private fun tapSwitch(label: String): Boolean = switchNode(label)?.let(::tapNode) == true
    private fun switchChecked(label: String): Boolean = switchNode(label)?.isChecked == true

    /** ColorOS and similar builds refuse shell permission grants unless the owner changes a developer option. */
    private fun grantNotificationsOrSkip() {
        try {
            automation.grantRuntimePermission(context.packageName, Manifest.permission.POST_NOTIFICATIONS)
        } catch (_: SecurityException) {
            assumeTrue("This device blocks shell permission grants; notification checks need an emulator or a device that allows them", false)
        }
    }

    /** Parent node, refreshed before API 34 so bounds and enabled state are not read from a stale cache. */
    private val AccessibilityNodeInfo.up: AccessibilityNodeInfo?
        get() = parent?.also { if (Build.VERSION.SDK_INT < 34) it.refresh() }

    private fun waitForNode(message: String, find: () -> AccessibilityNodeInfo?): AccessibilityNodeInfo {
        var found: AccessibilityNodeInfo? = null
        waitFor(message) { found = find(); found != null }
        return requireNotNull(found)
    }

    private fun waitFor(message: String, timeoutMs: Long = 12_000L, condition: () -> Boolean) {
        val deadline = SystemClock.elapsedRealtime() + timeoutMs
        while (SystemClock.elapsedRealtime() < deadline) {
            if (condition()) return
            SystemClock.sleep(100)
        }
        val visible = runCatching { nodes { !it.text.isNullOrBlank() }.map { it.text.toString() }.take(30) }.getOrDefault(emptyList())
        throw AssertionError("$message | visible: $visible")
    }

    private fun nodes(predicate: (AccessibilityNodeInfo) -> Boolean): List<AccessibilityNodeInfo> {
        val result = mutableListOf<AccessibilityNodeInfo>()
        fun visit(node: AccessibilityNodeInfo?) {
            if (node == null) return
            // Before API 34 there is no clearCache(); refresh() bypasses the cache so Compose text updates show.
            if (Build.VERSION.SDK_INT < 34) node.refresh()
            if (!node.isVisibleToUser) return
            if (predicate(node)) result.add(node)
            for (i in 0 until node.childCount) visit(node.getChild(i))
        }
        // Only our own window: on the owner's phone the daily Tazer can surface between tests and must never be touched.
        val root = automation.rootInActiveWindow ?: return result
        if (root.packageName?.toString() != context.packageName) return result
        visit(root)
        return result
    }

    private fun find(predicate: (AccessibilityNodeInfo) -> Boolean) = nodes(predicate).firstOrNull()
    private fun findText(text: String) = find { it.text?.toString() == text || it.contentDescription?.toString() == text }
    private fun clickText(text: String): Boolean =
        nodes { it.text?.toString() == text || it.contentDescription?.toString() == text }.any(::tapNode)
    private fun isChoiceSelected(label: String): Boolean {
        var node = findText(label)
        while (node != null) {
            if (node.isChecked || node.isSelected) return true
            node = node.up
        }
        return false
    }
    private fun taggedWithText(tag: String, text: String): AccessibilityNodeInfo? = nodes {
        it.viewIdResourceName == tag && hasText(it, text)
    }.firstOrNull()
    private fun hasText(node: AccessibilityNodeInfo, text: String): Boolean {
        if (node.text?.toString() == text || node.contentDescription?.toString()?.contains(text) == true) return true
        return (0 until node.childCount).any { node.getChild(it)?.let { child -> hasText(child, text) } == true }
    }
    private fun bounds(node: AccessibilityNodeInfo) = Rect().also { node.getBoundsInScreen(it) }
    /** Bounds of the floating bottom bar: the first ancestor of the "Tugas" tab label that spans most of the width. */
    private fun bottomBar(): Rect {
        if (Build.VERSION.SDK_INT >= 34) automation.clearCache()
        val width = context.resources.displayMetrics.widthPixels
        val label = nodes { it.text?.toString() == "Tugas" }.maxBy { bounds(it).top }
        return requireNotNull(generateSequence(label) { it.up }.map(::bounds).firstOrNull { it.width() > width * 0.8 }) {
            "Bottom bar missing"
        }
    }
    private fun tapNode(node: AccessibilityNodeInfo): Boolean {
        var target: AccessibilityNodeInfo? = node
        while (target != null && !target.isClickable) target = target.up
        if (target?.isEnabled != true) return false
        val rect = bounds(target)
        tap(rect.exactCenterX(), rect.exactCenterY())
        return true
    }
    private fun tap(x: Float, y: Float) {
        val down = SystemClock.uptimeMillis()
        for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
            // Fixed 40 ms press: NumberPicker only steps on taps shorter than the 100 ms tap timeout,
            // which a slow emulator can exceed if the up event takes the wall-clock time of injection.
            val event = MotionEvent.obtain(down, if (action == MotionEvent.ACTION_DOWN) down else down + 40, action, x, y, 0)
            try { automation.injectInputEvent(event, true) } finally { event.recycle() }
        }
    }
    private fun scrollUp(): Boolean {
        val display = context.resources.displayMetrics
        val x = display.widthPixels / 2f
        val down = SystemClock.uptimeMillis()
        for (i in 0..10) {
            val action = when (i) { 0 -> MotionEvent.ACTION_DOWN; 10 -> MotionEvent.ACTION_UP; else -> MotionEvent.ACTION_MOVE }
            val event = MotionEvent.obtain(down, down + i * 30L, action, x, display.heightPixels * (.75f - .4f * i / 10), 0)
            try { automation.injectInputEvent(event, true) } finally { event.recycle() }
        }
        return false
    }

    private companion object {
        const val UID = "tazer-demo-local"
        const val MOCK_PRO = "demo-pro"
        val DateDescription = Regex("^\\p{L}+, \\d")
    }
}
