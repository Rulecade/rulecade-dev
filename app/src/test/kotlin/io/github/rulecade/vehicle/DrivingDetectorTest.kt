package io.github.rulecade.vehicle

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DrivingDetectorTest {

    // Feeds one reading per second starting at [from] seconds; returns the state after each.
    private fun DrivingDetector.feed(vararg kmh: Float, from: Long = 0) =
        kmh.mapIndexed { i, v -> onSpeed(v, (from + i) * 1_000L) }

    @Test
    fun parkedJitterNeverLocks() {
        val detector = DrivingDetector()
        assertEquals(List(6) { false }, detector.feed(0f, 2f, 4f, 9.9f, 3f, 0f))
    }

    @Test
    fun locksOnTheFirstFastReading() {
        val detector = DrivingDetector()
        assertEquals(listOf(false, true), detector.feed(5f, 10f))
    }

    @Test
    fun unlocksAfterThreeSecondsNearlyStill() {
        val detector = DrivingDetector()
        detector.feed(40f)
        assertEquals(listOf(true, true, true, false), detector.feed(0f, 1f, 2f, 0f, from = 1))
    }

    @Test
    fun aSlowdownThatPicksUpAgainStaysLocked() {
        val detector = DrivingDetector()
        detector.feed(40f)
        assertEquals(
            listOf(true, true, true, true, true, true),
            detector.feed(0f, 0f, 5f, 0f, 0f, 20f, from = 1)
        )
    }

    @Test
    fun noReadingsKeepTheLock() {
        val detector = DrivingDetector()
        detector.feed(40f)
        assertTrue(detector.onSpeed(0f, 60_000L))
        assertTrue(detector.onSpeed(0f, 62_000L))
        assertFalse(detector.onSpeed(0f, 63_000L))
    }
}
