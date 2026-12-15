package com.example.praktikum10_jasonmanuel_245150201111050.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserPreferencesRepository(
    private val context: Context
) {

    // Key untuk menyimpan pencarian terakhir
    private val lastSearchQueryKey =
        stringPreferencesKey("last_search_query")

    // Key untuk menyimpan urutan nama mahasiswa favorit
    private val sortAscendingKey =
        booleanPreferencesKey("sort_ascending")

    // Mengambil query pencarian terakhir dari DataStore
    val lastSearchQuery: Flow<String> =
        context.userPreferencesDataStore.data.map { preferences ->
            preferences[lastSearchQueryKey] ?: ""
        }

    // Menyimpan query pencarian terakhir ke DataStore
    suspend fun saveLastSearchQuery(value: String) {
        context.userPreferencesDataStore.edit { preferences ->
            preferences[lastSearchQueryKey] = value
        }
    }

    // Mengambil pengaturan urutan nama dari DataStore
    val sortAscending: Flow<Boolean> =
        context.userPreferencesDataStore.data.map { preferences ->
            preferences[sortAscendingKey] ?: true
        }

    // Menyimpan pengaturan urutan nama ke DataStore
    suspend fun saveSortAscending(value: Boolean) {
        context.userPreferencesDataStore.edit { preferences ->
            preferences[sortAscendingKey] = value
        }
    }
}
