package com.example.data.network

import com.example.data.network.dto.SyncSessionDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface RestClient {
    @POST("sessions")
    suspend fun syncSession(@Body syncSessionDto: SyncSessionDto): Response<Unit>
}