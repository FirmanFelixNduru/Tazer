package com.tazer.taskorganizer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tazer.taskorganizer.data.Routine
import com.tazer.taskorganizer.data.RoutineDraft
import com.tazer.taskorganizer.data.UserKind
import com.tazer.taskorganizer.data.WorkSession
import com.tazer.taskorganizer.data.WorkSessionState
import com.tazer.taskorganizer.data.toSpec
import com.tazer.taskorganizer.domain.DailyPlanner
import com.tazer.taskorganizer.domain.DayPart
import com.tazer.taskorganizer.domain.FocusPreset
import com.tazer.taskorganizer.domain.PlacedRoutine
import com.tazer.taskorganizer.domain.PlannerLayer
import com.tazer.taskorganizer.domain.RoutineSpec
import com.tazer.taskorganizer.domain.ScheduleRule
import com.tazer.taskorganizer.domain.TaskSearch
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val TodayTitleFormat = DateTimeFormatter.ofPattern("EEEE, d MMMM", Indonesian)
private val shortDayNames = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

private data class DayRow(
    val id: String, val layer: PlannerLayer, val title: String, val start: Long, val end: Long,
    val routine: PlacedRoutine? = null, val session: WorkSession? = null, val category: String? = null,
    val done: Boolean = false, val detail: String? = null,
)

/** Category suggestions: the quick profile's set, the user's own list, then categories already in use. */
internal fun categorySuggestions(state: TazerState, workspace: Workspace): List<String> =
    ((state.planner.kind ?: UserKind.STUDENT).categories + state.planner.categories +
        TaskSearch.courses(workspace.tasks.map { it.course } + workspace.routines.map { it.category }))
        .map(String::trim).filter(String::isNotEmpty).distinct()

/**
 * Hari Ini (v2.0.0): the four planner layers of one date on a single timeline, with a transition pill between
 * blocks, Atur Ulang in the header and Edit / Geser / Selesai on flexible cards.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TodayScreen(
    workspace: Workspace, state: TazerState, zone: ZoneId, day: LocalDate, selectDay: (LocalDate) -> Unit,
    model: TazerViewModel, openFocus: (WorkSession) -> Unit, editRoutine: (String?) -> Unit, focusPreset: FocusPreset,
) {
    val today = localDate(state.now, zone)
    val adjustments = state.planner.day(day.toEpochDay())
    val buffer = state.planner.bufferMinutes
    val dayStart = day.atStartOfDay(zone).toInstant().toEpochMilli()
    val dayEnd = day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
    val layers = remember(workspace, day, zone, state.planner) {
        DailyPlanner.dayLayers(
            day, workspace.fixed.map { ScheduleRule(it.id, it.label, it.dayOfWeek, it.startMinute, it.endMinute) },
            workspace.events.map { it.toSpec() }, workspace.routines.map { it.toSpec() }, buffer, adjustments,
        )
    }
    val rows = remember(layers, workspace.sessions, workspace.tasks, dayStart) {
        fun at(minute: Int) = day.atStartOfDay(zone).plusMinutes(minute.toLong()).toInstant().toEpochMilli()
        fun range(start: Int, end: Int) = at(start) to if (end >= 1440) dayEnd else at(end)
        val tasks = workspace.tasks.associateBy { it.id }
        buildList {
            layers.fixed.forEach { (rule, block) ->
                val (s, e) = range(block.start, block.end)
                add(DayRow("fixed-${rule.id}", PlannerLayer.FIXED, rule.label, s, e))
            }
            layers.events.forEach { (event, block) ->
                val (s, e) = range(block.start, block.end)
                add(DayRow("event-${event.id}", PlannerLayer.EVENT, event.title, s, e))
            }
            layers.urgent?.let { block ->
                val (s, e) = range(block.start, block.end)
                add(DayRow("urgent", PlannerLayer.URGENT, "Urusan mendadak", s, e))
            }
            layers.routines.placed.forEach { placed ->
                val (s, e) = range(placed.block.start, placed.block.end)
                add(DayRow("routine-${placed.routine.id}", PlannerLayer.ROUTINE, placed.routine.title, s, e, routine = placed,
                    category = placed.routine.category, done = placed.routine.id in adjustments.doneRoutines,
                    detail = if (placed.displaced) "Jam ${formatMinute(requireNotNull(placed.routine.fixedStartMinute))} bentrok, digeser" else null))
            }
            workspace.sessions.filter {
                (it.state == WorkSessionState.PENDING || it.state in ActiveFocusStates) &&
                    (it.plannedStartAt < dayEnd && it.plannedEndAt > dayStart || it.state in ActiveFocusStates && day == today)
            }.forEach { session ->
                val task = tasks[session.taskId] ?: return@forEach
                val start = session.startedAt ?: session.plannedStartAt
                val duration = (session.cutoffElapsedMs ?: 0L) - (session.activeSinceElapsedMs ?: 0L)
                val end = if (duration > 0) start + duration else session.plannedEndAt
                val open = workspace.subtasks.filter { it.taskId == task.id }
                val detail = if (open.isEmpty()) null else "${open.count { it.completed }}/${open.size} sub-tugas selesai"
                add(DayRow("work-${session.id}", PlannerLayer.TASK, task.title, start, end, session = session,
                    category = task.course, detail = detail))
            }
        }.sortedWith(compareBy<DayRow> { it.start }.thenBy { it.layer.ordinal }.thenBy { it.id })
    }
    var reschedule by rememberSaveable { mutableStateOf(false) }
    var bufferSheet by rememberSaveable { mutableStateOf(false) }
    var shiftRow by rememberSaveable { mutableStateOf<String?>(null) }
    LazyColumn(
        Modifier.fillMaxWidth().testTag("today-timeline"),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 120.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(TodayTitleFormat.format(day).replaceFirstChar(Char::uppercase), style = MaterialTheme.typography.titleMedium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.semantics { heading() })
                    Text("${rows.size} blok · jeda $buffer menit", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (day == today) PrimaryButton(onClick = { reschedule = true }, enabled = !state.busy,
                    contentPadding = PaddingValues(start = 14.dp, end = 18.dp, top = 8.dp, bottom = 8.dp),
                    modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "Atur Ulang jadwal hari ini" }) {
                    TazerIcon(TazerGlyph.Refresh)
                    Spacer(Modifier.width(6.dp))
                    Text("Atur Ulang")
                }
            }
            DateSpinner(day, today, selectDay, Modifier.padding(top = 10.dp))
            if (state.planner.kind == null) ProfilePrompt(model::saveKind)
            FocusRhythm(focusPreset, Modifier.padding(top = 2.dp))
            if (adjustments.light || adjustments.urgent != null) {
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (adjustments.light) "Mode Hari Ringan aktif" else "Urusan mendadak sampai ${formatMinute(requireNotNull(adjustments.urgent).end)}",
                        Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (day == today) TextButton(onClick = { model.rescheduleAuto {} }, enabled = !state.busy) {
                        Text("Susun ulang", color = neu().accent)
                    }
                }
            }
            if (state.risks.isNotEmpty()) Text(
                "Risiko lewat deadline pada ${state.risks.size} tugas. Lihat tab Tugas.",
                color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 8.dp),
            )
            if (layers.allDayEvents.isNotEmpty()) FlowRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                layers.allDayEvents.forEach { LayerTag("Seharian · ${it.title}", PlannerLayer.EVENT) }
            }
            Row(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 12.dp)) {
                Text("Jam", Modifier.width(68.dp), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Jadwal", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (rows.isEmpty()) Text(
                "Belum ada blok. Ketuk + untuk menambah rutinitas atau acara.",
                Modifier.padding(vertical = 24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(rows.size, key = { rows[it].id }) { index ->
            val row = rows[index]
            if (index > 0) TransitionPill(buffer, rows[index - 1].end, row.start) { bufferSheet = true }
            DayEntry(row, state, zone, day == today, model, openFocus, editRoutine) { shiftRow = row.id }
        }
        if (layers.routines.unplaced.isNotEmpty() || layers.routines.deferred.isNotEmpty()) item {
            NeuCard(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (layers.routines.unplaced.isNotEmpty()) {
                        Text("Tidak muat hari ini", style = MaterialTheme.typography.titleSmall)
                        layers.routines.unplaced.forEach { routine ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${routine.title} · ${routine.durationMinutes} menit", Modifier.weight(1f))
                                if (day == today) TextButton(onClick = { model.shiftRoutine(routine.id, 1440, true) }) {
                                    Text("Pindah ke besok", color = neu().accent)
                                }
                            }
                        }
                    }
                    if (layers.routines.deferred.isNotEmpty()) {
                        Text("Dipindah ke besok (Mode Hari Ringan)", style = MaterialTheme.typography.titleSmall)
                        Text(layers.routines.deferred.joinToString { it.title }, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
    if (reschedule) RescheduleSheet(state, zone, model) { reschedule = false }
    if (bufferSheet) BufferSheet(buffer, state.busy, model) { bufferSheet = false }
    rows.firstOrNull { it.id == shiftRow }?.let { row ->
        ShiftDialog(row.title, close = { shiftRow = null }) { tomorrow ->
            val routine = row.routine
            if (routine != null) model.shiftRoutine(routine.routine.id, routine.block.end, tomorrow)
            else row.session?.let { model.shiftTask(it.taskId, row.end, tomorrow) }
            shiftRow = null
        }
    }
}

@Composable
private fun ProfilePrompt(choose: (UserKind) -> Unit) {
    NeuCard(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Kamu lebih banyak mengatur apa?", style = MaterialTheme.typography.titleSmall)
            Text("Tazer menyiapkan kategori awal yang cocok. Bisa diubah kapan saja di Pengaturan.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            NeuSegmented(UserKind.entries.map { it.label }, -1, { choose(UserKind.entries[it]) })
        }
    }
}

@Composable
private fun layerColors(layer: PlannerLayer): Pair<Color, Color> {
    val colors = MaterialTheme.colorScheme
    return when (layer) {
        PlannerLayer.FIXED -> colors.secondaryContainer to colors.onSecondaryContainer
        PlannerLayer.EVENT -> colors.tertiaryContainer to colors.onTertiaryContainer
        PlannerLayer.ROUTINE -> colors.primaryContainer to colors.onPrimaryContainer
        PlannerLayer.TASK -> colors.surfaceContainerHighest to colors.onSurface
        PlannerLayer.URGENT -> colors.errorContainer to colors.onErrorContainer
    }
}

/** Stronger stripe colour per layer so the left edge reads at a glance (decorative; the tag carries the name). */
@Composable
private fun layerStripe(layer: PlannerLayer): Color {
    val colors = MaterialTheme.colorScheme
    return when (layer) {
        PlannerLayer.FIXED -> colors.secondary
        PlannerLayer.EVENT -> colors.tertiary
        PlannerLayer.ROUTINE -> colors.primary
        PlannerLayer.TASK -> colors.onSurfaceVariant
        PlannerLayer.URGENT -> colors.error
    }
}

@Composable
private fun LayerTag(label: String, layer: PlannerLayer) {
    val (fill, ink) = layerColors(layer)
    Surface(shape = RoundedCornerShape(8.dp), color = fill, contentColor = ink) {
        Text(label, Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelMedium)
    }
}

/** Tappable transition between two blocks; opens Edit Lama Jeda Antar-Lapisan. */
@Composable
private fun TransitionPill(buffer: Int, previousEnd: Long, nextStart: Long, edit: () -> Unit) {
    val neu = neu()
    val gap = ((nextStart - previousEnd) / 60_000).toInt()
    val label = when {
        gap < 0 -> "Bertumpuk · jeda transisi $buffer menit"
        gap > buffer + 5 -> "Jeda transisi $buffer menit · luang ${formatGap(gap)}"
        else -> "Jeda transisi $buffer menit"
    }
    Row(Modifier.fillMaxWidth().padding(start = 68.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.clip(RoundedCornerShape(16.dp)).neumorphicInset(neu, 16.dp, 2.dp)
                .border(1.dp, neu.outline.copy(alpha = .6f), RoundedCornerShape(16.dp))
                .clickable(role = Role.Button, onClick = edit)
                .semantics { contentDescription = "$label. Ketuk untuk mengubah lama jeda" }
                .heightIn(min = 36.dp).padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) { Text(label, style = MaterialTheme.typography.labelMedium, color = neu.accent) }
    }
}

private fun formatGap(minutes: Int) = if (minutes >= 60) "${minutes / 60} j ${minutes % 60} m" else "$minutes m"

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DayEntry(
    row: DayRow, state: TazerState, zone: ZoneId, isToday: Boolean, model: TazerViewModel,
    openFocus: (WorkSession) -> Unit, editRoutine: (String?) -> Unit, shift: () -> Unit,
) {
    val now = state.now
    val active = row.session?.state in ActiveFocusStates
    val status = when {
        row.done -> "Selesai"
        row.session?.state == WorkSessionState.PAUSED -> "Dijeda"
        row.session?.state == WorkSessionState.OVERTIME -> "Lewat waktu · Lembur"
        active -> "Sedang fokus"
        row.start > now -> {
            val minutes = (row.start - now + 59_999) / 60_000
            if (minutes >= 60) "Dimulai dalam ${minutes / 60} jam ${minutes % 60} menit" else "Dimulai dalam $minutes menit"
        }
        row.end > now -> "Sedang berlangsung"
        row.layer == PlannerLayer.ROUTINE -> "Terlewat · geser atau tandai selesai"
        else -> "Berakhir"
    }
    val (fill, ink) = layerColors(row.layer)
    val flexible = row.layer == PlannerLayer.ROUTINE || row.layer == PlannerLayer.TASK
    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), verticalAlignment = Alignment.Top) {
        Column(Modifier.width(68.dp).padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(formatTime(row.start, zone), style = MaterialTheme.typography.labelLarge)
            Text(formatTime(row.end, zone), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        NeuCard(Modifier.weight(1f), radius = 18.dp) {
            val stripe = layerStripe(row.layer)
            Row(Modifier.drawBehind { drawRect(stripe, size = Size(6.dp.toPx(), size.height)) }) {
                Column(Modifier.padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(status, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(row.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).semantics { heading() })
                        val session = row.session
                        if (session != null && (active || isToday && row.end > now)) {
                            TimerIconButton(if (active) "Buka timer aktif" else "Buka timer") { openFocus(session) }
                        }
                        row.routine?.let { placed ->
                            NeuIconAction(TazerGlyph.Edit, "Edit rutinitas ${row.title}", !state.busy) { editRoutine(placed.routine.id) }
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(shape = RoundedCornerShape(8.dp), color = fill, contentColor = ink) {
                            Text(row.layer.label, Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelMedium)
                        }
                        row.category?.takeIf(String::isNotBlank)?.let { CourseChip(it) }
                        LayerTag("${((row.end - row.start) / 60_000).coerceAtLeast(1)} menit", PlannerLayer.TASK)
                        if (row.routine?.pinned == true) LayerTag("Jam terkunci", PlannerLayer.TASK)
                    }
                    row.detail?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    if (flexible && isToday && !row.done && row.session?.state !in ActiveFocusStates) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedButton(onClick = shift, enabled = !state.busy,
                                modifier = Modifier.semantics { contentDescription = "Geser ${row.title}" }) { Text("Geser") }
                            row.routine?.let { placed ->
                                TextButton(onClick = { model.setRoutineDone(placed.routine.id, localDate(row.start, zone).toEpochDay(), true) }) {
                                    Text("Selesai", color = neu().accent)
                                }
                            }
                        }
                    } else if (row.done) row.routine?.let { placed ->
                        TextButton(onClick = { model.setRoutineDone(placed.routine.id, localDate(row.start, zone).toEpochDay(), false) }) {
                            Text("Batalkan selesai", color = neu().accent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShiftDialog(title: String, close: () -> Unit, choose: (tomorrow: Boolean) -> Unit) = AlertDialog(
    onDismissRequest = close,
    title = { Text("Geser “$title”") },
    text = { Text("Pindahkan hanya blok ini. Jadwal Tetap dan acara tidak ikut bergeser.") },
    confirmButton = { PrimaryButton(onClick = { choose(false) }) { Text("Slot berikutnya") } },
    dismissButton = {
        Row {
            TextButton(onClick = close) { Text("Batal") }
            OutlinedButton(onClick = { choose(true) }) { Text("Besok") }
        }
    },
)

/** Atur Ulang: the three modes that replace “Saya lagi sibuk”. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun RescheduleSheet(state: TazerState, zone: ZoneId, model: TazerViewModel, close: () -> Unit) {
    var urgent by rememberSaveable { mutableStateOf(false) }
    var minutes by rememberSaveable { mutableIntStateOf(60) }
    var untilMinute by rememberSaveable { mutableStateOf<Int?>(null) }
    val neu = neu()
    ModalBottomSheet(onDismissRequest = close, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = neu.canvas) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Atur Ulang Jadwal", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            Text("Jadwal Tetap tidak pernah digeser. Pilih yang paling cocok dengan kondisimu.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            ModeCard("Ada Urusan Mendadak", "Buat blok sementara, lalu rutinitas dan tugas fleksibel bergeser setelahnya.", urgent) { urgent = !urgent }
            if (urgent) {
                val now = System.currentTimeMillis()
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(30, 60, 90, 120, 180).forEach { option ->
                        FilterChip(untilMinute == null && minutes == option, { minutes = option; untilMinute = null },
                            label = { Text(if (option < 60) "$option menit" else "${option / 60}${if (option % 60 == 0) "" else ",5"} jam") })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Atau selesai jam", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val current = java.time.Instant.ofEpochMilli(now).atZone(zone)
                    PickerTimeButton(untilMinute ?: ((current.hour * 60 + current.minute + minutes) % 1440), !state.busy) { untilMinute = it }
                }
                PrimaryButton(onClick = {
                    val today = localDate(now, zone)
                    val end = untilMinute?.let { today.atStartOfDay(zone).plusMinutes(it.toLong()).toInstant().toEpochMilli() }
                        ?: (now + minutes * 60_000L)
                    model.rescheduleUrgent(end, close)
                }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Geser jadwal fleksibel") }
            }
            ModeCard("Mode Hari Ringan (Lelah)", "Rutinitas non-kritis dan tugas prioritas rendah dipindah ke besok.", false) {
                model.rescheduleLight(close)
            }
            ModeCard("Susun Ulang Otomatis", "Kembalikan optimasi 4 lapisan penuh dari sekarang.", false) {
                model.rescheduleAuto(close)
            }
        }
    }
}

@Composable
private fun ModeCard(title: String, detail: String, open: Boolean, onClick: () -> Unit) {
    NeuCard(Modifier.fillMaxWidth().semantics { contentDescription = title }, onClick = onClick,
        border = if (open) neu().accent else null) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Edit Lama Jeda Antar-Lapisan: presets or a custom 0–180 minute value, saved and applied at once. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BufferSheet(current: Int, busy: Boolean, model: TazerViewModel, close: () -> Unit) {
    val neu = neu()
    ModalBottomSheet(onDismissRequest = close, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = neu.canvas) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp).navigationBarsPadding()) {
            BufferEditor(current, busy) { minutes -> model.saveBuffer(minutes) { model.showMessage("Jeda transisi $minutes menit diterapkan."); close() } }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BufferEditor(current: Int, busy: Boolean, save: (Int) -> Unit) {
    var chosen by rememberSaveable(current) { mutableIntStateOf(current) }
    var custom by rememberSaveable(current) { mutableStateOf(if (current in DailyPlanner.BUFFER_PRESETS) "" else current.toString()) }
    val customValue = custom.trim().toIntOrNull()
    val value = if (custom.isBlank()) chosen else customValue?.takeIf { it in DailyPlanner.BUFFER_RANGE }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Edit Lama Jeda Antar-Lapisan", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        Text("Jeda ini disisipkan di antara Jadwal Tetap, Acara, Rutinitas, dan Tugas. Blok fleksibel langsung dihitung ulang.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            DailyPlanner.BUFFER_PRESETS.forEach { option ->
                FilterChip(custom.isBlank() && chosen == option, { chosen = option; custom = "" }, label = { Text("$option menit") },
                    enabled = !busy, colors = accentChipColors())
            }
        }
        OutlinedTextField(custom, { custom = it.filter(Char::isDigit).take(3) }, Modifier.fillMaxWidth(),
            label = { Text("Menit kustom (0–180)") }, singleLine = true, enabled = !busy,
            isError = custom.isNotBlank() && value == null, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        PrimaryButton(onClick = { save(requireNotNull(value)) }, enabled = !busy && value != null, modifier = Modifier.fillMaxWidth()) {
            Text("Simpan jeda")
        }
    }
}

@Composable
internal fun accentChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = neu().fill, selectedLabelColor = neu().onFill,
)

// ---------------------------------------------------------------- Tambah / Kelola Rutinitas

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RoutinesPage(
    workspace: Workspace, state: TazerState, model: TazerViewModel, editId: String?, setEditId: (String?) -> Unit,
) {
    val editing = workspace.routines.firstOrNull { it.id == editId }
    var deleteId by rememberSaveable { mutableStateOf<String?>(null) }
    val categories = remember(workspace, state.planner) { categorySuggestions(state, workspace) }
    LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Rutinitas berulang seperti Gym, Baca Buku, atau Ibadah. Tazer menaruhnya di sela Jadwal Tetap dan Acara di Hari Ini.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item(key = "form-" + (editing?.id ?: "new")) {
            RoutineForm(editing, categories, state.busy, model, done = { setEditId(null) }, delete = { deleteId = it })
        }
        item {
            Text("Rutinitas tersimpan", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            if (workspace.routines.isEmpty()) Text("Belum ada rutinitas.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items(workspace.routines, key = { it.id }) { routine ->
            RoutineCard(routine, !state.busy, { setEditId(routine.id) }, { model.setRoutineActive(routine.id, it) })
        }
    }
    workspace.routines.firstOrNull { it.id == deleteId }?.let { routine ->
        AlertDialog(
            onDismissRequest = { deleteId = null },
            title = { Text("Hapus rutinitas?") },
            text = { Text(routine.title) },
            confirmButton = { PrimaryButton(onClick = { model.deleteRoutine(routine.id) { setEditId(null) }; deleteId = null }) { Text("Hapus") } },
            dismissButton = { TextButton(onClick = { deleteId = null }) { Text("Batal") } },
        )
    }
}

internal fun routineSummary(routine: RoutineSpec): String {
    val days = if (routine.daysMask == RoutineSpec.EVERY_DAY) "Setiap hari"
        else (1..7).filter { routine.runsOn(it) }.joinToString(", ") { shortDayNames[it - 1] }
    val time = routine.fixedStartMinute?.let { "Jam ${formatMinute(it)}" } ?: routine.part.label
    val priority = listOf("Rendah", "Sedang", "Tinggi")[(routine.priority - 1).coerceIn(0, 2)]
    return "$days · $time · ${routine.durationMinutes} menit · Prioritas $priority"
}

@Composable
private fun RoutineCard(routine: Routine, enabled: Boolean, edit: () -> Unit, setActive: (Boolean) -> Unit) {
    NeuCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(start = 16.dp, top = 10.dp, bottom = 10.dp, end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (routine.category.isNotBlank()) CourseDot(routine.category, Modifier.padding(end = 8.dp))
                    Text(routine.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Text(routineSummary(routine.toSpec()), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (!routine.active) Text("Nonaktif", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(routine.active, setActive, enabled = enabled, colors = accentSwitchColors(),
                modifier = Modifier.semantics { contentDescription = "Aktifkan ${routine.title}" })
            NeuIconAction(TazerGlyph.Edit, "Edit ${routine.title}", enabled, edit)
        }
    }
}

@Composable
internal fun accentSwitchColors() = SwitchDefaults.colors(checkedTrackColor = neu().fill, checkedThumbColor = neu().onFill)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoutineForm(
    routine: Routine?, categories: List<String>, busy: Boolean, model: TazerViewModel, done: () -> Unit, delete: (String) -> Unit,
) {
    var title by rememberSaveable { mutableStateOf(routine?.title.orEmpty()) }
    var category by rememberSaveable { mutableStateOf(routine?.category.orEmpty()) }
    var duration by rememberSaveable { mutableStateOf((routine?.durationMinutes ?: 60).toString()) }
    var days by rememberSaveable { mutableIntStateOf(routine?.daysMask ?: RoutineSpec.EVERY_DAY) }
    var part by rememberSaveable { mutableStateOf(DayPart.fromName(routine?.dayPart ?: DayPart.EVENING.name)) }
    var pinned by rememberSaveable { mutableStateOf(routine?.fixedStartMinute != null) }
    var start by rememberSaveable { mutableIntStateOf(routine?.fixedStartMinute ?: 16 * 60 + 30) }
    var priority by rememberSaveable { mutableIntStateOf(routine?.priority ?: RoutineSpec.PRIORITY_MEDIUM) }
    var active by rememberSaveable { mutableStateOf(routine?.active ?: true) }
    val minutes = duration.trim().toIntOrNull()?.takeIf { it in RoutineSpec.DURATION_RANGE }
    val valid = title.trim().length in 1..120 && minutes != null && days != 0 && category.trim().length <= 60
    NeuCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(if (routine == null) "Tambah rutinitas" else "Edit rutinitas", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("Nama rutinitas") }, singleLine = true, enabled = !busy)
            OutlinedTextField(category, { category = it }, Modifier.fillMaxWidth(), label = { Text("Kategori") }, singleLine = true, enabled = !busy)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                categories.take(10).forEach { option ->
                    FilterChip(category == option, { category = option }, label = { Text(option) }, enabled = !busy, colors = accentChipColors())
                }
            }
            Text("Durasi", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
                itemVerticalAlignment = Alignment.CenterVertically) {
                listOf(15, 30, 45, 60, 90).forEach { option ->
                    FilterChip(minutes == option, { duration = option.toString() }, label = { Text("$option m") }, enabled = !busy, colors = accentChipColors())
                }
                OutlinedTextField(duration, { duration = it.filter(Char::isDigit).take(3) }, Modifier.width(120.dp),
                    label = { Text("Menit") }, singleLine = true, enabled = !busy, isError = minutes == null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            }
            Text("Hari berulang", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(days == RoutineSpec.EVERY_DAY, { days = RoutineSpec.EVERY_DAY }, label = { Text("Setiap hari") }, enabled = !busy, colors = accentChipColors())
                shortDayNames.forEachIndexed { index, name ->
                    val bit = 1 shl index
                    FilterChip(days and bit != 0, { days = days xor bit }, label = { Text(name) }, enabled = !busy, colors = accentChipColors(),
                        modifier = Modifier.semantics { contentDescription = dayName(index + 1) })
                }
            }
            Text("Waktu", style = MaterialTheme.typography.labelLarge)
            NeuSegmented(listOf("Otomatis", "Jam spesifik"), if (pinned) 1 else 0, { pinned = it == 1 })
            if (pinned) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Mulai jam", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    PickerTimeButton(start, !busy) { start = it }
                }
                Text("Jam dikunci. Pilih Otomatis untuk kembali ke slot ${part.label}.", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                NeuSegmented(DayPart.entries.map { it.label }, part.ordinal, { part = DayPart.entries[it] })
            }
            Text("Prioritas", style = MaterialTheme.typography.labelLarge)
            NeuSegmented(listOf("Rendah", "Sedang", "Tinggi"), priority - 1, { priority = it + 1 })
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Aktif", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                Switch(active, { active = it }, enabled = !busy, colors = accentSwitchColors(), modifier = Modifier.semantics { contentDescription = "Rutinitas aktif" })
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryButton(onClick = {
                    val draft = RoutineDraft(title, category, requireNotNull(minutes), days, part, start.takeIf { pinned }, priority, active)
                    model.saveRoutine(routine?.id, draft) {
                        model.showMessage(if (routine == null) "Rutinitas tersimpan." else "Rutinitas diperbarui.")
                        if (routine == null) { title = ""; category = "" }
                        done()
                    }
                }, enabled = !busy && valid) { Text(if (routine == null) "Simpan Rutinitas" else "Simpan Perubahan") }
                if (routine != null) {
                    OutlinedButton(onClick = done, enabled = !busy) { Text("Tutup") }
                    TextButton(onClick = { delete(routine.id) }, enabled = !busy) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}
