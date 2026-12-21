package com.tazer.taskorganizer.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.TextAutoSize
import com.tazer.taskorganizer.data.CalendarEvent
import com.tazer.taskorganizer.data.WorkSession
import com.tazer.taskorganizer.data.WorkSessionState
import com.tazer.taskorganizer.data.toSpec
import com.tazer.taskorganizer.domain.AgendaEntry
import com.tazer.taskorganizer.domain.AgendaKind
import com.tazer.taskorganizer.domain.CalendarMonth
import com.tazer.taskorganizer.domain.CalendarView
import com.tazer.taskorganizer.domain.DailyPlanner
import com.tazer.taskorganizer.domain.ScheduleRule
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val monthLabel = DateTimeFormatter.ofPattern("MMMM yyyy", Indonesian)
private val shortDateLabel = DateTimeFormatter.ofPattern("d MMM", Indonesian)
private val sundayFirst = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")

@Composable
internal fun MonthPicker(month: YearMonth, modifier: Modifier = Modifier, selectMonth: (YearMonth) -> Unit) {
    var pickerOpen by rememberSaveable { mutableStateOf(false) }
    FilledTonalButton(
        onClick = { pickerOpen = true },
        modifier = modifier.testTag("calendar-month-picker"),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Text(monthLabel.format(month), textAlign = TextAlign.Center, maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = MaterialTheme.typography.labelLarge.fontSize))
    }
    // The label can still move while the strip settles, so the open dialog keeps the month it was opened with.
    if (pickerOpen) MonthPickerDialog(remember { month }, selectMonth) { pickerOpen = false }
}

@Composable
private fun MonthPickerDialog(month: YearMonth, selectMonth: (YearMonth) -> Unit, close: () -> Unit) {
    var year by rememberSaveable(month) { mutableIntStateOf(month.year) }
    AlertDialog(
        onDismissRequest = close,
        title = { Text("Pilih bulan") },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { year-- }) { TazerIcon(TazerGlyph.Previous, "Tahun sebelumnya") }
                    Text(year.toString(), Modifier.weight(1f), textAlign = TextAlign.Center)
                    IconButton(onClick = { year++ }) { TazerIcon(TazerGlyph.Next, "Tahun berikutnya") }
                }
                (1..12).chunked(3).forEach { months ->
                    Row(Modifier.fillMaxWidth()) {
                        months.forEach { number ->
                            val choice = YearMonth.of(year, number)
                            val text = DateTimeFormatter.ofPattern("MMM", Indonesian).format(choice)
                            val choose = { selectMonth(choice); close() }
                            if (choice == month) FilledTonalButton(choose, Modifier.weight(1f)) { Text(text) }
                            else OutlinedButton(choose, Modifier.weight(1f)) { Text(text) }
                        }
                    }
                }
            }
        },
        confirmButton = { PrimaryButton(onClick = close) { Text("Tutup") } },
    )
}

/** One agenda line with what its actions need. */
private data class CalendarItem(
    val entry: AgendaEntry, val event: CalendarEvent? = null, val session: WorkSession? = null, val course: String? = null,
)

/** Legend and dot colour per agenda kind; each keeps 3:1 against the Light and Dark surfaces. */
@Composable
internal fun agendaColor(kind: AgendaKind): Color {
    val dark = LocalTazerDark.current
    return when (kind) {
        AgendaKind.FIXED -> if (dark) Color(0xFF9AA8C0) else Color(0xFF475569)
        AgendaKind.EVENT -> if (dark) Color(0xFFC79BFF) else Color(0xFF7C3AED)
        AgendaKind.ROUTINE -> if (dark) Color(0xFF2DD4BF) else Color(0xFF0F766E)
        AgendaKind.TASK -> if (dark) Color(0xFFFBBF24) else Color(0xFFB45309)
    }
}

/**
 * Kalender (v2.0.1): one control card (month navigation, Hari Ini, legend and Bulan | Agenda), a symmetric
 * Sunday-first grid with up to three dots per date, and the agenda of the selected date. No + here: new schedules
 * start from the + on Hari Ini.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun CalendarScreen(
    workspace: Workspace, state: TazerState, zone: ZoneId, model: TazerViewModel, openEvents: (String?) -> Unit,
    openDay: (LocalDate) -> Unit = {},
) {
    val today = localDate(state.now, zone)
    var selected by rememberSaveable { mutableLongStateOf(today.toEpochDay()) }
    var view by rememberSaveable { mutableStateOf(CalendarView.MONTH) }
    var picker by rememberSaveable { mutableStateOf(false) }
    val day = LocalDate.ofEpochDay(selected)
    val month = YearMonth.from(day)
    val agenda = remember(workspace, month, zone, state.planner) { monthItems(workspace, month, zone, state) }
    val selectMonth: (YearMonth) -> Unit = { target ->
        selected = (if (target == YearMonth.from(today)) today else target.atDay(1)).toEpochDay()
    }
    LazyColumn(
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
    ) {
        item(key = "bar") {
            CalendarBar(month, view, { view = it }, { picker = true }, { selectMonth(month.minusMonths(1)) },
                { selectMonth(month.plusMonths(1)) }) { selected = today.toEpochDay() }
        }
        if (view == CalendarView.MONTH) {
            item(key = "grid") { MonthGrid(month, today, day, agenda) { selected = it.toEpochDay() } }
            val items = agenda[day].orEmpty()
            item(key = "day-head") {
                NeuCard(Modifier.fillMaxWidth().padding(top = 12.dp), radius = 18.dp) {
                    Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Agenda ${day.dayOfMonth} ${monthLabel.format(month)}", Modifier.weight(1f).semantics { heading() },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text("${items.size} item", Modifier.padding(end = 8.dp), style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (items.isEmpty()) {
                            Text("Tidak ada agenda di tanggal ini. Tambah jadwal baru lewat tombol + di tab Hari Ini.",
                                Modifier.padding(top = 8.dp, end = 8.dp), style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            TextButton(onClick = { openDay(day) }) { Text("Buka Hari Ini", color = neu().accent) }
                        }
                        items.forEach { item -> AgendaRow(item, null, day == today, state, model, openEvents) }
                    }
                }
            }
        } else {
            val list = CalendarMonth.monthAgenda(month, agenda.values.flatten().map { it.entry })
            val byKey = agenda.values.flatten().associateBy { it.entry.key to it.entry.date }
            item(key = "agenda-head") {
                Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 4.dp, start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Semua Agenda ${monthLabel.format(month)}", Modifier.weight(1f).semantics { heading() },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text("${list.size} item", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (list.isEmpty()) Text("Belum ada agenda bulan ini. Tambah jadwal lewat tombol + di tab Hari Ini.",
                    Modifier.padding(vertical = 12.dp, horizontal = 4.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(list, key = { it.key + "@" + it.date }) { entry ->
                val item = byKey.getValue(entry.key to entry.date)
                AgendaRow(item, shortDateLabel.format(entry.date), entry.date == today, state, model, openEvents,
                    Modifier.testTag("calendar-agenda-row"))
            }
        }
    }
    if (picker) MonthPickerDialog(month, selectMonth) { picker = false }
}

/** The unified control card: ‹ Bulan Tahun › with Hari Ini, then the legend with Bulan | Agenda. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalendarBar(
    month: YearMonth, view: CalendarView, setView: (CalendarView) -> Unit, pick: () -> Unit,
    previous: () -> Unit, next: () -> Unit, goToday: () -> Unit,
) {
    val neu = neu()
    NeuCard(Modifier.fillMaxWidth().testTag("calendar-bar"), radius = 20.dp) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                NeuIconAction(TazerGlyph.Previous, "Bulan sebelumnya", onClick = previous)
                Text(
                    monthLabel.format(month), textAlign = TextAlign.Center, maxLines = 1,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = neu.ink,
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button, onClickLabel = "Pilih bulan", onClick = pick)
                        .testTag("calendar-month-picker").padding(vertical = 12.dp),
                )
                NeuIconAction(TazerGlyph.Next, "Bulan berikutnya", onClick = next)
                PrimaryButton(onClick = goToday, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.padding(start = 4.dp).heightIn(min = 40.dp).testTag("calendar-today")) { Text("Hari Ini") }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(Modifier.weight(1f).padding(start = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AgendaKind.entries.forEach { kind ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(Modifier.size(7.dp).background(agendaColor(kind), CircleShape))
                            Text(kind.legend, style = MaterialTheme.typography.labelSmall, color = neu.muted)
                        }
                    }
                }
                NeuSegmented(CalendarView.entries.map { it.label }, view.ordinal, { setView(CalendarView.entries[it]) },
                    Modifier.width(156.dp).testTag("calendar-view"))
            }
        }
    }
}

/** Sunday-first month grid: equal cells, the date in the middle and up to three dots under it. */
@Composable
private fun MonthGrid(
    month: YearMonth, today: LocalDate, selected: LocalDate, agenda: Map<LocalDate, List<CalendarItem>>, select: (LocalDate) -> Unit,
) {
    val neu = neu()
    val sunday = if (LocalTazerDark.current) Color(0xFFFF8A8A) else Color(0xFFC62828)
    NeuCard(Modifier.fillMaxWidth().padding(top = 12.dp), radius = 20.dp) {
        Column(Modifier.padding(8.dp)) {
            Row(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                sundayFirst.forEachIndexed { index, label ->
                    Text(label, Modifier.weight(1f), textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (index == 0) sunday else neu.muted)
                }
            }
            CalendarMonth.cells(month).chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth()) {
                    week.forEach { date ->
                        Box(Modifier.weight(1f).padding(2.5.dp)) {
                            if (date == null) Box(Modifier.fillMaxWidth().height(48.dp).alpha(.36f).background(neu.recessed, RoundedCornerShape(11.dp)))
                            else DateCell(date, date == today, date == selected,
                                CalendarMonth.dots(agenda[date].orEmpty().map { it.entry.kind }), agenda[date].orEmpty().size) { select(date) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DateCell(date: LocalDate, current: Boolean, active: Boolean, dots: List<AgendaKind>, count: Int, select: () -> Unit) {
    val neu = neu()
    val shape = RoundedCornerShape(11.dp)
    val gradient = Brush.linearGradient(listOf(blend(neu.fill, Color.White, .14f), neu.fill, blend(neu.fill, Color.Black, .12f)))
    val base = when {
        active -> Modifier.neumorphicRaised(neu, 11.dp, 3.dp, neu.fill).background(gradient, shape)
        current -> Modifier.background(neu.surface, shape).border(1.5.dp, neu.accent, shape)
        else -> Modifier.neumorphicRaised(neu, 11.dp, 2.dp).background(neu.surface, shape).border(1.dp, neu.outline.copy(alpha = .3f), shape)
    }
    Column(
        Modifier.fillMaxWidth().height(48.dp).then(base).clip(shape)
            .selectable(selected = active, role = Role.Button, onClick = select)
            .semantics {
                contentDescription = DayFormat.format(date) + (if (current) ", hari ini" else "") + if (count > 0) ", $count agenda" else ""
            }
            .testTag("calendar-date-cell"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        Text(date.dayOfMonth.toString(), Modifier.clearAndSetSemantics { },
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = when { active -> neu.onFill; current -> neu.accent; else -> neu.ink })
        Row(Modifier.height(9.dp).padding(top = 3.dp), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
            dots.forEach { kind ->
                Box(Modifier.size(5.dp).background(if (active) Color.White.copy(alpha = .92f) else agendaColor(kind), CircleShape))
            }
        }
    }
}

/** One agenda line: title, time range (and date in Agenda mode), the kind badge and its action. */
@Composable
private fun AgendaRow(
    item: CalendarItem, dateLabel: String?, isToday: Boolean, state: TazerState, model: TazerViewModel,
    openEvents: (String?) -> Unit, modifier: Modifier = Modifier,
) {
    val entry = item.entry
    val neu = neu()
    HorizontalDivider(color = neu.outline.copy(alpha = .2f))
    Row(
        modifier.fillMaxWidth().heightIn(min = 56.dp)
            .then(if (item.event != null) Modifier.clickable(role = Role.Button, onClickLabel = "Edit acara") { openEvents(item.event.id) } else Modifier)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (item.course != null) CourseDot(item.course, Modifier.padding(end = 6.dp))
                Text(listOfNotNull(dateLabel, entry.title).joinToString(" · "), style = MaterialTheme.typography.titleSmall,
                    maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.testTag("calendar-agenda-title"))
            }
            Text(listOfNotNull(CalendarMonth.timeLabel(entry), entry.detail).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall, color = neu.muted)
        }
        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer) {
            Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(Modifier.size(6.dp).background(agendaColor(entry.kind), CircleShape))
                Text(entry.kind.label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1)
            }
        }
        val session = item.session
        when {
            item.event != null -> NeuIconAction(TazerGlyph.Edit, "Edit " + entry.title) { openEvents(item.event.id) }
            session != null && (session.state in ActiveFocusStates ||
                session.state == WorkSessionState.PENDING && isToday && session.plannedEndAt > state.now) ->
                TimerIconButton("Buka timer") { model.openFocus(session) }
        }
    }
}

/** Every agenda item of [month] per date: fixed schedule, events, placed routines, deadlines and focus sessions. */
private fun monthItems(workspace: Workspace, month: YearMonth, zone: ZoneId, state: TazerState): Map<LocalDate, List<CalendarItem>> {
    val rules = workspace.fixed.map { ScheduleRule(it.id, it.label, it.dayOfWeek, it.startMinute, it.endMinute) }
    val specs = workspace.events.map { it.toSpec() }
    val eventsById = workspace.events.associateBy { it.id }
    val routines = workspace.routines.map { it.toSpec() }
    val tasks = workspace.tasks.associateBy { it.id }
    return (1..month.lengthOfMonth()).map(month::atDay).associateWith { date ->
        val dayStart = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val dayEnd = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        fun minute(at: Long) = ((at.coerceIn(dayStart, dayEnd) - dayStart) / 60_000).toInt()
        val layers = DailyPlanner.dayLayers(date, rules, specs, routines, state.planner.effectiveBuffer(date.toEpochDay()), state.planner.day(date.toEpochDay()), state.planner.paramsFor(date.toEpochDay()).deferLowRoutines)
        val items = buildList {
            layers.fixed.forEach { (rule, block) ->
                add(CalendarItem(AgendaEntry("fixed-" + rule.id, date, AgendaKind.FIXED, rule.label, block.start, block.end)))
            }
            (layers.events.map { it.first to it.second } + layers.allDayEvents.map { it to null }).forEach { (spec, block) ->
                val multi = spec.startEpochDay != spec.endEpochDay
                add(CalendarItem(AgendaEntry("event-" + spec.id, date, AgendaKind.EVENT, spec.title, block?.start, block?.end,
                    if (multi) "Multi-hari" else null), event = eventsById[spec.id]))
            }
            layers.routines.placed.forEach { placed ->
                add(CalendarItem(AgendaEntry("routine-" + placed.routine.id, date, AgendaKind.ROUTINE, placed.routine.title,
                    placed.block.start, placed.block.end), course = placed.routine.category.takeIf(String::isNotBlank)))
            }
            workspace.tasks.filter { it.deadlineAt in dayStart until dayEnd }.forEach {
                add(CalendarItem(AgendaEntry("task-" + it.id, date, AgendaKind.TASK, it.title, minute(it.deadlineAt), null, "Deadline"),
                    course = it.course.takeIf(String::isNotBlank)))
            }
            workspace.sessions.filter { it.state != WorkSessionState.CANCELLED && it.plannedStartAt < dayEnd && it.plannedEndAt > dayStart }.forEach {
                val task = tasks[it.taskId] ?: return@forEach
                add(CalendarItem(AgendaEntry("session-" + it.id, date, AgendaKind.TASK, task.title, minute(it.plannedStartAt),
                    minute(it.plannedEndAt), "Sesi fokus"), session = it, course = task.course.takeIf(String::isNotBlank)))
            }
        }
        val order = CalendarMonth.chronological(items.map { it.entry }).withIndex().associate { (index, entry) -> entry.key to index }
        items.sortedBy { order[it.entry.key] }
    }
}
