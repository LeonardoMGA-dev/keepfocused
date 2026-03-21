package com.example.domain.usecase

import com.example.domain.detector.NoiseDetector
import javax.inject.Inject

class StopNoiseDetectorUseCase @Inject constructor(private val noiseDetector: NoiseDetector) {
    operator fun invoke() {
        noiseDetector.stopListening()
    }
}
