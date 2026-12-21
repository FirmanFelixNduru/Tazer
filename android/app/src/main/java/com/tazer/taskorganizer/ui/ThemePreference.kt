package com.tazer.taskorganizer.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import android.app.Activity
import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

internal enum class TazerThemeMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System"),
}

internal val LocalTazerDark = staticCompositionLocalOf { false }
internal val LocalTazerAccent = staticCompositionLocalOf { TazerAccent.BLUE }

/**
 * Accent palettes (docs/UI_NEUMORPHIC_SPEC.md#aksen-tema-v200). [light] is both the accent text on the light canvas
 * and the fill under white labels; [darkText] is the accent text on the dark canvas and [darkFill] the dark fill.
 * Every pair keeps 4.5:1 (NeumorphicTokensTest).
 */
internal enum class TazerAccent(val label: String, val light: Color, val darkText: Color, val darkFill: Color) {
    BLUE("Biru", Color(0xFF2254E6), Color(0xFF4F94FF), Color(0xFF2D66EB)),
    ORANGE("Oranye", Color(0xFFA8420A), Color(0xFFFF9F5A), Color(0xFFC2410C)),
    RED("Merah", Color(0xFFC0262D), Color(0xFFFF7B80), Color(0xFFC62828)),
    GREEN("Hijau", Color(0xFF11713A), Color(0xFF4CD685), Color(0xFF15803D)),
    PURPLE("Ungu", Color(0xFF6D3FD9), Color(0xFFB79BFF), Color(0xFF7448E0)),
    TEAL("Teal", Color(0xFF0A6E6B), Color(0xFF3DD1C4), Color(0xFF0F766E));

    companion object {
        fun fromName(value: String?) = entries.firstOrNull { it.name == value } ?: BLUE
    }
}

internal class ThemePreference(context: Context) {
    private val preferences = context.getSharedPreferences("display_preferences", Context.MODE_PRIVATE)

    fun read(): TazerThemeMode = TazerThemeMode.entries.firstOrNull {
        it.name == preferences.getString("theme", null)
    } ?: TazerThemeMode.SYSTEM

    fun save(mode: TazerThemeMode) = preferences.edit().putString("theme", mode.name).apply()

    /** Missing on upgrade from 1.9.1, which keeps the original blue. */
    fun readAccent(): TazerAccent = TazerAccent.fromName(preferences.getString("accent", null))

    fun saveAccent(accent: TazerAccent) = preferences.edit().putString("accent", accent.name).apply()

    /** Haptics default to on (v2.2.0); only an explicit opt-out is stored. */
    fun readHaptics(): Boolean = preferences.getBoolean("haptics", true)

    fun saveHaptics(enabled: Boolean) = preferences.edit().putBoolean("haptics", enabled).apply()
}

@Composable
internal fun TazerThemeMode.isDark(): Boolean = when (this) {
    TazerThemeMode.LIGHT -> false
    TazerThemeMode.DARK -> true
    TazerThemeMode.SYSTEM -> isSystemInDarkTheme()
}

@Composable
internal fun ThemeSystemBars(dark: Boolean) {
    val view = LocalView.current
    val activity = view.context as? Activity ?: return
    SideEffect {
        val controller = WindowCompat.getInsetsController(activity.window, view)
        controller.isAppearanceLightStatusBars = !dark
        controller.isAppearanceLightNavigationBars = !dark
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ThemeSetting(
    theme: TazerThemeMode, setTheme: (TazerThemeMode) -> Unit, accent: TazerAccent = TazerAccent.BLUE,
    setAccent: (TazerAccent) -> Unit = {}, compact: Boolean = false,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (compact) Text("Tema", style = MaterialTheme.typography.labelLarge, color = neu().muted)
        else Text("Tema", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        val modes = TazerThemeMode.entries
        NeuSegmented(modes.map { it.label }, modes.indexOf(theme), { setTheme(modes[it]) }, Modifier.padding(top = 6.dp))
        Text("Warna aksen", style = if (compact) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleMedium,
            color = if (compact) neu().muted else Color.Unspecified, modifier = Modifier.padding(top = 14.dp))
        val dark = LocalTazerDark.current
        // Compact (Pengaturan group): all six swatches on one row.
        if (compact) Row(Modifier.fillMaxWidth().padding(top = 6.dp).selectableGroup()) {
            TazerAccent.entries.forEach { option ->
                AccentSwatch(option, option == accent, dark, Modifier.weight(1f), 36.dp) { setAccent(option) }
            }
        } else FlowRow(
            Modifier.fillMaxWidth().padding(top = 6.dp).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            TazerAccent.entries.forEach { option -> AccentSwatch(option, option == accent, dark, Modifier.width(64.dp)) { setAccent(option) } }
        }
    }
}

/** Raised swatch with the accent fill and its name; the chosen one gets a check and a 2 dp ink ring. */
@Composable
private fun AccentSwatch(
    accent: TazerAccent, selected: Boolean, dark: Boolean, modifier: Modifier = Modifier, circle: Dp = 44.dp,
    choose: () -> Unit,
) {
    val neu = neu()
    val fill = if (dark) accent.darkFill else accent.light
    Column(
        modifier.clip(RoundedCornerShape(16.dp))
            .selectable(selected, role = Role.RadioButton, onClick = choose)
            .semantics { contentDescription = "Warna aksen ${accent.label}" }.padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(circle).neumorphicRaised(neu, circle / 2, 3.dp, fill).background(fill, CircleShape)
                .border(if (selected) 3.dp else 1.dp, if (selected) neu.ink else neu.outline, CircleShape),
            contentAlignment = Alignment.Center,
        ) { if (selected) CompositionLocalProvider(LocalContentColor provides Color.White) { TazerIcon(TazerGlyph.Check) } }
        Text(accent.label, style = MaterialTheme.typography.labelMedium, color = neu.ink, modifier = Modifier.padding(top = 4.dp))
    }
}
