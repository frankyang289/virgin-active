package com.virginactive.core.model

data class Session(
    val accessToken: String,
    val refreshToken: String,
    val expiresAtMillis: Long,
)
