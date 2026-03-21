package com.example.domain.entity

sealed interface Result<T> {
    data class Error<T>(val e: Throwable, val fallbackData: T? = null) : Result<T>
    data class Success<T>(val data: T) : Result<T>
}