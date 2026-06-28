package com.virginactive.core.data.repository

import com.virginactive.core.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val sessionState: Flow<SessionState>
    suspend fun login(username: String, password: String): Result<UserProfile>
    suspend fun getProfile(): Result<UserProfile>
    suspend fun logout()
}

sealed interface SessionState {
    data object Loading : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val userId: String) : SessionState
}
