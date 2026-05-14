package com.seed.app.navigation

import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavHostController
import androidx.navigation.navArgument
import com.seed.app.feature.auth.LoginScreen
import com.seed.app.feature.collection.CollectionScreen
import com.seed.app.feature.sync.SyncScreen
import com.seed.app.feature.task.TaskListScreen
import com.seed.app.feature.track.TrackScreen
import com.seed.core.data.AppContainer

@androidx.compose.runtime.Composable
fun AppNavHost(
    navController: NavHostController,
    container: AppContainer,
) {
    NavHost(
        navController = navController,
        startDestination = AppDestination.Login.route,
    ) {
        composable(AppDestination.Login.route) {
            LoginScreen(
                authRepository = container.authRepository,
                onLoginSuccess = {
                    navController.navigate(AppDestination.Tasks.route) {
                        popUpTo(AppDestination.Login.route) { inclusive = true }
                    }
                },
            )
        }

        composable(AppDestination.Tasks.route) {
            TaskListScreen(
                taskRepository = container.taskRepository,
                onOpenCollection = { taskId ->
                    navController.navigate(AppDestination.Collection.route(taskId))
                },
                onOpenTrack = { taskId ->
                    navController.navigate(AppDestination.Track.route(taskId))
                },
                onOpenSync = {
                    navController.navigate(AppDestination.Sync.route)
                },
            )
        }

        composable(
            route = AppDestination.Collection.route,
            arguments = listOf(navArgument("taskId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId").orEmpty()
            CollectionScreen(
                taskId = taskId,
                collectionRepository = container.collectionRepository,
                syncRepository = container.syncRepository,
                qrScannerGateway = container.qrScannerGateway,
                qrCodeRepository = container.qrCodeRepository,
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = AppDestination.Track.route,
            arguments = listOf(navArgument("taskId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId").orEmpty()
            TrackScreen(
                taskId = taskId,
                trackRepository = container.trackRepository,
                syncRepository = container.syncRepository,
                onBack = { navController.popBackStack() },
            )
        }

        composable(AppDestination.Sync.route) {
            SyncScreen(
                syncRepository = container.syncRepository,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
