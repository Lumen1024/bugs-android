package com.lumen.bugs_android.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumen.bugs_android.model.GameSettings
import com.lumen.bugs_android.repository.SettingsRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SettingsScreenViewModel(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {
    val state: StateFlow<GameSettings> = settingsRepository.settings

    fun update(transform: (GameSettings) -> GameSettings) {
        viewModelScope.launch { settingsRepository.update(transform) }
    }
}
