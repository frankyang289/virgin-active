package com.virginactive.core.data.session

import com.virginactive.core.datastore.SessionDataSource
import com.virginactive.core.model.Session
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.concurrent.TimeUnit

class SessionTokenProviderTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)
    private val sessionDataSource: SessionDataSource = mockk()

    private fun providerWithSession(session: Session?): SessionTokenProvider {
        every { sessionDataSource.session } returns flowOf(session)
        return SessionTokenProvider(sessionDataSource, scope = testScope)
    }

    @Test
    fun `getAccessToken returns null when no session`() = runTest {
        val provider = providerWithSession(null)
        assertNull(provider.getAccessToken())
    }

    @Test
    fun `getAccessToken returns token when session is valid and not expired`() = runTest {
        val provider = providerWithSession(
            Session(
                accessToken = "valid-token",
                refreshToken = "refresh-token",
                expiresAtMillis = System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1),
            )
        )
        assertNotNull(provider.getAccessToken())
    }

    @Test
    fun `getAccessToken returns null when token is expired`() = runTest {
        val provider = providerWithSession(
            Session(
                accessToken = "expired-token",
                refreshToken = "refresh-token",
                expiresAtMillis = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(1),
            )
        )
        assertNull(provider.getAccessToken())
    }

    @Test
    fun `getAccessToken returns null when token expires within 60 second buffer`() = runTest {
        val provider = providerWithSession(
            Session(
                accessToken = "about-to-expire-token",
                refreshToken = "refresh-token",
                expiresAtMillis = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(30),
            )
        )
        assertNull(provider.getAccessToken())
    }

    @Test
    fun `getRefreshToken returns refresh token even when access token is expired`() = runTest {
        val provider = providerWithSession(
            Session(
                accessToken = "expired-token",
                refreshToken = "still-valid-refresh-token",
                expiresAtMillis = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(1),
            )
        )
        // Refresh token must still be accessible so TokenAuthenticator can use it
        assertNotNull(provider.getRefreshToken())
    }
}
