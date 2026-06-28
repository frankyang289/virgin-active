package com.virginactive.core.data.repository

import com.virginactive.core.data.mapper.toDomain
import com.virginactive.core.model.BookingResult
import com.virginactive.core.model.TimetableWeek
import com.virginactive.core.network.VirginActiveApiService
import javax.inject.Inject

class ClassesRepositoryImpl @Inject constructor(
    private val apiService: VirginActiveApiService,
) : ClassesRepository {

    override suspend fun getTimetable(clubId: String, date: String?): Result<TimetableWeek> =
        runCatching { apiService.getTimetable(clubId, date).toDomain() }

    override suspend fun bookClass(clubId: String, classId: String): Result<BookingResult> =
        runCatching { apiService.bookClass(clubId, classId).toDomain() }

    override suspend fun cancelBooking(clubId: String, classId: String): Result<Unit> =
        runCatching { apiService.cancelBooking(clubId, classId) }
}
