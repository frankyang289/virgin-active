package com.virginactive.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookingResponseDto(
    val bookingId: String,
    val status: BookingStatusDto,
    val waitlistPosition: Int? = null,
    val classInstance: ClassInstanceDto,
)

@Serializable
enum class BookingStatusDto {
    @SerialName("booked") BOOKED,
    @SerialName("waitlisted") WAITLISTED,
}
