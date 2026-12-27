package com.falakpatel.stridelocal

import com.falakpatel.stridelocal.sensor.CadenceEstimator
import com.falakpatel.stridelocal.sensor.DayClock
import com.falakpatel.stridelocal.sensor.StepDelta
import com.falakpatel.stridelocal.sensor.splitAcrossMidnight
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId

class StepDeltaTest {
    @Test fun firstReadingIsBaselineOnly() = assertEquals(0L, StepDelta.compute(null, -1, 52_000, 7))
    @Test fun normalDelta() = assertEquals(120L, StepDelta.compute(1_000, 7, 1_120, 7))
    @Test fun noChange() = assertEquals(0L, StepDelta.compute(1_000, 7, 1_000, 7))
    @Test fun rebootCounterSmaller() = assertEquals(300L, StepDelta.compute(9_000, 7, 300, 8))
    @Test fun rebootDetectedByBootCountEvenWhenCounterIsLarger() =
        assertEquals(12_000L, StepDelta.compute(9_000, 7, 12_000, 8))
    @Test fun resetWithoutBootCount() = assertEquals(50L, StepDelta.compute(9_000, -1, 50, -1))
    @Test fun implausibleJumpIgnored() = assertEquals(0L, StepDelta.compute(0, 7, 5_000_000, 7))

    @Test fun lateReadingIsNotARestart() {
        // The app screen saved 50,120 at time 2,000; the service then hands over 50,100 from time 1,500.
        assertEquals(true, StepDelta.isLate(50_120, 7, 2_000, 50_100, 7, 1_500))
        // A newer reading, a restart of the phone and a counter that went back to 0 are not late ones.
        assertEquals(false, StepDelta.isLate(50_120, 7, 2_000, 50_150, 7, 2_500))
        assertEquals(false, StepDelta.isLate(50_120, 7, 2_000, 50_100, 8, 1_500))
        assertEquals(false, StepDelta.isLate(50_120, 7, 2_000, 12, 7, 1_500))
        assertEquals(false, StepDelta.isLate(900, 7, 2_000, 12, 7, 1_500))
        assertEquals(false, StepDelta.isLate(50_120, 7, 2_000, 50_100, 7, 2_500))
        assertEquals(false, StepDelta.isLate(null, -1, 0, 50_100, 7, 1_500))
    }

    @Test fun cadenceFromSteadyWalking() {
        val c = CadenceEstimator()
        var t = 0L
        repeat(30) { t += 500; c.add(1, t) } // 1 step per 500 ms = 120 spm
        assertEquals(120.0, c.stepsPerMinute, 1.0)
    }

    @Test fun cadenceFallsBackAfterLongGap() {
        val c = CadenceEstimator(defaultSpm = 100.0)
        c.add(1, 0); c.add(500, 600_000)
        assertEquals(100.0, c.stepsPerMinute, 0.01)
    }

    @Test fun epochDayUsesLocalZone() {
        val zone = ZoneId.of("Asia/Kolkata")
        // 2026-10-03T18:31:00Z is 00:01 on 4 Oct in India
        val ms = java.time.Instant.parse("2026-10-03T18:31:00Z").toEpochMilli()
        assertEquals(java.time.LocalDate.of(2026, 10, 4).toEpochDay(), DayClock.epochDay(ms, zone))
    }

    @Test fun splitsStepsAcrossMidnight() {
        val zone = ZoneId.of("Asia/Kolkata")
        val last = java.time.Instant.parse("2026-10-04T18:20:00Z").toEpochMilli() // 23:50 IST
        val now = java.time.Instant.parse("2026-10-04T18:40:00Z").toEpochMilli()  // 00:10 IST
        val d = java.time.LocalDate.of(2026, 10, 5).toEpochDay()
        assertEquals(listOf(d - 1 to 300L, d to 300L), splitAcrossMidnight(600, last, now, zone))
        // gap over 2 hours: all on today
        assertEquals(listOf(d to 600L), splitAcrossMidnight(600, last - 3 * 3_600_000L, now, zone))
    }

    @Test fun nextMidnightIsLocal() {
        val zone = ZoneId.of("Asia/Kolkata")
        val midnight = java.time.Instant.parse("2026-10-04T18:30:00Z").toEpochMilli() // 00:00 IST, 5 Oct
        assertEquals(midnight, DayClock.nextMidnight(midnight - 60_000, zone)) // from 23:59
        assertEquals(midnight + 86_400_000L, DayClock.nextMidnight(midnight, zone)) // at midnight: the next one
    }

    @Test fun nextMidnightOnShortDay() {
        // Clocks go forward on 29 March 2026 in London, so that day is 23 hours long.
        val zone = ZoneId.of("Europe/London")
        val start = java.time.Instant.parse("2026-03-29T00:00:00Z").toEpochMilli() // 00:00 GMT
        assertEquals(start + 23 * 3_600_000L, DayClock.nextMidnight(start + 3_600_000L, zone))
    }
}
