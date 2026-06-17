package com.example.lab7.navigation

// Task 5 — Navigation graph kept identical to Lab5; ViewModel has no access to these routes
sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object EnterName  : Screen("enter_name")
    object Main       : Screen("main/{userName}") {
        fun createRoute(userName: String) = "main/$userName"
    }
}

sealed class TabScreen(val route: String) {
    object List    : TabScreen("list")
    object Grid    : TabScreen("grid")
    object Profile : TabScreen("profile")
}

sealed class NestedScreen(val route: String) {
    object Detail : NestedScreen("detail/{itemId}") {
        fun createRoute(itemId: Int) = "detail/$itemId"
    }
}
