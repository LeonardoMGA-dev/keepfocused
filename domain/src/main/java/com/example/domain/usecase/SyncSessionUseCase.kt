package com.example.domain.usecase

import com.example.domain.entity.Result
import com.example.domain.entity.Session
import com.example.domain.repository.SessionRepository
import kotlinx.coroutines.delay
import javax.inject.Inject

class SyncSessionUseCase @Inject constructor(private val sessionRepository: SessionRepository) {
    suspend operator fun invoke(newSession: Session): Result<Unit> {
        if (newSession.id != null) {
            return Result.Error(e = IllegalArgumentException("New sessions should not contain id"))
        }
        delay(2000)
        return sessionRepository.syncSession(newSession)
    }
}