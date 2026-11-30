package com.example.comtanruimingweatherlab

import java.io.IOException
import java.net.URL
import java.time.Clock
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit
import java.util.Locale
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

private const val forecastUrl =
    "https://api.open-meteo.com/v1/forecast?latitude=1.3521&longitude=103.8198" +
        "&hourly=precipitation_probability&timezone=Asia%2FSingapore&forecast_days=2"

private val singaporeTimezone = ZoneId.of("Asia/Singapore")
private val slotStartFormat = DateTimeFormatter.ofPattern("EEE, d MMM HH:mm", Locale.ENGLISH)
private val slotEndFormat = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)

internal class LiveForecastRepository(private val clock: Clock = Clock.systemUTC()) {
    suspend fun fetchForecast(): List<ForecastSlot> = withContext(Dispatchers.IO) {
        val connection = URL(forecastUrl).openConnection() as HttpsURLConnection
        try {
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 7_000
            connection.readTimeout = 7_000
            connection.setRequestProperty("Accept", "application/json")

            val status = connection.responseCode
            if (status !in 200..299) {
                throw IOException("Weather service returned HTTP $status.")
            }

            val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val now = LocalDateTime.ofInstant(clock.instant(), singaporeTimezone)
            readHourlyForecast(body, now)
        } finally {
            connection.disconnect()
        }
    }
}

private fun readHourlyForecast(body: String, now: LocalDateTime): List<ForecastSlot> {
    try {
        val hourly = JSONObject(body).getJSONObject("hourly")
        val timestamps = hourly.getJSONArray("time")
        val probabilities = hourly.getJSONArray("precipitation_probability")

        val times = List(timestamps.length()) { index ->
            LocalDateTime.parse(timestamps.getString(index))
        }
        val rainChances = List(probabilities.length()) { index ->
            when (val value = probabilities.get(index)) {
                JSONObject.NULL -> null
                is Number -> {
                    val chance = value.toDouble()
                    if (chance !in 0.0..100.0 || chance != chance.toInt().toDouble()) {
                        throw IOException("Weather service returned an invalid probability.")
                    }
                    chance.toInt()
                }
                else -> throw IOException("Weather service returned a nonnumeric probability.")
            }
        }

        return nextForecastSlots(times, rainChances, now)
    } catch (error: JSONException) {
        throw IOException("Weather service did not return a valid hourly forecast.", error)
    } catch (error: DateTimeParseException) {
        throw IOException("Weather service returned an invalid forecast time.", error)
    }
}

internal fun nextForecastSlots(
    times: List<LocalDateTime>,
    probabilities: List<Int?>,
    now: LocalDateTime
): List<ForecastSlot> {
    if (times.size != probabilities.size || times.toSet().size != times.size) {
        throw IOException("Weather service returned mismatched or duplicate hourly times.")
    }

    val probabilitiesByEnd = times.zip(probabilities).toMap()
    val hour = now.truncatedTo(ChronoUnit.HOURS)
    val firstStart = if (now == hour) hour else hour.plusHours(1)

    return List(3) { index ->
        val start = firstStart.plusHours(index.toLong())
        // Open-Meteo timestamps precipitation probability at the end of the represented hour.
        val end = start.plusHours(1)
        val probability = probabilitiesByEnd[end]
        if (probability == null || probability !in 0..100) {
            throw IOException("Weather service did not provide the next three hourly probabilities.")
        }

        val endFormat = if (start.toLocalDate() == end.toLocalDate()) slotEndFormat else slotStartFormat
        ForecastSlot(
            time = "${start.format(slotStartFormat)}–${end.format(endFormat)}",
            rainChance = probability
        )
    }
}
