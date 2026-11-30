package com.example.comtanruimingweatherlab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    private val liveForecastViewModelFactory = viewModelFactory {
        initializer {
            LiveForecastViewModel(LiveForecastRepository(), createSavedStateHandle())
        }
    }

    private val settingsViewModelFactory by lazy {
        viewModelFactory {
            initializer {
                SettingsViewModel(SettingsRepository(applicationContext.settingsDataStore))
            }
        }
    }

    private val practiceViewModelFactory by lazy {
        viewModelFactory {
            initializer {
                val dao = PracticeDatabase.getInstance(applicationContext).practiceRoundDao()
                PracticeViewModel(PracticeRepository(dao))
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                val practiceViewModel: PracticeViewModel = viewModel(factory = practiceViewModelFactory)
                val settingsViewModel: SettingsViewModel = viewModel(factory = settingsViewModelFactory)
                val showExplanations by settingsViewModel.showExplanations.collectAsStateWithLifecycle(
                    initialValue = null
                )

                Scaffold { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home") {
                            HomeScreen(
                                onStartPractice = {
                                    navController.navigate("practice") {
                                        launchSingleTop = true
                                    }
                                },
                                onStartLivePractice = {
                                    navController.navigate("livePractice") {
                                        launchSingleTop = true
                                    }
                                },
                                onShowStatistics = {
                                    navController.navigate("statistics") {
                                        launchSingleTop = true
                                    }
                                },
                                onShowSettings = {
                                    navController.navigate("settings") {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable("practice") {
                            ForecastPracticeScreen(
                                forecast = sampleForecast,
                                isLiveForecast = false,
                                showExplanations = showExplanations == true,
                                onSaveRound = practiceViewModel::saveRound,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("livePractice") {
                            val liveViewModel: LiveForecastViewModel =
                                viewModel(factory = liveForecastViewModelFactory)
                            val forecastState by liveViewModel.state.collectAsStateWithLifecycle()
                            LiveForecastPracticeScreen(
                                state = forecastState,
                                showExplanations = showExplanations == true,
                                onSaveRound = practiceViewModel::saveRound,
                                onRetry = liveViewModel::retry,
                                onUseSample = {
                                    navController.navigate("practice") {
                                        popUpTo("livePractice") { inclusive = true }
                                        launchSingleTop = true
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("statistics") {
                            val stats by practiceViewModel.stats.collectAsStateWithLifecycle(
                                initialValue = null
                            )
                            PracticeStatisticsScreen(
                                stats = stats,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("settings") {
                            val saveState by settingsViewModel.saveState.collectAsStateWithLifecycle()
                            SettingsScreen(
                                showExplanations = showExplanations,
                                saveState = saveState,
                                onShowExplanationsChange = settingsViewModel::setShowExplanations,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    onStartPractice: () -> Unit,
    onStartLivePractice: () -> Unit,
    onShowStatistics: () -> Unit,
    onShowSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Weather Lab", style = MaterialTheme.typography.headlineLarge)
        Text("Practise reading forecasts and comparing the chance of rain.")

        Button(onClick = onStartPractice) {
            Text("Start Practice")
        }

        OutlinedButton(onClick = onStartLivePractice) {
            Text("Live Forecast Practice")
        }

        OutlinedButton(onClick = onShowStatistics) {
            Text("Statistics")
        }

        OutlinedButton(onClick = onShowSettings) {
            Text("Settings")
        }
    }
}
