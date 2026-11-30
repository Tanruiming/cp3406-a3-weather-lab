package com.example.comtanruimingweatherlab

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ForecastQuestionTest {
    @Test
    fun lowestChanceIsCorrectForSecondQuestion() {
        val question = forecastQuestions[1]

        assertTrue(question.isCorrect(sampleForecast, 0))
        assertFalse(question.isCorrect(sampleForecast, 1))
        assertFalse(question.isCorrect(sampleForecast, 2))
    }

    @Test
    fun highestChanceIsCorrect() {
        assertFalse(isCorrectAnswer(sampleForecast, 0))
        assertTrue(isCorrectAnswer(sampleForecast, 1))
        assertFalse(isCorrectAnswer(sampleForecast, 2))
    }

    @Test
    fun correctAnswerFollowsForecastData() {
        val forecast = listOf(
            ForecastSlot("9–10 am", 80),
            ForecastSlot("10–11 am", 25)
        )

        assertTrue(isCorrectAnswer(forecast, 0))
        assertFalse(isCorrectAnswer(forecast, 1))
    }

    @Test
    fun invalidChoiceIsIncorrect() {
        assertFalse(isCorrectAnswer(sampleForecast, -1))
        assertFalse(isCorrectAnswer(emptyList(), 0))
    }
}
