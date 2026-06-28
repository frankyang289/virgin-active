package com.virginactive.core.network

interface TokenProvider {
    fun getAccessToken(): String?
    fun getRefreshToken(): String?
    suspend fun updateSession(accessToken: String, refreshToken: String, expiresIn: Int)
    suspend fun clearSession()
}
