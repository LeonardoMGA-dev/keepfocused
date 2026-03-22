package com.example.data

import com.example.data.network.RestClient
import com.example.data.network.dto.SaveSessionDto
import com.example.domain.entity.Result
import com.example.domain.entity.Session
import com.example.domain.repository.SessionRepository
import javax.inject.Inject

class SessionRepositoryImp @Inject constructor(
    private val restClient: RestClient
) : SessionRepository {

    private val sessions = mutableListOf<Session>()

    override suspend fun saveSession(newSession: Session): Result<Unit> {
        try {
            sessions.add(newSession)
            restClient.saveSession(
                SaveSessionDto(
                    duration = newSession.duration,
                    motionDetectionCount = newSession.motionDetectionCount,
                    noiseDetectionCount = newSession.noiseDetectionCount
                )
            )
            return Result.Success(Unit)
        } catch (e: Exception) {
            return Result.Error(e)
        }
    }
}