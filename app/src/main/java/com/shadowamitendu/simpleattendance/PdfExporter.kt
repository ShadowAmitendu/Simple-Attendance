package com.shadowamitendu.simpleattendance

import android.app.Activity
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.graphics.toColorInt
import com.shadowamitendu.simpleattendance.data.StudentEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PdfExporter {

    fun exportAttendanceToUri(
        activity: Activity,
        students: List<StudentEntity>,
        uri: Uri,
        date: String,
        subject: String = "",
        primaryColor: Int = "#2E7D32".toColorInt(),
        secondaryColor: Int = "#4CAF50".toColorInt(),
        errorColor: Int = "#C62828".toColorInt()
    ) {
        val outputStream = activity.contentResolver.openOutputStream(uri)
            ?: throw Exception("Unable to open file for writing")

        val pdfDocument = PdfDocument()
        val pageWidth = 595   // A4 width
        val pageHeight = 842  // A4 height
        var pageNumber = 1

        // Use passed colors or modern defaults
        val textDark = "#212121".toColorInt()     // Dark gray
        val textLight = "#757575".toColorInt()    // Light gray
        val backgroundColor = "#F8F9FA".toColorInt() // Light background

        // Paint objects with modern styling
        val paintTitle = Paint().apply {
            textSize = 26f
            color = primaryColor
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val paintSubtitle = Paint().apply {
            textSize = 14f
            color = textLight
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
        }

        Paint().apply {
            textSize = 12f
            color = Color.WHITE
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val paintText = Paint().apply {
            textSize = 11f
            color = textDark
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
        }

        val paintPresent = Paint().apply {
            textSize = 11f
            color = primaryColor
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val paintAbsent = Paint().apply {
            textSize = 11f
            color = errorColor
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val paintLeft = Paint().apply {
            textSize = 11f
            color = textLight
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val paintStats = Paint().apply {
            textSize = 11f
            color = textLight
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
        }

        val paintFooter = Paint().apply {
            textSize = 10f
            color = textLight
            isAntiAlias = true
        }

        fun drawPageHeader(canvas: Canvas, pageNum: Int): Int {
            var y = 40

            // Title - Aligned with the content boxes (30f)
            canvas.drawText("ATTENDANCE REPORT", 30f, y + 20f, paintTitle)
            y += 45

            // Date and generation info - Only on first page, single line
            if (pageNum == 1) {
                val dateText = "Date: $date"
                canvas.drawText(dateText, 30f, y + 10f, paintSubtitle)

                val currentTime =
                    SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault()).format(Date())
                val genText = "Generated: $currentTime"
                val genTextWidth = paintSubtitle.measureText(genText)
                canvas.drawText(genText, pageWidth - 30f - genTextWidth, y + 10f, paintSubtitle)

                y += 25 // Spacing after date/time line

                if (subject.isNotBlank()) {
                    val subjectText = "Subject: $subject"
                    canvas.drawText(subjectText, 30f, y + 10f, paintSubtitle)
                    y += 25 // Additional spacing if subject exists
                }

                // Ensure enough space for the summary box
                if (y < 130) y = 130

                val presentCount =
                    students.count { it.status == com.shadowamitendu.simpleattendance.data.AttendanceStatus.PRESENT }
                val absentCount =
                    students.count { it.status == com.shadowamitendu.simpleattendance.data.AttendanceStatus.ABSENT }
                val leftCount =
                    students.count { it.status == com.shadowamitendu.simpleattendance.data.AttendanceStatus.LEFT }
                val totalStudents = students.size
                val attendanceRate =
                    if (totalStudents > 0) (presentCount * 100f / totalStudents) else 0f

                val statsRect = RectF(30f, y.toFloat(), pageWidth - 30f, y + 60f)
                val statsPaint = Paint().apply {
                    color = backgroundColor
                    style = Paint.Style.FILL
                }
                canvas.drawRoundRect(statsRect, 8f, 8f, statsPaint)

                val borderPaint = Paint().apply {
                    color = secondaryColor
                    style = Paint.Style.STROKE
                    strokeWidth = 2f
                }
                canvas.drawRoundRect(statsRect, 8f, 8f, borderPaint)

                val summaryPaint = Paint().apply {
                    textSize = 12f
                    color = primaryColor
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    isAntiAlias = true
                }
                canvas.drawText("SUMMARY", 50f, y + 20f, summaryPaint)

                val statsPaintGreen = Paint().apply {
                    textSize = 11f
                    color = primaryColor
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    isAntiAlias = true
                }

                val statsPaintRed = Paint().apply {
                    textSize = 11f
                    color = errorColor
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    isAntiAlias = true
                }

                canvas.drawText("Total: $totalStudents", 50f, y + 40f, paintStats)
                canvas.drawText("Present: $presentCount", 130f, y + 40f, statsPaintGreen)
                canvas.drawText("Absent: $absentCount", 220f, y + 40f, statsPaintRed)
                canvas.drawText("Left: $leftCount", 310f, y + 40f, paintStats)
                canvas.drawText(
                    "Rate: ${String.format("%.1f", attendanceRate)}%",
                    380f,
                    y + 40f,
                    paintStats
                )

                y += 80
            } else {
                y = 90 // Start higher on subsequent pages
            }

            // Table header with lighter background
            val tableHeaderRect = RectF(30f, y.toFloat(), pageWidth - 30f, y + 30f)
            val tableHeaderPaint = Paint().apply {
                color = secondaryColor
                alpha = 40
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(tableHeaderRect, 4f, 4f, tableHeaderPaint)

            val borderPaint = Paint().apply {
                color = primaryColor
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
            canvas.drawRoundRect(tableHeaderRect, 4f, 4f, borderPaint)

            val headerTextPaint = Paint().apply {
                textSize = 12f
                color = primaryColor
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }

            canvas.drawText("S.No.", 45f, y + 20f, headerTextPaint)
            canvas.drawText("Roll No.", 90f, y + 20f, headerTextPaint)
            canvas.drawText("Student Name", 180f, y + 20f, headerTextPaint)
            canvas.drawText("Status", 480f, y + 20f, headerTextPaint)

            return y + 40 // Return where rows should start
        }

        // Start first page
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas

        var y = drawPageHeader(canvas, pageNumber)
        var serialNumber = 1

        for (student in students) {
            // Check if we need a new page
            if (y > pageHeight - 70) {
                // Footer for current page
                canvas.drawText("Simple Attendance App", 50f, pageHeight - 30f, paintFooter)
                canvas.drawText("Page $pageNumber", pageWidth - 100f, pageHeight - 30f, paintFooter)

                pdfDocument.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas
                y = drawPageHeader(canvas, pageNumber)
            }

            // Alternating row colors
            if (serialNumber % 2 == 0) {
                val rowRect = RectF(30f, y - 6f, pageWidth - 30f, y + 18f)
                val rowPaint = Paint().apply {
                    color = "#F8F9FA".toColorInt()
                    style = Paint.Style.FILL
                }
                canvas.drawRect(rowRect, rowPaint)
            }

            // Row content with improved spacing
            canvas.drawText("$serialNumber.", 45f, y + 8f, paintText)

            // Roll number (truncated if too long)
            val displayRoll = if (student.roll.length > 12) {
                student.roll.substring(0, 9) + "..."
            } else {
                student.roll
            }
            canvas.drawText(displayRoll, 90f, y + 8f, paintText)

            // Student name (truncated if too long)
            val displayName = if (student.name.length > 28) {
                student.name.substring(0, 25) + "..."
            } else {
                student.name.uppercase()
            }
            canvas.drawText(displayName, 180f, y + 8f, paintText)

            // Status with different colors and dot indicator
            val status = when (student.status) {
                com.shadowamitendu.simpleattendance.data.AttendanceStatus.PRESENT -> "Present"
                com.shadowamitendu.simpleattendance.data.AttendanceStatus.ABSENT -> "Absent"
                com.shadowamitendu.simpleattendance.data.AttendanceStatus.LEFT -> "Left"
            }
            val statusPaint = when (student.status) {
                com.shadowamitendu.simpleattendance.data.AttendanceStatus.PRESENT -> paintPresent
                com.shadowamitendu.simpleattendance.data.AttendanceStatus.ABSENT -> paintAbsent
                com.shadowamitendu.simpleattendance.data.AttendanceStatus.LEFT -> paintLeft
            }
            canvas.drawText(status, 480f, y + 8f, statusPaint)

            // Status indicator dot
            val dotPaint = Paint().apply {
                color = when (student.status) {
                    com.shadowamitendu.simpleattendance.data.AttendanceStatus.PRESENT -> primaryColor
                    com.shadowamitendu.simpleattendance.data.AttendanceStatus.ABSENT -> errorColor
                    com.shadowamitendu.simpleattendance.data.AttendanceStatus.LEFT -> textLight
                }
                style = Paint.Style.FILL
                isAntiAlias = true
            }
            canvas.drawCircle(465f, y + 4f, 3.5f, dotPaint)

            y += 22
            serialNumber++
        }

        // Footer for last page
        canvas.drawText("Simple Attendance App", 50f, pageHeight - 30f, paintFooter)
        canvas.drawText("Page $pageNumber", pageWidth - 100f, pageHeight - 30f, paintFooter)

        pdfDocument.finishPage(page)
        pdfDocument.writeTo(outputStream)
        pdfDocument.close()
        outputStream.close()
    }

    // Fallback method for direct file saving
    fun exportAttendance(
        context: android.content.Context,
        students: List<StudentEntity>,
        date: String
    ) {
        val file = java.io.File(context.getExternalFilesDir(null), "Attendance_$date.pdf")

        try {
            val outputStream = java.io.FileOutputStream(file)

            // Create a mock URI for the file-based export
            val pdfDocument = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842

            // Use similar logic as exportAttendanceToUri but with FileOutputStream
            // This is a simplified version for backward compatibility
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            val paintTitle = Paint().apply {
                textSize = 24f
                isFakeBoldText = true
                color = "#2E7D32".toColorInt()
            }
            val paintText = Paint().apply {
                textSize = 12f
                color = "#212121".toColorInt()
            }

            var y = 50
            canvas.drawText("Attendance - $date", 50f, y.toFloat(), paintTitle)
            y += 40

            canvas.drawText(
                "S.No.  Roll No.       Student Name                    Status",
                50f,
                y.toFloat(),
                paintText
            )
            y += 30

            var serialNumber = 1
            for (student in students) {
                if (y > pageHeight - 50) break // Simple page overflow handling

                val status = if (student.isPresent) "Present" else "Absent"
                val line =
                    "${serialNumber}.     ${student.roll}       ${student.name}       $status"
                canvas.drawText(line, 50f, y.toFloat(), paintText)
                y += 20
                serialNumber++
            }

            pdfDocument.finishPage(page)
            pdfDocument.writeTo(outputStream)
            pdfDocument.close()
            outputStream.close()

            android.widget.Toast.makeText(
                context,
                "PDF saved: ${file.absolutePath}",
                android.widget.Toast.LENGTH_LONG
            ).show()

        } catch (e: Exception) {
            android.widget.Toast.makeText(
                context,
                "Error saving PDF: ${e.message}",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }
}