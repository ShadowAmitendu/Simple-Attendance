package com.shadowamitendu.simpleattendance

import android.content.ContentResolver
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowamitendu.simpleattendance.data.AttendanceStatus
import com.shadowamitendu.simpleattendance.data.StudentEntity
import com.shadowamitendu.simpleattendance.data.StudentRepository
import com.shadowamitendu.simpleattendance.data.SubjectEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.util.Date
import java.util.UUID

class MainViewModel(
    private val repository: StudentRepository,
    private val prefs: SharedPreferences
) : ViewModel() {

    private val _students = MutableStateFlow<List<StudentEntity>>(emptyList())
    val students: StateFlow<List<StudentEntity>> = _students.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredStudents: StateFlow<List<StudentEntity>> =
        combine(_students, _searchQuery) { list, query ->
            if (query.isBlank()) list
            else list.filter {
                it.name.contains(query, ignoreCase = true) || it.roll.contains(
                    query,
                    ignoreCase = true
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedDate = MutableStateFlow(Date())
    val selectedDate: StateFlow<Date> = _selectedDate.asStateFlow()

    private val _selectedRolls = MutableStateFlow<Set<String>>(emptySet())
    val selectedRolls: StateFlow<Set<String>> = _selectedRolls.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _isLoaded = MutableStateFlow(false)
    val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

    // Update States
    private val _latestVersion = MutableStateFlow<String?>(null)
    val latestVersion = _latestVersion.asStateFlow()

    private val _isUpdateAvailable = MutableStateFlow(false)
    val isUpdateAvailable = _isUpdateAvailable.asStateFlow()

    private val _updateDescription = MutableStateFlow<String?>(null)
    val updateDescription = _updateDescription.asStateFlow()

    private val _downloadUrl = MutableStateFlow<String?>(null)
    val downloadUrl = _downloadUrl.asStateFlow()

    private val _isCheckingUpdate = MutableStateFlow(false)
    val isCheckingUpdate = _isCheckingUpdate.asStateFlow()

    private val _showOnboarding = MutableStateFlow(false)
    val showOnboarding = _showOnboarding.asStateFlow()

    // Settings
    private val _showProfilePictures = MutableStateFlow(prefs.getBoolean("show_profile_pictures", true))
    val showProfilePictures = _showProfilePictures.asStateFlow()

    private val _clearSelectionAfterAction = MutableStateFlow(prefs.getBoolean("clear_selection", true))
    val clearSelectionAfterAction = _clearSelectionAfterAction.asStateFlow()

    private val _forceDarkMode = MutableStateFlow(prefs.getBoolean("force_dark_mode", false))
    val forceDarkMode = _forceDarkMode.asStateFlow()

    private val _isBiometricEnabled = MutableStateFlow(prefs.getBoolean("biometric_enabled", false))
    val isBiometricEnabled = _isBiometricEnabled.asStateFlow()

    fun toggleProfilePictures() { 
        val newValue = !_showProfilePictures.value
        _showProfilePictures.value = newValue
        prefs.edit().putBoolean("show_profile_pictures", newValue).apply()
    }
    
    fun toggleClearSelection() { 
        val newValue = !_clearSelectionAfterAction.value
        _clearSelectionAfterAction.value = newValue
        prefs.edit().putBoolean("clear_selection", newValue).apply()
    }
    
    fun toggleForceDarkMode() { 
        val newValue = !_forceDarkMode.value
        _forceDarkMode.value = newValue
        prefs.edit().putBoolean("force_dark_mode", newValue).apply()
    }

    fun toggleBiometric() {
        val newValue = !_isBiometricEnabled.value
        _isBiometricEnabled.value = newValue
        prefs.edit().putBoolean("biometric_enabled", newValue).apply()
    }

    fun dismissOnboarding() { _showOnboarding.value = false }

    val subjects: StateFlow<List<String>> = repository.getAllSubjects()
        .map { list -> list.map { it.name } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var previousStudentsState: List<StudentEntity>? = null

    init {
        loadStudents()
    }

    fun loadStudents() {
        viewModelScope.launch {
            val list = repository.getAllStudents()
            _students.value = list
            _isLoaded.value = true
            
            // Show onboarding if no students exist (first time)
            if (list.isEmpty()) {
                _showOnboarding.value = true
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onDateSelected(date: Date) {
        _selectedDate.value = date
    }

    fun toggleAttendance(student: StudentEntity) {
        viewModelScope.launch {
            val nextStatus = when (student.status) {
                AttendanceStatus.ABSENT -> AttendanceStatus.PRESENT
                AttendanceStatus.PRESENT -> AttendanceStatus.ABSENT
                AttendanceStatus.LEFT -> AttendanceStatus.ABSENT
            }
            repository.updateStudent(
                student.copy(
                    status = nextStatus,
                    isPresent = nextStatus == AttendanceStatus.PRESENT
                )
            )
            loadStudents()
        }
    }

    fun setStatus(student: StudentEntity, status: AttendanceStatus) {
        viewModelScope.launch {
            repository.updateStudent(
                student.copy(
                    status = status,
                    isPresent = status == AttendanceStatus.PRESENT
                )
            )
            loadStudents()
        }
    }

    fun toggleSelection(roll: String) {
        _selectedRolls.update { current ->
            if (roll in current) current - roll else current + roll
        }
    }

    fun updateSelectionRange(rolls: List<String>, selected: Boolean) {
        _selectedRolls.update { current ->
            if (selected) current + rolls else current - rolls
        }
    }

    fun clearSelection() {
        _selectedRolls.value = emptySet()
    }

    fun deleteSelected(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val rollsToDelete = _selectedRolls.value
                _students.value.filter { it.roll in rollsToDelete }.forEach {
                    repository.deleteStudent(it)
                }
                loadStudents()
                onResult(true, "Selected students deleted")
                clearSelection()
            } catch (e: Exception) {
                onResult(false, "Failed to delete: ${e.message}")
            }
        }
    }

    fun markSelectedAsLeft(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val rollsToMark = _selectedRolls.value
                _students.value.filter { it.roll in rollsToMark }.forEach {
                    repository.updateStudent(
                        it.copy(
                            status = AttendanceStatus.LEFT,
                            isPresent = false
                        )
                    )
                }
                loadStudents()
                onResult(true, "Marked as Left")
                if (_clearSelectionAfterAction.value) {
                    clearSelection()
                }
            } catch (e: Exception) {
                onResult(false, "Failed: ${e.message}")
            }
        }
    }

    fun markSelectedAsPresent(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val rollsToMark = _selectedRolls.value
                _students.value.filter { it.roll in rollsToMark }.forEach {
                    repository.updateStudent(
                        it.copy(
                            status = AttendanceStatus.PRESENT,
                            isPresent = true
                        )
                    )
                }
                loadStudents()
                onResult(true, "Marked as Present")
                if (_clearSelectionAfterAction.value) {
                    clearSelection()
                }
            } catch (e: Exception) {
                onResult(false, "Failed: ${e.message}")
            }
        }
    }

    fun addStudent(
        roll: String,
        name: String,
        imageUri: String? = null,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val newStudent = StudentEntity(roll = roll, name = name, imageUri = imageUri)
                repository.insertStudent(newStudent)
                loadStudents()
                onResult(true, "Student added successfully")
            } catch (e: Exception) {
                onResult(false, "Failed to add student: ${e.message}")
            }
        }
    }

    fun updateStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.updateStudent(student)
            loadStudents()
        }
    }

    fun updateStudentImage(student: StudentEntity, imageUri: String?) {
        updateStudent(student.copy(imageUri = imageUri))
    }

    fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeStream(inputStream, null, options)
            inputStream.close()

            // Resize to reasonable profile size (e.g., 512x512 max)
            val reqWidth = 512
            val reqHeight = 512
            var inSampleSize = 1
            if (options.outHeight > reqHeight || options.outWidth > reqWidth) {
                val halfHeight = options.outHeight / 2
                val halfWidth = options.outWidth / 2
                while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                    inSampleSize *= 2
                }
            }

            val finalInputStream = context.contentResolver.openInputStream(uri)
            val finalOptions = BitmapFactory.Options().apply {
                this.inSampleSize = inSampleSize
            }
            val bitmap = BitmapFactory.decodeStream(finalInputStream, null, finalOptions)
            finalInputStream?.close()

            if (bitmap == null) return null

            val fileName = "profile_${UUID.randomUUID()}.jpg"
            val file = File(context.filesDir, fileName)
            val out = FileOutputStream(file)
            bitmap.compress(
                Bitmap.CompressFormat.JPEG,
                85,
                out
            ) // 85 quality is clean but compressed
            out.flush()
            out.close()
            bitmap.recycle()

            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun clearAllData(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteAll()
                _students.value = emptyList()
                onResult(true, "All data cleared successfully")
            } catch (e: Exception) {
                onResult(false, "Failed to clear data: ${e.message}")
            }
        }
    }

    fun resetAttendance(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val currentStudents = repository.getAllStudents()
                previousStudentsState = currentStudents.map { it.copy() }

                currentStudents.forEach { student ->
                    repository.updateStudent(
                        student.copy(
                            status = AttendanceStatus.ABSENT,
                            isPresent = false
                        )
                    )
                }
                loadStudents()
                onResult(true, "Attendance reset")
            } catch (e: Exception) {
                onResult(false, "Failed: ${e.message}")
            }
        }
    }

    fun undoReset() {
        viewModelScope.launch {
            previousStudentsState?.let { oldState ->
                oldState.forEach { student ->
                    repository.updateStudent(student)
                }
                loadStudents()
                previousStudentsState = null
            }
        }
    }

    fun deleteStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.deleteStudent(student)
            loadStudents()
        }
    }

    fun addSubject(name: String) {
        viewModelScope.launch {
            repository.insertSubject(SubjectEntity(name))
        }
    }

    fun deleteSubject(name: String) {
        viewModelScope.launch {
            repository.deleteSubject(name)
        }
    }

    fun triggerRefresh(onConfirmRequested: () -> Unit) {
        onConfirmRequested()
    }

    fun checkForUpdates(currentVersionName: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            _isCheckingUpdate.value = true
            try {
                val client = OkHttpClient()
                val request = Request.Builder()
                    .url("https://api.github.com/repos/ShadowAmitendu/Simple-Attendance/releases/latest")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) throw Exception("Unexpected code $response")

                    val body = response.body?.string() ?: throw Exception("Empty response body")
                    val json = Json { ignoreUnknownKeys = true }
                    val release = json.decodeFromString<GitHubRelease>(body)

                    val latestVer = release.tagName.replace("v", "")
                    _latestVersion.value = latestVer
                    _updateDescription.value = release.body
                    _downloadUrl.value = release.htmlUrl // Or find an APK in assets

                    // Simple semantic version comparison (v1.0.0 format)
                    val isNewer = compareVersions(latestVer, currentVersionName)
                    _isUpdateAvailable.value = isNewer

                    withContext(Dispatchers.Main) {
                        if (isNewer) {
                            onResult(true, "New version available: $latestVer")
                        } else {
                            onResult(false, "App is up to date")
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Failed to check for updates: ${e.message}")
                }
            } finally {
                _isCheckingUpdate.value = false
            }
        }
    }

    private fun compareVersions(latest: String, current: String): Boolean {
        val latestParts = latest.split(".").mapNotNull { it.toIntOrNull() }
        val currentParts = current.split(".").mapNotNull { it.toIntOrNull() }
        
        val size = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until size) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }

    @Serializable
    data class GitHubRelease(
        val tagName: String,
        val body: String,
        val htmlUrl: String
    )

    fun importCSV(uri: Uri, contentResolver: ContentResolver, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val inputStream = contentResolver.openInputStream(uri)
                val reader = BufferedReader(InputStreamReader(inputStream))
                val importedStudents = mutableListOf<StudentEntity>()
                var lineNumber = 0
                reader.lineSequence().forEach { line ->
                    lineNumber++
                    if (line.trim().isEmpty() || (lineNumber == 1 && (line.lowercase()
                            .contains("roll") || line.lowercase().contains("name")))
                    ) return@forEach
                    val parts = line.split(",")
                    if (parts.size >= 2) {
                        val roll = parts[0].trim()
                        val name = parts[1].trim()
                        if (roll.isNotEmpty() && name.isNotEmpty() && importedStudents.none { it.roll == roll }) {
                            importedStudents.add(StudentEntity(roll = roll, name = name))
                        }
                    }
                }
                if (importedStudents.isNotEmpty()) {
                    repository.deleteAll()
                    repository.insertAll(importedStudents)
                    val all = repository.getAllStudents()
                    withContext(Dispatchers.Main) {
                        _students.value = all
                        onResult(
                            true,
                            "CSV Imported Successfully (${importedStudents.size} students)"
                        )
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        onResult(
                            false,
                            "No valid student data found in CSV"
                        )
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { onResult(false, "CSV Import Failed: ${e.message}") }
            }
        }
    }
}
