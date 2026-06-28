package com.virginactive.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TimetableResponseDto(
    val clubId: String,
    val weekStart: String,
    val weekEnd: String,
    val selectedDate: String,
    val days: List<TimetableDayDto>,
)

@Serializable
data class TimetableDayDto(
    val date: String,
    val classes: List<ClassInstanceDto>,
)

@Serializable
data class ClassInstanceDto(
    val classId: String,
    val clubId: String,
    val title: String,
    val trainer: String,
    val type: String,
    val startsAt: String,
    val endsAt: String,
    val spots: Int,
    val available: Int,
    val waitlistCount: Int,
    val status: ClassStatusDto,
    val userBookingStatus: UserBookingStatusDto,
)

@Serializable
enum class ClassStatusDto {
    @SerialName("available") AVAILABLE,
    @SerialName("full") FULL,
    @SerialName("cancelled") CANCELLED,
}

@Serializable
enum class UserBookingStatusDto {
    @SerialName("none") NONE,
    @SerialName("booked") BOOKED,
    @SerialName("waitlisted") WAITLISTED,
}
