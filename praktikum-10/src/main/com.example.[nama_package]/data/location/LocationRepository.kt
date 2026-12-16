package com.example.praktikum10_jasonmanuel_245150201111050.data.location

interface LocationRepository {
    suspend fun getCurrentLocation(): Result<DeviceLocation>
}
