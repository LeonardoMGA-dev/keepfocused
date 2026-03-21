package com.example.domain.entity

data class Session(
    val id: String? = null,
    val startTime: String,
    val endTime: String,
    val noiseDetectionCount: Int,
    val motionDetectionCount: Int,
)