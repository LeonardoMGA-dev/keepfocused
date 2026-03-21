package com.example.data.network.dto

data class SyncSessionDto(
    val id: String? = null,
    val duration: Int,
    val noiseDetectionCount: Int,
    val motionDetectionCount: Int,
)
