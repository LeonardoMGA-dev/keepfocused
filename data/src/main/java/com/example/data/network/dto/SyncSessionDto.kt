package com.example.data.network.dto

data class SyncSessionDto(
    val id: String? = null,
    val startTime: String,
    val endTime: String,
    val noiseDetectionCount: Int,
    val motionDetectionCount: Int,
)
