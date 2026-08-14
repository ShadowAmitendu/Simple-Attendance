package com.shadowamitendu.simpleattendance

import android.content.ContentResolver
import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowamitendu.simpleattendance.data.AttendanceRecordEntity
import com.shadowamitendu.simpleattendance.data.AttendanceStatus
import com.shadowamitendu.simpleattendance.data.ClassGroupEntity
import com.shadowamitendu.simpleattendance.data.StudentAnalytics
import com.shadowamitendu.simpleattendance.data.StudentEntity
import com.shadowamitendu.simpleattendance.data.StudentRepository
import com.shadowamitendu.simpleattendance.data.SubjectEntity
import com.shadowamitendu.simpleattendance.util.BackupManager
import com.shadowamitendu.simpleattendance.util.CsvExporter
import com.shadowamitendu.simpleattendance.util.CsvImporter
import com.shadowamitendu.simpleattendance.util.ImageUtils
import com.shadowamitendu.simpleattendance.util.UpdateChecker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AttendanceFilter {
    ALL,
    DEFAULTERS,
    PRESENT_TODAY,
    ABSENT_TODAY,
    LEFT_EARLY,
    LEFT_COLLEGE
}

class MainViewModel(
    private val repository: StudentRepository,
    private val prefs: SharedPreferences
) : ViewModel() {

    private val dbDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    val students: StateFlow<List<StudentEntity>> = repository.getAllStudentsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAttendanceRecords: StateFlow<List<AttendanceRecordEntity>> =
        repository.getAllRecordsFlow()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allClassGroups: StateFlow<List<ClassGroupEntity>> = repository.getAllGroupsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Class / Batch / Section Filter States ─────────────────────────
    private val _selectedCourse =
        MutableStateFlow(prefs.getString("selected_course", "All") ?: "All")
    val selectedCourse: StateFlow<String> = _selectedCourse.asStateFlow()

    private val _selectedBatch = MutableStateFlow(prefs.getString("selected_batch", "All") ?: "All")
    val selectedBatch: StateFlow<String> = _selectedBatch.asStateFlow()

    private val _selectedSection =
        MutableStateFlow(prefs.getString("selected_section", "All") ?: "All")
    val selectedSection: StateFlow<String> = _selectedSection.asStateFlow()

    val availableCourses: StateFlow<List<String>> =
        combine(students, allClassGroups) { sList, gList ->
            val fromStudents = sList.map { it.course }
            val fromGroups = gList.map { it.courseName }
            val distinct =
                (fromStudents + fromGroups).filter { it.isNotBlank() && it != "All" }.distinct()
                    .sorted()
            listOf("All") + distinct
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("All"))

    val availableBatches: StateFlow<List<String>> =
        combine(students, allClassGroups, _selectedCourse) { sList, gList, course ->
            val fromStudents =
                sList.filter { course == "All" || it.course == course }.map { it.batch }
            val fromGroups =
                gList.filter { course == "All" || it.courseName == course }.map { it.batchName }
            val distinct =
                (fromStudents + fromGroups).filter { it.isNotBlank() && it != "All" }.distinct()
                    .sorted()
            listOf("All") + distinct
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("All"))

    val availableSections: StateFlow<List<String>> =
        combine(
            students,
            allClassGroups,
            _selectedCourse,
            _selectedBatch
        ) { sList, gList, course, batch ->
            val fromStudents = sList.filter {
                (course == "All" || it.course == course) && (batch == "All" || it.batch == batch)
            }.map { it.section }
            val fromGroups = gList.filter {
                (course == "All" || it.courseName == course) && (batch == "All" || it.batchName == batch)
            }.map { it.sectionName }
            val distinct =
                (fromStudents + fromGroups).filter { it.isNotBlank() && it != "All" }.distinct()
                    .sorted()
            listOf("All") + distinct
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("All"))

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _currentFilter = MutableStateFlow(AttendanceFilter.ALL)
    val currentFilter: StateFlow<AttendanceFilter> = _currentFilter.asStateFlow()

    private val _defaulterThreshold = MutableStateFlow(prefs.getFloat("defaulter_threshold", 75f))
    val defaulterThreshold: StateFlow<Float> = _defaulterThreshold.asStateFlow()

    val studentAnalytics: StateFlow<Map<String, StudentAnalytics>> =
        combine(students, allAttendanceRecords) { studentList, recordList ->
            val recordsByRoll = recordList.groupBy { it.studentRoll }
            studentList.associate { student ->
                val recs = recordsByRoll[student.roll] ?: emptyList()
                val total = recs.size
                val present = recs.count { it.status == AttendanceStatus.PRESENT }
                val absent = recs.count { it.status == AttendanceStatus.ABSENT }
                val left = recs.count { it.status == AttendanceStatus.LEFT }
                student.roll to StudentAnalytics(
                    student = student,
                    totalClasses = total,
                    presentCount = present,
                    absentCount = absent,
                    leftCount = left,
                    percentage = if (total > 0) (present * 100f / total) else 100f
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    private val activeGroupFilter =
        combine(_selectedCourse, _selectedBatch, _selectedSection) { c, b, s ->
            Triple(c, b, s)
        }

    val filteredStudents: StateFlow<List<StudentEntity>> =
        combine(
            students,
            _searchQuery,
            _currentFilter,
            activeGroupFilter,
            studentAnalytics
        ) { list, query, filter, group, analyticsMap ->
            val (course, batch, section) = group
            var result = list

            // Course filter
            if (course != "All") {
                result = result.filter { it.course.equals(course, ignoreCase = true) }
            }
            // Batch filter
            if (batch != "All") {
                result = result.filter { it.batch.equals(batch, ignoreCase = true) }
            }
            // Section filter
            if (section != "All") {
                result = result.filter { it.section.equals(section, ignoreCase = true) }
            }

            // Search query filter
            val trimmed = query.trim()
            if (trimmed.isNotEmpty()) {
                result = result.filter {
                    it.name.contains(trimmed, ignoreCase = true) ||
                            it.roll.contains(trimmed, ignoreCase = true) ||
                            it.section.contains(trimmed, ignoreCase = true)
                }
            }

            // Status / Defaulter filter
            when (filter) {
                AttendanceFilter.ALL -> result.filter { !it.isLeftCollege }
                AttendanceFilter.DEFAULTERS -> result.filter {
                    !it.isLeftCollege && (analyticsMap[it.roll]?.isDefaulter(_defaulterThreshold.value) == true)
                }

                AttendanceFilter.PRESENT_TODAY -> result.filter { !it.isLeftCollege && it.status == AttendanceStatus.PRESENT }
                AttendanceFilter.ABSENT_TODAY -> result.filter { !it.isLeftCollege && it.status == AttendanceStatus.ABSENT }
                AttendanceFilter.LEFT_EARLY -> result.filter { !it.isLeftCollege && it.status == AttendanceStatus.LEFT }
                AttendanceFilter.LEFT_COLLEGE -> result.filter { it.isLeftCollege }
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

    private val _pendingImportStudents = MutableStateFlow<List<StudentEntity>?>(null)
    val pendingImportStudents = _pendingImportStudents.asStateFlow()

    // Settings
    private val _showProfilePictures =
        MutableStateFlow(prefs.getBoolean("show_profile_pictures", true))
    val showProfilePictures = _showProfilePictures.asStateFlow()

    private val _clearSelectionAfterAction =
        MutableStateFlow(prefs.getBoolean("clear_selection", true))
    val clearSelectionAfterAction = _clearSelectionAfterAction.asStateFlow()

    private val _forceDarkMode = MutableStateFlow(prefs.getBoolean("force_dark_mode", false))
    val forceDarkMode = _forceDarkMode.asStateFlow()

    private val _dynamicColor = MutableStateFlow(prefs.getBoolean("dynamic_color", false))
    val dynamicColor = _dynamicColor.asStateFlow()

    private val _isBiometricEnabled = MutableStateFlow(prefs.getBoolean("biometric_enabled", false))
    val isBiometricEnabled = _isBiometricEnabled.asStateFlow()

    val subjects: StateFlow<List<String>> = repository.getAllSubjects()
        .map { list -> list.map { it.name } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var previousStudentsState: List<StudentEntity>? = null

    init {
        students.onEach { list ->
            if (!_isLoaded.value) {
                _isLoaded.value = true
            }
            // Start the interactive spotlight tour only after students are loaded/imported
            val hasCompletedTour = prefs.getBoolean("has_completed_tour", false)
            if (!hasCompletedTour && list.isNotEmpty() && !_showOnboarding.value) {
                _showOnboarding.value = true
            }
        }.launchIn(viewModelScope)
    }

    fun setSelectedGroup(course: String, batch: String, section: String) {
        _selectedCourse.value = course
        _selectedBatch.value = batch
        _selectedSection.value = section
        prefs.edit()
            .putString("selected_course", course)
            .putString("selected_batch", batch)
            .putString("selected_section", section)
            .apply()
    }

    fun addClassGroup(course: String, batch: String, section: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertClassGroup(
                ClassGroupEntity(
                    courseName = course.trim(),
                    batchName = batch.trim(),
                    sectionName = section.trim()
                )
            )
        }
    }

    fun deleteClassGroup(course: String, batch: String, section: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteClassGroup(course, batch, section)
        }
    }

    fun moveSelectedStudentsToSection(
        rolls: List<String>,
        newSection: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.updateStudentsSection(rolls, newSection.trim())
                withContext(Dispatchers.Main) {
                    onResult(true, "${rolls.size} students moved to $newSection")
                    if (_clearSelectionAfterAction.value) {
                        clearSelection()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Failed to move students: ${e.message}")
                }
            }
        }
    }

    fun moveSelectedStudentsToGroup(
        rolls: List<String>,
        newCourse: String,
        newBatch: String,
        newSection: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.updateStudentsGroup(
                    rolls,
                    newCourse.trim(),
                    newBatch.trim(),
                    newSection.trim()
                )
                withContext(Dispatchers.Main) {
                    onResult(
                        true,
                        "${rolls.size} students moved to $newCourse - $newBatch - $newSection"
                    )
                    if (_clearSelectionAfterAction.value) {
                        clearSelection()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Failed: ${e.message}")
                }
            }
        }
    }

    fun setFilter(filter: AttendanceFilter) {
        _currentFilter.value = filter
    }

    fun setDefaulterThreshold(threshold: Float) {
        _defaulterThreshold.value = threshold
        prefs.edit().putFloat("defaulter_threshold", threshold).apply()
    }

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

    fun toggleDynamicColor() {
        val newValue = !_dynamicColor.value
        _dynamicColor.value = newValue
        prefs.edit().putBoolean("dynamic_color", newValue).apply()
    }

    fun toggleBiometric() {
        val newValue = !_isBiometricEnabled.value
        _isBiometricEnabled.value = newValue
        prefs.edit().putBoolean("biometric_enabled", newValue).apply()
    }

    fun dismissOnboarding() {
        _showOnboarding.value = false
        prefs.edit().putBoolean("has_completed_tour", true).apply()
    }

    fun restartOnboarding() {
        _showOnboarding.value = true
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onDateSelected(date: Date) {
        _selectedDate.value = date
        syncAttendanceForDate(date)
    }

    private fun syncAttendanceForDate(date: Date) {
        viewModelScope.launch(Dispatchers.IO) {
            val dateStr = dbDateFormat.format(date)
            val records = repository.getRecordsForDate(dateStr)
            val recordMap = records.associateBy { it.studentRoll }

            val currentList = repository.getAllStudents()
            currentList.forEach { student ->
                val record = recordMap[student.roll]
                val status = record?.status ?: AttendanceStatus.ABSENT
                if (student.status != status) {
                    repository.updateStudent(
                        student.copy(
                            status = status,
                            isPresent = status == AttendanceStatus.PRESENT
                        )
                    )
                }
            }
        }
    }

    fun toggleAttendance(student: StudentEntity) {
        viewModelScope.launch(Dispatchers.IO) {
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
            repository.upsertRecord(
                AttendanceRecordEntity(
                    studentRoll = student.roll,
                    dateString = dbDateFormat.format(_selectedDate.value),
                    status = nextStatus
                )
            )
        }
    }

    fun setStatus(student: StudentEntity, status: AttendanceStatus) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateStudent(
                student.copy(
                    status = status,
                    isPresent = status == AttendanceStatus.PRESENT
                )
            )
            repository.upsertRecord(
                AttendanceRecordEntity(
                    studentRoll = student.roll,
                    dateString = dbDateFormat.format(_selectedDate.value),
                    status = status
                )
            )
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

    fun setSelectedRolls(rolls: Set<String>) {
        _selectedRolls.value = rolls
    }

    fun clearSelection() {
        _selectedRolls.value = emptySet()
    }

    fun deleteSelected(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val rollsToDelete = _selectedRolls.value.toList()
                if (rollsToDelete.isNotEmpty()) {
                    repository.deleteStudentsByRoll(rollsToDelete)
                }
                withContext(Dispatchers.Main) {
                    onResult(true, "Selected students deleted")
                    clearSelection()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Failed to delete: ${e.message}")
                }
            }
        }
    }

    fun markSelectedAsLeft(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val rollsToMark = _selectedRolls.value.toList()
                if (rollsToMark.isNotEmpty()) {
                    repository.updateStatusForRolls(rollsToMark, AttendanceStatus.LEFT)
                    val dateStr = dbDateFormat.format(_selectedDate.value)
                    val records = rollsToMark.map { roll ->
                        AttendanceRecordEntity(
                            studentRoll = roll,
                            dateString = dateStr,
                            status = AttendanceStatus.LEFT
                        )
                    }
                    repository.upsertRecords(records)
                }
                withContext(Dispatchers.Main) {
                    onResult(true, "Marked as Left")
                    if (_clearSelectionAfterAction.value) {
                        clearSelection()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Failed: ${e.message}")
                }
            }
        }
    }

    fun markSelectedAsPresent(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val rollsToMark = _selectedRolls.value.toList()
                if (rollsToMark.isNotEmpty()) {
                    repository.updateStatusForRolls(rollsToMark, AttendanceStatus.PRESENT)
                    val dateStr = dbDateFormat.format(_selectedDate.value)
                    val records = rollsToMark.map { roll ->
                        AttendanceRecordEntity(
                            studentRoll = roll,
                            dateString = dateStr,
                            status = AttendanceStatus.PRESENT
                        )
                    }
                    repository.upsertRecords(records)
                }
                withContext(Dispatchers.Main) {
                    onResult(true, "Marked as Present")
                    if (_clearSelectionAfterAction.value) {
                        clearSelection()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Failed: ${e.message}")
                }
            }
        }
    }

    fun markSelectedAsLeftCollege(
        isLeft: Boolean,
        reason: String? = null,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val rollsToUpdate = _selectedRolls.value.toList()
                if (rollsToUpdate.isNotEmpty()) {
                    val currentList = repository.getAllStudents()
                    currentList.filter { it.roll in rollsToUpdate }.forEach { student ->
                        repository.updateStudent(
                            student.copy(
                                isLeftCollege = isLeft,
                                leftCollegeReason = reason,
                                status = if (isLeft) AttendanceStatus.ABSENT else student.status
                            )
                        )
                    }
                }
                withContext(Dispatchers.Main) {
                    onResult(
                        true,
                        if (isLeft) "Marked as Left College" else "Reactivated student(s)"
                    )
                    clearSelection()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Failed: ${e.message}")
                }
            }
        }
    }

    fun setDailyLeftWithRemark(student: StudentEntity, remark: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateStudent(
                student.copy(
                    status = AttendanceStatus.LEFT,
                    isPresent = false
                )
            )
            repository.upsertRecord(
                AttendanceRecordEntity(
                    studentRoll = student.roll,
                    dateString = dbDateFormat.format(_selectedDate.value),
                    status = AttendanceStatus.LEFT,
                    remark = remark
                )
            )
        }
    }

    fun addStudent(
        roll: String,
        name: String,
        imageUri: String? = null,
        course: String = "General",
        batch: String = "General",
        section: String = "Section A",
        phone: String? = null,
        parentPhone: String? = null,
        email: String? = null,
        isLeftCollege: Boolean = false,
        leftCollegeReason: String? = null,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val newStudent = StudentEntity(
                    roll = roll.trim(),
                    name = name.trim(),
                    imageUri = imageUri,
                    course = course.trim().ifEmpty { "General" },
                    batch = batch.trim().ifEmpty { "General" },
                    section = section.trim().ifEmpty { "Section A" },
                    phone = phone?.trim(),
                    parentPhone = parentPhone?.trim(),
                    email = email?.trim(),
                    isLeftCollege = isLeftCollege,
                    leftCollegeReason = leftCollegeReason?.trim()
                )
                repository.insertStudent(newStudent)
                withContext(Dispatchers.Main) {
                    onResult(true, "Student added successfully")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Failed to add student: ${e.message}")
                }
            }
        }
    }

    fun updateStudent(student: StudentEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateStudent(student)
        }
    }

    fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
        return ImageUtils.saveImageToInternalStorage(context, uri)
    }

    fun clearAllData(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.deleteAll()
                withContext(Dispatchers.Main) {
                    onResult(true, "All data cleared successfully")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Failed to clear data: ${e.message}")
                }
            }
        }
    }

    fun resetAttendance(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val currentStudents = repository.getAllStudents()
                previousStudentsState = currentStudents.map { it.copy() }
                repository.resetAllAttendance()
                val dateStr = dbDateFormat.format(_selectedDate.value)
                repository.deleteRecordsForDate(dateStr)
                withContext(Dispatchers.Main) {
                    onResult(true, "Attendance reset")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Failed: ${e.message}")
                }
            }
        }
    }

    fun undoReset() {
        viewModelScope.launch(Dispatchers.IO) {
            previousStudentsState?.let { oldState ->
                repository.insertAll(oldState)
                val dateStr = dbDateFormat.format(_selectedDate.value)
                val records = oldState.map {
                    AttendanceRecordEntity(
                        studentRoll = it.roll,
                        dateString = dateStr,
                        status = it.status
                    )
                }
                repository.upsertRecords(records)
                previousStudentsState = null
            }
        }
    }

    fun deleteStudent(student: StudentEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteStudent(student)
        }
    }

    fun addSubject(name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertSubject(SubjectEntity(name.trim()))
        }
    }

    fun deleteSubject(name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteSubject(name)
        }
    }

    fun checkForUpdates(currentVersionName: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            _isCheckingUpdate.value = true
            try {
                val result = UpdateChecker.check(currentVersionName)
                _latestVersion.value = result.latestVersion
                _updateDescription.value = result.description
                _downloadUrl.value = result.downloadUrl
                _isUpdateAvailable.value = result.isUpdateAvailable

                if (result.isUpdateAvailable) {
                    onResult(true, "New version available: ${result.latestVersion}")
                } else {
                    onResult(false, "App is up to date")
                }
            } catch (e: Exception) {
                onResult(false, "Failed to check for updates: ${e.message}")
            } finally {
                _isCheckingUpdate.value = false
            }
        }
    }

    fun importCSV(uri: Uri, contentResolver: ContentResolver, onResult: (Boolean, String) -> Unit) {
        stageCsvImport(uri, contentResolver, onResult)
    }

    fun stageCsvImport(
        uri: Uri,
        contentResolver: ContentResolver,
        onResult: (Boolean, String) -> Unit
    ) {
        stageMultipleCsvImports(listOf(uri), contentResolver, onResult)
    }

    fun stageMultipleCsvImports(
        uris: List<Uri>,
        contentResolver: ContentResolver,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val allImportedStudents = mutableListOf<StudentEntity>()
                for (uri in uris) {
                    val list = CsvImporter.parseCsv(uri, contentResolver)
                    for (st in list) {
                        if (allImportedStudents.none { it.roll == st.roll }) {
                            allImportedStudents.add(st)
                        }
                    }
                }

                if (allImportedStudents.isNotEmpty()) {
                    _pendingImportStudents.value = allImportedStudents
                    withContext(Dispatchers.Main) {
                        onResult(
                            true,
                            "Parsed ${allImportedStudents.size} students across ${uris.size} file(s)."
                        )
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        onResult(
                            false,
                            "No valid student data found in selected CSV file(s)"
                        )
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "CSV Import Failed: ${e.message}")
                }
            }
        }
    }

    fun applyPendingImportWithClass(
        className: String,
        sectionName: String,
        replaceExisting: Boolean = false,
        onResult: (Boolean, String) -> Unit
    ) {
        val pending = _pendingImportStudents.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val finalCourse = className.trim().ifEmpty { "General" }
                val finalSection = sectionName.trim().ifEmpty { "Section A" }

                val updatedStudents = pending.map { student ->
                    student.copy(
                        course = finalCourse,
                        section = finalSection
                    )
                }

                if (replaceExisting) {
                    repository.deleteAll()
                }
                repository.insertAll(updatedStudents)

                // Select this classroom
                _selectedCourse.value = finalCourse
                _selectedSection.value = finalSection
                _pendingImportStudents.value = null

                withContext(Dispatchers.Main) {
                    onResult(
                        true,
                        "Successfully imported ${updatedStudents.size} students to $finalCourse • $finalSection"
                    )
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Failed to save classroom: ${e.message}")
                }
            }
        }
    }

    fun skipPendingImportClassroom(
        replaceExisting: Boolean = false,
        onResult: (Boolean, String) -> Unit
    ) {
        val pending = _pendingImportStudents.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (replaceExisting) {
                    repository.deleteAll()
                }
                repository.insertAll(pending)
                _pendingImportStudents.value = null
                withContext(Dispatchers.Main) {
                    onResult(true, "Imported ${pending.size} students")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Failed: ${e.message}")
                }
            }
        }
    }

    fun dismissPendingImport() {
        _pendingImportStudents.value = null
    }

    fun exportCSV(
        uri: Uri,
        contentResolver: ContentResolver,
        subject: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val currentList = filteredStudents.value
                val dateStr = dbDateFormat.format(_selectedDate.value)
                CsvExporter.exportAttendanceToCsv(
                    contentResolver = contentResolver,
                    uri = uri,
                    students = currentList,
                    date = dateStr,
                    subject = subject
                )
                withContext(Dispatchers.Main) {
                    onResult(true, "CSV Exported successfully")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "CSV Export failed: ${e.message}")
                }
            }
        }
    }

    fun exportBackup(
        uri: Uri,
        contentResolver: ContentResolver,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val jsonString = BackupManager.createBackupJson(repository)
                BackupManager.exportBackupToUri(contentResolver, uri, jsonString)
                withContext(Dispatchers.Main) {
                    onResult(true, "Backup exported successfully")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Backup failed: ${e.message}")
                }
            }
        }
    }

    fun restoreBackup(
        uri: Uri,
        contentResolver: ContentResolver,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val backupData = BackupManager.parseBackup(contentResolver, uri)
                repository.deleteAll()
                repository.insertAll(backupData.students)
                backupData.subjects.forEach { sub ->
                    repository.insertSubject(SubjectEntity(sub))
                }
                repository.upsertRecords(backupData.records)
                withContext(Dispatchers.Main) {
                    onResult(
                        true,
                        "Backup restored: ${backupData.students.size} students, ${backupData.records.size} records"
                    )
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Restore failed: ${e.message}")
                }
            }
        }
    }

    fun loadDemoClass(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val demoStudents = listOf(
                    StudentEntity(
                        roll = "101",
                        name = "Alex Johnson",
                        course = "BCA",
                        batch = "1st Year",
                        section = "Section A",
                        status = AttendanceStatus.PRESENT,
                        isPresent = true,
                        parentPhone = "+1234567890"
                    ),
                    StudentEntity(
                        roll = "102",
                        name = "Sophia Miller",
                        course = "BCA",
                        batch = "1st Year",
                        section = "Section A",
                        status = AttendanceStatus.PRESENT,
                        isPresent = true,
                        parentPhone = "+1234567891"
                    ),
                    StudentEntity(
                        roll = "103",
                        name = "Ethan Davis",
                        course = "BCA",
                        batch = "1st Year",
                        section = "Section A",
                        status = AttendanceStatus.ABSENT,
                        isPresent = false,
                        parentPhone = "+1234567892"
                    ),
                    StudentEntity(
                        roll = "104",
                        name = "Olivia Wilson",
                        course = "BCA",
                        batch = "1st Year",
                        section = "Section A",
                        status = AttendanceStatus.LEFT,
                        isPresent = false,
                        parentPhone = "+1234567893"
                    ),
                    StudentEntity(
                        roll = "105",
                        name = "Liam Brown",
                        course = "BCA",
                        batch = "1st Year",
                        section = "Section B",
                        status = AttendanceStatus.PRESENT,
                        isPresent = true,
                        parentPhone = "+1234567894"
                    ),
                    StudentEntity(
                        roll = "106",
                        name = "Emma Martinez",
                        course = "BBA",
                        batch = "1st Year",
                        section = "Section A",
                        status = AttendanceStatus.PRESENT,
                        isPresent = true,
                        parentPhone = "+1234567895"
                    )
                )
                repository.deleteAll()
                repository.insertAll(demoStudents)
                addClassGroup("BCA", "1st Year", "Section A")
                addClassGroup("BCA", "1st Year", "Section B")
                addClassGroup("BBA", "1st Year", "Section A")
                addSubject("Computer Networks")
                addSubject("Data Structures")
                addSubject("Database Systems")

                withContext(Dispatchers.Main) {
                    onResult(true, "Demo class loaded! Starting tour...")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Failed to load demo: ${e.message}")
                }
            }
        }
    }
}
