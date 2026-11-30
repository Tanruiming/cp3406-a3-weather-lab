package com.example.comtanruimingweatherlab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun ForecastPracticeScreen(onBack: () -> Unit) {
    var selectedIndex by rememberSaveable { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Rain Forecast Practice", style = MaterialTheme.typography.headlineMedium)
        Text("Sample forecast for Singapore")

        sampleForecast.forEach { slot ->
            Text("${slot.time}: ${slot.rainChance}% chance of rain")
        }

        Text(
            text = "When is it most likely to rain?",
            style = MaterialTheme.typography.titleMedium
        )

        sampleForecast.forEachIndexed { index, slot ->
            OutlinedButton(
                onClick = { selectedIndex = index },
                enabled = selectedIndex == null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(slot.time)
            }
        }

        val answer = selectedIndex
        if (answer != null) {
            val bestSlot = sampleForecast.maxBy { it.rainChance }

            Text(if (isCorrectAnswer(sampleForecast, answer)) "Correct!" else "Not quite.")
            Text("${bestSlot.time} has the highest chance of rain at ${bestSlot.rainChance}%.")

            TextButton(onClick = { selectedIndex = null }) {
                Text("Try Again")
            }
        }

        TextButton(onClick = onBack) {
            Text("Back to Home")
        }
    }
}
