package com.example.keepfocused.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.entity.DistractionType
import com.example.domain.entity.Result
import com.example.domain.entity.Session
import com.example.domain.usecase.MonitorDistractionUseCase
import com.example.domain.usecase.NotifyDistractionUseCase
import com.example.domain.usecase.StartDistractionDetectionUseCase
import com.example.domain.usecase.StopDistractionDetectionUseCase
import com.example.domain.usecase.SaveSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SessionViewModel @Inject constructor(
    private val monitorDistractionUseCase: MonitorDistractionUseCase,
    private val startDistractionDetectionUseCase: StartDistractionDetectionUseCase,
    private val stopDistractionDetectionUseCase: StopDistractionDetectionUseCase,
    private val saveSessionUseCase: SaveSessionUseCase,
    private val notifyDistractionUseCase: NotifyDistractionUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SessionUiState(isLoading = false, isSessionActive = false)
    )
    val uiState = _uiState.asStateFlow()

    private val _event = MutableSharedFlow<SessionEvent>()
    val event = _event.asSharedFlow()

    private var timerJob: Job? = null

    fun onIntent(intent: SessionIntent) {
        viewModelScope.launch(Dispatchers.IO) {
            when (intent) {
                is SessionIntent.Start -> startSession()
                is SessionIntent.Stop -> stopSession()
            }
        }
    }

    private fun startSession() {
        viewModelScope.launch(Dispatchers.IO) {
            val result = startDistractionDetectionUseCase()
            if (result is Result.Error) {
                return@launch _event.emit(SessionEvent.Toast(result.e.message.orEmpty()))
            }
            _uiState.update {
                it.copy(
                    isSessionActive = true,
                    noiseCount = 0,
                    motionCount = 0,
                    elapsedSeconds = 0
                )
            }
            timerJob = viewModelScope.launch {
                while (true) {
                    delay(1000)
                    _uiState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                }
            }
            monitorDistractionUseCase().collect {
                if (it is Result.Success) {
                    notifyDistractionUseCase(it.data)
                    _uiState.update { state ->
                        when (it.data) {
                            DistractionType.NOISE -> state.copy(noiseCount = state.noiseCount + 1)
                            DistractionType.MOTION -> state.copy(motionCount = state.motionCount + 1)
                            else -> state
                        }
                    }
                }
            }
        }
    }

    private fun stopSession() {
        viewModelScope.launch(Dispatchers.IO) {
            timerJob?.cancel()
            stopDistractionDetectionUseCase()
            _uiState.update { it.copy(isSessionActive = false, isLoading = true) }
            val state = _uiState.value
            val result = saveSessionUseCase(
                Session(
                    duration = state.elapsedSeconds.toInt(),
                    noiseDetectionCount = state.noiseCount,
                    motionDetectionCount = state.motionCount
                )
            )
            _uiState.update { it.copy(isLoading = false) }
            when (result) {
                is Result.Error -> _event.emit(SessionEvent.Toast("Ups! Session not saved"))
                is Result.Success -> _event.emit(SessionEvent.Toast("Session saved!"))
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopDistractionDetectionUseCase()
    }
}