package com.example.domain.usecase

import com.example.domain.entity.DistractionType
import com.example.domain.entity.Result
import com.example.domain.notifier.DistractionNotifier
import javax.inject.Inject

class NotifyDistractionUseCase @Inject constructor(
    private val distractionNotifier: DistractionNotifier
) {
    operator fun invoke(reason: DistractionType): Result<Unit> {
        return try {
            distractionNotifier.notify(reason)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}