package com.shadowamitendu.simpleattendance.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AttendanceStatus {
    PRESENT, ABSENT, LEFT
}

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey
    val roll: String,
    val name: String,
    var isPresent: Boolean = false, // Keep for backward compatibility/simple toggle
    var status: AttendanceStatus = AttendanceStatus.ABSENT,
    var imageUri: String? = null
)
