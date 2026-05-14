package com.seed.app.navigation

sealed class AppDestination(val route: String) {
    data object Login : AppDestination("login")
    data object Tasks : AppDestination("tasks")
    data object Collection : AppDestination("collection/{taskId}") {
        fun route(taskId: String): String = "collection/$taskId"
    }

    data object Track : AppDestination("track/{taskId}") {
        fun route(taskId: String): String = "track/$taskId"
    }

    data object Sync : AppDestination("sync")
}
