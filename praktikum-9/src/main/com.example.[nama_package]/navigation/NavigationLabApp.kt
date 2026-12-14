package com.example.praktikum9_jasonmanuel_245150201111050.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.example.praktikum9_jasonmanuel_245150201111050.Routes
import com.example.praktikum9_jasonmanuel_245150201111050.data.local.DatabaseProvider
import com.example.praktikum9_jasonmanuel_245150201111050.data.preferences.UserPreferencesRepository
import com.example.praktikum9_jasonmanuel_245150201111050.data.remote.RetrofitClient
import com.example.praktikum9_jasonmanuel_245150201111050.data.remote.StudentRemoteDataSource
import com.example.praktikum9_jasonmanuel_245150201111050.data.repository.DefaultStudentRepository
import com.example.praktikum9_jasonmanuel_245150201111050.data.repository.FavoriteRepository
import com.example.praktikum9_jasonmanuel_245150201111050.ui.detail.DetailViewModel
import com.example.praktikum9_jasonmanuel_245150201111050.ui.favorites.FavoritesViewModel
import com.example.praktikum9_jasonmanuel_245150201111050.ui.home.HomeViewModel
import com.example.praktikum9_jasonmanuel_245150201111050.ui.screen.AboutScreen
import com.example.praktikum9_jasonmanuel_245150201111050.ui.screen.DetailScreen
import com.example.praktikum9_jasonmanuel_245150201111050.ui.screen.FavoritesScreen
import com.example.praktikum9_jasonmanuel_245150201111050.ui.screen.HomeScreen
import com.example.praktikum9_jasonmanuel_245150201111050.ui.screen.ProfileScreen

@Composable
fun NavigationLabApp() {

    // Mengambil Context aplikasi
    val context = LocalContext.current.applicationContext

    // Membuat Remote Data Source untuk mengambil data dari API
    val remoteDataSource = remember {
        StudentRemoteDataSource(RetrofitClient.apiService)
    }

    // Membuat Repository untuk data mahasiswa dari API
    val studentRepository = remember {
        DefaultStudentRepository(remoteDataSource)
    }

    // Membuat database Room
    val database = remember {
        DatabaseProvider.getDatabase(context)
    }

    // Membuat Favorite Repository
    val favoriteRepository = remember(database) {
        FavoriteRepository(database.favoriteStudentDao())
    }

    // Membuat DataStore Repository
    val preferencesRepository = remember {
        UserPreferencesRepository(context)
    }

    // Membuat NavController
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {

        // HOME
        composable(route = Routes.HOME) {

            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.factory(
                    studentRepository,
                    preferencesRepository
                )
            )

            val homeUiState by homeViewModel.uiState.collectAsStateWithLifecycle()
            val searchQuery by homeViewModel.searchQuery.collectAsStateWithLifecycle()

            HomeScreen(
                uiState = homeUiState,
                searchQuery = searchQuery,

                onSearchQueryChange = homeViewModel::onSearchQueryChange,

                onOpenDetail = { id ->
                    navController.navigate(Routes.detail(id))
                },

                onOpenProfile = {
                    navController.navigate(Routes.PROFILE)
                },

                onOpenAbout = {
                    navController.navigate(Routes.ABOUT)
                },

                onOpenFavorites = {
                    navController.navigate(Routes.FAVORITES)
                },

                onRetry = homeViewModel::retry,

                onRefresh = homeViewModel::refresh
            )
        }

        // DETAIL
        composable(
            route = Routes.DETAIL,
            arguments = listOf(
                navArgument("studentId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val studentId =
                backStackEntry.arguments?.getInt("studentId") ?: -1

            val detailViewModel: DetailViewModel = viewModel(
                factory = DetailViewModel.factory(
                    studentRepository,
                    favoriteRepository
                )
            )

            // Memuat data mahasiswa berdasarkan ID
            LaunchedEffect(studentId) {
                detailViewModel.loadStudent(studentId)
            }

            val detailUiState by detailViewModel.uiState.collectAsStateWithLifecycle()

            DetailScreen(
                uiState = detailUiState,

                onToggleFavorite = detailViewModel::toggleFavorite,

                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // FAVORITES
        composable(route = Routes.FAVORITES) {

            val favoritesViewModel: FavoritesViewModel = viewModel(
                factory = FavoritesViewModel.factory(
                    favoriteRepository,
                    preferencesRepository
                )
            )

            val favoritesUiState by
            favoritesViewModel.uiState.collectAsStateWithLifecycle()

            FavoritesScreen(
                uiState = favoritesUiState,

                onOpenDetail = { id ->
                    navController.navigate(Routes.detail(id))
                },

                onToggleSortOrder = favoritesViewModel::toggleSortOrder,

                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // PROFILE
        composable(route = Routes.PROFILE) {
            ProfileScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // ABOUT
        composable(route = Routes.ABOUT) {
            AboutScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
