package com.shadowamitendu.simpleattendance.data

import kotlinx.coroutines.flow.Flow

class StudentRepository(
    private val studentDao: StudentDao,
    private val subjectDao: SubjectDao
) {

    suspend fun getAllStudents(): List<StudentEntity> {
        return studentDao.getAllStudents()
    }

    suspend fun insertStudent(student: StudentEntity) {
        studentDao.insertStudent(student)
    }

    suspend fun insertAll(students: List<StudentEntity>) {
        studentDao.insertAll(students)
    }

    suspend fun updateStudent(student: StudentEntity) {
        studentDao.updateStudent(student)
    }

    suspend fun deleteStudent(student: StudentEntity) {
        studentDao.deleteStudent(student)
    }

    suspend fun deleteAll() {
        studentDao.deleteAll()
    }

    // Subject operations
    fun getAllSubjects(): Flow<List<SubjectEntity>> = subjectDao.getAllSubjects()

    suspend fun insertSubject(subject: SubjectEntity) {
        subjectDao.insertSubject(subject)
    }

    suspend fun deleteSubject(name: String) {
        subjectDao.deleteSubject(name)
    }
}
