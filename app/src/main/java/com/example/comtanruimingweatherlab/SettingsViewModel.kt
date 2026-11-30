package com.example.comtanruimingweatherlab

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal enum class SettingsSaveState {
    Ready,
    Saving,
    Failed
}

internal class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {
    val showExplanations = repository.showExplanations

    private val mutableSaveState = MutableStateFlow(SettingsSaveState.Ready)
    val saveState = mutableSaveState.asStateFlow()

    fun setShowExplanations(enabled: Boolean) {
        if (mutableSaveState.value == SettingsSaveState.Saving) return

        mutableSaveState.value = SettingsSaveState.Saving
        viewModelScope.launch {
            try {
                repository.setShowExplanations(enabled)
                mutableSaveState.value = SettingsSaveState.Ready
            } catch (_: IOException) {
                mutableSaveState.value = SettingsSaveState.Failed
            }
        }
    }
}
