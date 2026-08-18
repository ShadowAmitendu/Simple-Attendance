package com.shadowamitendu.simpleattendance.ui.navigation

/**
 * Type-safe navigation routes for the app.
 */
sealed class Screen(val route: String) {
    data object Attendance : Screen("attendance")
    data object RollCall : Screen("roll_call")
    data object AddStudent : Screen("add_student")
    data object Settings : Screen("settings")
    data object About : Screen("about")
    data object Updates : Screen("updates")
}
