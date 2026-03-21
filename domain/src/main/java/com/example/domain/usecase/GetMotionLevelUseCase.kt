package com.example.domain.usecase

import com.example.domain.detector.MotionDetector
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMotionLevelUseCase @Inject constructor(private val motionDetector: MotionDetector) {
    operator fun invoke(): Flow<Int> {
        return motionDetector.getMotionLevel()
    }
}
