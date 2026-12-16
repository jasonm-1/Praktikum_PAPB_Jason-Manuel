package com.example.praktikum10_jasonmanuel_245150201111050.ui.location

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.praktikum10_jasonmanuel_245150201111050.data.location.LocationRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LocationViewModel(
    private val repository: LocationRepository
) : ViewModel() {

    // State internal yang dapat diubah oleh ViewModel
    private val _uiState =
        MutableStateFlow<LocationUiState>(LocationUiState.Idle)

    // State yang dapat diamati oleh UI
    val uiState: StateFlow<LocationUiState> =
        _uiState.asStateFlow()

    // Mengambil atau memperbarui lokasi perangkat
    fun refreshLocation() {

        viewModelScope.launch {

            // Menampilkan kondisi Loading
            _uiState.value = LocationUiState.Loading

            // Meminta lokasi melalui Repository
            val result = repository.getCurrentLocation()

            // Mengubah hasil menjadi UI State
            _uiState.value = result.fold(

                onSuccess = { location ->
                    LocationUiState.Success(location)
                },

                onFailure = { error ->
                    LocationUiState.Error(
                        error.message ?: "Gagal mengambil lokasi"
                    )
                }
            )
        }
    }

    companion object {

        // Factory untuk membuat LocationViewModel
        fun factory(
            repository: LocationRepository
        ): ViewModelProvider.Factory {

            return object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {

                    if (modelClass.isAssignableFrom(LocationViewModel::class.java)) {
                        return LocationViewModel(repository) as T
                    }

                    throw IllegalArgumentException(
                        "Unknown ViewModel class: ${modelClass.name}"
                    )
                }
            }
        }
    }
}
