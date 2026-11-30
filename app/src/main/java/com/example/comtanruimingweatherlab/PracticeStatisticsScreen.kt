package com.example.comtanruimingweatherlab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
internal fun PracticeStatisticsScreen(stats: PracticeStats?, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Statistics", style = MaterialTheme.typography.headlineMedium)

        when {
            stats == null -> Text("Loading statistics…")
            stats.completedRounds == 0 -> Text("Complete a practice round to see your statistics.")
            else -> {
                val accuracy = (100.0 * stats.correctAnswers / stats.totalQuestions).roundToInt()
                Text("Completed rounds: ${stats.completedRounds}")
                Text("First-attempt accuracy: $accuracy%")
            }
        }

        TextButton(onClick = onBack) {
            Text("Back to Home")
        }
    }
}
