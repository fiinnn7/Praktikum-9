package com.example.pertemuan4

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pertemuan4.data.repository.DefaultStudentRepository
import com.example.pertemuan4.ui.detail.DetailViewModel
import com.example.pertemuan4.ui.home.HomeViewModel
import com.example.pertemuan4.ui.screens.AboutScreen
import ih.pam.tobearsitekturpapb.data.remote.RetrofitClient
import ih.pam.tobearsitekturpapb.data.remote.datasource.StudentRemoteDataSource
import ih.pam.tobearsitekturpapb.ui.screens.DetailScreen
import ih.pam.tobearsitekturpapb.ui.screens.HomeScreen
import ih.pam.tobearsitekturpapb.ui.screens.ProfileScreen

@Composable
fun NavigationLabApp() {

    val remoteDataSource = remember {
        StudentRemoteDataSource(RetrofitClient.apiService)
    }

    val repository = remember {
        DefaultStudentRepository(remoteDataSource)
    }

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {

        // HOME SCREEN
        composable(Routes.HOME) {

            val homeVM: HomeViewModel = viewModel(
                factory = HomeViewModel.factory(repository)
            )

            val homeUiState by homeVM.uiState
                .collectAsStateWithLifecycle()

            val searchQuery by homeVM.searchQuery
                .collectAsStateWithLifecycle()

            HomeScreen(
                uiState = homeUiState,
                searchQuery = searchQuery,

                onSearchQueryChange = homeVM::onSearchQueryChange,

                onStudentClick = { id ->
                    navController.navigate(Routes.detail(id))
                },

                onRetry = homeVM::retry,

                onRefresh = homeVM::refresh
            )
        }

        // DETAIL SCREEN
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

            val detailVM: DetailViewModel = viewModel(
                factory = DetailViewModel.factory(repository)
            )

            val detailUiState by detailVM.uiState
                .collectAsStateWithLifecycle()

            LaunchedEffect(studentId) {
                detailVM.loadStudent(studentId)
            }

            DetailScreen(
                onBack = {
                    navController.popBackStack()
                },
                uiState = detailUiState
            )
        }

        // PROFILE SCREEN
        composable(Routes.PROFILE) {
            ProfileScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // ABOUT SCREEN
        composable(Routes.ABOUT) {
            AboutScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}