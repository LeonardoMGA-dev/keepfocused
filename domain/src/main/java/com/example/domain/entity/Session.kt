package com.example.domain.entity

import kotlin.time.Duration

data class Session(
    val id: String? = null,
    val duration: Int,
    val noiseDetectionCount: Int,
    val motionDetectionCount: Int,
)