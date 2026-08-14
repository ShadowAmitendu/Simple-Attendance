package com.shadowamitendu.simpleattendance.data

data class StudentAnalytics(
    val student: StudentEntity,
    val totalClasses: Int = 0,
    val presentCount: Int = 0,
    val absentCount: Int = 0,
    val leftCount: Int = 0,
    val percentage: Float = if (totalClasses > 0) (presentCount * 100f / totalClasses) else 100f
) {
    fun isDefaulter(threshold: Float = 75f): Boolean {
        return totalClasses > 0 && percentage < threshold
    }
}
