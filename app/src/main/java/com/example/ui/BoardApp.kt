package com.example.ui

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.PostCreateEditScreen
import com.example.ui.screens.PostDetailScreen
import com.example.ui.screens.PostListScreen
import com.example.viewmodel.BoardViewModel
import com.example.viewmodel.BoardViewModelFactory

@Composable
fun BoardApp(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val application = context.applicationContext as Application

    // Initialize the shared ViewModel with BoardViewModelFactory
    val viewModel: BoardViewModel = viewModel(
        factory = BoardViewModelFactory(application)
    )

    NavHost(
        navController = navController,
        startDestination = "list",
        modifier = modifier
    ) {
        // List of all posts Screen
        composable("list") {
            PostListScreen(
                viewModel = viewModel,
                onNavigateToDetail = { postId ->
                    navController.navigate("detail/$postId")
                },
                onNavigateToCreate = {
                    navController.navigate("create")
                }
            )
        }

        // Post Details Screen
        composable(
            route = "detail/{postId}",
            arguments = listOf(
                navArgument("postId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val postId = backStackEntry.arguments?.getInt("postId") ?: 0
            PostDetailScreen(
                postId = postId,
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToEdit = { editPostId ->
                    navController.navigate("edit/$editPostId")
                }
            )
        }

        // Write New Post Screen
        composable("create") {
            PostCreateEditScreen(
                postId = null,
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Edit Post Screen
        composable(
            route = "edit/{postId}",
            arguments = listOf(
                navArgument("postId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val postId = backStackEntry.arguments?.getInt("postId") ?: 0
            PostCreateEditScreen(
                postId = postId,
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
