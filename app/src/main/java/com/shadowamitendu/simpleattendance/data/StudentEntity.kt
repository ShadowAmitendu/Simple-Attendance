package com.shadowamitendu.simpleattendance.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AttendanceStatus {
    PRESENT,
    ABSENT,
    LEFT // Left early during the day's classes
}

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey
    val roll: String,
    val name: String,
    @Deprecated("Use status == AttendanceStatus.PRESENT instead. Kept for backward compatibility.")
    val isPresent: Boolean = false,
    val status: AttendanceStatus = AttendanceStatus.ABSENT,
    val imageUri: String? = null,
    val course: String = "General",
    val batch: String = "General",
    val section: String = "Section A",
    val phone: String? = null,
    val parentPhone: String? = null,
    val email: String? = null,
    val isLeftCollege: Boolean = false, // Permanently left/withdrawn from college
    val leftCollegeReason: String? = null
)
