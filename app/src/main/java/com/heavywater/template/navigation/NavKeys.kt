package com.virginactive.navigation

import androidx.navigation3.runtime.NavKey
import com.virginactive.core.model.BookingResult
import kotlinx.serialization.Serializable

@Serializable
data object LoginNavKey : NavKey

@Serializable
data object HomeNavKey : NavKey

@Serializable
data class TimetableNavKey(val clubId: String) : NavKey

@Serializable
data class ClassDetailNavKey(val clubId: String, val classId: String) : NavKey

data class BookingConfirmationNavKey(val result: BookingResult) : NavKey
