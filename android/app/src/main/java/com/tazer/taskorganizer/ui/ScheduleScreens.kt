package com.tazer.taskorganizer.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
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
import kotlinx.coroutines.coroutineScope
import com.tazer.taskorganizer.domain.TaskSearch
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

private val SpinnerDateFormat = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(Indonesian)

@Composable
internal fun DateSpinner(day: LocalDate, today: LocalDate, selectDay: (LocalDate) -> Unit, modifier: Modifier = Modifier) {
    val startEpoch = rememberSaveable { day.toEpochDay() - 700_000 }
    val dayCount = 1_400_001
    val selectedIndex = (day.toEpochDay() - startEpoch).coerceIn(0, dayCount - 1L).toInt()
    val dates = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex)
    val latestSelectDay by rememberUpdatedState(selectDay)
    var navigationRequest by remember { mutableIntStateOf(0) }
    val request = navigationRequest

    fun navigateTo(date: LocalDate) {
        navigationRequest++
        selectDay(date)
    }

    LaunchedEffect(dates, selectedIndex, request) {
        val layout = dates.layoutInfo
        val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2f
        val target = layout.visibleItemsInfo.firstOrNull { it.index == selectedIndex }
        coroutineScope {
            // A new drag can cancel the centering animation while the observer stays active.
            launch {
                when {
                    target == null -> dates.scrollToItem(selectedIndex)
                    abs(target.offset + target.size / 2f - viewportCenter) > 1f -> dates.animateScrollToItem(selectedIndex)
                }
            }
        }
        snapshotFlow {
            if (navigationRequest != request || dates.isScrollInProgress) null
            else {
                val settled = dates.layoutInfo
                val center = (settled.viewportStartOffset + settled.viewportEndOffset) / 2f
                settled.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2f - center) }?.index
            }
        }.filterNotNull().collect { index ->
            if (index != selectedIndex) latestSelectDay(LocalDate.ofEpochDay(startEpoch + index))
        }
    }

    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            MonthPicker(YearMonth.from(day)) { month -> navigateTo(month.atDay(day.dayOfMonth.coerceAtMost(month.lengthOfMonth()))) }
            FilledTonalButton(onClick = { navigateTo(today) }, border = BorderStroke(1.dp, colors.outline)) { Text("Hari Ini") }
        }
        BoxWithConstraints(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
            val cellWidth = 56.dp.coerceAtMost(maxWidth)
            LazyRow(
                modifier = Modifier.fillMaxWidth().testTag("schedule-date-spinner").selectableGroup()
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
                flingBehavior = rememberSnapFlingBehavior(dates, SnapPosition.Center),
            ) {
                items(dayCount, key = { startEpoch + it }) { index ->
                    val date = LocalDate.ofEpochDay(startEpoch + index)
                    val isSelected = date == day
                    Surface(
                        modifier = Modifier.width(cellWidth).heightIn(min = 48.dp).testTag("schedule-date-$date")
                            .selectable(selected = isSelected, role = Role.Button, onClick = { navigateTo(date) })
                            .semantics {
                                contentDescription = SpinnerDateFormat.format(date) + if (date == today) ", hari ini" else ""
                            },
                        shape = RoundedCornerShape(14.dp),
                        border = if (isSelected) null else BorderStroke(1.dp, colors.outline),
                        color = if (isSelected) colors.primary else Color.Transparent,
                        contentColor = if (isSelected) colors.onPrimary else colors.onSurface,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SettingsScreen(
    workspace: Workspace, state: TazerState, model: TazerViewModel, theme: TazerThemeMode,
    setTheme: (TazerThemeMode) -> Unit, accent: TazerAccent, setAccent: (TazerAccent) -> Unit,
    permissionRefresh: Int, requestNotifications: () -> Unit, openFocusSettings: () -> Unit,
) {
    val profile = workspace.profile
    LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)) {
        // Each settings group is one raised card on the canvas, in the same order as before.
        item {
            SettingsCard { ThemeSetting(theme, setTheme, accent, setAccent) }
            SettingsCard { DailyBriefingSetting(permissionRefresh, requestNotifications) }
            SettingsCard { ReleaseUpdateSetting() }
            SettingsCard { OutlinedButton(onClick = openFocusSettings) { Text("Pengaturan fokus") } }
            SettingsCard { ReminderSetting(state.reminders, permissionRefresh, model::saveReminders, requestNotifications) }
            SettingsCard { BufferEditor(state.planner.bufferMinutes, state.busy) { minutes -> model.saveBuffer(minutes) { model.showMessage("Jeda transisi $minutes menit diterapkan.") } } }
            SettingsCard { CategorySetting(workspace, state, model) }
            state.cloudStatus?.let { status ->
                SettingsCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Sinkronisasi cloud", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                        Text(status, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        PrimaryButton(onClick = model::syncNow, enabled = !state.cloudSyncing) { Text("Sinkronkan sekarang") }
                    }
                }
            }
            SettingsCard { ProfileForm(profile, state.busy, model) }
        }
        item {
            SettingsCard {
                CourseColorSetting(remember(workspace.tasks, workspace.routines) {
                    TaskSearch.courses(workspace.tasks.map { it.course } + workspace.routines.map { it.category })
                },
                    model::chooseCourseColor)
            }
            SettingsCard { DataBackupSetting(state.busy, model) }
            SettingsCard { AccountSettings(state, model) }
        }
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    NeuCard(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(Modifier.padding(18.dp)) { content() }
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
