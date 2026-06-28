package com.virginactive.core.data.repository

import com.virginactive.core.model.BookingResult
import com.virginactive.core.model.TimetableWeek

interface ClassesRepository {
    suspend fun getTimetable(clubId: String, date: String? = null): Result<TimetableWeek>
    suspend fun bookClass(clubId: String, classId: String): Result<BookingResult>
    suspend fun cancelBooking(clubId: String, classId: String): Result<Unit>
}
