package com.example.comtanruimingweatherlab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.comtanruimingweatherlab.ui.theme.ComtanruimingweatherlabTheme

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
            ComtanruimingweatherlabTheme {
                val navController = rememberNavController()
                val practiceViewModel: PracticeViewModel = viewModel(factory = practiceViewModelFactory)
                val settingsViewModel: SettingsViewModel = viewModel(factory = settingsViewModelFactory)
                val showExplanations by settingsViewModel.showExplanations.collectAsStateWithLifecycle(
                    initialValue = null
                )

                Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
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
                                onOpenSimulator = {
                                    navController.navigate("simulator") {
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

                        composable("simulator") {
                            ForecastSimulatorScreen(onBack = { navController.popBackStack() })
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
