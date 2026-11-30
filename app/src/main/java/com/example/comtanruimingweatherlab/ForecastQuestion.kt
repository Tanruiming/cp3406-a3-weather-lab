package com.example.comtanruimingweatherlab

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

internal data class ForecastSlot(
    val time: String,
    val rainChance: Int,
    val startsAt: LocalDateTime? = null
)

internal val sampleForecast = listOf(
    ForecastSlot("9:00–10:00", 20),
    ForecastSlot("10:00–11:00", 40),
    ForecastSlot("11:00–12:00", 15)
)

internal data class ForecastChoice(
    val label: String,
    val hours: List<Int>,
    val isCorrect: Boolean,
    val explanation: String,
)

internal enum class ForecastQuestion(
    val title: String,
    val prompt: String,
    private val durationHours: Int?
) {
    ReadForecast(
        "Read the forecast",
        "Which hour is most likely to have rain?",
        null
    ),
    PlanOneHour(
        "Plan one hour",
        "Choose the first hour with a rain chance of 30% or less. Move indoors if none qualify.",
        1
    ),
    PlanTwoHours(
        "Plan two hours",
        "Choose the earliest pair of consecutive hours at 30% or less each. Move indoors if no pair qualifies.",
        2
    );

    fun choices(forecast: List<ForecastSlot>): List<ForecastChoice> =
        durationHours?.let { planningChoices(forecast, it) } ?: readingChoices(forecast)
}

private fun readingChoices(forecast: List<ForecastSlot>): List<ForecastChoice> {
    val highest = forecast.maxOfOrNull { it.rainChance } ?: return emptyList()
    val highestTimes = forecast.filter { it.rainChance == highest }.joinToString { it.time }
    return forecast.mapIndexed { index, slot ->
        ForecastChoice(
            label = slot.time,
            hours = listOf(index),
            isCorrect = slot.rainChance == highest,
            explanation = "The highest chance is $highest% at $highestTimes. This hour is ${slot.rainChance}%."
        )
    }
}

private const val outdoorLimit = 30

private fun planningChoices(forecast: List<ForecastSlot>, durationHours: Int): List<ForecastChoice> {
    val windows = forecast.indices.toList().windowed(durationHours)
    val earliest = windows.firstOrNull { hours -> hours.all { forecast[it].rainChance <= outdoorLimit } }
    val earliestLabel = earliest?.let { formatWindow(forecast, it) }
    val options = windows.map { hours ->
        val label = formatWindow(forecast, hours)
        val overLimit = hours.map { forecast[it] }.filter { it.rainChance > outdoorLimit }
        val explanation = when {
            overLimit.isNotEmpty() -> overLimit.joinToString(" ") {
                "${it.time} is at ${it.rainChance}%, above the 30% limit."
            }
            hours == earliest -> "$label meets the 30% limit and starts earliest."
            else -> "$label meets the limit, but $earliestLabel starts earlier."
        }
        ForecastChoice(label, hours, hours == earliest, explanation)
    }
    return options + ForecastChoice(
        label = "Move Indoors",
        hours = emptyList(),
        isCorrect = earliest == null,
        explanation = if (earliestLabel == null) {
            "Every available time window includes an hour above 30%."
        } else {
            "$earliestLabel meets the 30% limit, so an outdoor slot is available."
        }
    )
}

private fun formatWindow(forecast: List<ForecastSlot>, hours: List<Int>): String {
    val first = forecast[hours.first()]
    val last = forecast[hours.last()]
    if (hours.size == 1) return first.time
    val start = first.startsAt
    val end = last.startsAt?.plusHours(1)
    return if (start != null && end != null) {
        formatForecastRange(start, end)
    } else {
        "${first.time.substringBefore('–')}–${last.time.substringAfter('–')}"
    }
}

private val forecastDayAndTime = DateTimeFormatter.ofPattern("EEE, d MMM HH:mm", Locale.ENGLISH)
private val forecastTime = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)

internal fun formatForecastRange(start: LocalDateTime, end: LocalDateTime): String {
    val endFormat = if (start.toLocalDate() == end.toLocalDate()) forecastTime else forecastDayAndTime
    return "${start.format(forecastDayAndTime)}–${end.format(endFormat)}"
}
