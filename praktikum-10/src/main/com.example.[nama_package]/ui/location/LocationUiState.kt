package com.example.praktikum10_jasonmanuel_245150201111050.ui.location

import com.example.praktikum10_jasonmanuel_245150201111050.data.location.DeviceLocation
sealed interface LocationUiState {
    data object Idle : LocationUiState
    data object Loading : LocationUiState

    data class Success(
        val location: DeviceLocation,
        val updatedAt: Long = System.currentTimeMillis()
    ) : LocationUiState

    data class Error(
        val message: String
    ) : LocationUiState
}
