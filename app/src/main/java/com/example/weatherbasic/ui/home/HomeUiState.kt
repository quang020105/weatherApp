package com.example.weatherbasic.ui.home

sealed class HomeUiState {
    data object Idle: HomeUiState()
    data object LoadingLocation: HomeUiState()
    data class LoadingWeather(val withCache: Boolean = false): HomeUiState()
    data object Loaded: HomeUiState()
    data class Error(val message: String): HomeUiState()
    data object NoCurrentCity: HomeUiState()
}