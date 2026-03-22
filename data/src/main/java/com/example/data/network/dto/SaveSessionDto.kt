package com.example.data.network.dto

data class SaveSessionDto(
    val id: String? = null,
    val duration: Int,
    val noiseDetectionCount: Int,
    val motionDetectionCount: Int,
)
