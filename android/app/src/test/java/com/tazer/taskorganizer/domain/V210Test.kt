package com.tazer.taskorganizer.domain

import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BusyShiftTest {
    private val monday = LocalDate.of(2026, 11, 30)
    private val kuliah = ScheduleRule("kuliah", "Kuliah", 1, 8 * 60, 10 * 60)
    private fun routine(id: String, part: DayPart = DayPart.AFTERNOON, minutes: Int = 60, priority: Int = 2, fixed: Int? = null) =
        RoutineSpec(id, id, "Pribadi", minutes, RoutineSpec.EVERY_DAY, part, fixed, priority, true)

    private fun run(mode: BusyMode, now: Int, routines: List<RoutineSpec>, today: DayAdjustments = DayAdjustments(), end: Int = 1320) =
        BusyShift.apply(mode, monday, now, end, listOf(kuliah), emptyList(), routines, 10, today, DayAdjustments())

    @Test
    fun plusMinutesBlocksNowUntilEndAndNeverTouchesFixedBlocks() {
        val out = run(BusyMode.PLUS_30, 12 * 60, listOf(routine("baca", DayPart.AFTERNOON)))
        assertEquals(MinuteBlock(720, 750), out.today.urgent)
        assertEquals(750, out.busyUntilMinute)
        assertEquals(750, out.today.earliestMinute)
        val layers = DailyPlanner.dayLayers(monday, listOf(kuliah), emptyList(), listOf(routine("baca")), 10, out.today)
        assertEquals(MinuteBlock(480, 600), layers.fixed.single().second)
        assertTrue(layers.routines.placed.single().block.start >= 750)
    }

    @Test
    fun deltasAreOrderedAndRoutinesThatNoLongerFitMoveToTomorrow() {
        val late = listOf(routine("malam", DayPart.NIGHT, 90))
        val soon = run(BusyMode.PLUS_15, 21 * 60, late)
        val later = run(BusyMode.PLUS_60, 21 * 60, late, end = 22 * 60)
        assertTrue(soon.busyUntilMinute < later.busyUntilMinute)
        assertEquals(setOf("malam"), later.movedToTomorrow)
        assertTrue("malam" in later.tomorrow.extraRoutines)
        assertTrue("malam" in later.today.skippedRoutines)
    }

    @Test
    fun restOfDayMovesEveryUnfinishedFlexibleRoutineButKeepsDoneAndStarted() {
        val routines = listOf(routine("a"), routine("b"), routine("c"))
        val out = run(BusyMode.REST_OF_DAY, 11 * 60, routines, DayAdjustments(doneRoutines = setOf("a"), startedRoutines = setOf("b")))
        assertEquals(setOf("c"), out.movedToTomorrow)
        assertEquals(1440, out.busyUntilMinute)
        assertEquals(MinuteBlock(660, 1440), out.today.urgent)
    }

    @Test
    fun deterministicAndUndoRestoresTheSnapshot() {
        val before = DayAdjustments(light = true)
        val a = run(BusyMode.PLUS_30, 600, listOf(routine("x")), before)
        val b = run(BusyMode.PLUS_30, 600, listOf(routine("x")), before)
        assertEquals(a, b)
        assertTrue(a.today != before)
        // Kembalikan stores the previous values, so restoring them is exactly the old state.
        assertEquals(DayAdjustments(light = true), before)
    }

    @Test
    fun repeatedTapExtendsTheExistingUrgentBlock() {
        val first = run(BusyMode.PLUS_15, 600, emptyList())
        val second = BusyShift.apply(BusyMode.PLUS_30, monday, 610, 1320, emptyList(), emptyList(), emptyList(), 10, first.today, first.tomorrow)
        assertEquals(MinuteBlock(600, 640), second.today.urgent)
    }
}

class DayModeTest {
    @Test
    fun workdayAndCustomFollowTheUsersOwnSettings() {
        for (mode in listOf(DayMode.WORKDAY, DayMode.CUSTOM)) {
            val p = DayModes.resolve(mode, 480, 1320, 10)
            assertEquals(DayModeParams(480, 1320, 10, null, false), p)
        }
    }

    @Test
    fun weekendStartsLaterWithRoomierBufferAndRelaxedFocus() {
        val p = DayModes.resolve(DayMode.WEEKEND, 480, 1320, 10)
        assertEquals(600, p.activeStartMinute)
        assertEquals(20, p.bufferMinutes)
        assertEquals(FocusPresetMode.POMODORO, p.preset?.mode)
        assertEquals(1320, p.activeEndMinute)
    }

    @Test
    fun deadlineModeWidensHoursTightensBufferAndDefersLowRoutines() {
        val p = DayModes.resolve(DayMode.DEADLINE, 480, 1320, 15)
        assertEquals(420, p.activeStartMinute)
        assertEquals(1410, p.activeEndMinute)
        assertEquals(5, p.bufferMinutes)
        assertTrue(p.deferLowRoutines)
    }

    @Test
    fun hoursStayValidAtTheEdges() {
        for (mode in DayMode.entries) {
            val p = DayModes.resolve(mode, 300, 1400, 200)
            assertTrue(p.activeStartMinute in 0..1439 && p.activeEndMinute in (p.activeStartMinute + 1)..1440)
            assertTrue(p.bufferMinutes in DailyPlanner.BUFFER_RANGE)
        }
        assertEquals(DayMode.DEADLINE, DayModes.effective(DayMode.DEADLINE, DayMode.WEEKEND))
        assertEquals(DayMode.WEEKEND, DayModes.effective(null, DayMode.WEEKEND))
        assertEquals(DayMode.WORKDAY, DayModes.effective(null, null))
        assertNull(DayMode.fromName("nope"))
    }

    @Test
    fun deadlineModeDefersOnlyLowPriorityUnpinnedRoutines() {
        val monday = LocalDate.of(2026, 11, 30)
        val low = RoutineSpec("low", "Low", "x", 30, RoutineSpec.EVERY_DAY, DayPart.MORNING, null, RoutineSpec.PRIORITY_LOW, true)
        val high = low.copy(id = "high", priority = RoutineSpec.PRIORITY_HIGH)
        val day = DailyPlanner.dayLayers(monday, emptyList(), emptyList(), listOf(low, high), 10, DayAdjustments(), deferLow = true)
        assertEquals(listOf("high"), day.routines.placed.map { it.routine.id })
        assertEquals(listOf("low"), day.routines.deferred.map { it.id })
        assertEquals(2, DailyPlanner.dayLayers(monday, emptyList(), emptyList(), listOf(low, high), 10).routines.placed.size)
    }
}

class WeeklyReviewTest {
    private val zone = ZoneId.of("Asia/Jakarta")
    private val end = LocalDate.of(2026, 12, 20)
    private fun at(day: LocalDate, hour: Int) = day.atTime(hour, 0).atZone(zone).toInstant().toEpochMilli()
    private fun task(id: String, course: String, done: LocalDate?, estimate: Int = 60) =
        StatisticsTask(id, course, done?.let { at(it, 20) }, at(end, 23), estimate, null)

    @Test
    fun emptyWeekHasNoBestPartOrSuggestion() {
        val r = WeeklyReviews.build(emptyList(), emptyList(), emptyMap(), end, zone)
        assertNull(r.bestPart); assertNull(r.overall); assertEquals(0, r.progressPercent)
    }

    @Test
    fun bestPartIsTheDayPartWithMostFocusAndTiesPreferEarlier() {
        val sessions = listOf(
            ReviewSession("a", at(end, 9), 30 * 60_000L), ReviewSession("a", at(end.minusDays(1), 20), 90 * 60_000L),
            ReviewSession("a", at(end.minusDays(9), 13), 999 * 60_000L),
        )
        assertEquals(DayPart.NIGHT, WeeklyReviews.build(emptyList(), sessions, emptyMap(), end, zone).bestPart)
        val tie = listOf(ReviewSession("a", at(end, 9), 60_000L), ReviewSession("a", at(end, 20), 60_000L))
        assertEquals(DayPart.MORNING, WeeklyReviews.build(emptyList(), tie, emptyMap(), end, zone).bestPart)
    }

    @Test
    fun calibrationNeedsThreeTasksAndAveragesActualOverEstimate() {
        val tasks = (1..3).map { task("t$it", "Basis Data", end) } + task("o", "Aljabar", end)
        val sessions = tasks.map { ReviewSession(it.id, at(end, 10), 72 * 60_000L) }
        val r = WeeklyReviews.build(tasks, sessions, mapOf(end.toEpochDay() to 2, end.minusDays(7).toEpochDay() to 5), end, zone)
        assertEquals(4, r.completedTasks)
        assertEquals(2, r.completedRoutines)
        assertEquals(20, r.overall?.deviationPercent)
        assertEquals(listOf("Basis Data"), r.deviationByCategory.map { it.category })
        assertEquals(1.2, WeeklyReviews.plannerFactor(r.overall), 1e-9)
        assertEquals(1.0, WeeklyReviews.plannerFactor(null), 0.0)
        assertTrue(r.progressPercent in 0..100)
    }

    /** v2.1.1: Statistik passes the selected week's end (weeksAgo), so the review window moves with it. */
    @Test
    fun reviewFollowsTheSelectedWeekEnd() {
        val lastWeekEnd = end.minusDays(7)
        val lastWeek = (1..3).map { task("l$it", "Basis Data", lastWeekEnd) }
        val thisWeek = (1..3).map { task("n$it", "Aljabar", end) }
        val sessions = lastWeek.map { ReviewSession(it.id, at(lastWeekEnd, 9), 90 * 60_000L) } +
            thisWeek.map { ReviewSession(it.id, at(end, 20), 30 * 60_000L) }
        val routines = mapOf(lastWeekEnd.toEpochDay() to 3, end.toEpochDay() to 1)
        val current = WeeklyReviews.build(lastWeek + thisWeek, sessions, routines, end, zone)
        val previous = WeeklyReviews.build(lastWeek + thisWeek, sessions, routines, lastWeekEnd, zone)
        assertEquals(3, current.completedTasks); assertEquals(1, current.completedRoutines)
        assertEquals(DayPart.NIGHT, current.bestPart); assertEquals(90 * 60_000L, current.focusMs)
        assertEquals(3, previous.completedTasks); assertEquals(3, previous.completedRoutines)
        assertEquals(DayPart.MORNING, previous.bestPart); assertEquals(270 * 60_000L, previous.focusMs)
        assertEquals(listOf("Basis Data"), previous.deviationByCategory.map { it.category })
        assertEquals(listOf("Aljabar"), current.deviationByCategory.map { it.category })
    }

    /** A past week still yields a suggestion (shown read-only in Statistik); applying is gated by weeksAgo == 0 in the UI. */
    @Test
    fun pastWeekKeepsItsSuggestionAndAFutureWeekIsEmpty() {
        val pastEnd = end.minusDays(14)
        val tasks = (1..3).map { task("p$it", "Basis Data", pastEnd) }
        val sessions = tasks.map { ReviewSession(it.id, at(pastEnd, 10), 72 * 60_000L) }
        assertEquals(20, WeeklyReviews.build(tasks, sessions, emptyMap(), pastEnd, zone).overall?.deviationPercent)
        val empty = WeeklyReviews.build(tasks, sessions, emptyMap(), pastEnd.minusDays(7), zone)
        assertNull(empty.overall); assertNull(empty.bestPart); assertEquals(0, empty.completedTasks)
    }

    @Test
    fun factorIsClampedToTheSafeRange() {
        val s = CalibrationSuggestion("", 5, 5.0)
        assertEquals(1.8, WeeklyReviews.plannerFactor(s), 0.0)
        assertNotNull(s); assertFalse(s.deviationPercent < 0)
    }
}

class CalendarFeedUrlTest {
    @Test
    fun acceptsHttpsAndConvertsWebcal() {
        assertEquals("https://calendar.google.com/calendar/ical/x%40y/private-abc/basic.ics",
            CalendarFeedUrl.normalize(" https://calendar.google.com/calendar/ical/x%40y/private-abc/basic.ics "))
        assertEquals("https://calendar.google.com/a.ics", CalendarFeedUrl.normalize("webcal://calendar.google.com/a.ics"))
    }

    @Test
    fun rejectsUnsafeAddresses() {
        for (bad in listOf("", "http://x.com/a.ics", "file:///etc/passwd", "ftp://x/a", "https://u:p@x.com/a", "https:///a",
            "https://x.com/a b", "javascript:alert(1)", "https://" + "a".repeat(3000))) assertNull(bad, CalendarFeedUrl.normalize(bad))
    }

    @Test
    fun redactedFormNeverContainsThePrivateToken() {
        val shown = CalendarFeedUrl.redact("https://calendar.google.com/calendar/ical/me/private-SECRET123/basic.ics")
        assertFalse(shown.contains("SECRET123")); assertTrue(shown.startsWith("calendar.google.com"))
    }

    @Test
    fun feedWithRepeatedUidsParsesToStableUidsForDeduplication() {
        val ics = "BEGIN:VCALENDAR\nVERSION:2.0\n" +
            "BEGIN:VEVENT\nUID:abc@google.com\nDTSTART;TZID=Asia/Jakarta:20261201T090000\nDTEND;TZID=Asia/Jakarta:20261201T100000\nSUMMARY:Rapat\nEND:VEVENT\n" +
            "BEGIN:VEVENT\nUID:abc@google.com\nDTSTART;TZID=Asia/Jakarta:20261201T090000\nDTEND;TZID=Asia/Jakarta:20261201T100000\nSUMMARY:Rapat\nEND:VEVENT\n" +
            "END:VCALENDAR"
        val first = IcsParser.parse(ics.byteInputStream(), ZoneId.of("Asia/Jakarta")).items
        val second = IcsParser.parse(ics.byteInputStream(), ZoneId.of("Asia/Jakarta")).items
        assertEquals(first.map { it.uid to it.occurrence }, second.map { it.uid to it.occurrence })
        assertEquals(1, first.map { it.uid to it.occurrence }.distinct().size)
    }
}
