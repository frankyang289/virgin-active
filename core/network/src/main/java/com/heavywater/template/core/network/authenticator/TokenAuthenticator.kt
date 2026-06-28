package com.virginactive.core.network.authenticator

import com.virginactive.core.network.TokenProvider
import com.virginactive.core.network.di.BaseOkHttpClient
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import org.json.JSONObject
import javax.inject.Inject

class TokenAuthenticator @Inject constructor(
    private val tokenProvider: TokenProvider,
    @BaseOkHttpClient private val baseClient: OkHttpClient,
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.retryCount() > 0) return null

        val refreshToken = tokenProvider.getRefreshToken() ?: run {
            runBlocking { tokenProvider.clearSession() }
            return null
        }

        return runBlocking {
            try {
                val body = JSONObject()
                    .put("refreshToken", refreshToken)
                    .toString()
                    .toRequestBody("application/json".toMediaType())

                val refreshUrl = response.request.url
                    .newBuilder()
                    .encodedPath("/auth/refresh")
                    .build()

                val refreshRequest = Request.Builder()
                    .url(refreshUrl)
                    .post(body)
                    .build()

                val refreshResponse = baseClient.newCall(refreshRequest).execute()
                if (!refreshResponse.isSuccessful) {
                    tokenProvider.clearSession()
                    return@runBlocking null
                }

                val responseBody = refreshResponse.body?.string()
                    ?: return@runBlocking null
                val json = JSONObject(responseBody)
                val newAccessToken = json.getString("accessToken")
                val newRefreshToken = json.getString("refreshToken")
                val expiresIn = json.getInt("expiresIn")

                tokenProvider.updateSession(newAccessToken, newRefreshToken, expiresIn)

                response.request.newBuilder()
                    .header("Authorization", "Bearer $newAccessToken")
                    .build()
            } catch (e: Exception) {
                tokenProvider.clearSession()
                null
            }
        }
    }

    private fun Response.retryCount(): Int {
        var count = 0
        var prior = priorResponse
        while (prior != null) { count++; prior = prior.priorResponse }
        return count
    }
}
