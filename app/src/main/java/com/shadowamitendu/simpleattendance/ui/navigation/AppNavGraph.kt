package com.shadowamitendu.simpleattendance.ui.navigation

import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.shadowamitendu.simpleattendance.MainViewModel
import com.shadowamitendu.simpleattendance.ui.AttendanceScreen
import com.shadowamitendu.simpleattendance.ui.screens.AboutScreen
import com.shadowamitendu.simpleattendance.ui.screens.RollCallScreen
import com.shadowamitendu.simpleattendance.ui.screens.SettingsScreen
import com.shadowamitendu.simpleattendance.ui.screens.UpdateScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    viewModel: MainViewModel,
    onImportClick: () -> Unit,
    onExportPdfClick: (fileName: String, subject: String, primary: Int, secondary: Int, error: Int) -> Unit,
    onExportCsvClick: () -> Unit,
    onExportBackupClick: () -> Unit = {},
    onRestoreBackupClick: () -> Unit = {},
    onShowDatePicker: () -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Attendance.route,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { (it * 0.25f).toInt() },
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 400f)
            ) + fadeIn(animationSpec = tween(280))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { (-it * 0.2f).toInt() },
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 400f)
            ) + fadeOut(animationSpec = tween(200))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { (-it * 0.2f).toInt() },
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 400f)
            ) + fadeIn(animationSpec = tween(280))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { (it * 0.25f).toInt() },
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 400f)
            ) + fadeOut(animationSpec = tween(200))
        },
        modifier = modifier
    ) {
        composable(Screen.Attendance.route) {
            AttendanceScreen(
                viewModel = viewModel,
                onImportClick = onImportClick,
                onExportPdfClick = onExportPdfClick,
                onExportCsvClick = onExportCsvClick,
                onStartRollCall = { navController.navigate(Screen.RollCall.route) },
                onShowDatePicker = onShowDatePicker,
                onOpenDrawer = onOpenDrawer
            )
        }
        composable(
            route = Screen.RollCall.route,
            enterTransition = {
                slideInVertically(
                    initialOffsetY = { (it * 0.35f).toInt() },
                    animationSpec = spring(dampingRatio = 0.8f, stiffness = 380f)
                ) + fadeIn(animationSpec = tween(300)) + scaleIn(initialScale = 0.94f)
            },
            exitTransition = {
                slideOutVertically(
                    targetOffsetY = { (it * 0.35f).toInt() },
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f)
                ) + fadeOut(animationSpec = tween(250)) + scaleOut(targetScale = 0.94f)
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(250))
            },
            popExitTransition = {
                slideOutVertically(
                    targetOffsetY = { (it * 0.35f).toInt() },
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f)
                ) + fadeOut(animationSpec = tween(250)) + scaleOut(targetScale = 0.94f)
            }
        ) {
            RollCallScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onExportPdfClick = onExportPdfClick,
                onExportCsvClick = onExportCsvClick
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = viewModel,
                onOpenDrawer = onOpenDrawer,
                onExportBackupClick = onExportBackupClick,
                onRestoreBackupClick = onRestoreBackupClick,
                onNavigateToAbout = { navController.navigate(Screen.About.route) },
                onNavigateToUpdates = { navController.navigate(Screen.Updates.route) }
            )
        }
        composable(Screen.About.route) {
            AboutScreen(
                onOpenDrawer = onOpenDrawer
            )
        }
        composable(Screen.Updates.route) {
            UpdateScreen(
                viewModel = viewModel,
                onOpenDrawer = onOpenDrawer
            )
        }
    }
}
