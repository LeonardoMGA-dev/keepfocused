package com.example.domain.repository

import com.example.domain.entity.Result
import com.example.domain.entity.Session

interface SessionRepository {
    suspend fun saveSession(newSession: Session): Result<Unit>
}