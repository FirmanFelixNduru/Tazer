package com.tazer.taskorganizer.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.TextButton
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import com.tazer.taskorganizer.BuildConfig
import com.tazer.taskorganizer.data.UserKind
import com.tazer.taskorganizer.domain.FocusPresetMode
import com.tazer.taskorganizer.timer.BriefingPreferences
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListLayoutInfo
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tazer.taskorganizer.data.FixedScheduleKind
import com.tazer.taskorganizer.data.UserProfile
import com.tazer.taskorganizer.data.WorkSession
import com.tazer.taskorganizer.data.WorkSessionState
import com.tazer.taskorganizer.domain.ScheduleRule
import com.tazer.taskorganizer.domain.FocusPreset
import com.tazer.taskorganizer.domain.Scheduler
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import kotlin.math.abs
import com.tazer.taskorganizer.domain.TaskSearch

private val SpinnerDateFormat = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(Indonesian)

/** The date whose cell is nearest the strip's viewport centre, or null before the first layout. Display only. */
internal fun visibleCenterDay(layout: LazyListLayoutInfo, startEpoch: Long): LocalDate? {
    val centre = (layout.viewportStartOffset + layout.viewportEndOffset) / 2f
    return layout.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2f - centre) }
        ?.let { LocalDate.ofEpochDay(startEpoch + it.index) }
}

@Composable
internal fun DateSpinner(day: LocalDate, today: LocalDate, selectDay: (LocalDate) -> Unit, modifier: Modifier = Modifier) {
    val startEpoch = rememberSaveable { day.toEpochDay() - 700_000 }
    val dayCount = 1_400_001
    val selectedIndex = (day.toEpochDay() - startEpoch).coerceIn(0, dayCount - 1L).toInt()
    val dates = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex)
    var navigationRequest by remember { mutableIntStateOf(0) }
    val request = navigationRequest

    fun navigateTo(date: LocalDate) {
        navigationRequest++
        selectDay(date)
    }

    // v2.2.2: click-to-select only. Scrolling the strip merely browses; the day changes solely through navigateTo
    // (tap, month picker, "Hari Ini"). This effect only re-centres the chosen date after such an explicit change.
    LaunchedEffect(dates, selectedIndex, request) {
        val layout = dates.layoutInfo
        val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2f
        val target = layout.visibleItemsInfo.firstOrNull { it.index == selectedIndex }
        when {
            target == null -> dates.scrollToItem(selectedIndex)
            abs(target.offset + target.size / 2f - viewportCenter) > 1f -> dates.animateScrollToItem(selectedIndex)
        }
    }

    // v2.2.3: the month label follows the date at the strip's centre while browsing. Display only: it never calls
    // selectDay. Before the first layout it falls back to the active day's month.
    val visibleMonth by remember(dates, startEpoch, day) {
        derivedStateOf { YearMonth.from(visibleCenterDay(dates.layoutInfo, startEpoch) ?: day) }
    }

    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            // The label takes what "Hari Ini" leaves, so a long month never squeezes the button at large font sizes.
            MonthPicker(visibleMonth, Modifier.weight(1f, fill = false).padding(end = 8.dp)) { month ->
                navigateTo(month.atDay(day.dayOfMonth.coerceAtMost(month.lengthOfMonth())))
            }
            FilledTonalButton(onClick = { navigateTo(today) }, border = BorderStroke(1.dp, colors.outline)) { Text("Hari Ini", maxLines = 1) }
        }
        BoxWithConstraints(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
            val cellWidth = 56.dp.coerceAtMost(maxWidth)
            LazyRow(
                // Scrolling from the strip's edge must not trigger the system back gesture.
                modifier = Modifier.fillMaxWidth().systemGestureExclusion().testTag("schedule-date-spinner").selectableGroup()
                    .semantics { contentDescription = "Pilih tanggal" }
                    .drawWithCache {
                        val fade = 24.dp.toPx().coerceAtMost(size.width / 6f)
                        val surface = colors.surface
                        val clearSurface = surface.copy(alpha = 0f)
                        val left = Brush.horizontalGradient(listOf(surface, clearSurface), endX = fade)
                        val right = Brush.horizontalGradient(listOf(clearSurface, surface), startX = size.width - fade, endX = size.width)
                        onDrawWithContent {
                            drawContent()
                            if (fade > 0f) {
                                val edgeSize = Size(fade, size.height)
                                drawRect(left, size = edgeSize)
                                drawRect(right, topLeft = Offset(size.width - fade, 0f), size = edgeSize)
                            }
                        }
                    },
                state = dates,
                contentPadding = PaddingValues(horizontal = (maxWidth - cellWidth) / 2),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(dayCount, key = { startEpoch + it }) { index ->
                    val date = LocalDate.ofEpochDay(startEpoch + index)
                    val isSelected = date == day
                    val reduced = tzReduced()
                    // v2.2.0 pill glide: the fill and label colour ease between cells and the chosen one springs up a touch.
                    val fillColor by animateColorAsState(if (isSelected) colors.primary else Color.Transparent, TzMotion.effects(reduced), label = "date-fill")
                    val inkColor by animateColorAsState(if (isSelected) colors.onPrimary else colors.onSurface, TzMotion.effects(reduced), label = "date-ink")
                    val pop by animateFloatAsState(if (isSelected) 1.06f else 1f, TzMotion.spatial(reduced), label = "date-pop")
                    Surface(
                        modifier = Modifier.graphicsLayer { scaleX = pop; scaleY = pop }
                            .width(cellWidth).heightIn(min = 48.dp).testTag("schedule-date-$date")
                            .selectable(selected = isSelected, role = Role.Button, onClick = { navigateTo(date) })
                            .semantics {
                                contentDescription = SpinnerDateFormat.format(date) + if (date == today) ", hari ini" else ""
                            },
                        shape = RoundedCornerShape(14.dp),
                        border = if (isSelected) null else BorderStroke(1.dp, colors.outline),
                        color = fillColor,
                        contentColor = inkColor,
                    ) {
                        Column(
                            Modifier.clearAndSetSemantics { }.padding(vertical = 10.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(date.dayOfWeek.getDisplayName(TextStyle.SHORT, Indonesian), style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            Text(date.dayOfMonth.toString(), style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Pengaturan (v2.0.1): five collapsible group cards, each with an icon, its title and a live one-line summary of what
 * is active. All groups start closed, so the five categories fit on one screen.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SettingsScreen(
    workspace: Workspace, state: TazerState, model: TazerViewModel, theme: TazerThemeMode,
    setTheme: (TazerThemeMode) -> Unit, accent: TazerAccent, setAccent: (TazerAccent) -> Unit,
    permissionRefresh: Int, requestNotifications: () -> Unit, openFocusSettings: () -> Unit,
) {
    val profile = workspace.profile
    val context = LocalContext.current
    // Every group starts closed with its live summary, so all five fit on one screen even with large fonts.
    var appearance by rememberSaveable { mutableStateOf(false) }
    var planner by rememberSaveable { mutableStateOf(false) }
    var notifications by rememberSaveable { mutableStateOf(false) }
    var account by rememberSaveable { mutableStateOf(false) }
    var about by rememberSaveable { mutableStateOf(false) }
    var categories by rememberSaveable { mutableStateOf(false) }
    var calendarGroup by rememberSaveable { mutableStateOf(false) }
    var settingsMode by rememberSaveable { mutableStateOf(false) }
    val kind = state.planner.kind ?: UserKind.STUDENT
    val focus = model.focus.focusSettings()
    val briefing = remember(permissionRefresh, notifications, state.now / 60_000) { BriefingPreferences(context).read() }
    if (settingsMode) DayModeSheet(state, java.time.LocalDate.now(), model) { settingsMode = false }
    LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp)) {
        item(key = "appearance") {
            SettingsGroup(TazerGlyph.Palette, "Tampilan & Personalisasi",
                "${theme.label} · Aksen ${accent.label} · Profil ${kind.label}", appearance, { appearance = !appearance }) {
                ThemeSetting(theme, setTheme, accent, setAccent, compact = true)
                HapticSetting()
                Text("Profil penggunaan", style = MaterialTheme.typography.labelLarge, color = neu().muted)
                NeuSegmented(UserKind.entries.map { it.label }, UserKind.entries.indexOf(kind), { model.saveKind(UserKind.entries[it]) })
                TextButton(onClick = { categories = !categories }, modifier = Modifier.semantics {
                    stateDescription = if (categories) "Terbuka" else "Tertutup"
                }) { Text(if (categories) "Tutup kategori & warna" else "Kelola kategori & warna", color = neu().accent) }
                if (categories) {
                    CategorySetting(workspace, state, model, compact = true)
                    CourseColorSetting(remember(workspace.tasks, workspace.routines) {
                        TaskSearch.courses(workspace.tasks.map { it.course } + workspace.routines.map { it.category })
                    }, model::chooseCourseColor)
                }
            }
        }
        item(key = "planner") {
            val preset = when (focus.preset.mode) {
                FocusPresetMode.DEEP_WORK -> "Deep Work"
                FocusPresetMode.POMODORO -> "Pomodoro"
                FocusPresetMode.CUSTOM -> "Kustom"
            }
            SettingsGroup(TazerGlyph.Timer, "Jadwal & Auto-Planner",
                "Jeda ${state.planner.bufferMinutes} mnt · $preset ${focus.preset.workMinutes}/${focus.preset.breakMinutes} · " +
                    if (focus.dndEnabled) "DND Fokus" else "DND mati", planner, { planner = !planner }) {
                SettingRowTitle("Lama Jeda Antar-Lapisan", "Jarak aman antar blok otomatis di Hari Ini.")
                BufferEditor(state.planner.bufferMinutes, state.busy, showHeading = false) { minutes ->
                    model.saveBuffer(minutes) { model.showMessage("Jeda $minutes menit diterapkan.") }
                }
                SettingRowTitle("Preset Focus Timer & DND",
                    "${focus.preset.workMinutes} mnt fokus · ${focus.preset.breakMinutes} mnt istirahat · Ringbell 3 dtk")
                OutlinedButton(onClick = openFocusSettings) { Text("Pengaturan fokus") }
                ProfileForm(profile, state.busy, model)
                SettingRowTitle("Preset Hari", "Default: ${state.planner.defaultMode.label}. Bisa diganti per hari dari Hari Ini.")
                OutlinedButton(onClick = { settingsMode = true }) { Text("Pilih preset hari") }
            }
        }
        item(key = "calendar-integration") {
            SettingsGroup(TazerGlyph.Calendar, "Integrasi Kalender",
                if (state.calendarFeed) "Google Calendar tersambung" else "Google Calendar belum tersambung",
                calendarGroup, { calendarGroup = !calendarGroup }) {
                CalendarIntegrationSetting(state, model)
            }
        }
        item(key = "notifications") {
            val briefingText = when {
                briefing.morningEnabled && briefing.eveningEnabled -> "Briefing pagi & malam"
                briefing.morningEnabled -> "Briefing pagi"
                briefing.eveningEnabled -> "Briefing malam"
                else -> "Tanpa briefing"
            }
            val reminders = state.reminders
            SettingsGroup(TazerGlyph.Bell, "Notifikasi & Pengingat",
"${reminders.summary} · $briefingText", notifications, { notifications = !notifications }) {
                ReminderSetting(reminders, permissionRefresh, model::saveReminders, requestNotifications, showHeading = false)
                HorizontalDivider(color = neu().outline.copy(alpha = .3f))
                DailyBriefingSetting(permissionRefresh, requestNotifications)
            }
        }
        item(key = "account") {
            val who = when {
                state.guest -> "Mode Lokal"
                state.demo -> "Demo lokal"
                else -> state.subscription?.tier?.name?.let { "Akun $it" } ?: "Akun"
            }
            SettingsGroup(TazerGlyph.Cloud, "Akun & Sinkronisasi",
                "$who · ${if (state.cloudStatus != null) "Cloud Sync" else "Tanpa Cloud Sync"} · Backup JSON & .ics",
                account, { account = !account }) {
                AccountSettings(state, model)
                state.cloudStatus?.let { status ->
                    HorizontalDivider(color = neu().outline.copy(alpha = .3f))
                    Text("Sinkronisasi cloud", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                    Text(status, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    PrimaryButton(onClick = model::syncNow, enabled = !state.cloudSyncing) { Text("Sinkronkan sekarang") }
                }
                HorizontalDivider(color = neu().outline.copy(alpha = .3f))
                DataBackupSetting(state.busy, model)
            }
        }
        item(key = "about") {
            SettingsGroup(TazerGlyph.Info, "Tentang & Pembaruan", "Tazer v${BuildConfig.VERSION_NAME} · Cek Update GitHub Releases",
                about, { about = !about }) {
                ReleaseUpdateSetting()
            }
        }
    }
}

/** Haptic on/off (v2.2.0). Reduced Motion follows the system animation scale, so it has no switch here. */
@Composable
private fun HapticSetting() {
    val motion = LocalTzMotionSettings.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp)
            .toggleable(motion.hapticsEnabled, role = Role.Switch, onValueChange = { motion.setHaptics(it) })
            .testTag("haptic-setting"),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            SettingRowTitle("Haptic", "Getaran halus saat menekan dan menyelesaikan. Animasi ikut setelan sistem.")
        }
        androidx.compose.material3.Switch(checked = motion.hapticsEnabled, onCheckedChange = null)
    }
}

@Composable
private fun SettingRowTitle(title: String, detail: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** One accordion group of Pengaturan: icon tile, title, live summary and a chevron that turns while open. */
@Composable
private fun SettingsGroup(
    glyph: TazerGlyph, title: String, summary: String, expanded: Boolean, toggle: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val neu = neu()
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, TzMotion.spatial(tzReduced()), label = "settings-chevron")
    NeuCard(Modifier.fillMaxWidth().padding(vertical = 6.dp), border = if (expanded) neu.accent.copy(alpha = .55f) else null) {
        Column(Modifier.animateContentSize(TzMotion.spatial(tzReduced()))) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 68.dp)
                    .clickable(role = Role.Button, onClickLabel = if (expanded) "Tutup grup" else "Buka grup", onClick = toggle)
                    .semantics { stateDescription = if (expanded) "Terbuka" else "Tertutup"; heading() }
                    .testTag("settings-group")
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(Modifier.size(42.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center) {
                    CompositionLocalProvider(LocalContentColor provides neu.accent) { TazerIcon(glyph) }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = neu.ink)
                    Text(summary, style = MaterialTheme.typography.bodySmall, color = neu.muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Box(Modifier.rotate(rotation)) {
                    CompositionLocalProvider(LocalContentColor provides if (expanded) neu.accent else neu.muted) { TazerIcon(TazerGlyph.Down) }
                }
            }
            if (expanded) {
                HorizontalDivider(color = neu.outline.copy(alpha = .3f))
                Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp), content = content)
            }
        }
    }
}

@Composable
private fun ProfileForm(profile: UserProfile, busy: Boolean, model: TazerViewModel) {
    var start by rememberSaveable(profile.ownerUid, profile.activeStartMinute) { mutableStateOf(formatMinute(profile.activeStartMinute)) }
    var end by rememberSaveable(profile.ownerUid, profile.activeEndMinute) { mutableStateOf(formatMinute(profile.activeEndMinute)) }
    var zone by rememberSaveable(profile.ownerUid, profile.zoneId) { mutableStateOf(profile.zoneId) }
    val parsedStart = parseMinute(start)
    val parsedEnd = parseMinute(end)
    val zoneId = remember(zone) { runCatching { ZoneId.of(zone.trim()) }.getOrNull()?.takeIf { it.id in ZoneId.getAvailableZoneIds() } }
    val validRange = parsedStart != null && parsedEnd != null && parsedStart < parsedEnd
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Jam aktif", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        Text("Atur waktu yang tersedia untuk sesi fokus.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        TimeField(start, { start = it }, "Mulai", busy)
        TimeField(end, { end = it }, "Selesai", busy)
        OutlinedTextField(zone, { zone = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Zona waktu") },
            singleLine = true, enabled = !busy, isError = zoneId == null)
        if (!validRange) Text("Jam selesai harus setelah jam mulai.", color = MaterialTheme.colorScheme.error)
        PrimaryButton(
            onClick = {
                model.saveProfile(requireNotNull(zoneId), requireNotNull(parsedStart), requireNotNull(parsedEnd)) {
                    model.showMessage("Jam aktif tersimpan.")
                }
            }, enabled = !busy && validRange && zoneId != null,
        ) { Text("Simpan jam aktif") }
    }
}

@Composable
private fun TimeField(text: String, update: (String) -> Unit, label: String, busy: Boolean) {
    OutlinedTextField(text, update, label = { Text(label + " (HH:mm)") }, singleLine = true, enabled = !busy,
        isError = parseMinute(text) == null, modifier = Modifier.fillMaxWidth())
}

internal fun dayName(day: Int) = DayOfWeek.of(day).getDisplayName(TextStyle.FULL, Indonesian)
