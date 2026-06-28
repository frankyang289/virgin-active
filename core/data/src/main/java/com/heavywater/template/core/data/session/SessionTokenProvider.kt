package com.virginactive.core.data.session

import com.virginactive.core.datastore.SessionDataSource
import com.virginactive.core.model.Session
import com.virginactive.core.network.TokenProvider
import com.virginactive.core.data.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionTokenProvider @Inject constructor(
    private val sessionDataSource: SessionDataSource,
    @ApplicationScope private val scope: CoroutineScope,
) : TokenProvider {

    private val sessionState = sessionDataSource.session.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = null,
    )

    override fun getAccessToken(): String? {
        val session = sessionState.value ?: return null
        val bufferMillis = TimeUnit.SECONDS.toMillis(60)
        if (session.expiresAtMillis - bufferMillis < System.currentTimeMillis()) return null
        return session.accessToken
    }

    override fun getRefreshToken(): String? = sessionState.value?.refreshToken

    override suspend fun updateSession(accessToken: String, refreshToken: String, expiresIn: Int) {
        sessionDataSource.saveSession(
            Session(
                accessToken = accessToken,
                refreshToken = refreshToken,
                expiresAtMillis = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(expiresIn.toLong()),
            )
        )
    }

    override suspend fun clearSession() {
        sessionDataSource.clearSession()
    }
}
