package com.virginactive.core.model

data class ClassInstance(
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
    val status: ClassStatus,
    val userBookingStatus: UserBookingStatus,
)

enum class ClassStatus { AVAILABLE, FULL, CANCELLED }

enum class UserBookingStatus { NONE, BOOKED, WAITLISTED }
