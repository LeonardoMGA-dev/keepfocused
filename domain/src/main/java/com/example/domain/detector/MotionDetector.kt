package com.example.domain.detector

import kotlinx.coroutines.flow.Flow

interface MotionDetector {

    fun startListening()

    fun stopListening()

    fun getMotionLevel(): Flow<Int>
}