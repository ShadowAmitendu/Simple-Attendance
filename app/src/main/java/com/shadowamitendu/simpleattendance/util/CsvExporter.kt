package com.shadowamitendu.simpleattendance.util

import android.content.ContentResolver
import android.net.Uri
import com.shadowamitendu.simpleattendance.data.StudentEntity
import java.io.BufferedWriter
import java.io.OutputStreamWriter

object CsvExporter {

    fun exportAttendanceToCsv(
        contentResolver: ContentResolver,
        uri: Uri,
        students: List<StudentEntity>,
        date: String,
        subject: String = ""
    ) {
        val outputStream = contentResolver.openOutputStream(uri)
            ?: throw Exception("Unable to open file for writing CSV")

        outputStream.use { stream ->
            BufferedWriter(OutputStreamWriter(stream)).use { writer ->
                // Metadata Header
                writer.write("Attendance Report")
                writer.newLine()
                writer.write("Date:,$date")
                writer.newLine()
                if (subject.isNotBlank()) {
                    writer.write("Subject:,$subject")
                    writer.newLine()
                }
                writer.newLine()

                // Column Headers
                writer.write("S.No,Roll No,Student Name,Status")
                writer.newLine()

                // Rows
                students.forEachIndexed { index, student ->
                    val escapedName =
                        if (student.name.contains(",") || student.name.contains("\"")) {
                            "\"${student.name.replace("\"", "\"\"")}\""
                        } else {
                            student.name
                        }
                    val statusText = when (student.status) {
                        com.shadowamitendu.simpleattendance.data.AttendanceStatus.PRESENT -> "Present"
                        com.shadowamitendu.simpleattendance.data.AttendanceStatus.ABSENT -> "Absent"
                        com.shadowamitendu.simpleattendance.data.AttendanceStatus.LEFT -> "Left"
                    }

                    writer.write("${index + 1},${student.roll},$escapedName,$statusText")
                    writer.newLine()
                }

                // Summary footer
                writer.newLine()
                val total = students.size
                val present =
                    students.count { it.status == com.shadowamitendu.simpleattendance.data.AttendanceStatus.PRESENT }
                val absent =
                    students.count { it.status == com.shadowamitendu.simpleattendance.data.AttendanceStatus.ABSENT }
                val left =
                    students.count { it.status == com.shadowamitendu.simpleattendance.data.AttendanceStatus.LEFT }
                val rate = if (total > 0) (present * 100f / total) else 0f

                writer.write("Total Students:,$total")
                writer.newLine()
                writer.write("Present:,$present")
                writer.newLine()
                writer.write("Absent:,$absent")
                writer.newLine()
                writer.write("Left:,$left")
                writer.newLine()
                writer.write(
                    "Attendance Rate:,\"${
                        String.format(
                            java.util.Locale.getDefault(),
                            "%.1f%%",
                            rate
                        )
                    }\""
                )
                writer.newLine()

                writer.flush()
            }
        }
    }
}
