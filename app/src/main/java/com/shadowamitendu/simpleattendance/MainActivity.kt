package com.shadowamitendu.simpleattendance

import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shadowamitendu.simpleattendance.ui.theme.expressiveBounce
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.shadowamitendu.simpleattendance.data.AppDatabase
import com.shadowamitendu.simpleattendance.data.StudentRepository
import com.shadowamitendu.simpleattendance.ui.components.AppNavigationDrawer
import com.shadowamitendu.simpleattendance.ui.components.ExportPdfBottomSheet
import com.shadowamitendu.simpleattendance.ui.navigation.AppNavGraph
import com.shadowamitendu.simpleattendance.ui.navigation.Screen
import com.shadowamitendu.simpleattendance.ui.theme.SimpleAttendanceTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : FragmentActivity() {

    private val viewModel: MainViewModel by viewModels {
        val db = AppDatabase.getDatabase(this)
        val prefs = getSharedPreferences("attendance_prefs", MODE_PRIVATE)
        MainViewModelFactory(
            StudentRepository(
                db.studentDao(),
                db.subjectDao(),
                db.attendanceRecordDao(),
                db.classGroupDao()
            ),
            prefs
        )
    }

    private val pdfExporter = PdfExporter()
    private val dateFormatForFile = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
    private val folderDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // CSV File Picker
    private val csvPicker =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val uris = mutableListOf<Uri>()
                result.data?.clipData?.let { clipData ->
                    for (i in 0 until clipData.itemCount) {
                        uris.add(clipData.getItemAt(i).uri)
                    }
                } ?: result.data?.data?.let { uri ->
                    uris.add(uri)
                }

                if (uris.isNotEmpty()) {
                    viewModel.importMultipleCsvFiles(uris, contentResolver) { _, message ->
                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

    // CSV Exporter
    private val csvExporterLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
            uri?.let {
                viewModel.exportCSV(it, contentResolver, "") { _, message ->
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                }
            }
        }

    // JSON Backup Exporter
    private val backupExportLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            uri?.let {
                viewModel.exportBackup(it, contentResolver) { _, message ->
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                }
            }
        }

    // JSON Backup Restorer
    private val backupRestoreLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let {
                viewModel.restoreBackup(it, contentResolver) { _, message ->
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                }
            }
        }

    // Colors for PDF
    private var pendingPrimaryColor: Int = 0
    private var pendingSecondaryColor: Int = 0
    private var pendingErrorColor: Int = 0

    private var isUnlocked by mutableStateOf(false)
    private var showDatePicker by mutableStateOf(false)

    companion object {
        private const val PERMISSION_REQUEST_CODE = 100
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        splashScreen.setKeepOnScreenCondition {
            !viewModel.isLoaded.value
        }

        enableEdgeToEdge()
        checkAndRequestPermissions()

        if (viewModel.isBiometricEnabled.value) {
            showBiometricPrompt()
        } else {
            isUnlocked = true
        }

        setContent {
            val themeMode by viewModel.themeMode.collectAsState()
            val dynamicColor by viewModel.dynamicColor.collectAsState()
            val themePreset by viewModel.themePreset.collectAsState()
            val amoledMode by viewModel.amoledMode.collectAsState()

            val isSystemDark = androidx.compose.foundation.isSystemInDarkTheme()
            val isDark = when (themeMode) {
                com.shadowamitendu.simpleattendance.ui.theme.ThemeMode.SYSTEM -> isSystemDark
                com.shadowamitendu.simpleattendance.ui.theme.ThemeMode.LIGHT -> false
                com.shadowamitendu.simpleattendance.ui.theme.ThemeMode.DARK -> true
            }

            SimpleAttendanceTheme(
                darkTheme = isDark,
                dynamicColor = dynamicColor,
                themePreset = themePreset,
                amoledMode = amoledMode
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (isUnlocked) {
                        val navController = rememberNavController()
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentRoute =
                            navBackStackEntry?.destination?.route ?: Screen.Attendance.route
                        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                        val scope = rememberCoroutineScope()
                        val selectedDate by viewModel.selectedDate.collectAsState()
                        val subjects by viewModel.subjects.collectAsState()

                        var showDrawerExportPdfSheet by remember { mutableStateOf(false) }
                        val drawerExportSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

                        BackHandler(drawerState.isOpen) {
                            scope.launch { drawerState.close() }
                        }

                        AppNavigationDrawer(
                            drawerState = drawerState,
                            selectedDate = selectedDate,
                            currentRoute = currentRoute,
                            onNavigateToRoute = { route ->
                                if (currentRoute != route) {
                                    navController.navigate(route) {
                                        popUpTo(Screen.Attendance.route) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            onStartRollCall = {
                                navController.navigate(Screen.RollCall.route)
                            },
                            onExportPdf = {
                                showDrawerExportPdfSheet = true
                            },
                            onExportCsv = {
                                csvExporterLauncher.launch(
                                    "Attendance_${
                                        dateFormatForFile.format(
                                            viewModel.selectedDate.value
                                        )
                                    }.csv"
                                )
                            },
                            onImportCsv = { openCsvPicker() },
                            onRestartTour = {
                                viewModel.restartOnboarding()
                                if (currentRoute != Screen.Attendance.route) {
                                    navController.navigate(Screen.Attendance.route)
                                }
                            },
                            onShowDatePicker = {
                                scope.launch { drawerState.close() }
                                showDatePicker = true
                            }
                        ) {
                            AppNavGraph(
                                navController = navController,
                                viewModel = viewModel,
                                onImportClick = { openCsvPicker() },
                                onExportPdfClick = { fileName, subject, primary, secondary, error ->
                                    pendingPrimaryColor = primary
                                    pendingSecondaryColor = secondary
                                    pendingErrorColor = error
                                    if (subject.isNotBlank()) {
                                        viewModel.addSubject(subject)
                                    }
                                    exportPdfDirectly(fileName, subject)
                                },
                                onExportCsvClick = {
                                    csvExporterLauncher.launch(
                                        "Attendance_${
                                            dateFormatForFile.format(
                                                viewModel.selectedDate.value
                                            )
                                        }.csv"
                                    )
                                },
                                onExportBackupClick = {
                                    backupExportLauncher.launch(
                                        "SimpleAttendance_Backup_${
                                            dateFormatForFile.format(
                                                Date()
                                            )
                                        }.json"
                                    )
                                },
                                onRestoreBackupClick = {
                                    backupRestoreLauncher.launch(arrayOf("application/json", "text/*"))
                                },
                                onShowDatePicker = { showDatePicker = true },
                                onOpenDrawer = { scope.launch { drawerState.open() } }
                            )
                        }

                        // Compose DatePickerDialog
                        if (showDatePicker) {
                            val datePickerState = rememberDatePickerState(
                                initialSelectedDateMillis = viewModel.selectedDate.value.time
                            )
                            DatePickerDialog(
                                onDismissRequest = { showDatePicker = false },
                                confirmButton = {
                                    TextButton(onClick = {
                                        datePickerState.selectedDateMillis?.let {
                                            viewModel.onDateSelected(Date(it))
                                        }
                                        showDatePicker = false
                                    }) {
                                        Text("OK")
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showDatePicker = false }) {
                                        Text("Cancel")
                                    }
                                }
                            ) {
                                DatePicker(state = datePickerState)
                            }
                        }

                        // Export PDF Bottom Sheet (triggered from Drawer)
                        if (showDrawerExportPdfSheet) {
                            ExportPdfBottomSheet(
                                initialFileName = "Attendance_${dateFormatForFile.format(selectedDate)}",
                                subjects = subjects,
                                sheetState = drawerExportSheetState,
                                onDismiss = { showDrawerExportPdfSheet = false },
                                onConfirm = { fileName, subject ->
                                    if (subject.isNotBlank()) {
                                        viewModel.addSubject(subject)
                                    }
                                    exportPdfDirectly(fileName, subject)
                                    showDrawerExportPdfSheet = false
                                }
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background)
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(96.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Fingerprint,
                                            contentDescription = "Fingerprint",
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(52.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                    text = "Simple Attendance",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Locked with Fingerprint Security",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(32.dp))
                                Button(
                                    onClick = { showBiometricPrompt() },
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth(0.75f)
                                        .height(52.dp)
                                        .expressiveBounce(pressedScale = 0.94f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Fingerprint,
                                        contentDescription = null,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Unlock with Fingerprint",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun showBiometricPrompt() {
        val executor = ContextCompat.getMainExecutor(this)
        val biometricPrompt = BiometricPrompt(
            this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    isUnlocked = true
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    // Keep isUnlocked = false so the user can tap the "Unlock with Fingerprint" button to re-trigger prompt
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Simple Attendance")
            .setSubtitle("Scan fingerprint to unlock")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                        BiometricManager.Authenticators.BIOMETRIC_WEAK
            )
            .setNegativeButtonText("Cancel")
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    private fun openCsvPicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "*/*"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            putExtra(
                Intent.EXTRA_MIME_TYPES,
                arrayOf("text/csv", "text/comma-separated-values", "application/vnd.ms-excel")
            )
        }
        csvPicker.launch(intent)
    }

    private fun exportPdfDirectly(requestedFileName: String? = null, subject: String = "") {
        val dateValue = viewModel.selectedDate.value
        val dateString = dateFormatForFile.format(dateValue)
        val folderDate = folderDateFormat.format(dateValue)

        val fileName = if (requestedFileName != null) {
            val baseName = if (requestedFileName.lowercase().endsWith(".pdf")) {
                requestedFileName.substring(0, requestedFileName.length - 4)
            } else {
                requestedFileName
            }
            if (subject.isNotBlank() && !baseName.contains(subject, ignoreCase = true)) {
                "${baseName}_$subject.pdf"
            } else {
                "$baseName.pdf"
            }
        } else {
            if (subject.isNotBlank()) "Attendance_${subject}_$dateString.pdf" else "Attendance_$dateString.pdf"
        }

        val relativePath = "Documents/Attendance/$folderDate"

        try {
            val uri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
                }
                contentResolver.insert(MediaStore.Files.getContentUri("external"), contentValues)
            } else {
                val documentsDir =
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
                val attendanceDir = java.io.File(documentsDir, "Attendance/$folderDate")
                if (!attendanceDir.exists()) attendanceDir.mkdirs()
                val file = java.io.File(attendanceDir, fileName)
                Uri.fromFile(file)
            }

            uri?.let {
                pdfExporter.exportAttendanceToUri(
                    contentResolver = contentResolver,
                    students = viewModel.students.value,
                    uri = it,
                    date = dateString,
                    subject = subject,
                    primaryColor = pendingPrimaryColor,
                    secondaryColor = pendingSecondaryColor,
                    errorColor = pendingErrorColor
                )
                Toast.makeText(
                    this,
                    "PDF saved to Documents/Attendance/$folderDate",
                    Toast.LENGTH_LONG
                ).show()

                // Open the PDF file
                val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(it, "application/pdf")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(Intent.createChooser(viewIntent, "Open PDF"))
            } ?: run {
                Toast.makeText(this, "Failed to create file", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Log.e("PDF_EXPORT", "Error exporting PDF", e)
            Toast.makeText(this, "Export Failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun checkAndRequestPermissions() {
        val permissions = mutableListOf<String>()

        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                if (ContextCompat.checkSelfPermission(
                        this,
                        android.Manifest.permission.READ_MEDIA_IMAGES
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    permissions.add(android.Manifest.permission.READ_MEDIA_IMAGES)
                }
            }

            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                if (ContextCompat.checkSelfPermission(
                        this,
                        android.Manifest.permission.READ_EXTERNAL_STORAGE
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    permissions.add(android.Manifest.permission.READ_EXTERNAL_STORAGE)
                }
            }

            else -> {
                if (ContextCompat.checkSelfPermission(
                        this,
                        android.Manifest.permission.READ_EXTERNAL_STORAGE
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    permissions.add(android.Manifest.permission.READ_EXTERNAL_STORAGE)
                }
                if (ContextCompat.checkSelfPermission(
                        this,
                        android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    permissions.add(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                }
            }
        }

        if (permissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                this,
                permissions.toTypedArray(),
                PERMISSION_REQUEST_CODE
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) {
            showManageStoragePermissionDialog()
        }
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun showManageStoragePermissionDialog() {
        android.app.AlertDialog.Builder(this)
            .setTitle("Storage Access Required")
            .setMessage("This app needs access to manage all files to export PDFs.")
            .setPositiveButton("Grant Permission") { _, _ ->
                try {
                    val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                    intent.data = "package:$packageName".toUri()
                    startActivity(intent)
                } catch (_: Exception) {
                    val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                    startActivity(intent)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
