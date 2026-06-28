package com.virginactive.core.model

data class UserProfile(
    val id: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val membershipTier: MembershipTier,
    val homeClub: ClubSummary,
)

enum class MembershipTier { ESSENTIAL, PREMIUM, CLUB }

data class ClubSummary(val id: String, val name: String)
