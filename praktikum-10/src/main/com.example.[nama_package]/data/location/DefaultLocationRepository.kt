package com.example.praktikum10_jasonmanuel_245150201111050.data.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import kotlinx.coroutines.tasks.await

class DefaultLocationRepository(
    private val context: Context,
    private val client: FusedLocationProviderClient
) : LocationRepository {

    override suspend fun getCurrentLocation(): Result<DeviceLocation> =
        runCatching {

            // Memeriksa permission Precise Location
            val fineGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            // Memeriksa permission Approximate Location
            val coarseGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            // Memastikan minimal salah satu permission tersedia
            check(fineGranted || coarseGranted) {
                "Location permission belum diberikan"
            }

            // Menentukan tingkat akurasi berdasarkan permission
            val priority = if (fineGranted) {
                Priority.PRIORITY_HIGH_ACCURACY
            } else {
                Priority.PRIORITY_BALANCED_POWER_ACCURACY
            }

            // Mengambil satu lokasi terkini
            val location = client.getCurrentLocation(
                priority,
                null
            ).await() ?: error("Lokasi belum tersedia")

            // Mengubah Android Location menjadi DeviceLocation
            DeviceLocation(
                latitude = location.latitude,
                longitude = location.longitude,
                accuracy = location.accuracy
            )
        }
}
