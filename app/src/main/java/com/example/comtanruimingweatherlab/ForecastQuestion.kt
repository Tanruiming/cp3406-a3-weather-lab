package com.example.comtanruimingweatherlab

internal data class ForecastSlot(
    val time: String,
    val rainChance: Int
)

internal val sampleForecast = listOf(
    ForecastSlot("9–10 am", 20),
    ForecastSlot("10–11 am", 70),
    ForecastSlot("11 am–12 pm", 40)
)

internal fun isCorrectAnswer(forecast: List<ForecastSlot>, choice: Int): Boolean {
    return forecastQuestions.first().isCorrect(forecast, choice)
}

internal data class ForecastQuestion(
    val prompt: String,
    val explanation: String,
    val targetRainChance: (List<ForecastSlot>) -> Int
) {
    fun isCorrect(forecast: List<ForecastSlot>, choice: Int): Boolean {
        val selected = forecast.getOrNull(choice) ?: return false
        return selected.rainChance == targetRainChance(forecast)
    }
}

internal val forecastQuestions = listOf(
    ForecastQuestion(
        prompt = "When is it most likely to rain?",
        explanation = "the highest chance of rain",
        targetRainChance = { forecast -> forecast.maxOf { it.rainChance } }
    ),
    ForecastQuestion(
        prompt = "When is it least likely to rain?",
        explanation = "the lowest chance of rain",
        targetRainChance = { forecast -> forecast.minOf { it.rainChance } }
    )
)
