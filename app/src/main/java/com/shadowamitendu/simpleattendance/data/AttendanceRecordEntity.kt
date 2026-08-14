package com.shadowamitendu.simpleattendance.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "attendance_records",
    indices = [
        Index(value = ["studentRoll", "dateString"], unique = true),
        Index(value = ["dateString"]),
        Index(value = ["studentRoll"])
    ]
)
data class AttendanceRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val studentRoll: String,
    val dateString: String,
    val status: AttendanceStatus = AttendanceStatus.ABSENT,
    val subject: String = "",
    val remark: String? = null // e.g. "Left after 2nd period", "Medical leave"
)
