package com.example.domain.detector

import kotlinx.coroutines.flow.Flow

interface NoiseDetector {

    fun startListening()

    fun stopListening()

    fun getNoiseLevel(): Flow<Int>

}