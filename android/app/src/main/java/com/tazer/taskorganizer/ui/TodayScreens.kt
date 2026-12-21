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
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.tazer.taskorganizer.domain.FreeSlot
import com.tazer.taskorganizer.domain.FormChoices
import com.tazer.taskorganizer.domain.GapKind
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
private val TodayTitleYearFormat = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Indonesian)

/** v2.2.3: the strip's month label no longer names the active day's year, so the title does outside this year. */
internal fun todayTitle(day: LocalDate, today: LocalDate): String =
    (if (day.year == today.year) TodayTitleFormat else TodayTitleYearFormat).format(day).replaceFirstChar(Char::uppercase)

private val shortDayNames = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

private data class DayRow(
    val id: String, val layer: PlannerLayer, val title: String, val start: Long, val end: Long,
    val routine: PlacedRoutine? = null, val session: WorkSession? = null, val category: String? = null,
    val done: Boolean = false, val detail: String? = null, val raised: Boolean = false, val started: Boolean = false,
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
    val buffer = state.planner.effectiveBuffer(day.toEpochDay())
    val dayStart = day.atStartOfDay(zone).toInstant().toEpochMilli()
    val dayEnd = day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
    val layers = remember(workspace, day, zone, state.planner) {
        DailyPlanner.dayLayers(
            day, workspace.fixed.map { ScheduleRule(it.id, it.label, it.dayOfWeek, it.startMinute, it.endMinute) },
            workspace.events.map { it.toSpec() }, workspace.routines.map { it.toSpec() }, buffer, adjustments,
            state.planner.paramsFor(day.toEpochDay()).deferLowRoutines,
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
                    raised = placed.raised, started = placed.routine.id in adjustments.startedRoutines))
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
    var dayControls by rememberSaveable { mutableStateOf(false) }
    var bufferSheet by rememberSaveable { mutableStateOf(false) }
    var shiftRow by rememberSaveable { mutableStateOf<String?>(null) }
    var raiseAt by rememberSaveable { mutableStateOf<String?>(null) }
    var raisePick by rememberSaveable { mutableStateOf<String?>(null) }
    // Latest end before each row, so a block nested inside a longer one never reads as free time.
    val previousEnds = remember(rows) { rows.runningFold(Long.MIN_VALUE) { end, row -> maxOf(end, row.end) }.drop(1) }
    fun minuteOf(at: Long) = ((at - dayStart) / 60_000).toInt().coerceIn(0, 1440)
    // v2.0.3: the current minute (floored), refreshed by the ViewModel's minute ticker. A running gap keeps its
    // `↑ Naikkan jadwal?` until now reaches its end; a raise inside it starts now.
    val nowMinute = java.time.Instant.ofEpochMilli(state.now).atZone(zone).let { it.hour * 60 + it.minute }
    val earliest = TimelineGaps.earliestMinute(day, today, nowMinute)
    // Naikkan jadwal (v2.0.2): every flexible block of the date, keyed by "routine:id" / "task:id".
    val flexible = remember(rows) {
        rows.filter { it.raisable }.map { row ->
            val block = row.routine?.let { FlexibleBlock(it.routine.id, true, minuteOf(row.start), minuteOf(row.end) - minuteOf(row.start)) }
                ?: FlexibleBlock(requireNotNull(row.session).taskId, false, minuteOf(row.start), minuteOf(row.end) - minuteOf(row.start))
            block to row
        }.distinctBy { (block, _) -> block.routine to block.id }
    }
    fun keyOf(block: FlexibleBlock) = "${if (block.routine) "routine" else "task"}:${block.id}"
    /** The free slot before row [index] and the flexible blocks that can fill it, or null on a gap with none. */
    fun raiseSlot(index: Int): Pair<FreeSlot, List<FlexibleBlock>>? = if (index == 0) null else
        TimelineGaps.offer(minuteOf(previousEnds[index - 1]), minuteOf(rows[index].start), buffer, earliest, flexible.map { it.first })
    LazyColumn(
        Modifier.fillMaxWidth().testTag("today-timeline"),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 120.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(todayTitle(day, today), style = MaterialTheme.typography.titleMedium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.semantics { heading() })
                    DayCaption(state.planner.modeFor(day.toEpochDay()), rows.size, buffer) { dayControls = true }
                }
                DayControlPill(day == today, dayControlActive(state, day, today), state.busy, { reschedule = true }) { dayControls = true }
            }
            DateSpinner(day, today, selectDay, Modifier.padding(top = 10.dp))
            DayStatusRail(state, day, today, model)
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
            val reduced = tzReduced()
            // v2.2.0 timeline motion: blocks glide to their new slot when Naikkan, Lagi Sibuk, Atur Ulang or Kembalikan moves them.
            Column(Modifier.fillMaxWidth().animateItem(fadeInSpec = TzMotion.effects(reduced), placementSpec = TzMotion.spatial(reduced), fadeOutSpec = TzMotion.effects(reduced))
                .animateContentSize(TzMotion.spatial(reduced))) {
                if (index > 0) {
                    val previousEnd = previousEnds[index - 1]
                    val gap = ((row.start - previousEnd) / 60_000).toInt()
                    val previous = rows[index - 1]
                    val jeda = if (previous.layer == PlannerLayer.TASK && row.layer == PlannerLayer.TASK) maxOf(buffer, focusPreset.breakMinutes) else buffer
                    val restore = if (row.raised) ({
                        model.restoreRaised(day.toEpochDay(), setOfNotNull(row.routine?.routine?.id), setOfNotNull(row.session?.taskId))
                    }) else null
                    if (restore == null && TimelineGaps.kind(gap, jeda) == GapKind.FREE) {
                        val left = TimelineGaps.remaining(minuteOf(previousEnd), minuteOf(row.start), buffer, nowMinute.takeIf { day == today })
                        FreeTimeCard(TimelineGaps.freeMinutes(gap, jeda), left, previousEnd, row.start, row.title, zone,
                            raisable = !state.busy && raiseSlot(index) != null) { raiseAt = row.id; raisePick = null }
                    } else {
                        JedaLine(gap, previousEnd, row.start, zone, restore = restore.takeIf { gap >= 0 }, enabled = !state.busy) { bufferSheet = true }
                    }
                }
                // A raised block that runs into the next one shows `Melebihi slot`.
                val overflow = row.raised && rows.drop(index + 1).any { it.start < row.end && it.end > row.start }
                DayEntry(row, state, zone, day == today, model, openFocus, editRoutine, overflow) { shiftRow = row.id }
                    }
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
    if (dayControls) AturHariSheet(state, day, today, model) { dayControls = false }
    if (bufferSheet) BufferSheet(buffer, state.busy, model) { bufferSheet = false }
    rows.indexOfFirst { it.id == raiseAt }.takeIf { it > 0 }?.let { index ->
        val found = raiseSlot(index)
        if (found == null) {
            raiseAt = null
            return@let
        }
        val (slot, candidates) = found
        val choices = candidates.mapNotNull { block -> flexible.firstOrNull { it.first == block } }
        val picked = choices.firstOrNull { keyOf(it.first) == raisePick }
        val confirm = picked?.let { (block, pickedRow) ->
            val next = rows.firstOrNull { it.start >= dayStart + slot.gapEnd * 60_000L && it.id != pickedRow.id }
            RaiseConfirm(pickedRow.title, slot, block.durationMinutes, next?.let { it.title to formatTime(it.start, zone) }) {
                model.raiseSchedule(day.toEpochDay(), TimelineGaps.place(slot, block))
                raiseAt = null
                raisePick = null
            }
        }
        val held = remember { arrayOfNulls<RaiseConfirm>(1) }
        if (confirm != null) held[0] = confirm
        RaiseFlowSheet(step = if (picked == null) 0 else 1, close = { raiseAt = null; raisePick = null }) { step ->
            if (step == 0) RaisePickerBody(day, day == today, slot, choices, zone, close = { raiseAt = null }) { raisePick = keyOf(it) }
            else held[0]?.let { c ->
                RaiseConfirmBody(c.title, day, c.slot, c.duration, buffer, c.next,
                    back = { raisePick = null }, close = { raiseAt = null; raisePick = null }, raise = c.raise)
            }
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
 * `↑ Naikkan jadwal?` when a flexible block can move up. While the gap is running (v2.0.3) [left] is the free time
 * still usable from now: `Sisa X mnt · sebelum <blok>`.
 */
@Composable
private fun FreeTimeCard(
    free: Int, left: Int?, from: Long, until: Long, nextTitle: String, zone: ZoneId, raisable: Boolean, raise: () -> Unit,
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
                    // v2.0.3: a running gap shows what is left from now (or from the end of the jeda).
                    Text("${if (left != null) "Sisa $left" else "Efektif $free"} mnt · sebelum $nextTitle ${formatTime(until, zone)}", style = MaterialTheme.typography.bodySmall, color = neu.muted,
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

/** Fit colours of Naikkan jadwal (v2.0.2): text keeps 4.5:1 on its tint in Light and Dark. */
private class FitColors(val fill: Color, val border: Color, val text: Color)

@Composable
private fun fitColors(over: Boolean): FitColors {
    val dark = LocalTazerDark.current
    return when {
        over && dark -> FitColors(Color(0xFF2A1418), Color(0xFF7F1D1D), Color(0xFFFCA5A5))
        over -> FitColors(Color(0xFFFFF5F5), Color(0xFFFECACA), Color(0xFFB91C1C))
        dark -> FitColors(Color(0xFF10261B), Color(0xFF166534), Color(0xFF86EFAC))
        else -> FitColors(Color(0xFFF0FDF4), Color(0xFFBBF7D0), Color(0xFF166534))
    }
}

/** `Melebihi slot` on a raised block that runs into the next one. */
@Composable
private fun OverflowTag() {
    val colors = fitColors(true)
    Surface(shape = RoundedCornerShape(8.dp), color = colors.fill, contentColor = colors.text, border = BorderStroke(1.dp, colors.border)) {
        Text("⚠ Melebihi slot", Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun FitBadge(text: String, over: Boolean) {
    val colors = fitColors(over)
    Surface(shape = RoundedCornerShape(8.dp), color = colors.fill, contentColor = colors.text, border = BorderStroke(1.dp, colors.border)) {
        Text(text, Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1)
    }
}

private val PickerDateFormat = DateTimeFormatter.ofPattern("d MMM", Indonesian)
private val ConfirmDateFormat = DateTimeFormatter.ofPattern("dd MMMM yyyy", Indonesian)

/**
 * One sheet for both Naikkan Jadwal steps (v2.2.0): step 1 -> step 2 is a shared horizontal slide with the spatial
 * spring, so the pair reads as one flow instead of two sheets swapping. Reduced Motion snaps.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RaiseFlowSheet(step: Int, close: () -> Unit, content: @Composable (Int) -> Unit) {
    val reduced = tzReduced()
    ModalBottomSheet(onDismissRequest = close, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = neu().canvas) {
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                val dir = TzMotion.stepDirection(initialState, targetState)
                (slideInHorizontally(TzMotion.spatial(reduced)) { it * dir } + fadeIn(TzMotion.effects(reduced))) togetherWith
                    (slideOutHorizontally(TzMotion.spatial(reduced)) { -it * dir / 3 } + fadeOut(TzMotion.effects(reduced))) using
                    SizeTransform(clip = true) { _, _ -> TzMotion.spatial(reduced) }
            },
            label = "raise-step",
        ) { content(it) }
    }
}

/** Everything the confirm step needs, kept while step 2 slides out on Tidak so the exit never reads a null pick. */
private class RaiseConfirm(
    val title: String, val slot: FreeSlot, val duration: Int, val next: Pair<String, String>?, val raise: () -> Unit,
)

/**
 * Naikkan Jadwal, step 1 (v2.0.2): a half-page sheet listing the flexible blocks of the date that can fill the free
 * slot, each with its kind, category, duration, original start and a `✓ Muat` / `⚠ Lebih +X mnt` badge.
 */
@Composable
private fun RaisePickerBody(
    day: LocalDate, isToday: Boolean, slot: FreeSlot, choices: List<Pair<FlexibleBlock, DayRow>>, zone: ZoneId,
    close: () -> Unit, pick: (FlexibleBlock) -> Unit,
) {
    val neu = neu()
    run {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp)
            .navigationBarsPadding().testTag("raise-picker"), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Naikkan Jadwal", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.semantics { heading() })
            Text("Pilih jadwal ${if (isToday) "hari ini" else "tanggal ini"} (${PickerDateFormat.format(day)}) untuk mengisi waktu luang " +
                "${formatMinute(slot.target)} – ${formatMinute(slot.gapEnd)} (${slot.usable} menit):",
                style = MaterialTheme.typography.bodyMedium, color = neu.muted)
            choices.forEach { (block, row) ->
                val over = TimelineGaps.overBy(slot, block.durationMinutes) > 0
                val kind = if (block.routine) "Rutinitas" else "Tugas"
                val label = TimelineGaps.fitLabel(slot, block.durationMinutes)
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(neu.surface)
                        .border(1.dp, neu.outline.copy(alpha = .55f), RoundedCornerShape(14.dp))
                        .clickable(role = Role.Button) { pick(block) }.heightIn(min = 56.dp)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .semantics(mergeDescendants = true) { contentDescription = "Pilih ${row.title}, ${block.durationMinutes} menit, $label" },
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(row.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = neu.ink,
                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(listOfNotNull(kind, row.category?.takeIf(String::isNotBlank)).joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall, color = neu.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${block.durationMinutes} mnt · asal ${formatTime(row.start, zone)}", style = MaterialTheme.typography.bodySmall, color = neu.muted)
                    }
                    FitBadge(label, over)
                }
            }
            OutlinedButton(onClick = close, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Tutup") }
        }
    }
}

/**
 * Naikkan Jadwal, step 2 (v2.0.2): `Ingin menaikkan jadwal?` with the date and the new time, a `Perlu
 * Diperhatikan` box (calm when the block fits, red when it overflows the free time) and `Tidak` / `Ya`.
 */
@Composable
private fun RaiseConfirmBody(
    title: String, day: LocalDate, slot: FreeSlot, duration: Int, buffer: Int, next: Pair<String, String>?,
    back: () -> Unit, close: () -> Unit, raise: () -> Unit,
) {
    val neu = neu()
    val over = TimelineGaps.overBy(slot, duration)
    val end = slot.target + duration
    val warn = fitColors(true)
    run {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp)
            .navigationBarsPadding().testTag("raise-confirm-sheet"), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Ingin menaikkan jadwal?", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.semantics { heading() })
            Text("Apakah kamu yakin ingin menaikkan $title pada :", style = MaterialTheme.typography.bodyLarge, color = neu.muted)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides neu.muted) { TazerIcon(TazerGlyph.Calendar) }
                    Text(ConfirmDateFormat.format(day), style = MaterialTheme.typography.bodyLarge, color = neu.ink)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides neu.muted) { TazerIcon(TazerGlyph.Timer) }
                    Text("${formatMinute(slot.target)} – ${formatMinute(end.coerceAtMost(1440))} ($duration menit)",
                        style = MaterialTheme.typography.bodyLarge, color = neu.ink)
                }
            }
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(if (over > 0) warn.fill else neu.surface)
                    .border(1.dp, if (over > 0) warn.border else neu.outline.copy(alpha = .55f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp).testTag(if (over > 0) "raise-notice-over" else "raise-notice-fit"),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text("Perlu Diperhatikan", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = neu.ink)
                if (over > 0) Text(
                    "Durasi jadwal ini ($duration menit) melebihi waktu luang yang tersedia (${slot.usable} menit, lebih $over menit). " +
                        "Jika tetap dinaikkan, akhir jadwal (${formatMinute(end.coerceAtMost(1440))}) akan melewati batas waktu luang" +
                        (next?.let { (name, time) -> " dan berpotensi berhimpitan dengan $name ($time)." } ?: "."),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = warn.text,
                ) else Text(
                    "Jadwal ini muat di waktu luang (${slot.usable} menit) dan tetap menyisakan jeda aman $buffer menit. " +
                        "Jadwal Tetap dan Acara tidak akan bergeser.",
                    style = MaterialTheme.typography.bodyMedium, color = neu.muted,
                )
            }
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = back, modifier = Modifier.weight(1f).heightIn(min = 52.dp), shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, neu.accent)) {
                    Text("Tidak", color = neu.accent, style = MaterialTheme.typography.titleSmall)
                }
                androidx.compose.material3.Button(onClick = raise, modifier = Modifier.weight(1f).heightIn(min = 52.dp).testTag("raise-confirm"),
                    shape = RoundedCornerShape(12.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = neu.fill, contentColor = neu.onFill)) {
                    Text("Ya", style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DayEntry(
    row: DayRow, state: TazerState, zone: ZoneId, isToday: Boolean, model: TazerViewModel,
    openFocus: (WorkSession) -> Unit, editRoutine: (String?) -> Unit, overflow: Boolean, shift: () -> Unit,
) {
    val now = state.now
    val active = row.session?.state in ActiveFocusStates
    val status = when {
        row.done -> "Selesai"
        row.started -> "Sudah dimulai"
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
                        if (overflow) OverflowTag()
                    }
                    row.detail?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    if (flexible && isToday && !row.done && row.session?.state !in ActiveFocusStates) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedButton(onClick = shift, enabled = !state.busy,
                                modifier = Modifier.semantics { contentDescription = "Geser ${row.title}" }) { Text("Geser") }
                            row.routine?.takeIf { !row.started }?.let { placed ->
                                PrimaryButton(onClick = { model.startRoutine(placed.routine.id, localDate(row.start, zone).toEpochDay()) },
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                    modifier = Modifier.semantics { contentDescription = "Mulai ${row.title}" }) { Text("Mulai") }
                            }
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
