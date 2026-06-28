package com.virginactive.core.data.repository

import com.virginactive.core.data.mapper.toDomain
import com.virginactive.core.data.session.SessionTokenProvider
import com.virginactive.core.datastore.SessionDataSource
import com.virginactive.core.model.UserProfile
import com.virginactive.core.network.VirginActiveApiService
import com.virginactive.core.network.dto.LoginRequestDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val apiService: VirginActiveApiService,
    private val sessionDataSource: SessionDataSource,
    private val sessionTokenProvider: SessionTokenProvider,
) : AuthRepository {

    override val sessionState: Flow<SessionState> = sessionDataSource.session.map { session ->
        when {
            session == null -> SessionState.LoggedOut
            else -> SessionState.LoggedIn(userId = session.accessToken)
        }
    }

    override suspend fun login(username: String, password: String): Result<UserProfile> =
        runCatching {
            val response = apiService.login(LoginRequestDto(username, password))
            sessionTokenProvider.updateSession(
                accessToken = response.accessToken,
                refreshToken = response.refreshToken,
                expiresIn = response.expiresIn,
            )
            response.user.toDomain()
        }

    override suspend fun getProfile(): Result<UserProfile> =
        runCatching { apiService.getProfile().toDomain() }

    override suspend fun logout() {
        sessionDataSource.clearSession()
    }
}
