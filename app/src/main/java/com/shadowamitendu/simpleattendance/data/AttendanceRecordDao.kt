package com.shadowamitendu.simpleattendance.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceRecordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecord(record: AttendanceRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<AttendanceRecordEntity>)

    @Query("SELECT * FROM attendance_records")
    fun getAllRecordsFlow(): Flow<List<AttendanceRecordEntity>>

    @Query("SELECT * FROM attendance_records")
    suspend fun getAllRecords(): List<AttendanceRecordEntity>

    @Query("SELECT * FROM attendance_records WHERE dateString = :dateString")
    fun getRecordsForDateFlow(dateString: String): Flow<List<AttendanceRecordEntity>>

    @Query("SELECT * FROM attendance_records WHERE dateString = :dateString")
    suspend fun getRecordsForDate(dateString: String): List<AttendanceRecordEntity>

    @Query("SELECT * FROM attendance_records WHERE studentRoll = :studentRoll")
    fun getRecordsForStudentFlow(studentRoll: String): Flow<List<AttendanceRecordEntity>>

    @Query("SELECT * FROM attendance_records WHERE studentRoll = :studentRoll")
    suspend fun getRecordsForStudent(studentRoll: String): List<AttendanceRecordEntity>

    @Query("SELECT DISTINCT dateString FROM attendance_records ORDER BY dateString DESC")
    fun getAllRecordedDatesFlow(): Flow<List<String>>

    @Query("DELETE FROM attendance_records WHERE dateString = :dateString")
    suspend fun deleteRecordsForDate(dateString: String)

    @Query("DELETE FROM attendance_records WHERE studentRoll = :studentRoll")
    suspend fun deleteRecordsForRoll(studentRoll: String)

    @Query("DELETE FROM attendance_records WHERE studentRoll IN (:studentRolls)")
    suspend fun deleteRecordsForRolls(studentRolls: List<String>)

    @Query("DELETE FROM attendance_records")
    suspend fun deleteAll()
}
