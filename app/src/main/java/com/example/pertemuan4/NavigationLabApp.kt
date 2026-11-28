package com.example.pertemuan4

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
import com.example.pertemuan4.data.local.DatabaseProvider
import com.example.pertemuan4.data.preferences.UserPreferencesRepository
import com.example.pertemuan4.data.remote.RetrofitClient
import com.example.pertemuan4.data.remote.datasource.StudentRemoteDataSource
import com.example.pertemuan4.data.repository.DefaultStudentRepository
import com.example.pertemuan4.data.repository.FavoriteRepository
import com.example.pertemuan4.ui.detail.DetailViewModel
import com.example.pertemuan4.ui.favorites.FavoriteViewModel
import com.example.pertemuan4.ui.home.HomeViewModel
import com.example.pertemuan4.ui.screens.AboutScreen
import com.example.pertemuan4.ui.screens.DetailScreen
import com.example.pertemuan4.ui.screens.FavoriteScreen
import com.example.pertemuan4.ui.screens.HomeScreen
import com.example.pertemuan4.ui.screens.ProfileScreen

@Composable
fun NavigationLabApp() {
    val remoteDataSource = remember { StudentRemoteDataSource(RetrofitClient.apiService) }
    val repository = remember { DefaultStudentRepository(remoteDataSource) }
    val context = LocalContext.current
    val preferencesRepository = remember {
        UserPreferencesRepository(context.applicationContext)
    }
    val favoriteRepository = remember {
        FavoriteRepository(
            DatabaseProvider.getDatabase(
                context
            ).favoriteStudentDao()
        )
    }

    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            val homeVM: HomeViewModel = viewModel(
                factory = HomeViewModel.factory(repository, preferencesRepository)
            )

            val homeUiState by homeVM.uiState.collectAsStateWithLifecycle()
            val searchQuery by homeVM.searchQuery.collectAsStateWithLifecycle()

            LaunchedEffect(Unit) { homeVM.fetchAllStudents() }

            HomeScreen(
                uiState = homeUiState,
                onStudentClick = { id -> navController.navigate(Routes.detail(id)) },
                onRetry = homeVM::retry,
                searchQuery = searchQuery,
                onSearchQueryChange = homeVM::onSearchQueryChange,
                onRefresh = homeVM::refresh,
                onFavorite = { navController.navigate(Routes.FAVORITES) }
            )
        }
        composable(
            route = Routes.DETAIL,
            arguments = listOf(
                navArgument("studentId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val studentId =
                backStackEntry.arguments?.getInt("studentId") ?: 0

            val viewModelKita: DetailViewModel =
                viewModel(factory = DetailViewModel.factory(repository, favoriteRepository))

            val detailUiState by viewModelKita.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(studentId) {
                viewModelKita.loadStudent(studentId)
            }

            DetailScreen(
                onBack = { navController.popBackStack() },
                uiState = detailUiState,
                toggleFavorite = viewModelKita::toggleFavorite
            )
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.ABOUT) {
            AboutScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.FAVORITES){
            val favoriteVM: FavoriteViewModel = viewModel(
                factory = FavoriteViewModel.factory(favoriteRepository, preferencesRepository)
            )
            val favoriteUiState by favoriteVM.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(Unit){
                favoriteVM.fetchAllFavorites()
            }
            FavoriteScreen(
                uiState = favoriteUiState,
                onRetry = favoriteVM::fetchAllFavorites,
                onRefresh = favoriteVM::fetchAllFavorites,
                onBack = {navController.popBackStack()},
                onStudentClick = { id -> navController.navigate(Routes.detail(id)) },
                onSort = favoriteVM::changeSortOrder
            )
        }
    }
}