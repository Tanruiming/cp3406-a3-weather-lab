package com.example.comtanruimingweatherlab

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import java.util.UUID
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException

@Composable
internal fun ForecastPracticeScreen(
    forecast: List<ForecastSlot>,
    isLiveForecast: Boolean,
    showExplanations: Boolean,
    onSaveRound: suspend (PracticeRound) -> Unit,
    onBack: () -> Unit
) {
    key("weather-planning") {
        WeatherPlanningRound(forecast, isLiveForecast, showExplanations, onSaveRound, onBack)
    }
}

@Composable
private fun WeatherPlanningRound(
    forecast: List<ForecastSlot>,
    isLiveForecast: Boolean,
    showExplanations: Boolean,
    onSaveRound: suspend (PracticeRound) -> Unit,
    onBack: () -> Unit
) {
    var roundId by rememberSaveable { mutableStateOf(UUID.randomUUID().toString()) }
    var questionIndex by rememberSaveable { mutableStateOf(0) }
    var selectedIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var checked by rememberSaveable { mutableStateOf(false) }
    var firstAttemptCorrect by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var correctCount by rememberSaveable { mutableStateOf(0) }
    val questions = ForecastQuestion.entries

    if (questionIndex == questions.size) {
        PracticeResults(
            round = PracticeRound(roundId, correctCount, questions.size),
            onSaveRound = onSaveRound,
            onRestart = {
                roundId = UUID.randomUUID().toString()
                questionIndex = 0
                selectedIndex = null
                checked = false
                firstAttemptCorrect = null
                correctCount = 0
            },
            onBack = onBack
        )
        return
    }

    val question = questions[questionIndex]
    val choices = remember(question, forecast) { question.choices(forecast) }
    val selection = selectedIndex?.let { choices.getOrNull(it) }
    val scroll = rememberScrollState()
    LaunchedEffect(questionIndex) { scroll.scrollTo(0) }

    Box(
        modifier = Modifier.fillMaxWidth().verticalScroll(scroll).padding(20.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(onClick = onBack) { Text("Back to Home") }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Step ${questionIndex + 1} of ${questions.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    question.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics { heading() }
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                questions.indices.forEach { index ->
                    Box(
                        Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(3.dp)).background(
                            if (index <= questionIndex) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                }
            }

            ForecastCard(
                forecast = forecast,
                source = if (isLiveForecast) "Live forecast for Singapore (local time)" else "Sample forecast for Singapore",
                selectedHours = selection?.hours.orEmpty(),
                showAttribution = isLiveForecast
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(question.prompt, style = MaterialTheme.typography.titleMedium)
                    Column(
                        modifier = Modifier.selectableGroup(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        choices.forEachIndexed { index, choice ->
                            ForecastOptionRow(
                                label = choice.label,
                                selected = selectedIndex == index,
                                enabled = !checked,
                                onSelect = { selectedIndex = index }
                            )
                        }
                    }
                }
            }

            if (checked && selection != null) {
                AnswerFeedback(selection, showExplanations)
                Button(
                    onClick = {
                        if (firstAttemptCorrect == true) correctCount += 1
                        selectedIndex = null
                        firstAttemptCorrect = null
                        checked = false
                        questionIndex += 1
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(if (questionIndex == questions.lastIndex) "View Results" else "Next Step")
                }
                OutlinedButton(
                    onClick = {
                        selectedIndex = null
                        checked = false
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text("Try Again")
                }
            } else {
                Button(
                    onClick = {
                        if (selection != null) {
                            if (firstAttemptCorrect == null) firstAttemptCorrect = selection.isCorrect
                            checked = true
                        }
                    },
                    enabled = selection != null,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text("Check Answer")
                }
            }
        }
    }
}

@Composable
internal fun ForecastCard(
    forecast: List<ForecastSlot>,
    source: String,
    selectedHours: List<Int>,
    showAttribution: Boolean = false,
    onRainChanceChange: ((Int, Int) -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    Card(
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text("Singapore forecast", style = MaterialTheme.typography.titleMedium)
            Text(
                source,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
            forecast.forEachIndexed { index, slot ->
                val highlighted = index in selectedHours
                val shape = RoundedCornerShape(8.dp)
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .testTag("forecast-hour-$index")
                        .semantics { selected = highlighted }
                        .background(if (highlighted) colors.primaryContainer else colors.surface, shape)
                        .padding(horizontal = 7.dp, vertical = 5.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(slot.time, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        Text("${slot.rainChance}%", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    }
                    if (onRainChanceChange == null) {
                        Box(Modifier.fillMaxWidth().height(6.dp).clip(shape).background(colors.surfaceVariant)) {
                            Box(Modifier.fillMaxWidth(slot.rainChance / 100f).height(6.dp).clip(shape).background(colors.primary))
                        }
                    } else {
                        Slider(
                            value = slot.rainChance.toFloat(),
                            onValueChange = { onRainChanceChange(index, it.roundToInt()) },
                            valueRange = 0f..100f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("forecast-rain-probability-$index")
                                .semantics { contentDescription = "Rain probability for ${slot.time}" }
                        )
                    }
                }
            }
            if (showAttribution) {
                val links = TextLinkStyles(
                    style = SpanStyle(color = colors.primary, textDecoration = TextDecoration.Underline)
                )
                Text(
                    buildAnnotatedString {
                        append("Weather data by ")
                        withLink(LinkAnnotation.Url("https://open-meteo.com/", styles = links)) { append("Open-Meteo") }
                        append(" (")
                        withLink(LinkAnnotation.Url("https://creativecommons.org/licenses/by/4.0/", styles = links)) {
                            append("CC BY 4.0")
                        }
                        append(")")
                    },
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
internal fun ForecastOptionRow(label: String, selected: Boolean, enabled: Boolean = true, onSelect: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) colors.primaryContainer else colors.surface,
        border = BorderStroke(1.dp, if (selected) colors.primary else colors.outlineVariant)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(
                selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onSelect
            ).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(label, modifier = Modifier.weight(1f))
            if (selected) Text("Selected", style = MaterialTheme.typography.labelSmall, color = colors.primary)
        }
    }
}

@Composable
private fun AnswerFeedback(choice: ForecastChoice, showExplanations: Boolean) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        shape = RoundedCornerShape(14.dp),
        color = if (choice.isCorrect) colors.tertiaryContainer else colors.errorContainer,
        contentColor = if (choice.isCorrect) colors.onTertiaryContainer else colors.onErrorContainer
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(if (choice.isCorrect) "Correct!" else "Not quite.", fontWeight = FontWeight.Bold)
            if (showExplanations) {
                Text(choice.explanation, modifier = Modifier.testTag("forecast-answer-explanation"))
            }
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
        Text(
            "Practice Results",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }
        )
        if (saveState == RoundSaveState.Saving) {
            Text("Saving your results…")
            return@Column
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
            Text(
                "${round.correctCount} of ${round.questionCount} correct on the first try",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (saveState == RoundSaveState.Failed) {
            Text("Could not save this score.", color = MaterialTheme.colorScheme.error)
            TextButton(onClick = { saveState = RoundSaveState.Saving }) {
                Text("Retry Save")
            }
        }

        Button(onClick = onRestart, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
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
