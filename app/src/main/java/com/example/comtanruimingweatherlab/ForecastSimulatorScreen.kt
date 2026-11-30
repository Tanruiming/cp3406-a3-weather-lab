package com.example.comtanruimingweatherlab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val initialRainChances = sampleForecast.map { it.rainChance }.toIntArray()

@Composable
internal fun ForecastSimulatorScreen(onBack: () -> Unit) {
    var chances by rememberSaveable { mutableStateOf(initialRainChances.copyOf()) }
    var durationHours by rememberSaveable { mutableIntStateOf(2) }
    var predictionIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var checked by rememberSaveable { mutableStateOf(false) }

    val forecast = remember(chances) {
        sampleForecast.mapIndexed { index, slot -> slot.copy(rainChance = chances[index]) }
    }
    val question = if (durationHours == 1) ForecastQuestion.PlanOneHour else ForecastQuestion.PlanTwoHours
    val plans = remember(question, forecast) { question.choices(forecast) }
    val bestPlan = plans.single { it.isCorrect }
    val prediction = predictionIndex?.let { plans.getOrNull(it) }

    Box(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(onClick = onBack) { Text("Back to Home") }
            Text(
                "Forecast Simulator",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() }
            )
            Text("Can changing just one hour make a two-hour plan possible?")

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Activity duration", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (hours in 1..2) {
                        FilterChip(
                            selected = durationHours == hours,
                            onClick = {
                                if (durationHours != hours) {
                                    durationHours = hours
                                    predictionIndex = null
                                    checked = false
                                }
                            },
                            label = { Text(if (hours == 1) "1 hour" else "2 hours") }
                        )
                    }
                }
            }

            ForecastCard(
                forecast = forecast,
                source = "Practice data · adjust the hourly chances",
                selectedHours = if (checked) bestPlan.hours else emptyList(),
                onRainChanceChange = { hour, chance ->
                    if (chances[hour] != chance) {
                        chances = chances.copyOf().apply { this[hour] = chance }
                        predictionIndex = null
                        checked = false
                    }
                }
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text("Predict the best plan", style = MaterialTheme.typography.titleMedium)
                    Text(question.prompt)
                    Column(
                        modifier = Modifier.selectableGroup(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        plans.forEachIndexed { index, plan ->
                            ForecastOptionRow(
                                label = plan.label,
                                selected = predictionIndex == index,
                                onSelect = {
                                    if (predictionIndex != index) {
                                        predictionIndex = index
                                        checked = false
                                    }
                                }
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { checked = true },
                enabled = prediction != null && !checked,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Text("Check Plan")
            }

            if (checked && prediction != null) {
                PlanFeedback(prediction, bestPlan)
            }

            TextButton(onClick = {
                chances = initialRainChances.copyOf()
                durationHours = 2
                predictionIndex = null
                checked = false
            }) {
                Text("Reset Forecast")
            }
        }
    }
}

@Composable
private fun PlanFeedback(prediction: ForecastChoice, bestPlan: ForecastChoice) {
    val colors = MaterialTheme.colorScheme
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(requester) {
        withFrameNanos { }
        requester.bringIntoView()
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requester)
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = RoundedCornerShape(14.dp),
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(if (prediction.isCorrect) "That plan works." else "Check your prediction.")
            Text("Best plan: ${bestPlan.label}", fontWeight = FontWeight.Bold)
            if (!prediction.isCorrect) Text(prediction.explanation)
            Text(bestPlan.explanation)
        }
    }
}
