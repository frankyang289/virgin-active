package com.virginactive.core.model

data class BookingResult(
    val bookingId: String,
    val status: BookingStatus,
    val waitlistPosition: Int?,
    val classInstance: ClassInstance,
)

enum class BookingStatus { BOOKED, WAITLISTED }
