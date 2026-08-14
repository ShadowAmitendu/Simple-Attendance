package com.shadowamitendu.simpleattendance.util

import android.content.ContentResolver
import android.net.Uri
import com.shadowamitendu.simpleattendance.data.StudentEntity
import java.io.BufferedReader
import java.io.InputStreamReader

object CsvImporter {

    /**
     * Parses a CSV file from a given content Uri into a list of StudentEntity objects.
     *
     * Supported column headers (case-insensitive, in any order):
     * - Roll / Roll No / ID / Student ID
     * - Name / Student Name / Full Name
     * - Section / Sec
     * - Class / Course / Grade / Department
     * - Batch / Year / Academic Year
     * - Phone / Parent Phone / Mobile / Contact
     * - Email / Student Email
     *
     * Fallback positional format (without headers):
     * 1. Roll, Name
     * 2. Roll, Name, Section
     * 3. Roll, Name, Section, Course, Batch, Phone, Email
     */
    fun parseCsv(uri: Uri, contentResolver: ContentResolver): List<StudentEntity> {
        val inputStream = contentResolver.openInputStream(uri) ?: return emptyList()
        val reader = BufferedReader(InputStreamReader(inputStream))
        val importedStudents = mutableListOf<StudentEntity>()
        val lines = reader.readLines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return emptyList()

        // 1. Detect if the first line is a header
        val firstLineParts = parseCsvLine(lines.first())
        val headerMap = mutableMapOf<String, Int>()

        var hasHeader = false
        firstLineParts.forEachIndexed { index, header ->
            val clean = header.trim().lowercase()
            when {
                clean in listOf(
                    "roll",
                    "roll no",
                    "roll_no",
                    "rollno",
                    "id",
                    "student id",
                    "student_id",
                    "s.no",
                    "reg no",
                    "registration no"
                ) -> {
                    headerMap["roll"] = index
                    hasHeader = true
                }

                clean in listOf(
                    "name",
                    "student name",
                    "student_name",
                    "full name",
                    "fullname"
                ) -> {
                    headerMap["name"] = index
                    hasHeader = true
                }

                clean in listOf("section", "sec") -> {
                    headerMap["section"] = index
                    hasHeader = true
                }

                clean in listOf("class", "course", "grade", "department", "dept") -> {
                    headerMap["course"] = index
                    hasHeader = true
                }

                clean in listOf("batch", "year", "academic year", "session") -> {
                    headerMap["batch"] = index
                    hasHeader = true
                }

                clean in listOf(
                    "phone",
                    "parent phone",
                    "parent_phone",
                    "mobile",
                    "contact",
                    "phone number"
                ) -> {
                    headerMap["phone"] = index
                    hasHeader = true
                }

                clean in listOf("email", "student email", "mail") -> {
                    headerMap["email"] = index
                    hasHeader = true
                }
            }
        }

        val dataLines = if (hasHeader) lines.drop(1) else lines

        for (line in dataLines) {
            val parts = parseCsvLine(line)
            if (parts.size < 2) continue

            val roll: String
            val name: String
            val section: String
            val course: String
            val batch: String
            val phone: String?
            val email: String?

            if (hasHeader && headerMap.containsKey("roll") && headerMap.containsKey("name")) {
                val rollIdx = headerMap["roll"] ?: 0
                val nameIdx = headerMap["name"] ?: 1
                if (rollIdx >= parts.size || nameIdx >= parts.size) continue

                roll = parts[rollIdx].trim()
                name = parts[nameIdx].trim()
                section =
                    headerMap["section"]?.let { if (it < parts.size && parts[it].isNotBlank()) parts[it].trim() else null }
                        ?: "Section A"
                course =
                    headerMap["course"]?.let { if (it < parts.size && parts[it].isNotBlank()) parts[it].trim() else null }
                        ?: "General"
                batch =
                    headerMap["batch"]?.let { if (it < parts.size && parts[it].isNotBlank()) parts[it].trim() else null }
                        ?: "General"
                phone =
                    headerMap["phone"]?.let { if (it < parts.size && parts[it].isNotBlank()) parts[it].trim() else null }
                email =
                    headerMap["email"]?.let { if (it < parts.size && parts[it].isNotBlank()) parts[it].trim() else null }
            } else {
                // Positional parsing
                roll = parts[0].trim()
                name = parts[1].trim()
                section =
                    if (parts.size >= 3 && parts[2].isNotBlank()) parts[2].trim() else "Section A"
                course =
                    if (parts.size >= 4 && parts[3].isNotBlank()) parts[3].trim() else "General"
                batch = if (parts.size >= 5 && parts[4].isNotBlank()) parts[4].trim() else "General"
                phone = if (parts.size >= 6 && parts[5].isNotBlank()) parts[5].trim() else null
                email = if (parts.size >= 7 && parts[6].isNotBlank()) parts[6].trim() else null
            }

            if (roll.isNotEmpty() && name.isNotEmpty() && importedStudents.none { it.roll == roll }) {
                importedStudents.add(
                    StudentEntity(
                        roll = roll,
                        name = name,
                        section = section,
                        course = course,
                        batch = batch,
                        phone = phone,
                        parentPhone = phone,
                        email = email
                    )
                )
            }
        }

        return importedStudents
    }

    /**
     * Splits CSV line taking into account quoted strings with commas.
     */
    private fun parseCsvLine(line: String): List<String> {
        val tokens = mutableListOf<String>()
        var inQuotes = false
        val currentToken = StringBuilder()

        for (ch in line) {
            when {
                ch == '\"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    tokens.add(currentToken.toString().trim().removeSurrounding("\""))
                    currentToken.clear()
                }

                else -> currentToken.append(ch)
            }
        }
        tokens.add(currentToken.toString().trim().removeSurrounding("\""))
        return tokens
    }
}
