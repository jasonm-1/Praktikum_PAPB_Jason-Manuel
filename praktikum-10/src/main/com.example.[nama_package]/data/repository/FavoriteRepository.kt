package com.example.praktikum10_jasonmanuel_245150201111050.data.repository

import com.example.praktikum10_jasonmanuel_245150201111050.data.local.FavoriteStudentDao
import com.example.praktikum10_jasonmanuel_245150201111050.data.local.FavoriteStudentEntity
import com.example.praktikum10_jasonmanuel_245150201111050.data.model.Student
import kotlinx.coroutines.flow.Flow

class FavoriteRepository(
    private val dao: FavoriteStudentDao
) {

    // Mengamati status favorit berdasarkan ID mahasiswa
    fun observeIsFavorite(id: Int): Flow<Boolean> =
        dao.observeIsFavorite(id)

    // Mengamati seluruh daftar mahasiswa favorit
    fun observeFavorites(): Flow<List<FavoriteStudentEntity>> =
        dao.observeFavorites()

    // Menambahkan mahasiswa ke daftar favorit
    suspend fun add(student: Student) {
        dao.insert(
            FavoriteStudentEntity(
                id = student.id,
                firstName = student.name,
                lastName = "",
                email = student.email
            )
        )
    }

    // Menghapus mahasiswa dari daftar favorit
    suspend fun remove(id: Int) {
        dao.deleteById(id)
    }
}
