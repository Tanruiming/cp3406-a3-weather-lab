package com.example.comtanruimingweatherlab

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import java.util.UUID
import kotlinx.coroutines.CancellationException

@Composable
internal fun ForecastPracticeScreen(
    forecast: List<ForecastSlot>,
    isLiveForecast: Boolean,
    showExplanations: Boolean,
    onSaveRound: suspend (PracticeRound) -> Unit,
    onBack: () -> Unit
) {
    var roundId by rememberSaveable { mutableStateOf(UUID.randomUUID().toString()) }
    var questionIndex by rememberSaveable { mutableStateOf(0) }
    var selectedIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var firstAttemptCorrect by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var correctCount by rememberSaveable { mutableStateOf(0) }

    if (questionIndex == forecastQuestions.size) {
        PracticeResults(
            round = PracticeRound(roundId, correctCount, forecastQuestions.size),
            onSaveRound = onSaveRound,
            onRestart = {
                roundId = UUID.randomUUID().toString()
                questionIndex = 0
                selectedIndex = null
                firstAttemptCorrect = null
                correctCount = 0
            },
            onBack = onBack
        )
        return
    }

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
        if (isLiveForecast) {
            Text("Live forecast for Singapore (local time)")
            Text(
                buildAnnotatedString {
                    append("Weather data by ")
                    withLink(LinkAnnotation.Url("https://open-meteo.com/")) {
                        append("Open-Meteo")
                    }
                    append(" (")
                    withLink(LinkAnnotation.Url("https://creativecommons.org/licenses/by/4.0/")) {
                        append("CC BY 4.0")
                    }
                    append(")")
                }
            )
        } else {
            Text("Sample forecast for Singapore")
        }

        forecast.forEach { slot ->
            Text("${slot.time}: ${slot.rainChance}% chance of rain")
        }

        Text(
            text = question.prompt,
            style = MaterialTheme.typography.titleMedium
        )

        forecast.forEachIndexed { index, slot ->
            OutlinedButton(
                onClick = {
                    selectedIndex = index
                    if (firstAttemptCorrect == null) {
                        firstAttemptCorrect = question.isCorrect(forecast, index)
                    }
                },
                enabled = selectedIndex == null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(slot.time)
            }
        }

        val answer = selectedIndex
        if (answer != null) {
            Text(if (question.isCorrect(forecast, answer)) "Correct!" else "Not quite.")
            if (showExplanations) {
                val targetChance = question.targetRainChance(forecast)
                val matchingTimes = forecast
                    .filter { it.rainChance == targetChance }
                    .joinToString { it.time }
                Text("Time slots with ${question.explanation} ($targetChance%): $matchingTimes.")
            }

            TextButton(onClick = { selectedIndex = null }) {
                Text("Try Again")
            }

            TextButton(
                onClick = {
                    if (firstAttemptCorrect == true) {
                        correctCount += 1
                    }
                    selectedIndex = null
                    firstAttemptCorrect = null
                    questionIndex += 1
                }
            ) {
                Text(if (isLastQuestion) "View Results" else "Next Question")
            }
        }

        TextButton(onClick = onBack) {
            Text("Back to Home")
        }
    }
}

@Composable
private fun PracticeResults(
    round: PracticeRound,
    onSaveRound: suspend (PracticeRound) -> Unit,
    onRestart: () -> Unit,
    onBack: () -> Unit
) {
    var saveState by rememberSaveable(round.id) { mutableStateOf(RoundSaveState.Saving) }
    LaunchedEffect(round.id, saveState) {
        if (saveState == RoundSaveState.Saving) {
            try {
                onSaveRound(round)
                saveState = RoundSaveState.Saved
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.e("WeatherLab", "Could not save the completed practice round", error)
                saveState = RoundSaveState.Failed
            }
        }
    }
    BackHandler(enabled = saveState == RoundSaveState.Saving) {}

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Practice Results", style = MaterialTheme.typography.headlineMedium)
        if (saveState == RoundSaveState.Saving) {
            Text("Saving your results…")
            return@Column
        }

        Text("${round.correctCount} of ${round.questionCount} correct on the first try")

        if (saveState == RoundSaveState.Failed) {
            Text("Could not save this score.", color = MaterialTheme.colorScheme.error)
            TextButton(onClick = { saveState = RoundSaveState.Saving }) {
                Text("Retry Save")
            }
        }

        Button(onClick = onRestart) {
            Text("Start Over")
        }

        TextButton(onClick = onBack) {
            Text("Back to Home")
        }
    }
}

private enum class RoundSaveState {
    Saving,
    Saved,
    Failed
}
