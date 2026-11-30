package com.tazer.taskorganizer.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import com.tazer.taskorganizer.domain.FlexibleBlock
import com.tazer.taskorganizer.domain.FormChoices
import com.tazer.taskorganizer.domain.GapKind
import com.tazer.taskorganizer.domain.RaisePlan
import com.tazer.taskorganizer.domain.TimelineGaps
import com.tazer.taskorganizer.domain.RepeatChoice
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
    val done: Boolean = false, val detail: String? = null, val raised: Boolean = false,
) {
    /** Blocks that Naikkan jadwal may move: auto-slotted routines and pending focus work. */
    val raisable get() = !done && (layer == PlannerLayer.ROUTINE && routine?.pinned == false ||
        layer == PlannerLayer.TASK && session?.state == WorkSessionState.PENDING)
}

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
                    detail = if (placed.displaced) "Jam ${formatMinute(requireNotNull(placed.routine.fixedStartMinute))} bentrok, digeser" else null,
                    raised = placed.raised))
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
                    category = task.course, detail = detail, raised = task.id in adjustments.raisedTasks))
            }
        }.sortedWith(compareBy<DayRow> { it.start }.thenBy { it.layer.ordinal }.thenBy { it.id })
    }
    var reschedule by rememberSaveable { mutableStateOf(false) }
    var bufferSheet by rememberSaveable { mutableStateOf(false) }
    var shiftRow by rememberSaveable { mutableStateOf<String?>(null) }
    var raiseAt by rememberSaveable { mutableStateOf<String?>(null) }
    // Latest end before each row, so a block nested inside a longer one never reads as free time.
    val previousEnds = remember(rows) { rows.runningFold(Long.MIN_VALUE) { end, row -> maxOf(end, row.end) }.drop(1) }
    fun minuteOf(at: Long) = ((at - dayStart) / 60_000).toInt().coerceIn(0, 1440)
    val earliest = when {
        day < today -> null
        day == today -> java.time.Instant.ofEpochMilli(state.now).atZone(zone).let { (it.hour * 60 + it.minute + 4) / 5 * 5 }
        else -> 0
    }
    fun chainAfter(index: Int) = rows.drop(index).takeWhile { it.raisable }
    fun raisePlan(index: Int): RaisePlan? {
        if (earliest == null || index == 0) return null
        val blocks = chainAfter(index).map { row ->
            row.routine?.let { FlexibleBlock(it.routine.id, true, minuteOf(row.start)) }
                ?: FlexibleBlock(requireNotNull(row.session).taskId, false, minuteOf(row.start))
        }.distinctBy { it.id to it.routine }
        return TimelineGaps.raise(minuteOf(previousEnds[index - 1]), buffer, blocks, earliest)
    }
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
                "Belum ada blok. Ketuk + untuk menambah rutinitas, acara, atau jadwal tetap.",
                Modifier.padding(vertical = 24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(rows.size, key = { rows[it].id }) { index ->
            val row = rows[index]
            if (index > 0) {
                val previousEnd = previousEnds[index - 1]
                val gap = ((row.start - previousEnd) / 60_000).toInt()
                val previous = rows[index - 1]
                val jeda = if (previous.layer == PlannerLayer.TASK && row.layer == PlannerLayer.TASK) maxOf(buffer, focusPreset.breakMinutes) else buffer
                if (TimelineGaps.kind(gap, jeda) == GapKind.FREE) {
                    FreeTimeCard(TimelineGaps.freeMinutes(gap, jeda), previousEnd, row.start, row.title, zone,
                        raisable = !state.busy && raisePlan(index) != null) { raiseAt = row.id }
                } else {
                    val raised = chainAfter(index).filter { it.raised }
                    JedaLine(gap, previousEnd, row.start, zone, restore = if (row.raised && raised.isNotEmpty()) ({
                        model.restoreRaised(day.toEpochDay(), raised.mapNotNull { it.routine?.routine?.id }.toSet(),
                            raised.mapNotNull { it.session?.taskId }.toSet())
                    }) else null, enabled = !state.busy) { bufferSheet = true }
                }
            }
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
    rows.indexOfFirst { it.id == raiseAt }.takeIf { it > 0 }?.let { index ->
        val plan = raisePlan(index)
        val previousEnd = previousEnds[index - 1]
        val previous = rows.take(index).last { it.end == previousEnd }
        if (plan == null) raiseAt = null
        else RaiseSheet(rows[index].title, chainAfter(index).size > 1, previous.title, formatTime(previousEnd, zone),
            TimelineGaps.freeMinutes(((rows[index].start - previousEnd) / 60_000).toInt(), buffer), plan, buffer,
            close = { raiseAt = null }) {
            model.raiseSchedule(day.toEpochDay(), plan)
            raiseAt = null
        }
    }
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

/** Time column shared by the gap rows: start and end in small muted labels. */
@Composable
private fun GapTimes(from: Long, until: Long, zone: ZoneId) {
    Column(Modifier.width(68.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(formatTime(from, zone), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(formatTime(until, zone), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * Short gap (v2.0.1): a calm recessed `Jeda N mnt` line with `Ubah` (Edit Lama Jeda) or, right after a raise,
 * `Kembalikan`. Overlapping blocks read `Bertumpuk`.
 */
@Composable
private fun JedaLine(gap: Int, from: Long, until: Long, zone: ZoneId, restore: (() -> Unit)?, enabled: Boolean, edit: () -> Unit) {
    val neu = neu()
    val label = if (gap < 0) "Bertumpuk" else if (restore != null) "Jeda aman $gap mnt" else "Jeda $gap mnt"
    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp).testTag("timeline-jeda"), verticalAlignment = Alignment.CenterVertically) {
        if (gap > 0) GapTimes(from, until, zone) else Spacer(Modifier.width(68.dp))
        Row(
            Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).neumorphicInset(neu, 12.dp, 2.dp)
                .border(1.dp, neu.outline.copy(alpha = .45f), RoundedCornerShape(12.dp))
                .heightIn(min = 40.dp).padding(start = 14.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, color = neu.muted)
            if (restore != null) TextButton(onClick = restore, enabled = enabled,
                modifier = Modifier.semantics { contentDescription = "Kembalikan jadwal yang dinaikkan" }) {
                Text("Kembalikan", color = neu.accent)
            } else TextButton(onClick = edit, enabled = enabled, modifier = Modifier.semantics { contentDescription = "Ubah lama jeda" }) {
                Text("Ubah", color = neu.accent)
            }
        }
    }
}

/**
 * Real free time (v2.0.1): a dashed accent-soft pill with `Waktu luang <durasi>`, which block comes next, and
 * `↑ Naikkan jadwal?` when a flexible block can move up.
 */
@Composable
private fun FreeTimeCard(
    free: Int, from: Long, until: Long, nextTitle: String, zone: ZoneId, raisable: Boolean, raise: () -> Unit,
) {
    val neu = neu()
    val colors = MaterialTheme.colorScheme
    val title = "Waktu luang ${TimelineGaps.format(free)}"
    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp).testTag("timeline-free"), verticalAlignment = Alignment.CenterVertically) {
        GapTimes(from, until, zone)
        BoxWithConstraints(
            Modifier.weight(1f).background(colors.primaryContainer.copy(alpha = if (LocalTazerDark.current) .5f else .75f), RoundedCornerShape(14.dp))
                .dashedBorder(neu.accent, 14.dp).padding(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
        ) {
            val text: @Composable (Modifier) -> Unit = { modifier ->
                Column(modifier.semantics(mergeDescendants = true) { }) {
                    Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = neu.accent)
                    Text("Ada jeda panjang sebelum $nextTitle", style = MaterialTheme.typography.bodySmall, color = neu.muted,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            val button: @Composable () -> Unit = {
                if (raisable) PrimaryButton(onClick = raise, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.heightIn(min = 40.dp).semantics { contentDescription = "Naikkan jadwal? $title" }) {
                    Text("↑ Naikkan jadwal?", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
            // Side by side as in the mockup; stacked on narrow cards or large font sizes.
            if (maxWidth >= 300.dp * androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceAtLeast(1f)) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                text(Modifier.weight(1f))
                button()
            } else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                text(Modifier)
                button()
            }
        }
    }
}

/** `Dinaikkan ↑` on a block moved up by Naikkan jadwal. */
@Composable
private fun RaisedTag() {
    val neu = neu()
    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        border = BorderStroke(1.dp, neu.accent.copy(alpha = .6f))) {
        Text("Dinaikkan ↑", Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelMedium)
    }
}

/** “Ingin menaikkan jadwal?”: raise the flexible blocks after the free time, or keep it as a break. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RaiseSheet(
    nextTitle: String, more: Boolean, previousTitle: String, previousEnd: String, free: Int, plan: RaisePlan, buffer: Int,
    close: () -> Unit, raise: () -> Unit,
) {
    val neu = neu()
    ModalBottomSheet(onDismissRequest = close, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = neu.canvas) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Ingin menaikkan jadwal?", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            Text("Kamu punya waktu luang ${TimelineGaps.format(free)} setelah $previousTitle ($previousEnd). Pilih tindakan:",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            PrimaryButton(onClick = raise, modifier = Modifier.fillMaxWidth().testTag("raise-confirm"),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)) {
                Column(Modifier.fillMaxWidth()) {
                    Text("↑ Naikkan $nextTitle${if (more) " & jadwal fleksibel setelahnya" else ""} ke ${formatMinute(plan.newStart)}",
                        style = MaterialTheme.typography.titleSmall)
                    Text("Tetap menyisakan jeda aman $buffer menit. Jadwal Tetap dan Acara tidak bergeser.",
                        style = MaterialTheme.typography.bodySmall)
                }
            }
            OutlinedButton(onClick = close, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text("Biarkan waktu luang untuk istirahat")
            }
        }
    }
}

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
                        if (row.raised) RaisedTag()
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
            BufferEditor(current, busy) { minutes -> model.saveBuffer(minutes) { model.showMessage("Jeda $minutes menit diterapkan."); close() } }
        }
    }
}

/**
 * Lama Jeda Antar-Lapisan (v2.0.1): a dropdown of 0–60 minute presets that applies at once, plus `✎ Kustom...`
 * with a 0–180 minute field and `Terapkan`.
 */
@Composable
internal fun BufferEditor(current: Int, busy: Boolean, showHeading: Boolean = true, save: (Int) -> Unit) {
    val presets = DailyPlanner.BUFFER_PRESETS
    var custom by rememberSaveable(current) { mutableStateOf(current !in presets) }
    var text by rememberSaveable(current) { mutableStateOf(current.toString()) }
    val value = FormChoices.parseMinutes(text, DailyPlanner.BUFFER_RANGE)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (showHeading) {
            Text("Edit Lama Jeda Antar-Lapisan", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            Text("Jeda ini disisipkan di antara Jadwal Tetap, Acara, Rutinitas, dan Tugas. Blok fleksibel langsung dihitung ulang.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column {
            NeuDropdown("Lama jeda", if (custom) minutesLabel(value, presets, true) else "$current menit",
                presets.map { "$it menit" } + "✎ Kustom (0–180 menit)...", { index ->
                    if (index == presets.size) custom = true
                    else { custom = false; text = presets[index].toString(); if (presets[index] != current) save(presets[index]) }
                }, enabled = !busy, showLabel = showHeading)
            if (custom) CustomValueBox(text, { text = it.filter(Char::isDigit).take(3) }, "Menit (0–180)", numeric = true,
                suffix = "mnt", isError = text.isNotBlank() && value == null, enabled = !busy, action = "Terapkan",
                actionEnabled = value != null && value != current) { save(requireNotNull(value)) }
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
    val minutes = FormChoices.parseMinutes(duration, RoutineSpec.DURATION_RANGE)
    val valid = title.trim().length in 1..120 && minutes != null && days != 0 && category.trim().length <= FormChoices.MAX_CATEGORY_LENGTH
    NeuCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (routine == null) "Tambah rutinitas" else "Edit rutinitas", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("Nama rutinitas") }, singleLine = true, enabled = !busy)
            CategoryDropdown(category, categories, !busy, model) { category = it }
            DurationDropdown(duration, RoutineSpec.DURATION_RANGE, !busy) { duration = it }
            RepeatDropdown(days, !busy) { days = it }
            val partOptions = DayPart.entries.map { "Otomatis · ${it.label} (${formatMinute(it.startMinute)}–${formatMinute(it.endMinute)})" } +
                "✎ Jam Spesifik (Kustom)..."
            NeuDropdown("Preferensi Waktu", if (pinned) "Jam spesifik · ${formatMinute(start)}" else partOptions[part.ordinal], partOptions,
                { index -> if (index == DayPart.entries.size) pinned = true else { pinned = false; part = DayPart.entries[index] } },
                enabled = !busy)
            if (pinned) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Mulai jam", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    PickerTimeButton(start, !busy) { start = it }
                }
                Text("Jam dikunci. Pilih Otomatis untuk kembali ke slot ${part.label}.", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("Prioritas", style = MaterialTheme.typography.labelLarge, color = neu().muted)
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

/**
 * Kategori dropdown (v2.0.1): the suggested and saved categories, the stored value of older data, and
 * `+ Kustom (isi sendiri)...` with an inline field whose `Pakai` saves the name for later sessions.
 */
@Composable
internal fun CategoryDropdown(
    value: String, suggested: List<String>, enabled: Boolean, model: TazerViewModel, label: String = "Kategori",
    choose: (String) -> Unit,
) {
    val options = remember(suggested, value) { FormChoices.categoryOptions(suggested, value) }
    var custom by rememberSaveable { mutableStateOf(false) }
    var typed by rememberSaveable { mutableStateOf("") }
    Column {
        NeuDropdown(label, if (custom) CustomCategoryLabel else value.ifBlank { "Pilih kategori" }, options + CustomCategoryLabel,
            { index -> if (index == options.size) custom = true else { custom = false; choose(options[index]) } }, enabled = enabled)
        if (custom) {
            val clean = typed.trim()
            CustomValueBox(typed, { typed = it.take(FormChoices.MAX_CATEGORY_LENGTH) }, "Ketik kategori baru (mis. Musik)",
                enabled = enabled, action = "Pakai", actionEnabled = clean.isNotEmpty()) {
                model.addCustomCategory(clean)
                choose(options.firstOrNull { it.equals(clean, ignoreCase = true) } ?: clean)
                model.showMessage("Kategori “$clean” ditambahkan ke dropdown.")
                typed = ""
                custom = false
            }
        }
    }
}

internal const val CustomCategoryLabel = "+ Kustom (isi sendiri)..."

/** Durasi dropdown (15–120 menit) with `✎ Kustom...` and an inline minute field checked against [range]. */
@Composable
internal fun DurationDropdown(
    text: String, range: IntRange, enabled: Boolean, label: String = "Durasi", choose: (String) -> Unit,
) {
    val presets = FormChoices.DURATION_PRESETS
    val value = FormChoices.parseMinutes(text, range)
    var custom by rememberSaveable { mutableStateOf(text.isNotBlank() && FormChoices.presetIndex(text.trim().toIntOrNull(), presets) < 0) }
    Column {
        NeuDropdown(label, if (custom) minutesLabel(value, presets, true) else if (value == null) "Pilih durasi" else "$value menit",
            presets.map { "$it menit" } + CustomOptionLabel,
            { index -> if (index == presets.size) custom = true else { custom = false; choose(presets[index].toString()) } }, enabled = enabled)
        if (custom) CustomValueBox(text, { choose(it.filter(Char::isDigit).take(5)) }, "Menit (${range.first}–${range.last})",
            numeric = true, suffix = "mnt", isError = text.isNotBlank() && value == null, enabled = enabled)
    }
}

/** Pengulangan dropdown; the seven day chips appear only for `Pilih Hari Kustom...` or to adjust `3x Seminggu`. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RepeatDropdown(days: Int, enabled: Boolean, choose: (Int) -> Unit) {
    var choice by rememberSaveable { mutableStateOf(RepeatChoice.of(days)) }
    Column {
        NeuDropdown("Pengulangan", choice.label, RepeatChoice.entries.map { it.label }, { index ->
            choice = RepeatChoice.entries[index]
            choice.mask?.let(choose)
        }, enabled = enabled)
        if (choice.showsDays) {
            FlowRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                shortDayNames.forEachIndexed { index, name ->
                    FilterChip(days and (1 shl index) != 0, {
                        val next = FormChoices.toggleDay(days, index)
                        choice = FormChoices.choiceAfterToggle(next)
                        choose(next)
                    }, label = { Text(name) }, enabled = enabled, colors = accentChipColors(),
                        modifier = Modifier.semantics { contentDescription = dayName(index + 1) })
                }
            }
            if (days == 0) Text("Pilih minimal satu hari.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}
