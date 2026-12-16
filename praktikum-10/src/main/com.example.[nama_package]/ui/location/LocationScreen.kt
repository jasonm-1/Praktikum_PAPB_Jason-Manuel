package com.example.praktikum10_jasonmanuel_245150201111050.ui.location

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.praktikum10_jasonmanuel_245150201111050.data.location.DeviceLocation
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LocationScreen(
    viewModel: LocationViewModel
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val lifecycleOwner = LocalLifecycleOwner.current

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var permissionRefresh by remember {
        mutableIntStateOf(0)
    }

    var permissionRequestAttempted by rememberSaveable {
        mutableStateOf(false)
    }

    var permissionDenied by rememberSaveable {
        mutableStateOf(false)
    }

    // Memeriksa izin lokasi yang sudah dimiliki aplikasi.
    val fineGranted = remember(context, permissionRefresh) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    val coarseGranted = remember(context, permissionRefresh) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    val hasLocationPermission = fineGranted || coarseGranted

    // Memeriksa apakah Android masih mengizinkan dialog permission ditampilkan.
    val shouldShowRationale = remember(
        activity,
        permissionRefresh,
        permissionRequestAttempted
    ) {
        activity != null && (
                ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) ||
                        ActivityCompat.shouldShowRequestPermissionRationale(
                            activity,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                )
    }

    // Launcher untuk meminta izin lokasi.
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->

        val finePermissionGranted =
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true

        val coarsePermissionGranted =
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        permissionRequestAttempted = true
        permissionRefresh++

        if (finePermissionGranted || coarsePermissionGranted) {
            permissionDenied = false

            // Jika izin berhasil diberikan, ambil lokasi.
            viewModel.refreshLocation()
        } else {
            permissionDenied = true
        }
    }

    // Memperbarui status izin ketika pengguna kembali dari pengaturan aplikasi.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionRefresh++
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Membuka halaman pengaturan izin aplikasi.
    fun openAppSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        )

        context.startActivity(intent)
    }

    // Mengatur tindakan tombol utama.
    fun requestOrRefreshLocation() {
        if (hasLocationPermission) {
            // Izin sudah tersedia, langsung ambil lokasi.
            permissionDenied = false
            viewModel.refreshLocation()
        } else {
            // Izin belum tersedia.
            if (permissionRequestAttempted && !shouldShowRationale) {
                // Android kemungkinan sudah tidak menampilkan dialog izin.
                // Arahkan pengguna ke pengaturan aplikasi.
                openAppSettings()
            } else {
                // Minta izin lokasi kembali.
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Location Services",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "Gunakan fitur ini untuk mendapatkan koordinat lokasi perangkat.",
            style = MaterialTheme.typography.bodyMedium
        )

        // Menampilkan status izin lokasi.
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Status Permission",
                    style = MaterialTheme.typography.titleMedium
                )

                when {
                    fineGranted -> {
                        Text("Precise Location: Diizinkan")
                    }

                    coarseGranted -> {
                        Text("Approximate Location: Diizinkan")
                    }

                    else -> {
                        Text("Location Permission: Belum diberikan")
                    }
                }
            }
        }

        // Jika izin belum diberikan, tampilkan informasi dan tombol permintaan izin.
        if (!hasLocationPermission) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (permissionDenied) {
                            "Akses Lokasi Ditolak"
                        } else {
                            "Izin Lokasi Dibutuhkan"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = if (permissionDenied) {
                            "Aplikasi belum mendapatkan izin lokasi. Kamu dapat mencoba meminta izin kembali."
                        } else {
                            "Berikan izin lokasi agar aplikasi dapat mengambil koordinat perangkat."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Button(
                        onClick = {
                            requestOrRefreshLocation()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = when {
                                permissionRequestAttempted && !shouldShowRationale ->
                                    "Buka Pengaturan Izin"

                                permissionDenied ->
                                    "Minta Izin Lagi"

                                else ->
                                    "Minta Izin Lokasi"
                            }
                        )
                    }
                }
            }

        } else {

            // Jika izin tersedia, tampilkan tombol untuk mengambil atau memperbarui lokasi.
            Button(
                onClick = {
                    requestOrRefreshLocation()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ambil / Perbarui Lokasi")
            }

            when (val state = uiState) {

                is LocationUiState.Idle -> {
                    Text(
                        text = "Tekan tombol di atas untuk mengambil lokasi perangkat."
                    )
                }

                is LocationUiState.Loading -> {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator()

                        Text("Sedang mengambil lokasi...")
                    }
                }

                is LocationUiState.Success -> {
                    LocationResultCard(
                        location = state.location,
                        updatedAt = state.updatedAt,
                        isPrecise = fineGranted
                    )
                }

                is LocationUiState.Error -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Gagal Mengambil Lokasi",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(state.message)

                            Button(
                                onClick = {
                                    requestOrRefreshLocation()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationResultCard(
    location: DeviceLocation,
    updatedAt: Long,
    isPrecise: Boolean
) {
    val dateFormat = remember {
        SimpleDateFormat(
            "dd MMMM yyyy, HH:mm:ss",
            Locale("id", "ID")
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Lokasi Berhasil Didapatkan",
                style = MaterialTheme.typography.titleMedium
            )

            Text("Jenis Lokasi: ${if (isPrecise) "Precise" else "Approximate"}")

            Text("Latitude: ${location.latitude}")

            Text("Longitude: ${location.longitude}")

            Text(
                text = "Akurasi: ${
                    location.accuracy?.let { "$it meter" } ?: "Tidak tersedia"
                }"
            )

            Text(
                text = "Terakhir diperbarui: ${
                    dateFormat.format(Date(updatedAt))
                }"
            )
        }
    }
}

// Mengambil Activity dari Context agar dapat memeriksa rationale permission.
private tailrec fun Context.findActivity(): Activity? {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
