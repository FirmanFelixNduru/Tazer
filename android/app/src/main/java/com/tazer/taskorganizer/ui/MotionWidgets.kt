package com.tazer.taskorganizer.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Checkbox with a drawn check (v2.2.0 completion delight): the box fills with the accent, the tick draws itself,
 * and one pulse (spring 0.60/800) confirms it. Reduced Motion snaps all three; the haptic fires from the caller.
 */
@Composable
internal fun TzCheck(checked: Boolean, enabled: Boolean = true, size: Dp = 24.dp) {
    val neu = neu()
    val reduced = tzReduced()
    val fill by animateColorAsState(if (checked) neu.fill else Color.Transparent, TzMotion.effects(reduced), label = "check-fill")
    val edge by animateColorAsState(if (checked) neu.fill else neu.outline, TzMotion.effects(reduced), label = "check-edge")
    val draw by animateFloatAsState(if (checked) 1f else 0f, TzMotion.effects(reduced), label = "check-draw")
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(checked) {
        if (checked && !reduced) {
            pulse.snapTo(1.16f)
            pulse.animateTo(1f, TzMotion.celebrate(false))
        } else pulse.snapTo(1f)
    }
    val tick = neu.onFill
    Canvas(Modifier.size(size).graphicsLayer { alpha = if (enabled) 1f else .45f; scaleX = pulse.value; scaleY = pulse.value }) {
        val corner = CornerRadius(size.toPx() * .28f)
        drawRoundRect(fill, cornerRadius = corner)
        drawRoundRect(edge, cornerRadius = corner, style = Stroke(2.dp.toPx()))
        if (draw > 0f) {
            val w = this.size.width
            val h = this.size.height
            val path = Path().apply {
                moveTo(w * .24f, h * .52f)
                lineTo(w * .43f, h * .70f)
                lineTo(w * .78f, h * .31f)
            }
            val measure = PathMeasure().apply { setPath(path, false) }
            val partial = Path()
            measure.getSegment(0f, measure.length * draw, partial, true)
            drawPath(partial, tick, style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

/** Label that gets a strikethrough drawn across it from the start when [done] turns true. */
@Composable
internal fun TzStrikeText(text: String, done: Boolean, modifier: Modifier = Modifier, style: TextStyle = MaterialTheme.typography.bodyMedium) {
    val reduced = tzReduced()
    val progress by animateFloatAsState(if (done) 1f else 0f, TzMotion.effects(reduced), label = "strike")
    val neu = neu()
    val color by animateColorAsState(if (done) neu.muted else neu.ink, TzMotion.effects(reduced), label = "strike-ink")
    Text(
        text, style = style, color = color,
        modifier = modifier.drawWithContent {
            drawContent()
            if (progress > 0f) {
                val y = size.height * .55f
                drawLine(neu.muted, Offset(0f, y), Offset(size.width * progress, y), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            }
        },
    )
}

/**
 * Clock text whose digits roll vertically as they change (the Compose twin of SwiftUI `numericText`). Only the
 * characters that change animate; the colon and sign stay put. Reduced Motion makes the change instant.
 */
@Composable
internal fun RollingClock(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    val reduced = tzReduced()
    Row(modifier.clearAndSetSemantics { this.text = AnnotatedString(text) }, verticalAlignment = Alignment.CenterVertically) {
        // Index from the end so seconds stay in their column when the clock gains or loses an hour digit.
        text.forEachIndexed { index, ch ->
            if (ch.isDigit()) {
                AnimatedContent(
                    targetState = ch,
                    transitionSpec = {
                        // Counting down: the new digit rises in from below, the old one leaves upward.
                        if (reduced) fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                        else (slideInVertically(tween(TzMotion.DigitMs)) { it } + fadeIn(tween(TzMotion.DigitMs))) togetherWith
                            (slideOutVertically(tween(TzMotion.DigitMs)) { -it } + fadeOut(tween(TzMotion.DigitMs / 2))) using
                            SizeTransform(clip = true) { _, _ -> tween(1) }
                    },
                    label = "digit-$index",
                ) { digit -> Text(digit.toString(), style = style) }
            } else Text(ch.toString(), style = style)
        }
    }
}

/** True while the screen is resumed, so infinite animations stop in the background instead of ticking invisibly. */
@Composable
internal fun rememberIsResumed(): Boolean {
    val owner = LocalLifecycleOwner.current
    val state by owner.lifecycle.currentStateFlow.collectAsStateWithLifecycle()
    return state.isAtLeast(Lifecycle.State.RESUMED)
}

/** Scale 1 -> 1.04 -> 1 over 4 s while [active]; a constant 1 under Reduced Motion or when the app is not resumed. */
@Composable
internal fun rememberBreathScale(active: Boolean): Float {
    val reduced = tzReduced()
    val resumed = rememberIsResumed()
    if (!active || reduced || !resumed) return 1f
    val transition = rememberInfiniteTransition(label = "breathe")
    val scale by transition.animateFloat(
        initialValue = 1f, targetValue = TzMotion.BreatheScale,
        animationSpec = infiniteRepeatable(tween(TzMotion.BreatheMs / 2, easing = androidx.compose.animation.core.FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breathe-scale",
    )
    return scale
}

/** Thin progress ring drawn behind the clock; [fraction] is the share of the planned time already used. */
@Composable
internal fun TzProgressRing(fraction: Float, color: Color, track: Color, modifier: Modifier = Modifier, stroke: Dp = 8.dp) {
    val reduced = tzReduced()
    val shown by animateFloatAsState(
        fraction.coerceIn(0f, 1f), if (reduced) TzMotion.effects(true) else tween(350, easing = LinearEasing), label = "ring",
    )
    Canvas(modifier) {
        val width = stroke.toPx()
        val inset = width / 2
        val arc = Size(size.width - width, size.height - width)
        drawArc(track, 0f, 360f, false, Offset(inset, inset), arc, style = Stroke(width))
        if (shown > 0f) drawArc(color, -90f, 360f * shown, false, Offset(inset, inset), arc, style = Stroke(width, cap = StrokeCap.Round))
    }
}

/**
 * Growth animatable for a bar or fill: 0 -> [target] with a staggered spatial spring when its tab shows or [key]
 * (the week) changes. Read `.value` in a draw or layer block so frames do not recompose.
 */
@Composable
internal fun rememberGrow(target: Float, index: Int = 0, key: Any? = Unit): Animatable<Float, androidx.compose.animation.core.AnimationVector1D> {
    val reduced = tzReduced()
    val value = remember(key) { Animatable(if (reduced) target else 0f) }
    LaunchedEffect(key, target, reduced) {
        if (reduced) value.snapTo(target) else {
            kotlinx.coroutines.delay(TzMotion.staggerDelay(index, false).toLong())
            value.animateTo(target, TzMotion.spatial(false))
        }
    }
    return value
}

/** Integer that counts up to [target] (Statistik KPIs); instant under Reduced Motion. */
@Composable
internal fun rememberCountUp(target: Int, key: Any? = Unit): Int {
    val reduced = tzReduced()
    val value = remember(key) { Animatable(if (reduced) target.toFloat() else 0f) }
    LaunchedEffect(key, target, reduced) {
        if (reduced) value.snapTo(target.toFloat()) else value.animateTo(target.toFloat(), tween(600, easing = androidx.compose.animation.core.FastOutSlowInEasing))
    }
    return value.value.toInt()
}
