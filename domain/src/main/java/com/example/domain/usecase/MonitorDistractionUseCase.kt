package com.example.domain.usecase

import com.example.domain.detector.MotionDetector
import com.example.domain.detector.NoiseDetector
import com.example.domain.entity.DistractionType
import com.example.domain.entity.Result
import com.example.domain.utils.throttleFirst
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.sample
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MonitorDistractionUseCase @Inject constructor(
    private val noiseDetector: NoiseDetector,
    private val motionDetector: MotionDetector,
) {

    companion object {
        private const val NOISE_THRESHOLD = 70
        private const val MOVEMENT_THRESHOLD = 1.5f
    }

    @OptIn(FlowPreview::class)
    operator fun invoke(): Flow<Result<DistractionType>> {
        return combine(
            motionDetector.getMotionLevel(),
            noiseDetector.getNoiseLevel()
        ) { movementLevel, noiseLevel ->
            val distraction = when {
                noiseLevel > NOISE_THRESHOLD -> DistractionType.NOISE
                movementLevel > MOVEMENT_THRESHOLD -> DistractionType.MOTION
                else -> DistractionType.NONE
            }
            Result.Success(distraction)
        }
            .filter { it.data != DistractionType.NONE }
            .sample(300)
            .throttleFirst(10_000L)

    }
}