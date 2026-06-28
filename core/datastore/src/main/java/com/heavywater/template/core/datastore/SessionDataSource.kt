package com.virginactive.core.datastore

import androidx.datastore.core.DataStore
import com.virginactive.core.model.Session
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SessionDataSource @Inject constructor(
    private val sessionPreferences: DataStore<SessionPreferences>,
) {
    val session: Flow<Session?> = sessionPreferences.data.map { prefs ->
        if (prefs.access_token.isBlank()) null
        else Session(
            accessToken = prefs.access_token,
            refreshToken = prefs.refresh_token,
            expiresAtMillis = prefs.expires_at_millis,
        )
    }

    suspend fun saveSession(session: Session) {
        sessionPreferences.updateData { prefs ->
            prefs.copy(
                access_token = session.accessToken,
                refresh_token = session.refreshToken,
                expires_at_millis = session.expiresAtMillis,
            )
        }
    }

    suspend fun clearSession() {
        sessionPreferences.updateData { SessionPreferences() }
    }
}
