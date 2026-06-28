package com.virginactive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.virginactive.core.data.repository.AuthRepository
import com.virginactive.core.data.repository.SessionState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    val sessionState: StateFlow<SessionState> = authRepository.sessionState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SessionState.Loading,
        )

    private val _homeClubId = MutableStateFlow<String?>(null)
    val homeClubId: StateFlow<String?> = _homeClubId.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.sessionState.collect { state ->
                if (state is SessionState.LoggedIn && _homeClubId.value == null) {
                    authRepository.getProfile().onSuccess { profile ->
                        _homeClubId.value = profile.homeClub.id
                    }
                }
                if (state is SessionState.LoggedOut) {
                    _homeClubId.value = null
                }
            }
        }
    }
}
