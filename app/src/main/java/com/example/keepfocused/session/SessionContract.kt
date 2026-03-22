package com.example.keepfocused.session

data class SessionUiState(
    val isLoading: Boolean,
    val isSessionActive: Boolean,
    val noiseCount: Int = 0,
    val motionCount: Int = 0,
    val elapsedSeconds: Long = 0,
)

sealed interface SessionEvent {
    data class Error(val message: String) : SessionEvent
}

sealed interface SessionIntent {
    data object Start : SessionIntent
    data object Stop : SessionIntent
}