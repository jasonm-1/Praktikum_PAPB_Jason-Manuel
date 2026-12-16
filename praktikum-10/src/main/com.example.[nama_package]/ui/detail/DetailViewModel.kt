package com.example.praktikum10_jasonmanuel_245150201111050.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.praktikum10_jasonmanuel_245150201111050.data.repository.FavoriteRepository
import com.example.praktikum10_jasonmanuel_245150201111050.data.repository.StudentRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetailViewModel(
    private val repository: StudentRepository,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    // State untuk tampilan Detail
    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    // Menyimpan Job untuk pengamatan status favorit
    private var favoriteJob: Job? = null

    // Mengambil detail mahasiswa berdasarkan ID
    fun loadStudent(id: Int) {
        // Membatalkan pengamatan mahasiswa sebelumnya
        favoriteJob?.cancel()

        viewModelScope.launch {
            _uiState.value = DetailUiState(
                isLoading = true
            )

            try {
                val student = repository.getStudent(id)

                // Memperbarui state dengan data mahasiswa
                _uiState.value = DetailUiState(
                    student = student
                )

                // Mengamati status favorit setelah data dimuat
                observeFavorite(id)

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.value = DetailUiState(
                    errorMessage = e.message ?: "Data tidak tersedia"
                )
            }
        }
    }

    // Mengamati perubahan status favorit dari Room
    private fun observeFavorite(id: Int) {
        favoriteJob?.cancel()

        favoriteJob = viewModelScope.launch {
            favoriteRepository.observeIsFavorite(id).collect { value ->
                _uiState.update {
                    it.copy(isFavorite = value)
                }
            }
        }
    }

    // Menambahkan atau menghapus mahasiswa dari daftar favorit
    fun toggleFavorite() {
        val student = uiState.value.student ?: return

        viewModelScope.launch {
            if (uiState.value.isFavorite) {
                favoriteRepository.remove(student.id)
            } else {
                favoriteRepository.add(student)
            }
        }
    }

    companion object {
        fun factory(
            repository: StudentRepository,
            favoriteRepository: FavoriteRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {
                    if (modelClass.isAssignableFrom(DetailViewModel::class.java)) {
                        return DetailViewModel(
                            repository,
                            favoriteRepository
                        ) as T
                    }

                    throw IllegalArgumentException(
                        "Unknown ViewModel class: ${modelClass.name}"
                    )
                }
            }
    }
}
