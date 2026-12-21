package com.tazer.taskorganizer.ui

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListLayoutInfo
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** v2.2.3: the strip's month label comes from the date at the viewport centre, never from the active day. */
class DateStripTest {
    private class Cell(override val index: Int, override val offset: Int, override val size: Int = 112) : LazyListItemInfo {
        override val key: Any get() = index
    }

    /** A 640 px strip with 112 px cells, 16 px gaps and centring padding, like the phone's; [scroll] px into day 0. */
    private fun strip(scroll: Int, count: Int = 200): LazyListLayoutInfo {
        val pad = (640 - 112) / 2
        return object : LazyListLayoutInfo {
            override val viewportStartOffset = -pad
            override val viewportEndOffset = 640 - pad
            override val totalItemsCount = count
            override val orientation = Orientation.Horizontal
            override val visibleItemsInfo = (0 until count).map { Cell(it, it * 128 - scroll) }
                .filter { it.offset + it.size > viewportStartOffset && it.offset < viewportEndOffset }
        }
    }

    private fun centre(first: LocalDate, scroll: Int) = visibleCenterDay(strip(scroll), first.toEpochDay())

    @Test
    fun emptyLayoutHasNoCentreSoTheActiveMonthIsShown() {
        assertNull(visibleCenterDay(strip(0, count = 0), 0L))
    }

    @Test
    fun centreIsTheNearestCellAndFlipsHalfwayToTheNextDay() {
        val first = LocalDate.of(2026, 12, 21)
        assertEquals(first, centre(first, 0))
        assertEquals(first, centre(first, 63))
        assertEquals(first.plusDays(1), centre(first, 65))
        assertEquals(first.plusDays(1), centre(first, 128))
    }

    @Test
    fun monthFlipsExactlyAtTheBoundaryInBothDirectionsAcrossTheYear() {
        val nov30 = LocalDate.of(2026, 11, 30)
        fun month(date: LocalDate) = centre(nov30, (date.toEpochDay() - nov30.toEpochDay()).toInt() * 128)?.let(YearMonth::from)
        assertEquals(YearMonth.of(2026, 11), month(nov30))
        assertEquals(YearMonth.of(2026, 12), month(LocalDate.of(2026, 12, 1)))
        assertEquals(YearMonth.of(2026, 12), month(LocalDate.of(2026, 12, 31)))
        assertEquals(YearMonth.of(2027, 1), month(LocalDate.of(2027, 1, 1)))
        assertEquals(YearMonth.of(2027, 1), month(LocalDate.of(2027, 1, 31)))
        assertEquals(YearMonth.of(2027, 2), month(LocalDate.of(2027, 2, 28)))
        assertEquals(YearMonth.of(2027, 3), month(LocalDate.of(2027, 3, 1)))
    }

    @Test
    fun farScrollsStayAccurate() {
        val first = LocalDate.of(2026, 11, 21)
        for (days in listOf(0, 30, 60, 90, 180)) assertEquals(first.plusDays(days.toLong()), centre(first, days * 128))
    }

    @Test
    fun titleNamesTheYearOnlyOutsideTheCurrentOne() {
        val today = LocalDate.of(2026, 12, 21)
        assertEquals("Senin, 21 Desember", todayTitle(today, today))
        assertEquals("Jumat, 1 Januari 2027", todayTitle(LocalDate.of(2027, 1, 1), today))
        assertEquals("Rabu, 31 Desember 2025", todayTitle(LocalDate.of(2025, 12, 31), today))
    }
}
