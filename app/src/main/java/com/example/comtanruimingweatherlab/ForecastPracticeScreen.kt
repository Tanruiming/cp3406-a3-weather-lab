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
    var questionIndex by rememberSaveable { mutableStateOf(0) }
    var selectedIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    val question = forecastQuestions[questionIndex]
    val isLastQuestion = questionIndex == forecastQuestions.lastIndex

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Rain Forecast Practice", style = MaterialTheme.typography.headlineMedium)
        Text("Question ${questionIndex + 1} of ${forecastQuestions.size}")
        Text("Sample forecast for Singapore")

        sampleForecast.forEach { slot ->
            Text("${slot.time}: ${slot.rainChance}% chance of rain")
        }

        Text(
            text = question.prompt,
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
            val targetChance = question.targetRainChance(sampleForecast)
            val matchingTimes = sampleForecast
                .filter { it.rainChance == targetChance }
                .joinToString { it.time }

            Text(if (question.isCorrect(sampleForecast, answer)) "Correct!" else "Not quite.")
            Text("Time slots with ${question.explanation} ($targetChance%): $matchingTimes.")

            TextButton(onClick = { selectedIndex = null }) {
                Text("Try Again")
            }

            TextButton(
                onClick = {
                    selectedIndex = null
                    questionIndex = if (isLastQuestion) 0 else questionIndex + 1
                }
            ) {
                Text(if (isLastQuestion) "Start Over" else "Next Question")
            }
        }

        TextButton(onClick = onBack) {
            Text("Back to Home")
        }
    }
}
