package com.fitsync.app.navigation

enum class AppDestination(
    val route: String,
    val title: String,
) {
    HOME("home", "Home"),
    WORKOUT_PLAN("workout_plan", "Workout plan"),
    NUTRITION("nutrition", "Nutrition"),
    FAMILY("family", "Family"),
}
