package com.example.comtanruimingweatherlab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun LiveForecastPracticeScreen(
    state: LiveForecastState,
    showExplanations: Boolean,
    onSaveRound: suspend (PracticeRound) -> Unit,
    onRetry: () -> Unit,
    onUseSample: () -> Unit,
    onBack: () -> Unit
) {
    if (state is LiveForecastState.Ready) {
        ForecastPracticeScreen(
            forecast = state.slots,
            isLiveForecast = true,
            showExplanations = showExplanations,
            onSaveRound = onSaveRound,
            onBack = onBack
        )
        return
    }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Live Forecast Practice", style = MaterialTheme.typography.headlineMedium)

        if (state == LiveForecastState.Loading) {
            Text("Loading the Singapore forecast…")
        } else {
            Text("Could not load the live forecast.")
            Button(onClick = onRetry) {
                Text("Try Again")
            }
            OutlinedButton(onClick = onUseSample) {
                Text("Use Sample Forecast")
            }
        }

        TextButton(onClick = onBack) {
            Text("Back to Home")
        }
    }
}
