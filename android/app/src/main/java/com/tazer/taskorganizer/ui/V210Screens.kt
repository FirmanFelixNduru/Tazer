package com.tazer.taskorganizer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.tazer.taskorganizer.data.TaskStatus
import com.tazer.taskorganizer.data.WorkSessionState
import com.tazer.taskorganizer.domain.BusyMode
import com.tazer.taskorganizer.domain.DayMode
import com.tazer.taskorganizer.domain.ReviewSession
import com.tazer.taskorganizer.domain.StatisticsTask
import com.tazer.taskorganizer.domain.WeeklyReviews
import java.text.DateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date

/** v2.1.0 strip on Hari Ini: day-mode chip, Lagi Sibuk, Refleksi Mingguan and the Kembalikan banner. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DayToolsStrip(
    state: TazerState, day: LocalDate, today: LocalDate, model: TazerViewModel, openMode: () -> Unit, openBusy: () -> Unit,
    openReview: () -> Unit,
) {
    val mode = state.planner.modeFor(day.toEpochDay())
    Column(Modifier.fillMaxWidth().padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
            itemVerticalAlignment = Alignment.CenterVertically) {
            FilterChip(selected = true, onClick = openMode, label = { Text("Mode: ${mode.label}") },
                modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "Preset hari: ${mode.label}. Ketuk untuk mengganti" })
            if (day == today) FilterChip(selected = false, onClick = openBusy, enabled = !state.busy, label = { Text("Lagi Sibuk") },
                modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "Lagi Sibuk, geser jadwal molor" })
            FilterChip(selected = false, onClick = openReview, label = { Text("Refleksi Mingguan") },
                modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "Buka Refleksi Mingguan" })
        }
        val undo = state.busyUndo
        if (undo != null && day == today && undo.epochDay == today.toEpochDay()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (undo.moved > 0) "Jadwal digeser · ${undo.moved} rutinitas pindah ke besok" else "Jadwal fleksibel digeser",
                    Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = model::undoBusy, enabled = !state.busy, modifier = Modifier.heightIn(min = 48.dp)
                    .semantics { contentDescription = "Kembalikan jadwal sebelum Lagi Sibuk" }) { Text("Kembalikan", color = neu().accent) }
            }
        }
    }
}

@Composable
private fun OptionCard(title: String, detail: String, selected: Boolean, onClick: () -> Unit) {
    NeuCard(Modifier.fillMaxWidth().semantics { contentDescription = title }, onClick = onClick,
        border = if (selected) neu().accent else null) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
            if (detail.isNotEmpty()) Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Lagi Sibuk / Jadwal Molor: the four one-tap shifts. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BusySheet(state: TazerState, model: TazerViewModel, close: () -> Unit) {
    ModalBottomSheet(onDismissRequest = close, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = neu().canvas) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp)
            .navigationBarsPadding(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Lagi Sibuk / Jadwal Molor", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            Text("Rutinitas dan tugas fleksibel bergeser. Jadwal Tetap dan Acara tidak pernah bergeser. Kamu bisa menekan Kembalikan.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            BusyMode.entries.forEach { mode ->
                OptionCard(mode.label, "", false) { if (!state.busy) model.busyShift(mode, close) }
            }
        }
    }
}

/** Preset Hari: choose the mode for this date or as the default. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DayModeSheet(state: TazerState, day: LocalDate, model: TazerViewModel, close: () -> Unit) {
    var scope by rememberSaveable { mutableStateOf(0) }
    val current = if (scope == 0) state.planner.day(day.toEpochDay()).mode ?: state.planner.defaultMode else state.planner.defaultMode
    ModalBottomSheet(onDismissRequest = close, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = neu().canvas) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp)
            .navigationBarsPadding(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Preset Hari", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            NeuSegmented(listOf("Hari ini saja", "Semua hari"), scope, { scope = it })
            DayMode.entries.forEach { mode ->
                OptionCard(mode.label, mode.hint, mode == current) {
                    model.setDayMode(if (scope == 0) day.toEpochDay() else null, mode)
                    close()
                }
            }
            Text("Data tidak dihapus. Preset hanya mengubah jam aktif, jeda, dan filter rutinitas yang dipakai Auto-Planner.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Refleksi Mingguan: the last seven days with the best part of the day and the calibration suggestion. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WeeklyReviewSheet(workspace: Workspace, state: TazerState, zone: ZoneId, model: TazerViewModel, close: () -> Unit) {
    val today = localDate(state.now, zone)
    val review = remember(workspace.tasks, workspace.sessions, state.planner, today) {
        WeeklyReviews.build(
            workspace.tasks.map {
                StatisticsTask(it.id, it.course, if (it.status == TaskStatus.DONE) it.completedAt else null, it.deadlineAt,
                    it.initialEstimatedMinutes, it.analyzerBaselineMinutes)
            },
            workspace.sessions.filter { it.state == WorkSessionState.DONE && it.startedAt != null && (it.actualWorkMs ?: 0L) > 0 }
                .map { ReviewSession(it.taskId, requireNotNull(it.startedAt), requireNotNull(it.actualWorkMs)) },
            state.planner.routineDoneLog, today, zone,
        )
    }
    ModalBottomSheet(onDismissRequest = close, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = neu().canvas) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp)
            .navigationBarsPadding(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Refleksi Mingguan", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            Text("7 hari terakhir", color = MaterialTheme.colorScheme.onSurfaceVariant)
            val focusMinutes = review.focusMs / 60_000
            val targetMinutes = review.targetMs / 60_000
            OptionCard("Jam fokus: ${focusMinutes / 60} j ${focusMinutes % 60} m dari target ${targetMinutes / 60} j",
                "${review.progressPercent}% tercapai", false) {}
            OptionCard("${review.completedTasks} tugas · ${review.completedRoutines} rutinitas selesai", "", false) {}
            OptionCard("Jam Produktif Terbaik: ${review.bestPart?.label ?: "belum cukup data"}",
                if (review.bestPart == null) "Selesaikan sesi fokus agar pola muncul." else "Berdasarkan lama sesi fokus nyata.", false) {}
            val suggestion = review.overall
            if (suggestion == null) {
                Text("Saran Kalibrasi Estimasi muncul setelah 3 tugas selesai pada minggu ini.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                val sign = if (suggestion.deviationPercent >= 0) "+" else ""
                OptionCard("Estimasi meleset rata-rata $sign${suggestion.deviationPercent}%", "Dari ${suggestion.samples} tugas selesai.", false) {}
                review.deviationByCategory.forEach {
                    val s = if (it.deviationPercent >= 0) "+" else ""
                    Text("${it.category}: $s${it.deviationPercent}% (${it.samples} tugas)", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val applied = state.planner.calibrationFactor != 1.0
                PrimaryButton(onClick = { model.applyCalibration(WeeklyReviews.plannerFactor(suggestion)) }, enabled = !state.busy,
                    modifier = Modifier.fillMaxWidth()) { Text("Terapkan faktor ${(WeeklyReviews.plannerFactor(suggestion) * 100).toInt()}% ke Auto-Planner") }
                if (applied) OutlinedButton(onClick = { model.applyCalibration(null) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Matikan kalibrasi (sekarang ${(state.planner.calibrationFactor * 100).toInt()}%)")
                }
            }
        }
    }
}

/** Settings → Integrasi Kalender: Google Calendar iCal subscription and .ics export guidance. */
@Composable
internal fun CalendarIntegrationSetting(state: TazerState, model: TazerViewModel) {
    var address by rememberSaveable { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Google Calendar (gratis)", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
        Text("Langganan: di Google Calendar buka Setelan kalender → Integrasikan kalender → Alamat rahasia dalam format iCal, " +
            "lalu tempel di sini. Alamat hanya disimpan di perangkat ini, tidak masuk backup, log, atau cloud.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (state.calendarFeed) {
            val last = if (state.calendarFeedSyncedAt > 0) DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                .format(Date(state.calendarFeedSyncedAt)) else "belum pernah"
            Text("Tersambung · sinkron terakhir: $last", color = neu().accent)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryButton(onClick = { model.syncCalendarFeed() }, enabled = !state.busy) { Text("Sinkronkan sekarang") }
                OutlinedButton(onClick = model::removeCalendarFeed) { Text("Hapus langganan") }
            }
        } else {
            OutlinedTextField(address, { address = it }, label = { Text("Alamat iCal rahasia (https/webcal)") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri), modifier = Modifier.fillMaxWidth())
            PrimaryButton(onClick = { model.saveCalendarFeed(address) { address = "" } }, enabled = address.isNotBlank() && !state.busy) {
                Text("Simpan & sinkronkan")
            }
        }
        Text("Ekspor ke Google Calendar: di Akun & Sinkronisasi pilih Ekspor .ics, simpan atau bagikan filenya, lalu di " +
            "calendar.google.com pilih Setelan → Impor & ekspor → Impor.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
