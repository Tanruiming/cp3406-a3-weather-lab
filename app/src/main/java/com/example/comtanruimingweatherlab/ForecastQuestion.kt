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
    val selected = forecast.getOrNull(choice) ?: return false
    return selected.rainChance == forecast.maxOf { it.rainChance }
}
