package com.shadowamitendu.simpleattendance.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.shadowamitendu.simpleattendance.MainViewModel
import com.shadowamitendu.simpleattendance.ui.AttendanceScreen
import com.shadowamitendu.simpleattendance.ui.screens.AboutScreen
import com.shadowamitendu.simpleattendance.ui.screens.AddStudentScreen
import com.shadowamitendu.simpleattendance.ui.screens.RollCallScreen
import com.shadowamitendu.simpleattendance.ui.screens.SettingsScreen
import com.shadowamitendu.simpleattendance.ui.screens.UpdateScreen
import com.shadowamitendu.simpleattendance.ui.theme.ExpressiveMotion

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
        enterTransition = { ExpressiveMotion.screenEnterTransition() },
        exitTransition = { ExpressiveMotion.screenExitTransition() },
        popEnterTransition = { ExpressiveMotion.screenPopEnterTransition() },
        popExitTransition = { ExpressiveMotion.screenPopExitTransition() },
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
            enterTransition = { ExpressiveMotion.modalEnterTransition() },
            exitTransition = { ExpressiveMotion.modalExitTransition() },
            popEnterTransition = { ExpressiveMotion.modalEnterTransition() },
            popExitTransition = { ExpressiveMotion.modalExitTransition() }
        ) {
            RollCallScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onExportPdfClick = onExportPdfClick,
                onExportCsvClick = onExportCsvClick
            )
        }
        composable(
            route = Screen.AddStudent.route,
            enterTransition = { ExpressiveMotion.modalEnterTransition() },
            exitTransition = { ExpressiveMotion.modalExitTransition() },
            popEnterTransition = { ExpressiveMotion.modalEnterTransition() },
            popExitTransition = { ExpressiveMotion.modalExitTransition() }
        ) {
            AddStudentScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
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
