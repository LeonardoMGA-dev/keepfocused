package com.example.domain.usecase

import com.example.domain.detector.MotionDetector
import javax.inject.Inject

class StopMotionDetectorUseCase @Inject constructor(private val motionDetector: MotionDetector) {
    operator fun invoke() {
        motionDetector.stopListening()
    }
}
