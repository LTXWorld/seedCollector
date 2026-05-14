package com.seed.app

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.seed.app.navigation.AppNavHost
import com.seed.core.data.AppContainer

@Composable
fun SeedCollectApp(container: AppContainer) {
    val navController = rememberNavController()
    AppNavHost(
        navController = navController,
        container = container,
    )
}
