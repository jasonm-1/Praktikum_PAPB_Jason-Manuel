package com.example.praktikum10_jasonmanuel_245150201111050.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.praktikum10_jasonmanuel_245150201111050.data.preferences.UserPreferencesRepository
import com.example.praktikum10_jasonmanuel_245150201111050.data.repository.FavoriteRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val favoriteRepository: FavoriteRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    // State untuk tampilan Favorites
    private val _uiState = MutableStateFlow(FavoritesUiState())

    val uiState: StateFlow<FavoritesUiState> =
        _uiState.asStateFlow()

    init {
        observeFavorites()
    }

    // Mengamati daftar favorit dan preferensi pengurutan
    private fun observeFavorites() {
        viewModelScope.launch {
            combine(
                favoriteRepository.observeFavorites(),
                preferencesRepository.sortAscending
            ) { favorites, sortAscending ->

                // Mengurutkan daftar berdasarkan preferensi
                val sortedFavorites = if (sortAscending) {
                    favorites.sortedBy {
                        "${it.firstName} ${it.lastName}".trim()
                    }
                } else {
                    favorites.sortedByDescending {
                        "${it.firstName} ${it.lastName}".trim()
                    }
                }

                FavoritesUiState(
                    favorites = sortedFavorites,
                    isLoading = false,
                    errorMessage = null,
                    sortAscending = sortAscending
                )
            }
                .onStart {
                    _uiState.value = _uiState.value.copy(
                        isLoading = true,
                        errorMessage = null
                    )
                }
                .catch { exception ->
                    if (exception is CancellationException) {
                        throw exception
                    }

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = exception.message
                            ?: "Gagal mengambil data favorit"
                    )
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }

    // Mengubah dan menyimpan urutan nama mahasiswa
    fun toggleSortOrder() {
        viewModelScope.launch {
            val newValue = !_uiState.value.sortAscending
            preferencesRepository.saveSortAscending(newValue)
        }
    }

    companion object {
        fun factory(
            favoriteRepository: FavoriteRepository,
            preferencesRepository: UserPreferencesRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {
                    if (
                        modelClass.isAssignableFrom(
                            FavoritesViewModel::class.java
                        )
                    ) {
                        return FavoritesViewModel(
                            favoriteRepository,
                            preferencesRepository
                        ) as T
                    }

                    throw IllegalArgumentException(
                        "Unknown ViewModel class: ${modelClass.name}"
                    )
                }
            }
    }
}
