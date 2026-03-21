package com.example.domain.usecase

import com.example.domain.entity.Result
import com.example.domain.notifier.DistractionNotifier
import javax.inject.Inject

class NotifyDistractionUseCase @Inject constructor(
    private val distractionNotifier: DistractionNotifier
) {
    operator fun invoke(reason: DistractionNotifier.Reason): Result<Unit> {
        return try {
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}