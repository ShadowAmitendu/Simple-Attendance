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
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.shadowamitendu.simpleattendance.data.AppDatabase
import com.shadowamitendu.simpleattendance.data.StudentRepository
import com.shadowamitendu.simpleattendance.ui.AttendanceScreen
import com.shadowamitendu.simpleattendance.ui.screens.AboutScreen
import com.shadowamitendu.simpleattendance.ui.screens.SettingsScreen
import com.shadowamitendu.simpleattendance.ui.screens.UpdateScreen
import com.shadowamitendu.simpleattendance.ui.theme.SimpleAttendanceTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels {
        val db = AppDatabase.getDatabase(this)
        val prefs = getSharedPreferences("attendance_prefs", MODE_PRIVATE)
        MainViewModelFactory(StudentRepository(db.studentDao(), db.subjectDao()), prefs)
    }

    private val pdfExporter = PdfExporter()
    private val dateFormatForFile = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
    private val folderDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // CSV File Picker
    private val csvPicker =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                result.data?.data?.let { uri ->
                    viewModel.importCSV(uri, contentResolver) { _, message ->
                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

    // Colors for PDF
    private var pendingPrimaryColor: Int = 0
    private var pendingSecondaryColor: Int = 0
    private var pendingErrorColor: Int = 0

    private var isUnlocked by mutableStateOf(false)

    companion object {
        private const val PERMISSION_REQUEST_CODE = 100
    }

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
            val forceDarkMode by viewModel.forceDarkMode.collectAsState()
            SimpleAttendanceTheme(darkTheme = forceDarkMode || androidx.compose.foundation.isSystemInDarkTheme()) {
                if (isUnlocked) {
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = "attendance",
                        enterTransition = { slideInHorizontally { it } + fadeIn() },
                        exitTransition = { slideOutHorizontally { -it } + fadeOut() },
                        popEnterTransition = { slideInHorizontally { -it } + fadeIn() },
                        popExitTransition = { slideOutHorizontally { it } + fadeOut() }
                    ) {
                        composable("attendance") {
                            AttendanceScreen(
                                viewModel = viewModel,
                                onImportClick = { openCsvPicker() },
                                onExportClick = { fileName, subject, primary, secondary, error ->
                                    pendingPrimaryColor = primary
                                    pendingSecondaryColor = secondary
                                    pendingErrorColor = error
                                    if (subject.isNotBlank()) {
                                        viewModel.addSubject(subject)
                                    }
                                    exportPdfDirectly(fileName, subject)
                                },
                                onShowDatePicker = { showDatePicker() },
                                onNavigateToSettings = { navController.navigate("settings") }
                            )
                        }
                        composable("settings") { 
                            SettingsScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onNavigateToAbout = { navController.navigate("about") },
                                onNavigateToUpdates = { navController.navigate("updates") }
                            ) 
                        }
                        composable("about") { AboutScreen(onBack = { navController.popBackStack() }) }
                        composable("updates") { UpdateScreen(viewModel = viewModel, onBack = { navController.popBackStack() }) }
                    }
                } else {
                    // Empty or loading state while waiting for biometric
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = androidx.compose.ui.Alignment.Center
                    ) {
                        // You could show a logo or message here
                    }
                }
            }
        }
    }

    private fun showBiometricPrompt() {
        val executor = ContextCompat.getMainExecutor(this)
        val biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    isUnlocked = true
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    if (errorCode == BiometricPrompt.ERROR_USER_CANCELED || errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                        finish()
                    }
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Simple Attendance")
            .setSubtitle("Authenticate to access your records")
            .setNegativeButtonText("Close App")
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    private fun openCsvPicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "*/*"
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
            if (subject.isNotBlank()) "${baseName}_$subject.pdf" else "$baseName.pdf"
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
                    activity = this,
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

    private fun showDatePicker() {
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Select Date")
            .setSelection(viewModel.selectedDate.value.time)
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            viewModel.onDateSelected(Date(selection))
        }

        datePicker.show(supportFragmentManager, "DATE_PICKER")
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
        MaterialAlertDialogBuilder(this)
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
