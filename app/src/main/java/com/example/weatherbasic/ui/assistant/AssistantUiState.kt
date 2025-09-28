package com.example.weatherbasic.ui.assistant

sealed class AssistantUiState {
    data object Idle: AssistantUiState()
    data object Loading: AssistantUiState()
    data class Error(val message: String): AssistantUiState()
    data object Success: AssistantUiState()
}