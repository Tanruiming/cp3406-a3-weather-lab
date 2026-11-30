package com.example.comtanruimingweatherlab

import android.os.Bundle
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import java.time.LocalDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal sealed interface LiveForecastState {
    data object Loading : LiveForecastState
    data class Ready(val slots: List<ForecastSlot>) : LiveForecastState
    data object Unavailable : LiveForecastState
}

internal class LiveForecastViewModel(
    private val repository: LiveForecastRepository,
    private val savedState: SavedStateHandle
) : ViewModel() {
    private val mutableState = MutableStateFlow<LiveForecastState>(
        savedForecast()?.let { LiveForecastState.Ready(it) } ?: LiveForecastState.Loading
    )
    val state = mutableState.asStateFlow()

    init {
        if (mutableState.value == LiveForecastState.Loading) fetchForecast()
    }

    fun retry() {
        if (mutableState.value == LiveForecastState.Unavailable) fetchForecast()
    }

    private fun fetchForecast() {
        mutableState.value = LiveForecastState.Loading
        viewModelScope.launch {
            try {
                val slots = repository.fetchForecast()
                savedState["forecast"] = Bundle().apply {
                    putStringArrayList("times", ArrayList(slots.map { it.time }))
                    putIntArray("chances", slots.map { it.rainChance }.toIntArray())
                    putStringArrayList("starts", ArrayList(slots.map { requireNotNull(it.startsAt).toString() }))
                }
                mutableState.value = LiveForecastState.Ready(slots)
            } catch (error: IOException) {
                Log.w("WeatherLab", "Could not load the live forecast", error)
                mutableState.value = LiveForecastState.Unavailable
            }
        }
    }

    private fun savedForecast(): List<ForecastSlot>? {
        val snapshot = savedState.get<Bundle>("forecast") ?: return null
        val times = snapshot.getStringArrayList("times") ?: return null
        val chances = snapshot.getIntArray("chances") ?: return null
        val starts = snapshot.getStringArrayList("starts") ?: return null
        if (times.isEmpty() || times.size != chances.size || times.size != starts.size) return null
        return times.mapIndexed { index, time ->
            ForecastSlot(time, chances[index], LocalDateTime.parse(starts[index]))
        }
    }
}
