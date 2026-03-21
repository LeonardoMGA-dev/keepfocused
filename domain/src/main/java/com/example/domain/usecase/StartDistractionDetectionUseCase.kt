package com.example.domain.usecase

import com.example.domain.detector.MotionDetector
import com.example.domain.detector.NoiseDetector
import com.example.domain.entity.Result
import javax.inject.Inject

class StartDistractionDetectionUseCase @Inject constructor(
    private val noiseDetector: NoiseDetector,
    private val motionDetector: MotionDetector,
) {
    operator fun invoke(): Result<Unit> {
        return try {
            noiseDetector.startListening()
            motionDetector.startListening()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}