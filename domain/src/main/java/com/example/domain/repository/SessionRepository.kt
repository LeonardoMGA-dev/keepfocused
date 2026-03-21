package com.example.domain.repository

import com.example.domain.entity.Result
import com.example.domain.entity.Session

interface SessionRepository {
    suspend fun syncSession(newSession: Session): Result<Unit>
}