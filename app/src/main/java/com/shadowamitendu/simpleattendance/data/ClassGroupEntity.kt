package com.shadowamitendu.simpleattendance.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing an academic group: Course (e.g. BCA, BBA, Class 10),
 * Batch/Year (e.g. 1st Year, 2024-2028), and Section (e.g. Section A, Section B).
 */
@Entity(
    tableName = "class_groups",
    indices = [
        Index(value = ["courseName", "batchName", "sectionName"], unique = true)
    ]
)
data class ClassGroupEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val courseName: String,
    val batchName: String,
    val sectionName: String
)
