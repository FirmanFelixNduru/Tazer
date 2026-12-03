package com.tazer.taskorganizer.ui

import android.app.AlarmManager
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tazer.taskorganizer.data.UserKind
import com.tazer.taskorganizer.domain.ReminderSchedule
import com.tazer.taskorganizer.domain.ReminderSettings
import com.tazer.taskorganizer.domain.ReminderSound
import com.tazer.taskorganizer.timer.ReminderAlarms
import com.tazer.taskorganizer.timer.ReminderPreview

/** Notifikasi & Pengingat (v2.0.2: Never and repeats past the start): toggle, Mulai Ingatkan and Interval dropdowns with `Kustom`, and the sound dropdown with ▶ Tes. */
@Composable
internal fun ReminderSetting(
    settings: ReminderSettings, permissionRefresh: Int, save: (ReminderSettings) -> Unit, requestNotifications: () -> Unit,
    showHeading: Boolean = true,
) {
    val context = LocalContext.current
    val preview = remember(context) { ReminderPreview(context.applicationContext) }
    DisposableEffect(preview) { onDispose { preview.stop() } }
    val notifications = remember(permissionRefresh) { ReminderAlarms.canPost(context) }
    val exact = remember(permissionRefresh) {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (showHeading) Text("Notifikasi & Pengingat", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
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
        MinutesSetting("Mulai ingatkan", settings.leadMinutes, ReminderSchedule.LEAD_PRESETS, { "$it menit sebelumnya" }) {
            save(settings.copy(leadMinutes = it))
        }
        MinutesSetting("Interval pengingat", settings.intervalMinutes, ReminderSchedule.INTERVAL_PRESETS, { "Setiap $it menit" },
            never = "Never (Sekali saja / Tidak berulang)") {
            save(settings.copy(intervalMinutes = it))
        }
        Text(
            if (settings.never) "Mode Never: hanya berbunyi 1x, ${settings.leadMinutes} menit sebelum kegiatan, tanpa pengulangan."
            else "Mulai ${settings.leadMinutes} menit sebelum kegiatan, lalu tetap berbunyi setiap ${settings.intervalMinutes} menit " +
                "meskipun melewati jam mulai, sampai kamu memulai sesi, menandai selesai, atau menggeser jadwal. " +
                "Berhenti otomatis 2 jam setelah jadwal berakhir atau di akhir hari.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("reminder-behaviour"),
        )
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NeuDropdown("Variasi bunyi notifikasi", settings.sound.label, ReminderSound.entries.map { it.label },
                { save(settings.copy(sound = ReminderSound.entries[it])) }, Modifier.weight(1f))
            PrimaryButton(onClick = { preview.play(settings.sound) }, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "Putar contoh ${settings.sound.label}" }) {
                Text("▶ Tes")
            }
        }
    }
}

/**
 * A minutes dropdown with presets and `✎ Kustom (1–180 menit)...` that saves at once or with `Terapkan`. With
 * [never], the first entry saves [ReminderSchedule.NEVER] (v2.0.2).
 */
@Composable
private fun MinutesSetting(
    label: String, current: Int, presets: List<Int>, text: (Int) -> String, never: String? = null, save: (Int) -> Unit,
) {
    val isNever = never != null && current == ReminderSchedule.NEVER
    var custom by rememberSaveable(label) { mutableStateOf(!isNever && current !in presets) }
    var typed by rememberSaveable(label, current) { mutableStateOf(if (isNever) "" else current.toString()) }
    val parsed = ReminderSchedule.parseMinutes(typed)
    val values = listOfNotNull(ReminderSchedule.NEVER.takeIf { never != null }) + presets
    Column {
        NeuDropdown(label, when {
            custom -> "Kustom · ${text(current)}"
            isNever -> requireNotNull(never)
            else -> text(current)
        }, values.map { if (it == ReminderSchedule.NEVER) requireNotNull(never) else text(it) } + "✎ Kustom (1–180 menit)...", { index ->
                if (index == values.size) custom = true else { custom = false; save(values[index]) }
            })
        if (custom) CustomValueBox(typed, { typed = it.filter(Char::isDigit).take(3) }, "Menit (1–180)", numeric = true,
            suffix = "menit", isError = typed.isNotBlank() && parsed == null, action = "Terapkan",
            actionEnabled = parsed != null && parsed != current) { save(requireNotNull(parsed)) }
    }
}

/** Profil & Kategori: the quick profile and the user's own categories (add, rename everywhere, remove). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CategorySetting(workspace: Workspace, state: TazerState, model: TazerViewModel, compact: Boolean = false) {
    var added by rememberSaveable { mutableStateOf("") }
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    val categories = remember(workspace, state.planner) { categorySuggestions(state, workspace) }
    val kind = state.planner.kind
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(if (compact) "Kategori" else "Profil & Kategori", style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() })
        Text("Kategori menggantikan mata kuliah dan berlaku untuk tugas, rutinitas, filter, dan statistik.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (!compact) NeuSegmented(UserKind.entries.map { it.label }, UserKind.entries.indexOf(kind ?: UserKind.STUDENT), { model.saveKind(UserKind.entries[it]) })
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
