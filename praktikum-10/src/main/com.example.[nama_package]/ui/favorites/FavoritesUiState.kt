package com.example.praktikum10_jasonmanuel_245150201111050.ui.favorites

import com.example.praktikum10_jasonmanuel_245150201111050.data.local.FavoriteStudentEntity

data class FavoritesUiState(
    val favorites: List<FavoriteStudentEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val sortAscending: Boolean = true
)
