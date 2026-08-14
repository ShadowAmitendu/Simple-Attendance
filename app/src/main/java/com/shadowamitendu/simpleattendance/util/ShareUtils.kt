package com.shadowamitendu.simpleattendance.util

import android.content.Context
import android.content.Intent
import com.shadowamitendu.simpleattendance.data.AttendanceStatus
import com.shadowamitendu.simpleattendance.data.StudentEntity
import java.util.Locale

object ShareUtils {

    fun shareAttendanceSummary(
        context: Context,
        students: List<StudentEntity>,
        dateText: String,
        subject: String = ""
    ) {
        val total = students.size
        val present = students.count { it.status == AttendanceStatus.PRESENT }
        val absent = students.count { it.status == AttendanceStatus.ABSENT }
        val left = students.count { it.status == AttendanceStatus.LEFT }
        val rate = if (total > 0) (present * 100f / total) else 0f

        val absentRolls = students
            .filter { it.status == AttendanceStatus.ABSENT }
            .map { it.roll }

        val leftRolls = students
            .filter { it.status == AttendanceStatus.LEFT }
            .map { it.roll }

        val builder = StringBuilder()
        builder.append("📊 *Attendance Report* — $dateText\n")
        if (subject.isNotBlank()) {
            builder.append("📚 *Subject:* $subject\n")
        }
        builder.append("━━━━━━━━━━━━━━━━━━━\n")
        builder.append("👥 *Total Students:* $total\n")
        builder.append(
            "✅ *Present:* $present (${
                String.format(
                    Locale.getDefault(),
                    "%.1f%%",
                    rate
                )
            })\n"
        )
        builder.append("❌ *Absent:* $absent\n")
        if (left > 0) {
            builder.append("🚪 *Left:* $left\n")
        }
        builder.append("━━━━━━━━━━━━━━━━━━━\n")

        if (absentRolls.isNotEmpty()) {
            builder.append("\n⚠️ *Absent Roll Nos:*\n")
            builder.append(absentRolls.joinToString(", "))
            builder.append("\n")
        }

        if (leftRolls.isNotEmpty()) {
            builder.append("\n🚪 *Left Early Roll Nos:*\n")
            builder.append(leftRolls.joinToString(", "))
            builder.append("\n")
        }

        builder.append("\n_Generated via Simple Attendance_")

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, builder.toString())
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Share Attendance Summary")
        context.startActivity(shareIntent)
    }
}
