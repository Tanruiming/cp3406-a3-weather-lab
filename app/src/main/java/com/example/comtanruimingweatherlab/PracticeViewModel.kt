package com.example.comtanruimingweatherlab

import androidx.lifecycle.ViewModel

internal class PracticeViewModel(private val repository: PracticeRepository) : ViewModel() {
    val stats = repository.observeStats()

    suspend fun saveRound(round: PracticeRound) {
        repository.saveRound(round)
    }
}
