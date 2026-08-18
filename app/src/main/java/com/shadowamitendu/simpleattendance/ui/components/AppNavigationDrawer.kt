package com.shadowamitendu.simpleattendance.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TableView
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.DrawerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shadowamitendu.simpleattendance.ui.navigation.Screen
import com.shadowamitendu.simpleattendance.ui.theme.expressiveBounce
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AppNavigationDrawer(
    drawerState: DrawerState,
    selectedDate: Date,
    currentRoute: String,
    onNavigateToRoute: (String) -> Unit,
    onStartRollCall: () -> Unit = {},
    onExportPdf: () -> Unit = {},
    onExportCsv: () -> Unit = {},
    onImportCsv: () -> Unit = {},
    onRestartTour: () -> Unit = {},
    onShowDatePicker: () -> Unit = {},
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val shortDateFormat = SimpleDateFormat("MMM d", Locale.getDefault())

    val drawerItemColors = NavigationDrawerItemDefaults.colors(
        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
        selectedTextColor = MaterialTheme.colorScheme.onSecondaryContainer,
        selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
                drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.width(360.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 24.dp)
                ) {
                    // ── 1. Drawer Header ──────────────────────────────
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp, end = 20.dp, top = 26.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "SIMPLE ATTENDANCE",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.8.sp,
                                fontSize = 14.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Surface(
                            onClick = {
                                scope.launch { drawerState.close() }
                                onShowDatePicker()
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .height(34.dp)
                                .clip(CircleShape)
                                .expressiveBounce(pressedScale = 0.92f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = "Select Date",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = shortDateFormat.format(selectedDate),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                    )

                    // ── 2. Attendance Section ─────────────────────────
                    Text(
                        text = "ATTENDANCE",
                        style = MaterialTheme.typography.titleSmall.copy(letterSpacing = 1.2.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 28.dp, top = 16.dp, end = 28.dp, bottom = 8.dp)
                    )

                    val isAttendanceSelected = currentRoute == Screen.Attendance.route
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = if (isAttendanceSelected) Icons.Filled.Checklist else Icons.Outlined.Checklist,
                                contentDescription = null
                            )
                        },
                        label = {
                            Text(
                                text = "Take Attendance",
                                fontWeight = if (isAttendanceSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        selected = isAttendanceSelected,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onNavigateToRoute(Screen.Attendance.route)
                        },
                        shape = CircleShape,
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(NavigationDrawerItemDefaults.ItemPadding)
                            .expressiveBounce(pressedScale = 0.98f)
                    )

                    val isRollCallSelected = currentRoute == Screen.RollCall.route
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = if (isRollCallSelected) Icons.Filled.PlayArrow else Icons.Outlined.PlayArrow,
                                contentDescription = null
                            )
                        },
                        label = { Text("Roll Call", fontWeight = FontWeight.Medium) },
                        selected = isRollCallSelected,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onStartRollCall()
                        },
                        shape = CircleShape,
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(NavigationDrawerItemDefaults.ItemPadding)
                            .expressiveBounce(pressedScale = 0.98f)
                    )

                    val isAddStudentSelected = currentRoute == Screen.AddStudent.route
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = if (isAddStudentSelected) Icons.Filled.PersonAdd else Icons.Outlined.PersonAdd,
                                contentDescription = null
                            )
                        },
                        label = {
                            Text(
                                text = "Add Student",
                                fontWeight = if (isAddStudentSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        selected = isAddStudentSelected,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onNavigateToRoute(Screen.AddStudent.route)
                        },
                        shape = CircleShape,
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(NavigationDrawerItemDefaults.ItemPadding)
                            .expressiveBounce(pressedScale = 0.98f)
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                    )

                    // ── 3. Reports & Data Section ─────────────────────
                    Text(
                        text = "REPORTS & DATA",
                        style = MaterialTheme.typography.titleSmall.copy(letterSpacing = 1.2.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 28.dp, top = 16.dp, end = 28.dp, bottom = 8.dp)
                    )

                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.PictureAsPdf,
                                contentDescription = null
                            )
                        },
                        label = { Text("Export PDF", fontWeight = FontWeight.Medium) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onExportPdf()
                        },
                        shape = CircleShape,
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(NavigationDrawerItemDefaults.ItemPadding)
                            .expressiveBounce(pressedScale = 0.98f)
                    )

                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.TableView,
                                contentDescription = null
                            )
                        },
                        label = { Text("Export Excel / CSV", fontWeight = FontWeight.Medium) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onExportCsv()
                        },
                        shape = CircleShape,
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(NavigationDrawerItemDefaults.ItemPadding)
                            .expressiveBounce(pressedScale = 0.98f)
                    )

                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.UploadFile,
                                contentDescription = null
                            )
                        },
                        label = { Text("Import Students", fontWeight = FontWeight.Medium) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onImportCsv()
                        },
                        shape = CircleShape,
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(NavigationDrawerItemDefaults.ItemPadding)
                            .expressiveBounce(pressedScale = 0.98f)
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                    )

                    // ── 4. Settings & App Section ─────────────────────
                    Text(
                        text = "SETTINGS & APP",
                        style = MaterialTheme.typography.titleSmall.copy(letterSpacing = 1.2.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 28.dp, top = 16.dp, end = 28.dp, bottom = 8.dp)
                    )

                    val isSettingsSelected = currentRoute == Screen.Settings.route
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = if (isSettingsSelected) Icons.Filled.Settings else Icons.Outlined.Settings,
                                contentDescription = null
                            )
                        },
                        label = {
                            Text(
                                text = "Settings",
                                fontWeight = if (isSettingsSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        selected = isSettingsSelected,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onNavigateToRoute(Screen.Settings.route)
                        },
                        shape = CircleShape,
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(NavigationDrawerItemDefaults.ItemPadding)
                            .expressiveBounce(pressedScale = 0.98f)
                    )

                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                                contentDescription = null
                            )
                        },
                        label = { Text("App Tour", fontWeight = FontWeight.Medium) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onRestartTour()
                        },
                        shape = CircleShape,
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(NavigationDrawerItemDefaults.ItemPadding)
                            .expressiveBounce(pressedScale = 0.98f)
                    )

                    val isUpdatesSelected = currentRoute == Screen.Updates.route
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = if (isUpdatesSelected) Icons.Filled.Update else Icons.Outlined.Update,
                                contentDescription = null
                            )
                        },
                        label = {
                            Text(
                                text = "Updates",
                                fontWeight = if (isUpdatesSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        selected = isUpdatesSelected,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onNavigateToRoute(Screen.Updates.route)
                        },
                        shape = CircleShape,
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(NavigationDrawerItemDefaults.ItemPadding)
                            .expressiveBounce(pressedScale = 0.98f)
                    )

                    val isAboutSelected = currentRoute == Screen.About.route
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = if (isAboutSelected) Icons.Filled.Info else Icons.Outlined.Info,
                                contentDescription = null
                            )
                        },
                        label = {
                            Text(
                                text = "About",
                                fontWeight = if (isAboutSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        selected = isAboutSelected,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onNavigateToRoute(Screen.About.route)
                        },
                        shape = CircleShape,
                        colors = drawerItemColors,
                        modifier = Modifier
                            .padding(NavigationDrawerItemDefaults.ItemPadding)
                            .expressiveBounce(pressedScale = 0.98f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        },
        content = content
    )
}
