package com.virginactive.core.network

import com.virginactive.core.network.dto.BookingResponseDto
import com.virginactive.core.network.dto.LoginRequestDto
import com.virginactive.core.network.dto.LoginResponseDto
import com.virginactive.core.network.dto.ManifestResponseDto
import com.virginactive.core.network.dto.RefreshRequestDto
import com.virginactive.core.network.dto.RefreshResponseDto
import com.virginactive.core.network.dto.TimetableResponseDto
import com.virginactive.core.network.dto.UserProfileDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface VirginActiveApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): LoginResponseDto

    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshRequestDto): RefreshResponseDto

    @GET("me")
    suspend fun getProfile(): UserProfileDto

    @GET("home/manifest")
    suspend fun getHomeManifest(): ManifestResponseDto

    @GET("clubs/{clubId}/classes/timetable")
    suspend fun getTimetable(
        @Path("clubId") clubId: String,
        @Query("date") date: String? = null,
    ): TimetableResponseDto

    @POST("clubs/{clubId}/classes/{classId}/bookings")
    suspend fun bookClass(
        @Path("clubId") clubId: String,
        @Path("classId") classId: String,
    ): BookingResponseDto

    @DELETE("clubs/{clubId}/classes/{classId}/bookings")
    suspend fun cancelBooking(
        @Path("clubId") clubId: String,
        @Path("classId") classId: String,
    )
}
