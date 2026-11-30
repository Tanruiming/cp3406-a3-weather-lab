package com.example.comtanruimingweatherlab

import java.io.IOException
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LiveForecastMappingTest {
    private val evening = LocalDateTime.of(2026, 11, 30, 22, 0)

    @Test
    fun usesThePrecedingHourAcrossMidnightAndSkipsThePartialHour() {
        val slots = nextForecastSlots(
            times = listOf(
                evening,
                evening.plusHours(1),
                evening.plusHours(2),
                evening.plusHours(3),
                evening.plusHours(4)
            ),
            probabilities = listOf(5, 15, 0, 70, 100),
            now = evening.plusMinutes(17)
        )

        assertEquals(
            listOf(
                ForecastSlot("Mon, 30 Nov 23:00–Tue, 1 Dec 00:00", 0, evening.plusHours(1)),
                ForecastSlot("Tue, 1 Dec 00:00–01:00", 70, evening.plusHours(2)),
                ForecastSlot("Tue, 1 Dec 01:00–02:00", 100, evening.plusHours(3))
            ),
            slots
        )
    }

    @Test
    fun includesAnIntervalThatStartsAtTheCurrentHourBoundary() {
        val slots = nextForecastSlots(
            times = listOf(evening.plusHours(1), evening.plusHours(2), evening.plusHours(3)),
            probabilities = listOf(20, 60, 30),
            now = evening
        )

        assertEquals(ForecastSlot("Mon, 30 Nov 22:00–23:00", 20, evening), slots.first())
        assertEquals(listOf(20, 60, 30), slots.map { it.rainChance })
    }

    @Test
    fun rejectsARequiredHourThatIsMissingEvenWhenAThirdValueIsAvailableLater() {
        assertThrows(IOException::class.java) {
            nextForecastSlots(
                times = listOf(evening.plusHours(1), evening.plusHours(3), evening.plusHours(4)),
                probabilities = listOf(20, 60, 30),
                now = evening
            )
        }
    }

    @Test
    fun rejectsMissingAndOutOfRangeProbabilitiesInRequiredHours() {
        val times = listOf(evening.plusHours(1), evening.plusHours(2), evening.plusHours(3))

        for (invalidProbability in listOf(null, -1, 101)) {
            assertThrows(IOException::class.java) {
                nextForecastSlots(times, listOf(20, invalidProbability, 30), evening)
            }
        }
    }

    @Test
    fun rejectsMismatchedHourAndProbabilityLists() {
        assertThrows(IOException::class.java) {
            nextForecastSlots(
                times = listOf(evening.plusHours(1), evening.plusHours(2), evening.plusHours(3)),
                probabilities = listOf(20, 60),
                now = evening
            )
        }
    }
}
