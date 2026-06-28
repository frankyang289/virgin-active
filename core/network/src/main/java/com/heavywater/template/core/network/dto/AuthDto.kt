package com.virginactive.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val username: String,
    val password: String,
)

@Serializable
data class LoginResponseDto(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val expiresIn: Int,
    val user: UserProfileDto,
)

@Serializable
data class RefreshRequestDto(
    val refreshToken: String,
)

@Serializable
data class RefreshResponseDto(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val expiresIn: Int,
)

@Serializable
data class UserProfileDto(
    val id: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val membershipTier: MembershipTierDto,
    val homeClub: ClubSummaryDto,
)

@Serializable
enum class MembershipTierDto {
    @SerialName("essential") ESSENTIAL,
    @SerialName("premium") PREMIUM,
    @SerialName("club") CLUB,
}

@Serializable
data class ClubSummaryDto(
    val id: String,
    val name: String,
)
