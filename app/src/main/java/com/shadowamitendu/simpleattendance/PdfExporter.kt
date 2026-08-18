package com.shadowamitendu.simpleattendance

import android.content.ContentResolver
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.graphics.toColorInt
import com.shadowamitendu.simpleattendance.data.AttendanceStatus
import com.shadowamitendu.simpleattendance.data.StudentEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PdfExporter {

    // ── Standard Simple Blue Palette ──────────────────────────────────────
    private val bluePrimary = "#1E3A8A".toColorInt()       // Deep Classic Navy Blue
    private val blueSecondary = "#2563EB".toColorInt()     // Royal Accent Blue
    private val blueHeaderBg = "#DBEAFE".toColorInt()      // Light Blue Header Container
    private val blueSummaryBg = "#EFF6FF".toColorInt()     // Ice Blue Summary Box
    private val textDark = "#0F172A".toColorInt()          // Dark Charcoal Body Text
    private val textLight = "#64748B".toColorInt()         // Slate Gray Secondary Text
    private val rowAlternateBg = "#F8FAFC".toColorInt()    // Clean Row Striping
    private val colorPresent = "#16A34A".toColorInt()      // Standard Emerald Green
    private val colorAbsent = "#DC2626".toColorInt()       // Standard Crimson Red
    private val colorLeft = "#D97706".toColorInt()         // Standard Warm Amber
    private val colorLeftCollegeBg = "#FEE2E2".toColorInt() // Soft red tint for Left College students
    private val colorLeftCollegeText = "#B91C1C".toColorInt() // Dark Red Text

    fun exportAttendanceToUri(
        contentResolver: ContentResolver,
        students: List<StudentEntity>,
        uri: Uri,
        date: String,
        subject: String = "",
        primaryColor: Int = 0,
        secondaryColor: Int = 0,
        errorColor: Int = 0
    ) {
        val outputStream = contentResolver.openOutputStream(uri)
            ?: throw Exception("Unable to open file for writing")

        outputStream.use { stream ->
            val pdfDocument = PdfDocument()
            try {
                val pageWidth = 595   // A4 width
                val pageHeight = 842  // A4 height
                var pageNumber = 1

                val paints = createPaints()

                fun drawPageHeader(canvas: Canvas, pageNum: Int): Int {
                    var y = 40

                    canvas.drawText("ATTENDANCE REPORT", 30f, y + 20f, paints.title)
                    y += 45

                    if (pageNum == 1) {
                        val dateText = "Date: $date"
                        canvas.drawText(dateText, 30f, y + 10f, paints.subtitle)

                        val currentTime =
                            SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault()).format(
                                Date()
                            )
                        val genText = "Generated: $currentTime"
                        val genTextWidth = paints.subtitle.measureText(genText)
                        canvas.drawText(
                            genText,
                            pageWidth - 30f - genTextWidth,
                            y + 10f,
                            paints.subtitle
                        )

                        y += 25

                        if (subject.isNotBlank()) {
                            canvas.drawText("Subject: $subject", 30f, y + 10f, paints.subtitle)
                            y += 25
                        }

                        if (y < 130) y = 130

                        // Summary box with clean blue palette
                        val activeStudents = students.filter { !it.isLeftCollege }
                        val presentCount = activeStudents.count { it.status == AttendanceStatus.PRESENT }
                        val absentCount = activeStudents.count { it.status == AttendanceStatus.ABSENT }
                        val leftCount = activeStudents.count { it.status == AttendanceStatus.LEFT }
                        val leftCollegeCount = students.count { it.isLeftCollege }
                        val totalActive = activeStudents.size
                        val attendanceRate =
                            if (totalActive > 0) (presentCount * 100f / totalActive) else 0f

                        val statsRect = RectF(30f, y.toFloat(), pageWidth - 30f, y + 60f)
                        canvas.drawRoundRect(statsRect, 8f, 8f, Paint().apply {
                            color = blueSummaryBg
                            style = Paint.Style.FILL
                        })
                        canvas.drawRoundRect(statsRect, 8f, 8f, Paint().apply {
                            color = blueSecondary
                            style = Paint.Style.STROKE
                            strokeWidth = 1.5f
                            isAntiAlias = true
                        })

                        val summaryPaint = Paint().apply {
                            textSize = 12f
                            color = bluePrimary
                            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                            isAntiAlias = true
                        }
                        canvas.drawText("SUMMARY", 50f, y + 20f, summaryPaint)

                        canvas.drawText("Total: ${students.size}", 50f, y + 42f, paints.stats)
                        canvas.drawText("Present: $presentCount", 130f, y + 42f, paints.present)
                        canvas.drawText("Absent: $absentCount", 220f, y + 42f, paints.absent)
                        canvas.drawText("Left: $leftCount", 305f, y + 42f, paints.left)
                        if (leftCollegeCount > 0) {
                            canvas.drawText("Withdrawn: $leftCollegeCount", 375f, y + 42f, paints.leftCollege)
                        }
                        canvas.drawText(
                            "Rate: ${String.format(Locale.getDefault(), "%.1f", attendanceRate)}%",
                            if (leftCollegeCount > 0) 475f else 400f, y + 42f, paints.stats
                        )

                        y += 80
                    } else {
                        y = 90
                    }

                    // Table header with soft blue fill and navy border
                    val tableHeaderRect = RectF(30f, y.toFloat(), pageWidth - 30f, y + 30f)
                    canvas.drawRoundRect(tableHeaderRect, 4f, 4f, Paint().apply {
                        color = blueHeaderBg
                        style = Paint.Style.FILL
                    })
                    canvas.drawRoundRect(tableHeaderRect, 4f, 4f, Paint().apply {
                        color = bluePrimary
                        style = Paint.Style.STROKE
                        strokeWidth = 1f
                        isAntiAlias = true
                    })

                    val headerPaint = Paint().apply {
                        textSize = 11f
                        color = bluePrimary
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        isAntiAlias = true
                    }
                    canvas.drawText("S.No.", 42f, y + 20f, headerPaint)
                    canvas.drawText("Roll No.", 82f, y + 20f, headerPaint)
                    canvas.drawText("Student Name", 170f, y + 20f, headerPaint)
                    canvas.drawText("Section", 375f, y + 20f, headerPaint)
                    canvas.drawText("Status", 475f, y + 20f, headerPaint)

                    return y + 40
                }

                // Pagination and row rendering
                var pageInfo =
                    PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                var page = pdfDocument.startPage(pageInfo)
                var canvas = page.canvas

                var y = drawPageHeader(canvas, pageNumber)
                var serialNumber = 1

                for (student in students) {
                    if (y > pageHeight - 70) {
                        canvas.drawText(
                            "Simple Attendance App",
                            50f,
                            pageHeight - 30f,
                            paints.footer
                        )
                        canvas.drawText(
                            "Page $pageNumber",
                            pageWidth - 100f,
                            pageHeight - 30f,
                            paints.footer
                        )
                        pdfDocument.finishPage(page)

                        pageNumber++
                        pageInfo =
                            PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                        page = pdfDocument.startPage(pageInfo)
                        canvas = page.canvas
                        y = drawPageHeader(canvas, pageNumber)
                    }

                    // Row background: Red tint for left college students, alternating striping for others
                    if (student.isLeftCollege) {
                        canvas.drawRect(
                            RectF(30f, y - 6f, pageWidth - 30f, y + 18f),
                            Paint().apply { color = colorLeftCollegeBg; style = Paint.Style.FILL }
                        )
                    } else if (serialNumber % 2 == 0) {
                        canvas.drawRect(
                            RectF(30f, y - 6f, pageWidth - 30f, y + 18f),
                            Paint().apply { color = rowAlternateBg; style = Paint.Style.FILL }
                        )
                    }

                    canvas.drawText("$serialNumber.", 42f, y + 8f, paints.text)

                    val displayRoll = if (student.roll.length > 12) {
                        student.roll.substring(0, 9) + "..."
                    } else {
                        student.roll
                    }
                    canvas.drawText(displayRoll, 82f, y + 8f, paints.text)

                    val displayName = if (student.name.length > 25) {
                        student.name.substring(0, 22) + "..."
                    } else {
                        student.name.uppercase()
                    }
                    canvas.drawText(displayName, 170f, y + 8f, paints.text)

                    val sec = student.section.trim().ifEmpty { "-" }
                    val displaySection = if (sec.length > 13) {
                        sec.substring(0, 11) + "..."
                    } else {
                        sec
                    }
                    canvas.drawText(displaySection, 375f, y + 8f, paints.text)

                    if (student.isLeftCollege) {
                        canvas.drawText("Left College", 475f, y + 8f, paints.leftCollege)
                        // Red status dot
                        canvas.drawCircle(465f, y + 4f, 3.5f, Paint().apply {
                            color = colorAbsent
                            style = Paint.Style.FILL
                            isAntiAlias = true
                        })
                    } else {
                        val (status, statusPaint, dotColor) = when (student.status) {
                            AttendanceStatus.PRESENT -> Triple("Present", paints.present, colorPresent)
                            AttendanceStatus.ABSENT -> Triple("Absent", paints.absent, colorAbsent)
                            AttendanceStatus.LEFT -> Triple("Left Early", paints.left, colorLeft)
                        }
                        canvas.drawText(status, 475f, y + 8f, statusPaint)

                        // Status indicator dot
                        canvas.drawCircle(465f, y + 4f, 3.5f, Paint().apply {
                            color = dotColor
                            style = Paint.Style.FILL
                            isAntiAlias = true
                        })
                    }

                    y += 22
                    serialNumber++
                }

                // Footer for last page
                canvas.drawText("Simple Attendance App", 50f, pageHeight - 30f, paints.footer)
                canvas.drawText(
                    "Page $pageNumber",
                    pageWidth - 100f,
                    pageHeight - 30f,
                    paints.footer
                )

                pdfDocument.finishPage(page)
                pdfDocument.writeTo(stream)
            } finally {
                pdfDocument.close()
            }
        }
    }

    /**
     * Creates all Paint objects using the Standard Simple Blue Palette.
     */
    private fun createPaints(): PdfPaints {
        return PdfPaints(
            title = Paint().apply {
                textSize = 24f
                color = bluePrimary
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            },
            subtitle = Paint().apply {
                textSize = 13f
                color = textLight
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                isAntiAlias = true
            },
            text = Paint().apply {
                textSize = 11f
                color = textDark
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                isAntiAlias = true
            },
            present = Paint().apply {
                textSize = 11f
                color = colorPresent
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            },
            absent = Paint().apply {
                textSize = 11f
                color = colorAbsent
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            },
            left = Paint().apply {
                textSize = 11f
                color = colorLeft
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            },
            leftCollege = Paint().apply {
                textSize = 10.5f
                color = colorLeftCollegeText
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            },
            stats = Paint().apply {
                textSize = 11f
                color = textDark
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            },
            footer = Paint().apply {
                textSize = 10f
                color = textLight
                isAntiAlias = true
            }
        )
    }

    private data class PdfPaints(
        val title: Paint,
        val subtitle: Paint,
        val text: Paint,
        val present: Paint,
        val absent: Paint,
        val left: Paint,
        val leftCollege: Paint,
        val stats: Paint,
        val footer: Paint
    )
}