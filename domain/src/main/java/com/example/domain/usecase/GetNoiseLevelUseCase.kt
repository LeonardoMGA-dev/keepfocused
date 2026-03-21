package com.example.domain.usecase

import com.example.domain.detector.NoiseDetector
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetNoiseLevelUseCase @Inject constructor(private val noiseDetector: NoiseDetector) {
    operator fun invoke(): Flow<Int> {
        return noiseDetector.getNoiseLevel()
    }
}
