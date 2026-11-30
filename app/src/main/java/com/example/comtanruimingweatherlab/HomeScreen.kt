package com.example.comtanruimingweatherlab

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
internal fun HomeScreen(
    onStartPractice: () -> Unit,
    onStartLivePractice: () -> Unit,
    onOpenSimulator: () -> Unit,
    onShowStatistics: () -> Unit,
    onShowSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                "Weather Lab",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF142B55), Color(0xFF2D58A8))))
            ) {
                Canvas(Modifier.matchParentSize()) {
                    for (radius in listOf(62.dp, 91.dp, 119.dp)) {
                        drawCircle(
                            color = Color(0xFFA6C9FF).copy(alpha = 0.19f),
                            radius = radius.toPx(),
                            center = Offset(size.width - 6.dp.toPx(), 4.dp.toPx()),
                            style = Stroke(1.5.dp.toPx())
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text("Singapore weather practice", color = Color(0xFFDFEBFF), style = MaterialTheme.typography.labelLarge)
                    Text(
                        "Plan around the rain",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text("Read the forecast and choose when your class should go outdoors.", color = Color(0xFFE1EBFF))
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Plan an outdoor activity", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Compare three hours of rain probabilities, then plan a one-hour and a two-hour activity.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = onStartPractice, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text("Start Practice")
                    }
                    OutlinedButton(onClick = onStartLivePractice, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text("Live Forecast Practice")
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Explore what changes the plan", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Change the rain chances and predict which hours can work together.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(onClick = onOpenSimulator, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text("Forecast Simulator")
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onShowStatistics, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    Text("Statistics")
                }
                OutlinedButton(onClick = onShowSettings, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    Text("Settings")
                }
            }
        }
    }
}
