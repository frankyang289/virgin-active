package com.virginactive.feature.settings.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.virginactive.core.data.repository.AuthRepository
import com.virginactive.core.data.repository.UserDataRepository
import com.virginactive.core.model.DarkThemeConfig
import com.virginactive.core.model.UserData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userDataRepository: UserDataRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {
    val settingsUiState: StateFlow<SettingsUiState> =
        userDataRepository.userData
            .map { SettingsUiState.Success(it) }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                SettingsUiState.Loading,
            )

    fun updateDarkThemeConfig(config: DarkThemeConfig) {
        viewModelScope.launch { userDataRepository.setDarkThemeConfig(config) }
    }

    fun updateDynamicColor(useDynamicColor: Boolean) {
        viewModelScope.launch { userDataRepository.setDynamicColorPreference(useDynamicColor) }
    }

    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }
}

sealed interface SettingsUiState {
    data object Loading : SettingsUiState
    data class Success(val userData: UserData) : SettingsUiState
}