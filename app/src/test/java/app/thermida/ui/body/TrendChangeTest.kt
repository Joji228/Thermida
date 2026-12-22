package app.thermida.ui.body

import app.thermida.domain.TrendPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class TrendChangeTest {
    private val today = LocalDate.parse("2026-12-22")
    private fun point(daysAgo: Long, kg: Double) = TrendPoint(today.minusDays(daysAgo), kg, kg)

    @Test
    fun comparesTheTrendNowWithTheStartOfTheWindow() {
        val trend = listOf(point(40, 86.0), point(8, 85.0), point(1, 84.4))
        assertEquals(-0.6, trendChange(trend, today, 7)!!, 1e-9)
        assertEquals(-1.6, trendChange(trend, today, 30)!!, 1e-9)
    }

    @Test
    fun noWeighInsInTheWindowIsUnknownNotZero() {
        assertNull(trendChange(listOf(point(53, 84.3), point(52, 84.6)), today, 7))
        assertNull(trendChange(listOf(point(20, 84.3), point(12, 84.6)), today, 7))
        assertNull(trendChange(emptyList(), today, 7))
    }

    @Test
    fun aHistoryShorterThanTheWindowIsUnknown() {
        assertNull(trendChange(listOf(point(5, 85.0), point(1, 84.6)), today, 7))
    }
}
