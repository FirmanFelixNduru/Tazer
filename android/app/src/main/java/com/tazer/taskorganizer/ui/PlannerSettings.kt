package com.tazer.taskorganizer.ui

import android.app.AlarmManager
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tazer.taskorganizer.data.UserKind
import com.tazer.taskorganizer.domain.ReminderSchedule
import com.tazer.taskorganizer.domain.ReminderSettings
import com.tazer.taskorganizer.domain.ReminderSound
import com.tazer.taskorganizer.timer.ReminderAlarms
import com.tazer.taskorganizer.timer.ReminderPreview

/** Notifikasi & Pengingat: repeating reminder interval, lead time, and one of six sounds with a ▶ preview. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ReminderSetting(
    settings: ReminderSettings, permissionRefresh: Int, save: (ReminderSettings) -> Unit, requestNotifications: () -> Unit,
) {
    val context = LocalContext.current
    val preview = remember(context) { ReminderPreview(context.applicationContext) }
    DisposableEffect(preview) { onDispose { preview.stop() } }
    val notifications = remember(permissionRefresh) { ReminderAlarms.canPost(context) }
    val exact = remember(permissionRefresh) {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()
    }
    val customInterval = settings.intervalMinutes !in ReminderSchedule.INTERVAL_PRESETS
    var custom by rememberSaveable(settings.intervalMinutes) { mutableStateOf(if (customInterval) settings.intervalMinutes.toString() else "") }
    var customOpen by rememberSaveable { mutableStateOf(customInterval) }
    val neu = neu()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Notifikasi & Pengingat", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Pengingat berkala", style = MaterialTheme.typography.bodyLarge)
                Text("Untuk rutinitas, acara, jadwal tetap, dan tugas mendatang.", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(settings.enabled, { save(settings.copy(enabled = it)) }, colors = accentSwitchColors(),
                modifier = Modifier.semantics { contentDescription = "Pengingat berkala" })
        }
        if (settings.enabled && !notifications) {
            Text("Notifikasi Tazer belum diizinkan, jadi pengingat tidak akan muncul.", color = MaterialTheme.colorScheme.error)
            PrimaryButton(onClick = requestNotifications) { Text("Izinkan notifikasi") }
        }
        if (settings.enabled && !exact) Text(
            "Tanpa izin alarm tepat, Android bisa menunda pengingat beberapa menit.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text("Mulai mengingatkan sebelum kegiatan", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ReminderSchedule.LEAD_PRESETS.forEach { lead ->
                FilterChip(settings.leadMinutes == lead, { save(settings.copy(leadMinutes = lead)) },
                    label = { Text("$lead menit") }, colors = accentChipColors())
            }
        }
        Text("Ulangi setiap", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ReminderSchedule.INTERVAL_PRESETS.forEach { interval ->
                FilterChip(!customOpen && settings.intervalMinutes == interval, {
                    customOpen = false
                    save(settings.copy(intervalMinutes = interval))
                }, label = { Text("$interval menit") }, colors = accentChipColors())
            }
            FilterChip(customOpen, { customOpen = true }, label = { Text("Kustom") }, colors = accentChipColors())
        }
        if (customOpen) {
            val parsed = ReminderSchedule.parseMinutes(custom)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(custom, { custom = it.filter(Char::isDigit).take(3) }, Modifier.width(150.dp),
                    label = { Text("Menit (1–180)") }, singleLine = true, isError = custom.isNotBlank() && parsed == null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                PrimaryButton(onClick = { save(settings.copy(intervalMinutes = requireNotNull(parsed))) }, enabled = parsed != null) {
                    Text("Terapkan")
                }
            }
        }
        Text("Pengingat berulang tiap ${settings.intervalMinutes} menit mulai ${settings.leadMinutes} menit sebelum kegiatan, " +
            "sampai kegiatan dimulai atau kamu menutupnya dari notifikasi.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Bunyi notifikasi", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 4.dp))
        Column(Modifier.selectableGroup()) {
            ReminderSound.entries.forEach { sound ->
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        .selectable(settings.sound == sound, role = Role.RadioButton) { save(settings.copy(sound = sound)) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(settings.sound == sound, onClick = null, colors = RadioButtonDefaults.colors(selectedColor = neu.accent))
                    Text(sound.label, Modifier.weight(1f).padding(start = 12.dp), style = MaterialTheme.typography.bodyLarge)
                    NeuIconAction(TazerGlyph.Play, "Putar contoh ${sound.label}") { preview.play(sound) }
                }
            }
        }
    }
}

/** Profil & Kategori: the quick profile and the user's own categories (add, rename everywhere, remove). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CategorySetting(workspace: Workspace, state: TazerState, model: TazerViewModel) {
    var added by rememberSaveable { mutableStateOf("") }
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    val categories = remember(workspace, state.planner) { categorySuggestions(state, workspace) }
    val kind = state.planner.kind
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Profil & Kategori", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        Text("Kategori menggantikan mata kuliah dan berlaku untuk tugas, rutinitas, filter, dan statistik.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        NeuSegmented(UserKind.entries.map { it.label }, UserKind.entries.indexOf(kind ?: UserKind.STUDENT), { model.saveKind(UserKind.entries[it]) })
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            categories.forEach { category ->
                FilterChip(false, { editing = category }, label = { Text(category) }, leadingIcon = { CourseDot(category) },
                    modifier = Modifier.semantics { contentDescription = "Ubah kategori $category" })
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(added, { added = it.take(60) }, Modifier.weight(1f), label = { Text("Kategori baru") }, singleLine = true)
            PrimaryButton(onClick = {
                model.saveCategories(state.planner.categories + added.trim())
                added = ""
            }, enabled = added.isNotBlank() && added.trim() !in categories) { Text("Tambah") }
        }
    }
    editing?.let { category ->
        var name by rememberSaveable(category) { mutableStateOf(category) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("Ubah kategori") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it.take(60) }, Modifier.fillMaxWidth(), label = { Text("Nama kategori") }, singleLine = true)
                    Text("Tugas dan rutinitas dengan kategori ini ikut diganti.", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                PrimaryButton(onClick = {
                    val target = name.trim()
                    if (category !in state.planner.categories) model.saveCategories(state.planner.categories + target)
                    model.renameCategory(category, target)
                    editing = null
                }, enabled = name.isNotBlank() && name.trim() != category) { Text("Simpan") }
            },
            dismissButton = {
                Row {
                    if (category in state.planner.categories) TextButton(onClick = {
                        model.saveCategories(state.planner.categories - category)
                        editing = null
                    }) { Text("Hapus dari daftar", color = MaterialTheme.colorScheme.error) }
                    OutlinedButton(onClick = { editing = null }) { Text("Batal") }
                }
            },
        )
    }
}
