package com.tazer.taskorganizer.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * v2.0.3: `↑ Naikkan jadwal?` stays while now is inside the Waktu luang and goes only once now reaches its end.
 * Gap 13:50–15:00 before Praktikum, jeda 10 menit, flexible blocks after it.
 */
class RaiseVisibilityTest {
    private val today = LocalDate.of(2026, 12, 3)
    private val gapStart = 13 * 60 + 50
    private val gapEnd = 15 * 60
    private val buffer = 10
    private val flexible = listOf(FlexibleBlock("gym", true, 18 * 60 + 30, 60), FlexibleBlock("baca", true, 20 * 60, 4))

    private fun offerAt(nowMinute: Int, day: LocalDate = today) =
        TimelineGaps.offer(gapStart, gapEnd, buffer, TimelineGaps.earliestMinute(day, today, nowMinute), flexible)

    @Test
    fun beforeTheGapTheRaiseStartsAfterTheJeda() {
        val (slot, candidates) = requireNotNull(offerAt(9 * 60 + 12))
        assertEquals(14 * 60, slot.target)
        assertEquals(60, slot.usable)
        assertEquals(listOf("gym", "baca"), candidates.map { it.id })
        assertEquals("✓ Muat", TimelineGaps.fitLabel(slot, 60))
        assertNull(TimelineGaps.remaining(gapStart, gapEnd, buffer, 9 * 60 + 12))
    }

    @Test
    fun insideTheGapBeforeTheJedaEndsTheButtonStaysAndKeepsTheJeda() {
        val now = 13 * 60 + 54
        val (slot, _) = requireNotNull(offerAt(now))
        assertEquals(14 * 60, slot.target)
        assertEquals(60, slot.usable)
        assertEquals(60, TimelineGaps.remaining(gapStart, gapEnd, buffer, now))
        // Right at the gap start too.
        assertEquals(14 * 60, requireNotNull(offerAt(gapStart)).first.target)
    }

    @Test
    fun insideTheGapAfterTheJedaTheRaiseStartsNow() {
        val now = 14 * 60 + 23
        val (slot, candidates) = requireNotNull(offerAt(now))
        assertEquals(now, slot.target)
        assertEquals(gapEnd - now, slot.usable)
        assertEquals(37, TimelineGaps.remaining(gapStart, gapEnd, buffer, now))
        assertEquals(2, candidates.size)
        assertEquals("✓ Muat", TimelineGaps.fitLabel(slot, 37))
        assertEquals("⚠ Lebih +23 mnt", TimelineGaps.fitLabel(slot, 60))
        // Ya places the pick at now, never in the past, and Kembalikan undoes it.
        val plan = TimelineGaps.place(slot, flexible.first())
        assertEquals(RaisePlan(now, mapOf("gym" to now), emptyMap()), plan)
        val raised = TimelineGaps.apply(DayAdjustments(), plan, 0L)
        assertEquals(now, raised.raisedRoutines["gym"])
        assertEquals(DayAdjustments(), TimelineGaps.restore(raised, setOf("gym"), emptySet()))
    }

    @Test
    fun aThinRemainderStillOffersTheRaiseWithAnOverflowWarning() {
        val now = gapEnd - 5
        val (slot, candidates) = requireNotNull(offerAt(now))
        assertEquals(5, slot.usable)
        assertEquals(5, TimelineGaps.remaining(gapStart, gapEnd, buffer, now))
        assertEquals("⚠ Lebih +55 mnt", TimelineGaps.fitLabel(slot, candidates.first { it.id == "gym" }.durationMinutes))
        assertEquals("✓ Muat", TimelineGaps.fitLabel(slot, 4))
        // The last minute of the gap still shows it.
        assertEquals(1, requireNotNull(offerAt(gapEnd - 1)).first.usable)
    }

    @Test
    fun atOrAfterTheGapEndTheButtonGoes() {
        assertNull(offerAt(gapEnd))
        assertNull(offerAt(gapEnd + 1))
        assertNull(offerAt(23 * 60))
        assertNull(TimelineGaps.remaining(gapStart, gapEnd, buffer, gapEnd))
    }

    @Test
    fun aLaterDateAlwaysOffersAndAPastDateNever() {
        val tomorrow = requireNotNull(offerAt(23 * 60 + 59, today.plusDays(1)))
        assertEquals(14 * 60, tomorrow.first.target)
        assertNull(offerAt(0, today.minusDays(1)))
        assertNull(TimelineGaps.earliestMinute(today.minusDays(1), today, 600))
        assertEquals(0, TimelineGaps.earliestMinute(today.plusDays(3), today, 600))
        // No flexible block after the gap: no button even on a later date.
        assertNull(TimelineGaps.offer(gapStart, gapEnd, buffer, 0, listOf(FlexibleBlock("pagi", true, 9 * 60, 30))))
        assertNotNull(TimelineGaps.offer(gapStart, gapEnd, buffer, 0, flexible))
    }
}
