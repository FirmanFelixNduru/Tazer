package com.tazer.taskorganizer.ui

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * Tazer motion tokens (docs/UI_NEUMORPHIC_SPEC.md, bagian Motion, profil A "Tactile Neumorphic Spring").
 * Springs are Compose damping ratio / stiffness; the SwiftUI twins use response = 2*PI / sqrt(stiffness).
 * Every spec funnels through [reduced]: Reduced Motion (ANIMATOR_DURATION_SCALE = 0) turns springs into snap().
 */
internal object TzMotion {
    const val PressScale = .97f
    const val StaggerMs = 14
    const val MaxStaggered = 6
    const val EffectsMs = 160
    const val EffectsSlowMs = 300
    const val DigitMs = 180
    const val BreatheMs = 4000
    const val BreatheScale = 1.04f

    fun <T> press(reduced: Boolean): FiniteAnimationSpec<T> = if (reduced) snap() else spring(.90f, 1400f)
    fun <T> spatial(reduced: Boolean): FiniteAnimationSpec<T> = if (reduced) snap() else spring(.85f, 700f)
    fun <T> spatialSlow(reduced: Boolean): FiniteAnimationSpec<T> = if (reduced) snap() else spring(.90f, 380f)
    fun <T> celebrate(reduced: Boolean): FiniteAnimationSpec<T> = if (reduced) snap() else spring(.60f, 800f)
    fun <T> effects(reduced: Boolean): FiniteAnimationSpec<T> =
        if (reduced) snap() else tween(EffectsMs, easing = FastOutSlowInEasing)
    fun <T> effectsSlow(reduced: Boolean): FiniteAnimationSpec<T> =
        if (reduced) snap() else tween(EffectsSlowMs, easing = FastOutSlowInEasing)

    /** Stagger delay for the item at [index]; capped so long lists never wait more than six steps. */
    fun staggerDelay(index: Int, reduced: Boolean): Int =
        if (reduced) 0 else index.coerceIn(0, MaxStaggered) * StaggerMs

    /** Press scale 1 -> 0.97; Reduced Motion keeps the shadow cue but not the scale. */
    fun pressScale(progress: Float, reduced: Boolean): Float = if (reduced) 1f else 1f - (1f - PressScale) * progress

    /** Raised shadows fade and shrink toward 20% when pressed: alpha/offset only, never the blur radius. */
    fun shadowFactor(progress: Float): Float = 1f - .8f * progress.coerceIn(0f, 1f)

    /** ANIMATOR_DURATION_SCALE of 0 is the system "Animasi mati" setting. */
    fun isReduced(animatorDurationScale: Float): Boolean = animatorDurationScale <= 0f

    /** Ring fill from remaining/total milliseconds, clamped to 0..1. */
    fun ringFraction(remainingMs: Float, totalMs: Float): Float =
        if (totalMs <= 0f) 1f else (1f - remainingMs / totalMs).coerceIn(0f, 1f)

    /** Direction of a two-step sheet slide: forward = +1 (new step enters from the end), back = -1. */
    fun stepDirection(from: Int, to: Int): Int = if (to >= from) 1 else -1

    /** Digits of a clock string such as "24:59" for per-digit rolling; the colon is a fixed separator. */
    fun digitsOf(clock: String): List<Char> = clock.toList()
}

internal val LocalTzReducedMotion = staticCompositionLocalOf { false }
internal val LocalTzMotionSettings = staticCompositionLocalOf { TzMotionSettings(null) }

/** User motion preferences stored with the display preferences; haptics are on by default. */
@Stable
internal class TzMotionSettings(private val preference: ThemePreference?) {
    var hapticsEnabled by mutableStateOf(preference?.readHaptics() ?: true)
        private set

    fun setHaptics(enabled: Boolean) {
        hapticsEnabled = enabled
        preference?.saveHaptics(enabled)
    }
}

@Composable
internal fun tzReduced(): Boolean = LocalTzReducedMotion.current

/** Follows the system animation scale live, so toggling "Animasi" in developer options applies without a restart. */
@Composable
internal fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    var scale by remember { mutableFloatStateOf(readAnimatorScale(context)) }
    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { scale = readAnimatorScale(context) }
        }
        context.contentResolver.registerContentObserver(Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE), false, observer)
        scale = readAnimatorScale(context)
        onDispose { context.contentResolver.unregisterContentObserver(observer) }
    }
    return TzMotion.isReduced(scale)
}

private fun readAnimatorScale(context: Context): Float =
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)

/** Small, meaningful haptics only (HIG): tick on press, confirm on check, success on a finished task or session. */
@Stable
internal class TzHaptics(private val feedback: HapticFeedback?, private val enabled: Boolean) {
    fun tick() { if (enabled) feedback?.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
    fun soft() { if (enabled) feedback?.performHapticFeedback(HapticFeedbackType.SegmentTick) }
    fun confirm() { if (enabled) feedback?.performHapticFeedback(HapticFeedbackType.Confirm) }
    fun success() { if (enabled) feedback?.performHapticFeedback(HapticFeedbackType.Confirm) }
}

@Composable
internal fun rememberTzHaptics(): TzHaptics {
    val feedback = LocalHapticFeedback.current
    val enabled = LocalTzMotionSettings.current.hapticsEnabled
    return remember(feedback, enabled) { TzHaptics(feedback, enabled) }
}

/**
 * Observes presses without consuming them, so ripple and clickable keep working. [progress] drives the
 * raised -> pressed look (scale + shadow fade) and runs through [TzMotion.press] spring.
 */
@Composable
internal fun Modifier.tzPressTracker(enabled: Boolean, onPressedChange: (Boolean) -> Unit, onDown: () -> Unit = {}): Modifier =
    if (!enabled) this else pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            onPressedChange(true)
            onDown()
            waitForUpOrCancellation(PointerEventPass.Final)
            onPressedChange(false)
        }
    }
