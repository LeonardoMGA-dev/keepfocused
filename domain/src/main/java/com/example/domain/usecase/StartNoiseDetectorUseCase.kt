package com.example.domain.usecase

import com.example.domain.detector.NoiseDetector
import javax.inject.Inject

class StartNoiseDetectorUseCase @Inject constructor(private val noiseDetector: NoiseDetector) {
    operator fun invoke() {
        noiseDetector.startListening()
    }
}
