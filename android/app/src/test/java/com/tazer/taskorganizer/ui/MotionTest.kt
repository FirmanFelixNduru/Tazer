package com.tazer.taskorganizer.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Motion tokens and pure motion rules (docs/UI_NEUMORPHIC_SPEC.md, bagian Motion). */
class MotionTest {
    @Test
    fun pressScaleGoesFromOneToNinetySevenPercentAndSkipsUnderReducedMotion() {
        assertEquals(1f, TzMotion.pressScale(0f, false), 0.0001f)
        assertEquals(.97f, TzMotion.pressScale(1f, false), 0.0001f)
        assertEquals(1f, TzMotion.pressScale(1f, true), 0.0001f)
    }

    @Test
    fun shadowFadesToTwentyPercentAndNeverGoesNegativeOnSpringOvershoot() {
        assertEquals(1f, TzMotion.shadowFactor(0f), 0.0001f)
        assertEquals(.2f, TzMotion.shadowFactor(1f), 0.0001f)
        assertEquals(1f, TzMotion.shadowFactor(-.2f), 0.0001f)
        assertEquals(.2f, TzMotion.shadowFactor(1.3f), 0.0001f)
    }

    @Test
    fun animatorScaleZeroIsReducedMotion() {
        assertTrue(TzMotion.isReduced(0f))
        assertFalse(TzMotion.isReduced(.5f))
        assertFalse(TzMotion.isReduced(1f))
        assertFalse(TzMotion.isReduced(2f))
    }

    @Test
    fun staggerIsFourteenMillisecondsPerItemCappedAtSixAndZeroWhenReduced() {
        assertEquals(0, TzMotion.staggerDelay(0, false))
        assertEquals(14, TzMotion.staggerDelay(1, false))
        assertEquals(84, TzMotion.staggerDelay(6, false))
        assertEquals(84, TzMotion.staggerDelay(40, false))
        assertEquals(0, TzMotion.staggerDelay(3, true))
        assertEquals(0, TzMotion.staggerDelay(-2, false))
    }

    @Test
    fun twoStepSheetSlidesForwardOnNextAndBackOnReturn() {
        assertEquals(1, TzMotion.stepDirection(0, 1))
        assertEquals(-1, TzMotion.stepDirection(1, 0))
        assertEquals(1, TzMotion.stepDirection(0, 0))
    }

    @Test
    fun focusRingFillsFromRemainingTimeAndIsClamped() {
        assertEquals(0f, TzMotion.ringFraction(1_500_000f, 1_500_000f), 0.0001f)
        assertEquals(.5f, TzMotion.ringFraction(750_000f, 1_500_000f), 0.0001f)
        assertEquals(1f, TzMotion.ringFraction(0f, 1_500_000f), 0.0001f)
        assertEquals(1f, TzMotion.ringFraction(-5_000f, 1_500_000f), 0.0001f)
        assertEquals(1f, TzMotion.ringFraction(10f, 0f), 0.0001f)
    }

    @Test
    fun clockKeepsColonAndSignAsFixedCharacters() {
        assertEquals(listOf('2', '4', ':', '5', '9'), TzMotion.digitsOf("24:59"))
        assertEquals(listOf('+', '0', '1', ':', '0', '5'), TzMotion.digitsOf("+01:05"))
    }

    @Test
    fun tokenValuesMatchProfileA() {
        assertEquals(.97f, TzMotion.PressScale, 0f)
        assertEquals(14, TzMotion.StaggerMs)
        assertEquals(160, TzMotion.EffectsMs)
        assertEquals(300, TzMotion.EffectsSlowMs)
        assertEquals(1.04f, TzMotion.BreatheScale, 0f)
    }
}
