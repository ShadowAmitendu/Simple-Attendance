package com.shadowamitendu.simpleattendance.util

import android.content.ContentResolver
import android.net.Uri
import com.shadowamitendu.simpleattendance.data.AttendanceRecordEntity
import com.shadowamitendu.simpleattendance.data.AttendanceStatus
import com.shadowamitendu.simpleattendance.data.StudentEntity
import com.shadowamitendu.simpleattendance.data.StudentRepository
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter

object BackupManager {

    data class BackupData(
        val students: List<StudentEntity>,
        val subjects: List<String>,
        val records: List<AttendanceRecordEntity>
    )

    suspend fun createBackupJson(repository: StudentRepository): String {
        val students = repository.getAllStudents()
        val subjects = repository.getAllSubjectsList()
        val records = repository.getAllRecords()
        val json = JSONObject()

        json.put("appName", "SimpleAttendance")
        json.put("backupVersion", 2)
        json.put("timestamp", System.currentTimeMillis())

        // Students Array
        val studentsArray = JSONArray()
        students.forEach { s ->
            val obj = JSONObject()
            obj.put("roll", s.roll)
            obj.put("name", s.name)
            obj.put("status", s.status.name)
            obj.put("isPresent", s.status == AttendanceStatus.PRESENT)
            obj.put("course", s.course)
            obj.put("batch", s.batch)
            obj.put("section", s.section)
            if (s.phone != null) obj.put("phone", s.phone)
            if (s.parentPhone != null) obj.put("parentPhone", s.parentPhone)
            if (s.email != null) obj.put("email", s.email)
            if (s.imageUri != null) obj.put("imageUri", s.imageUri)
            obj.put("isLeftCollege", s.isLeftCollege)
            if (s.leftCollegeReason != null) obj.put("leftCollegeReason", s.leftCollegeReason)
            studentsArray.put(obj)
        }
        json.put("students", studentsArray)

        // Subjects Array
        val subjectsArray = JSONArray()
        subjects.forEach { sub ->
            subjectsArray.put(sub.name)
        }
        json.put("subjects", subjectsArray)

        // Records Array
        val recordsArray = JSONArray()
        records.forEach { r ->
            val obj = JSONObject()
            obj.put("studentRoll", r.studentRoll)
            obj.put("dateString", r.dateString)
            obj.put("status", r.status.name)
            obj.put("subject", r.subject)
            if (r.remark != null) obj.put("remark", r.remark)
            recordsArray.put(obj)
        }
        json.put("records", recordsArray)

        return json.toString(2)
    }

    fun exportBackupToUri(
        contentResolver: ContentResolver,
        uri: Uri,
        jsonString: String
    ) {
        val outputStream = contentResolver.openOutputStream(uri)
            ?: throw Exception("Unable to open backup file for writing")
        outputStream.use { stream ->
            BufferedWriter(OutputStreamWriter(stream)).use { writer ->
                writer.write(jsonString)
                writer.flush()
            }
        }
    }

    fun parseBackup(contentResolver: ContentResolver, uri: Uri): BackupData {
        val inputStream = contentResolver.openInputStream(uri)
            ?: throw Exception("Unable to open backup file for reading")

        val jsonString = inputStream.use { stream ->
            BufferedReader(InputStreamReader(stream)).use { reader ->
                reader.readText()
            }
        }

        val json = JSONObject(jsonString)
        if (!json.has("appName") || json.getString("appName") != "SimpleAttendance") {
            throw Exception("Invalid backup file: Not a Simple Attendance backup")
        }

        val studentsList = mutableListOf<StudentEntity>()
        if (json.has("students")) {
            val arr = json.getJSONArray("students")
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val roll = obj.getString("roll")
                val name = obj.getString("name")
                val statusStr = obj.optString("status", "ABSENT")
                val status = try {
                    AttendanceStatus.valueOf(statusStr)
                } catch (e: Exception) {
                    AttendanceStatus.ABSENT
                }
                val isPresent = obj.optBoolean("isPresent", status == AttendanceStatus.PRESENT)
                val imageUri = if (obj.has("imageUri")) obj.getString("imageUri") else null
                val course = obj.optString("course", "General")
                val batch = obj.optString("batch", "General")
                val section = obj.optString("section", "Section A")
                val phone = if (obj.has("phone")) obj.getString("phone") else null
                val parentPhone = if (obj.has("parentPhone")) obj.getString("parentPhone") else null
                val email = if (obj.has("email")) obj.getString("email") else null
                val isLeftCollege = obj.optBoolean("isLeftCollege", false)
                val leftCollegeReason =
                    if (obj.has("leftCollegeReason")) obj.getString("leftCollegeReason") else null

                studentsList.add(
                    StudentEntity(
                        roll = roll,
                        name = name,
                        status = status,
                        isPresent = isPresent,
                        imageUri = imageUri,
                        course = course,
                        batch = batch,
                        section = section,
                        phone = phone,
                        parentPhone = parentPhone,
                        email = email,
                        isLeftCollege = isLeftCollege,
                        leftCollegeReason = leftCollegeReason
                    )
                )
            }
        }

        val subjectsList = mutableListOf<String>()
        if (json.has("subjects")) {
            val arr = json.getJSONArray("subjects")
            for (i in 0 until arr.length()) {
                subjectsList.add(arr.getString(i))
            }
        }

        val recordsList = mutableListOf<AttendanceRecordEntity>()
        if (json.has("records")) {
            val arr = json.getJSONArray("records")
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val studentRoll = obj.getString("studentRoll")
                val dateString = obj.getString("dateString")
                val statusStr = obj.optString("status", "ABSENT")
                val status = try {
                    AttendanceStatus.valueOf(statusStr)
                } catch (e: Exception) {
                    AttendanceStatus.ABSENT
                }
                val subject = obj.optString("subject", "")
                val remark = if (obj.has("remark")) obj.getString("remark") else null

                recordsList.add(
                    AttendanceRecordEntity(
                        studentRoll = studentRoll,
                        dateString = dateString,
                        status = status,
                        subject = subject,
                        remark = remark
                    )
                )
            }
        }

        return BackupData(students = studentsList, subjects = subjectsList, records = recordsList)
    }
}
