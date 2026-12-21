package com.tazer.taskorganizer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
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

/** v2.1.1 status rail on Hari Ini: appears only while a Lagi Sibuk shift can be undone; replaces the v2.1.0 chip strip. */
@Composable
internal fun DayStatusRail(state: TazerState, day: LocalDate, today: LocalDate, model: TazerViewModel) {
    val undo = state.busyUndo?.takeIf { day == today && it.epochDay == today.toEpochDay() }
    val neu = neu()
    val reduced = tzReduced()
    // Keep the last undo while the rail animates out, so its text does not blank before it collapses.
    val held = remember { arrayOfNulls<BusyUndo>(1) }
    if (undo != null) held[0] = undo
    androidx.compose.animation.AnimatedVisibility(
        visible = undo != null,
        enter = androidx.compose.animation.expandVertically(TzMotion.spatial(reduced)) + androidx.compose.animation.fadeIn(TzMotion.effects(reduced)),
        exit = androidx.compose.animation.shrinkVertically(TzMotion.spatial(reduced)) + androidx.compose.animation.fadeOut(TzMotion.effects(reduced)),
    ) {
        val shown = undo ?: held[0] ?: return@AnimatedVisibility
        Row(
            Modifier.fillMaxWidth().padding(top = 8.dp).neumorphicInset(neu, 14.dp).padding(start = 14.dp, end = 4.dp)
                .heightIn(min = 48.dp).semantics(mergeDescendants = false) { },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (shown.moved > 0) "Jadwal digeser · ${shown.moved} rutinitas pindah ke besok" else "Jadwal fleksibel digeser",
                Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = model::undoBusy, enabled = !state.busy, modifier = Modifier.heightIn(min = 48.dp)
                .semantics { contentDescription = "Kembalikan jadwal sebelum Lagi Sibuk" }) { Text("Kembalikan", color = neu.accent) }
        }
    }
}

/** True when the Atur Hari chevron shows its indicator dot: a non-default mode for [day] or an undoable shift. */
internal fun dayControlActive(state: TazerState, day: LocalDate, today: LocalDate): Boolean {
    val undo = state.busyUndo
    return state.planner.modeFor(day.toEpochDay()) != DayMode.DEFAULT ||
        (undo != null && day == today && undo.epochDay == today.toEpochDay())
}

/**
 * v2.1.1 single entry for the day controls: `[↻ Atur Ulang | ⌄]` on today, a lone `Atur Hari ⌄` on other dates.
 * The chevron opens [AturHariSheet]; the dot marks a non-default mode or an undoable Lagi Sibuk shift.
 */
@Composable
internal fun DayControlPill(showReschedule: Boolean, active: Boolean, busy: Boolean, onReschedule: () -> Unit, onOpen: () -> Unit) {
    val neu = neu()
    val shape = RoundedCornerShape(28.dp)
    Row(
        Modifier.neumorphicRaised(neu, 28.dp, 3.dp, neu.fill).background(neu.fill, shape).clip(shape),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides neu.onFill) {
            if (showReschedule) {
                Row(
                    Modifier.heightIn(min = 48.dp).clickable(enabled = !busy, role = Role.Button, onClick = onReschedule)
                        .padding(start = 14.dp, end = 12.dp)
                        .semantics { contentDescription = "Atur Ulang jadwal hari ini" },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TazerIcon(TazerGlyph.Refresh)
                    Spacer(Modifier.width(6.dp))
                    Text("Atur Ulang", style = MaterialTheme.typography.labelLarge)
                }
                Box(Modifier.width(1.dp).height(24.dp).background(neu.onFill.copy(alpha = .4f)))
            }
            Row(
                Modifier.heightIn(min = 48.dp).widthIn(min = 48.dp).clickable(role = Role.Button, onClick = onOpen)
                    .padding(horizontal = if (showReschedule) 8.dp else 14.dp)
                    .semantics {
                        contentDescription = "Atur Hari"
                        if (active) stateDescription = "Mode atau geseran aktif"
                    },
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
            ) {
                if (!showReschedule) { Text("Atur Hari", style = MaterialTheme.typography.labelLarge); Spacer(Modifier.width(4.dp)) }
                TazerIcon(TazerGlyph.Down)
                if (active) Box(Modifier.padding(start = 2.dp).size(8.dp).background(Color(0xFFFFC857), CircleShape)
                    .border(1.dp, neu.fill, CircleShape))
            }
        }
    }
}

/** Subtitle under the day title: the mode in accent when it is not the default, tapping opens Atur Hari. */
@Composable
internal fun DayCaption(mode: DayMode, blocks: Int, buffer: Int, onOpen: () -> Unit) {
    val neu = neu()
    val custom = mode != DayMode.DEFAULT
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = if (custom) neu.accent else Color.Unspecified, fontWeight = FontWeight.SemiBold)) { append(mode.label) }
            append(" · $blocks blok · jeda $buffer mnt")
        },
        Modifier.heightIn(min = 48.dp).wrapContentHeight(Alignment.CenterVertically)
            .clickable(role = Role.Button, onClick = onOpen)
            .semantics { contentDescription = "Atur Hari. Mode ${mode.label}, $blocks blok, jeda $buffer menit" },
        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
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

/** Mode list with its Hari ini saja / Semua hari scope; shared by Atur Hari and the Settings preset sheet. */
@Composable
private fun DayModeChoices(state: TazerState, day: LocalDate, model: TazerViewModel, close: () -> Unit) {
    var scope by rememberSaveable { mutableStateOf(0) }
    val current = if (scope == 0) state.planner.day(day.toEpochDay()).mode ?: state.planner.defaultMode else state.planner.defaultMode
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

/** v2.1.1 Atur Hari: Lagi Sibuk (four one-tap shifts, today only) above the day Mode list, in one sheet on every screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AturHariSheet(state: TazerState, day: LocalDate, today: LocalDate, model: TazerViewModel, close: () -> Unit) {
    ModalBottomSheet(onDismissRequest = close, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = neu().canvas) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp)
            .navigationBarsPadding(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Atur Hari", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            if (day == today) {
                Text("Lagi Sibuk · geser jadwal molor", style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() })
                Text("Rutinitas dan tugas fleksibel bergeser. Jadwal Tetap dan Acara tidak pernah bergeser. Kamu bisa menekan Kembalikan.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BusyMode.entries.forEach { mode ->
                        val short = if (mode.minutes == null) "Sisa hari" else "+${mode.minutes}"
                        NeuCard(Modifier.weight(1f).heightIn(min = 56.dp).semantics { contentDescription = "Lagi Sibuk, ${mode.label}" },
                            radius = 16.dp, onClick = { if (!state.busy) model.busyShift(mode, close) }) {
                            Box(Modifier.fillMaxWidth().heightIn(min = 56.dp), contentAlignment = Alignment.Center) {
                                Text(short, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
            Text("Mode hari", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            DayModeChoices(state, day, model, close)
        }
    }
}

/** Preset Hari from Pengaturan: choose the mode for this date or as the default. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DayModeSheet(state: TazerState, day: LocalDate, model: TazerViewModel, close: () -> Unit) {
    ModalBottomSheet(onDismissRequest = close, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = neu().canvas) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp)
            .navigationBarsPadding(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Preset Hari", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            DayModeChoices(state, day, model, close)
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
