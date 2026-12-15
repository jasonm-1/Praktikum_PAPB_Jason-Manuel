
package com.example.praktikum10_jasonmanuel_245150201111050.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteStudentDao {

    // Mengamati seluruh daftar mahasiswa favorit
    @Query("SELECT * FROM favorite_students ORDER BY firstName ASC")
    fun observeFavorites(): Flow<List<FavoriteStudentEntity>>

    // Mengamati status favorit berdasarkan ID mahasiswa
    @Query("SELECT EXISTS(SELECT 1 FROM favorite_students WHERE id = :id)")
    fun observeIsFavorite(id: Int): Flow<Boolean>

    // Menambahkan mahasiswa ke database
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(student: FavoriteStudentEntity)

    // Menghapus mahasiswa berdasarkan ID
    @Query("DELETE FROM favorite_students WHERE id = :id")
    suspend fun deleteById(id: Int)
}
