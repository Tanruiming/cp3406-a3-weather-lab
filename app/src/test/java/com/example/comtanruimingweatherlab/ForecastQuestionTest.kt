package com.example.comtanruimingweatherlab

import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ForecastQuestionTest {
    @Test
    fun highestChanceIsCorrectAndTiesAreAccepted() {
        val forecast = sampleForecast.mapIndexed { index, slot ->
            if (index == 2) slot.copy(rainChance = 40) else slot
        }
        val choices = ForecastQuestion.ReadForecast.choices(forecast)
        assertEquals(listOf(false, true, true), choices.map { it.isCorrect })
    }

    @Test
    fun oneHourChoosesEarliestIncludingExactlyThirtyPercent() {
        val forecast = withChances(30, 10, 20)
        val choices = ForecastQuestion.PlanOneHour.choices(forecast)
        assertEquals(listOf(0), choices.single { it.isCorrect }.hours)
        assertTrue(choices[1].explanation.contains("starts earlier"))
    }

    @Test
    fun twoHoursChecksBothAndChoosesEarliestPair() {
        val choices = ForecastQuestion.PlanTwoHours.choices(withChances(30, 20, 15))
        assertEquals(listOf(0, 1), choices.single { it.isCorrect }.hours)
        assertFalse(choices[1].isCorrect)
        assertEquals("9:00–11:00", choices[0].label)
    }

    @Test
    fun separateSuitableHoursCannotFormAContinuousWindow() {
        val choices = ForecastQuestion.PlanTwoHours.choices(sampleForecast)
        assertEquals("Move Indoors", choices.single { it.isCorrect }.label)
        assertTrue(choices.first().explanation.contains("10:00–11:00 is at 40%"))
    }

    @Test
    fun selectsLaterPairWhenFirstHourExceedsLimit() {
        val choices = ForecastQuestion.PlanTwoHours.choices(withChances(75, 25, 30))
        assertEquals(listOf(1, 2), choices.single { it.isCorrect }.hours)
    }

    @Test
    fun oneHourMovesIndoorsWhenAllHoursExceedLimit() {
        val choices = ForecastQuestion.PlanOneHour.choices(withChances(31, 80, 90))
        assertEquals("Move Indoors", choices.single { it.isCorrect }.label)
    }

    @Test
    fun overnightWindowIncludesBothDates() {
        val firstHour = LocalDateTime.of(2026, 11, 30, 23, 0)
        val forecast = List(3) { index ->
            val start = firstHour.plusHours(index.toLong())
            ForecastSlot(formatForecastRange(start, start.plusHours(1)), 15, start)
        }
        val choice = ForecastQuestion.PlanTwoHours.choices(forecast).single { it.isCorrect }
        assertEquals("Mon, 30 Nov 23:00–Tue, 1 Dec 01:00", choice.label)
    }

    private fun withChances(vararg chances: Int): List<ForecastSlot> =
        sampleForecast.mapIndexed { index, slot -> slot.copy(rainChance = chances[index]) }
}
