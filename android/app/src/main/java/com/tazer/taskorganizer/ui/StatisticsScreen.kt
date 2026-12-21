package com.tazer.taskorganizer.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.draw.clip
import com.tazer.taskorganizer.domain.ReviewSession
import com.tazer.taskorganizer.domain.WeeklyReview
import com.tazer.taskorganizer.domain.WeeklyReviews
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tazer.taskorganizer.data.TaskStatus
import com.tazer.taskorganizer.data.WorkSessionState
import com.tazer.taskorganizer.domain.DailyFocus
import com.tazer.taskorganizer.domain.StatisticsSession
import com.tazer.taskorganizer.domain.StatisticsTask
import com.tazer.taskorganizer.domain.weeklyStatistics
import java.text.NumberFormat
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToLong

private val statisticsLocale = Locale.forLanguageTag("id-ID")
private val fullDate = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", statisticsLocale)
private val rangeDate = DateTimeFormatter.ofPattern("d MMM yyyy", statisticsLocale)

@Composable
internal fun StatisticsScreen(workspace: Workspace, state: TazerState, zone: ZoneId, model: TazerViewModel) {
    val ownerUid = workspace.profile.ownerUid
    val today = localDate(state.now, zone)
    var weeksAgo by rememberSaveable(ownerUid) { mutableIntStateOf(0) }
    val end = today.minusWeeks(weeksAgo.toLong())
    val tasks = remember(workspace.tasks, ownerUid) {
        workspace.tasks.filter { it.ownerUid == ownerUid }.map { task ->
            StatisticsTask(
                id = task.id,
                course = task.course,
                completedAt = if (task.status == TaskStatus.DONE) task.completedAt else null,
                deadlineAt = task.deadlineAt,
                initialEstimatedMinutes = task.initialEstimatedMinutes,
                analyzerBaselineMinutes = task.analyzerBaselineMinutes,
            )
        }
    }
    val sessions = remember(workspace.sessions, ownerUid) {
        workspace.sessions.filter { it.ownerUid == ownerUid }.map { session ->
            StatisticsSession(
                taskId = session.taskId,
                done = session.state == WorkSessionState.DONE,
                startedAt = session.startedAt,
                endedAt = session.endedAt,
                plannedEndAt = session.plannedEndAt,
                actualWorkMs = session.actualWorkMs,
            )
        }
    }
    val stats = remember(tasks, sessions, today, end, zone) { weeklyStatistics(tasks, sessions, today, end, zone) }
    // v2.1.1: Refleksi Mingguan lives here and follows the selected week (seven days ending at [end]).
    val review = remember(tasks, workspace.sessions, ownerUid, state.planner.routineDoneLog, end, zone) {
        WeeklyReviews.build(
            tasks,
            workspace.sessions.filter { it.ownerUid == ownerUid && it.state == WorkSessionState.DONE && it.startedAt != null && (it.actualWorkMs ?: 0L) > 0 }
                .map { ReviewSession(it.taskId, requireNotNull(it.startedAt), requireNotNull(it.actualWorkMs)) },
            state.planner.routineDoneLog, end, zone,
        )
    }
    val integerFormat = remember { NumberFormat.getIntegerInstance(statisticsLocale) }
    val paceFormat = remember {
        NumberFormat.getNumberInstance(statisticsLocale).apply {
            maximumFractionDigits = 2
            minimumFractionDigits = 2
        }
    }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 24.dp),
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NeuIconAction(TazerGlyph.Previous, "Minggu sebelumnya") { weeksAgo++ }
                Text(
                    "${rangeDate.format(stats.days.first().date)} – ${rangeDate.format(end)}",
                    modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium,
                )
                NeuIconAction(TazerGlyph.Next, "Minggu berikutnya", weeksAgo > 0) { weeksAgo-- }
            }
        }
        item(key = "weekly-reflection") { WeeklyReflectionCard(review, Modifier.padding(top = 16.dp, bottom = 10.dp)) }
        item {
            NeuCard(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StatisticsHeading("Fokus harian")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        if (stats.totalFocusMs > 0) "Total ${duration(stats.totalFocusMs, integerFormat)}"
                        else "Belum ada sesi fokus",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        "${integerFormat.format(stats.completedTaskCount)} tugas selesai",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End,
                    )
                }
                DailyFocusChart(stats.days, integerFormat)
            }
            }
        }
        item(key = "best-part") {
            NeuCard(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                Column(Modifier.padding(16.dp).semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Jam Produktif Terbaik: ${review.bestPart?.label ?: "belum cukup data"}", style = MaterialTheme.typography.titleSmall)
                    Text(if (review.bestPart == null) "Selesaikan sesi fokus agar pola muncul." else "Berdasarkan lama sesi fokus nyata.",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            val accuracy = stats.accuracy
            NeuCard(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Statistic(
                    label = "Akurasi estimasi",
                    value = accuracy?.let { "${it.percent}%" },
                    detail = accuracy?.let {
                        "${integerFormat.format(it.taskCount)} tugas · " +
                            "${duration(it.estimatedMinutes * 60_000, integerFormat)} estimasi · " +
                            "${duration(it.actualWorkMs, integerFormat)} aktual"
                    } ?: "Perlu tugas selesai dengan waktu fokus tercatat.",
                )
                Statistic(
                    label = "Faktor ritme",
                    value = stats.paceFactor?.let { "${paceFormat.format(it)}×" },
                    detail = if (stats.paceFactor == null) "Perlu 3 tugas selesai dengan waktu fokus tercatat."
                        else "Median durasi aktual dibanding estimasi dasar.",
                )
                Statistic(
                    label = "Streak tepat waktu",
                    value = "${integerFormat.format(stats.onTimeStreakDays)} hari",
                    detail = "Hari berurutan dengan setidaknya satu tugas selesai tepat waktu.",
                )
                CalibrationBlock(review, state, model, weeksAgo == 0)
            }
            }
        }
        item {
            Column(Modifier.padding(top = 18.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StatisticsHeading("Fokus per kategori")
                if (stats.courses.isEmpty()) {
                    Text(
                        "Durasi per kategori muncul setelah sesi fokus tercatat.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        items(stats.courses, key = { it.course }) { course ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 8.dp).semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CourseDot(course.course, Modifier.align(Alignment.CenterVertically))
                Text(course.course, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                Text(duration(course.workMs, integerFormat), style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.End, modifier = Modifier.weight(0.65f))
            }
        }
    }
}

/** Refleksi Mingguan hero card: focus hours against the target, finished work, and the seven-day window. */
@Composable
private fun WeeklyReflectionCard(review: WeeklyReview, modifier: Modifier = Modifier) {
    val neu = neu()
    val focusMinutes = review.focusMs / 60_000
    val targetMinutes = review.targetMs / 60_000
    NeuCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StatisticsHeading("Refleksi Mingguan")
            Text("7 hari pada minggu yang dipilih", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Jam fokus: ${focusMinutes / 60} j ${focusMinutes % 60} m dari target ${targetMinutes / 60} j",
                style = MaterialTheme.typography.titleMedium)
            // v2.2.0: the fill grows and the percentage counts up when the week is shown or changed.
            val fill = rememberGrow(review.progressPercent / 100f, 0, review.progressPercent to review.focusMs)
            val percent = rememberCountUp(review.progressPercent, review.progressPercent to review.focusMs)
            Box(Modifier.fillMaxWidth().height(8.dp).neumorphicInset(neu, 4.dp, 1.dp).clip(RoundedCornerShape(4.dp))
                .clearAndSetSemantics { }) {
                Box(Modifier.fillMaxWidth(fill.value.coerceIn(0f, 1f)).height(8.dp).background(neu.accent))
            }
            Text("$percent% tercapai", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("${review.completedTasks} tugas · ${review.completedRoutines} rutinitas selesai", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Saran Kalibrasi Estimasi inside the accuracy card; applying is allowed only for the current week. */
@Composable
private fun CalibrationBlock(review: WeeklyReview, state: TazerState, model: TazerViewModel, currentWeek: Boolean) {
    val suggestion = review.overall
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (suggestion == null) {
            Text("Saran Kalibrasi Estimasi muncul setelah 3 tugas selesai pada minggu ini.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            val sign = if (suggestion.deviationPercent >= 0) "+" else ""
            Text("Estimasi meleset rata-rata $sign${suggestion.deviationPercent}%", style = MaterialTheme.typography.titleSmall)
            Text("Dari ${suggestion.samples} tugas selesai.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            review.deviationByCategory.forEach {
                val s = if (it.deviationPercent >= 0) "+" else ""
                Text("${it.category}: $s${it.deviationPercent}% (${it.samples} tugas)", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (currentWeek) {
                PrimaryButton(onClick = { model.applyCalibration(WeeklyReviews.plannerFactor(suggestion)) }, enabled = !state.busy,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text("Terapkan faktor ${(WeeklyReviews.plannerFactor(suggestion) * 100).toInt()}% ke Auto-Planner")
                }
            } else {
                Text("Kalibrasi hanya bisa diterapkan dari minggu berjalan.", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (state.planner.calibrationFactor != 1.0) OutlinedButton(onClick = { model.applyCalibration(null) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text("Matikan kalibrasi (sekarang ${(state.planner.calibrationFactor * 100).toInt()}%)")
        }
    }
}

@Composable
private fun StatisticsHeading(label: String) {
    Text(label, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun Statistic(label: String, value: String?, detail: String) {
    Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        val typography = MaterialTheme.typography
        Text(if (value == null) label else "$label · $value", style = typography.titleSmall)
        Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant, style = typography.bodyMedium)
    }
}

@Composable
private fun DailyFocusChart(days: List<DailyFocus>, integerFormat: NumberFormat) {
    val scheme = MaterialTheme.colorScheme
    val peakMs = days.maxOf(DailyFocus::workMs)
    val labelStyle = MaterialTheme.typography.labelSmall
    // v2.2.0: bars grow from the baseline with a 14 ms stagger when the card shows or the week changes.
    val grows = days.mapIndexed { index, _ -> rememberGrow(1f, index, days) }
    Canvas(Modifier.fillMaxWidth().height(if (peakMs > 0) 120.dp else 24.dp)) {
        val columnWidth = size.width / days.size
        val barWidth = (columnWidth * 0.58f).coerceAtMost(36.dp.toPx())
        val baseline = size.height - 1.dp.toPx()
        drawLine(scheme.outlineVariant, Offset(0f, baseline), Offset(size.width, baseline), strokeWidth = 1.dp.toPx())
        days.forEachIndexed { index, day ->
            if (day.workMs > 0) {
                val height = ((day.workMs.toDouble() / peakMs * baseline).toFloat().coerceAtLeast(2.dp.toPx()) * grows[index].value.coerceAtLeast(0f))
                drawRoundRect(
                    color = scheme.primary,
                    topLeft = Offset(columnWidth * (index + 0.5f) - barWidth / 2, baseline - height),
                    size = Size(barWidth, height),
                    cornerRadius = CornerRadius(minOf(4.dp.toPx(), height / 2)),
                )
            }
        }
    }
    Row(Modifier.fillMaxWidth()) {
        days.forEach { day ->
            val accessibleValue = "${fullDate.format(day.date)}, ${duration(day.workMs, integerFormat)}"
            val minutes = if (day.workMs in 1L..<60_000L) "<1" else integerFormat.format(toMinutes(day.workMs))
            Column(
                Modifier.weight(1f).clearAndSetSemantics { contentDescription = accessibleValue },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(day.date.dayOfWeek.getDisplayName(TextStyle.SHORT, statisticsLocale), style = labelStyle,
                    textAlign = TextAlign.Center)
                Text(minutes, style = labelStyle, textAlign = TextAlign.Center)
            }
        }
    }
    Text("Dalam menit", style = labelStyle, color = scheme.onSurfaceVariant)
}

private fun toMinutes(workMs: Long): Long = (workMs / 60_000.0).roundToLong()

private fun duration(workMs: Long, integerFormat: NumberFormat): String {
    if (workMs in 1L..<60_000L) return "Kurang dari 1 menit"
    val minutes = toMinutes(workMs)
    val hours = minutes / 60
    val remainder = minutes % 60
    return when {
        hours == 0L -> "${integerFormat.format(minutes)} menit"
        remainder == 0L -> "${integerFormat.format(hours)} jam"
        else -> "${integerFormat.format(hours)} jam ${integerFormat.format(remainder)} menit"
    }
}
