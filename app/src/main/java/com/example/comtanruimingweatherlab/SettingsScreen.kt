package com.example.comtanruimingweatherlab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
internal fun SettingsScreen(
    showExplanations: Boolean?,
    saveState: SettingsSaveState,
    onShowExplanationsChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)

        if (showExplanations == null) {
            Text("Loading settings…")
        } else {
            val canChangeSetting = saveState != SettingsSaveState.Saving
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .toggleable(
                        value = showExplanations,
                        enabled = canChangeSetting,
                        role = Role.Switch,
                        onValueChange = onShowExplanationsChange
                    ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Show answer explanations", modifier = Modifier.weight(1f))
                Switch(
                    checked = showExplanations,
                    onCheckedChange = null,
                    enabled = canChangeSetting
                )
            }
        }

        when (saveState) {
            SettingsSaveState.Ready -> Unit
            SettingsSaveState.Saving -> Text("Saving setting…")
            SettingsSaveState.Failed -> Text(
                "Could not save this setting. Try again.",
                color = MaterialTheme.colorScheme.error
            )
        }

        TextButton(onClick = onBack) {
            Text("Back to Home")
        }
    }
}
