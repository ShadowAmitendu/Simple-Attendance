package com.shadowamitendu.simpleattendance.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(students: List<StudentEntity>)

    @Query("SELECT * FROM students")
    fun getAllStudentsFlow(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students")
    suspend fun getAllStudents(): List<StudentEntity>

    @Query("SELECT * FROM students WHERE course = :course AND batch = :batch AND section = :section")
    fun getStudentsByGroupFlow(
        course: String,
        batch: String,
        section: String
    ): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE course = :course AND batch = :batch")
    fun getStudentsByCourseAndBatchFlow(course: String, batch: String): Flow<List<StudentEntity>>

    @Update
    suspend fun updateStudent(student: StudentEntity)

    @Delete
    suspend fun deleteStudent(student: StudentEntity)

    @Query("DELETE FROM students WHERE roll IN (:rolls)")
    suspend fun deleteStudentsByRoll(rolls: List<String>)

    @Query("UPDATE students SET status = :status, isPresent = :isPresent WHERE roll IN (:rolls)")
    suspend fun updateStatusForRolls(rolls: List<String>, status: String, isPresent: Boolean)

    @Query("UPDATE students SET section = :newSection WHERE roll IN (:rolls)")
    suspend fun updateStudentsSection(rolls: List<String>, newSection: String)

    @Query("UPDATE students SET section = :newSection WHERE section = :oldSection")
    suspend fun renameSection(oldSection: String, newSection: String)

    @Query("UPDATE students SET section = 'General' WHERE section = :section")
    suspend fun deleteSection(section: String)

    @Query("UPDATE students SET course = :newCourse, batch = :newBatch, section = :newSection WHERE roll IN (:rolls)")
    suspend fun updateStudentsGroup(
        rolls: List<String>,
        newCourse: String,
        newBatch: String,
        newSection: String
    )

    @Query("UPDATE students SET status = :status, isPresent = :isPresent")
    suspend fun resetAllAttendance(status: String = "ABSENT", isPresent: Boolean = false)

    @Query("DELETE FROM students")
    suspend fun deleteAll()
}
