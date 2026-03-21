package com.example.domain.usecase

import com.example.domain.detector.MotionDetector
import javax.inject.Inject

class StartMotionDetectorUseCase @Inject constructor(private val motionDetector: MotionDetector) {
    operator fun invoke() {
        motionDetector.startListening()
    }
}
