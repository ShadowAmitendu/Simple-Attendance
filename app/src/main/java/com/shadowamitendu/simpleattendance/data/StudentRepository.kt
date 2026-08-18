package com.shadowamitendu.simpleattendance.data

import kotlinx.coroutines.flow.Flow

class StudentRepository(
    private val studentDao: StudentDao,
    private val subjectDao: SubjectDao,
    private val attendanceRecordDao: AttendanceRecordDao,
    private val classGroupDao: ClassGroupDao
) {

    fun getAllStudentsFlow(): Flow<List<StudentEntity>> = studentDao.getAllStudentsFlow()

    suspend fun getAllStudents(): List<StudentEntity> = studentDao.getAllStudents()

    suspend fun insertStudent(student: StudentEntity) {
        studentDao.insertStudent(student)
        // Ensure the course/batch/section is tracked in class_groups
        classGroupDao.insertGroup(
            ClassGroupEntity(
                courseName = student.course,
                batchName = student.batch,
                sectionName = student.section
            )
        )
    }

    suspend fun insertAll(students: List<StudentEntity>) {
        studentDao.insertAll(students)
        students.forEach { s ->
            classGroupDao.insertGroup(
                ClassGroupEntity(
                    courseName = s.course,
                    batchName = s.batch,
                    sectionName = s.section
                )
            )
        }
    }

    suspend fun updateStudent(student: StudentEntity) {
        studentDao.updateStudent(student)
        classGroupDao.insertGroup(
            ClassGroupEntity(
                courseName = student.course,
                batchName = student.batch,
                sectionName = student.section
            )
        )
    }

    suspend fun deleteStudent(student: StudentEntity) {
        studentDao.deleteStudent(student)
        attendanceRecordDao.deleteRecordsForRoll(student.roll)
    }

    suspend fun deleteStudentsByRoll(rolls: List<String>) {
        studentDao.deleteStudentsByRoll(rolls)
        attendanceRecordDao.deleteRecordsForRolls(rolls)
    }

    suspend fun updateStatusForRolls(rolls: List<String>, status: AttendanceStatus) {
        studentDao.updateStatusForRolls(
            rolls = rolls,
            status = status.name,
            isPresent = status == AttendanceStatus.PRESENT
        )
    }

    suspend fun updateStudentsSection(rolls: List<String>, newSection: String) {
        studentDao.updateStudentsSection(rolls, newSection)
    }

    suspend fun updateStudentsGroup(
        rolls: List<String>,
        newCourse: String,
        newBatch: String,
        newSection: String
    ) {
        studentDao.updateStudentsGroup(rolls, newCourse, newBatch, newSection)
        classGroupDao.insertGroup(
            ClassGroupEntity(
                courseName = newCourse,
                batchName = newBatch,
                sectionName = newSection
            )
        )
    }

    suspend fun resetAllAttendance() {
        studentDao.resetAllAttendance(
            status = AttendanceStatus.ABSENT.name,
            isPresent = false
        )
    }

    suspend fun deleteAll() {
        studentDao.deleteAll()
        attendanceRecordDao.deleteAll()
        classGroupDao.deleteAll()
    }

    // Subject operations
    fun getAllSubjects(): Flow<List<SubjectEntity>> = subjectDao.getAllSubjects()

    suspend fun getAllSubjectsList(): List<SubjectEntity> = subjectDao.getAllSubjectsList()

    suspend fun insertSubject(subject: SubjectEntity) {
        subjectDao.insertSubject(subject)
    }

    suspend fun deleteSubject(name: String) {
        subjectDao.deleteSubject(name)
    }

    // Historical Attendance Record operations
    fun getAllRecordsFlow(): Flow<List<AttendanceRecordEntity>> =
        attendanceRecordDao.getAllRecordsFlow()

    suspend fun getAllRecords(): List<AttendanceRecordEntity> =
        attendanceRecordDao.getAllRecords()

    fun getRecordsForDateFlow(dateString: String): Flow<List<AttendanceRecordEntity>> =
        attendanceRecordDao.getRecordsForDateFlow(dateString)

    suspend fun getRecordsForDate(dateString: String): List<AttendanceRecordEntity> =
        attendanceRecordDao.getRecordsForDate(dateString)

    fun getRecordsForStudentFlow(studentRoll: String): Flow<List<AttendanceRecordEntity>> =
        attendanceRecordDao.getRecordsForStudentFlow(studentRoll)

    suspend fun getRecordsForStudent(studentRoll: String): List<AttendanceRecordEntity> =
        attendanceRecordDao.getRecordsForStudent(studentRoll)

    fun getAllRecordedDatesFlow(): Flow<List<String>> =
        attendanceRecordDao.getAllRecordedDatesFlow()

    suspend fun upsertRecord(record: AttendanceRecordEntity) {
        attendanceRecordDao.upsertRecord(record)
    }

    suspend fun upsertRecords(records: List<AttendanceRecordEntity>) {
        attendanceRecordDao.upsertAll(records)
    }

    suspend fun deleteRecordsForDate(dateString: String) {
        attendanceRecordDao.deleteRecordsForDate(dateString)
    }

    // Class Group operations (Course, Batch, Section)
    fun getAllGroupsFlow(): Flow<List<ClassGroupEntity>> = classGroupDao.getAllGroupsFlow()

    suspend fun getAllGroups(): List<ClassGroupEntity> = classGroupDao.getAllGroups()

    fun getDistinctCoursesFlow(): Flow<List<String>> = classGroupDao.getDistinctCoursesFlow()

    fun getBatchesForCourseFlow(course: String): Flow<List<String>> =
        classGroupDao.getBatchesForCourseFlow(course)

    fun getSectionsForBatchFlow(course: String, batch: String): Flow<List<String>> =
        classGroupDao.getSectionsForBatchFlow(course, batch)

    suspend fun insertClassGroup(group: ClassGroupEntity) {
        classGroupDao.insertGroup(group)
    }

    suspend fun deleteClassGroup(course: String, batch: String, section: String) {
        classGroupDao.deleteGroup(course, batch, section)
    }

    suspend fun renameSection(oldSection: String, newSection: String) {
        studentDao.renameSection(oldSection, newSection)
        classGroupDao.renameSectionInGroups(oldSection, newSection)
    }

    suspend fun deleteSection(section: String) {
        studentDao.deleteSection(section)
        classGroupDao.deleteSectionFromGroups(section)
    }

    suspend fun addSection(section: String) {
        classGroupDao.insertGroup(
            ClassGroupEntity(
                courseName = "General",
                batchName = "General",
                sectionName = section.trim()
            )
        )
    }
}
