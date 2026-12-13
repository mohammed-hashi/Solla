package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.data.Beneficiary
import com.example.data.LegalAidCase
import java.io.File
import java.io.FileOutputStream
import java.io.FileWriter

object ReportExporter {

    fun exportCasesToPdf(context: Context, cases: List<LegalAidCase>, file: File) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size 595x842pt
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paintText = Paint()
        val paintTitle = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 16f
            color = Color.rgb(20, 60, 100) // Deep Sovereign Blue (Professional Legal)
        }
        val paintHeader = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 10f
            color = Color.BLACK
        }
        val paintBody = Paint().apply {
            textSize = 8f
            color = Color.DKGRAY
        }
        val paintGrid = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 0.5f
            style = Paint.Style.STROKE
        }

        // Title and Header
        canvas.drawText("Somaliland Lawyers Association (SOLLA)", 50f, 50f, paintTitle)
        canvas.drawText("Legal Aid Case Management System - Activity Report", 50f, 70f, Paint().apply {
            textSize = 10f
            color = Color.GRAY
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        })

        // Draw Divider
        canvas.drawLine(50f, 85f, 545f, 85f, paintGrid)

        // Draw Meta Info
        canvas.drawText("Date Generated: 2026-06-06", 50f, 105f, paintBody)
        canvas.drawText("Total Status Counts: ${cases.size} Active Cases", 50f, 118f, paintBody)

        // Draw Table headers
        val startY = 145f
        canvas.drawText("Case No", 50f, startY, paintHeader)
        canvas.drawText("Client Name", 150f, startY, paintHeader)
        canvas.drawText("Category", 260f, startY, paintHeader)
        canvas.drawText("Assigned Counsel", 380f, startY, paintHeader)
        canvas.drawText("Status", 500f, startY, paintHeader)

        canvas.drawLine(50f, startY + 5, 545f, startY + 5, paintGrid)

        var currentY = startY + 20f
        for (i in cases.indices) {
            val c = cases[i]
            // Safe truncations
            val clientTrunc = if (c.clientName.length > 20) c.clientName.substring(0, 18) + ".." else c.clientName
            val catTrunc = if (c.caseCategory.length > 20) c.caseCategory.substring(0, 18) + ".." else c.caseCategory
            val lawyerTrunc = if (c.assignedLawyerName.length > 20) c.assignedLawyerName.substring(0, 18) + ".." else c.assignedLawyerName

            canvas.drawText(c.caseNumber, 50f, currentY, paintBody)
            canvas.drawText(clientTrunc, 150f, currentY, paintBody)
            canvas.drawText(catTrunc, 260f, currentY, paintBody)
            canvas.drawText(lawyerTrunc, 380f, currentY, paintBody)
            canvas.drawText(c.status, 500f, currentY, paintBody)

            canvas.drawLine(50f, currentY + 5, 545f, currentY + 5, paintGrid)
            currentY += 20f

            // Break if exceeds page height to prevent crash; in production, multipage support is recommended
            if (currentY > 800f) {
                canvas.drawText(".. and more cases truncated for view readability.", 50f, currentY, Paint().apply { textSize = 8f; typeface = Typeface.defaultFromStyle(Typeface.ITALIC) })
                break
            }
        }

        // Footer note
        canvas.drawText("Somaliland Lawyers Association © 2026. Confidential Legal Aid Document.", 180f, 825f, Paint().apply {
            textSize = 7f
            color = Color.LTGRAY
        })

        pdfDocument.finishPage(page)

        val outputStream = FileOutputStream(file)
        pdfDocument.writeTo(outputStream)
        pdfDocument.close()
        outputStream.close()
    }

    fun exportBeneficiariesToPdf(context: Context, beneficiaries: List<Beneficiary>, file: File) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paintText = Paint()
        val paintTitle = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 16f
            color = Color.rgb(20, 60, 100)
        }
        val paintHeader = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 10f
            color = Color.BLACK
        }
        val paintBody = Paint().apply {
            textSize = 8f
            color = Color.DKGRAY
        }
        val paintGrid = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 0.5f
            style = Paint.Style.STROKE
        }

        canvas.drawText("Somaliland Lawyers Association (SOLLA)", 50f, 50f, paintTitle)
        canvas.drawText("Legal Aid Case Management System - Beneficiary Audit", 50f, 70f, Paint().apply {
            textSize = 10f
            color = Color.GRAY
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        })

        canvas.drawLine(50f, 85f, 545f, 85f, paintGrid)
        canvas.drawText("Beneficiary Total Served Count: ${beneficiaries.size}", 50f, 110f, paintBody)

        val startY = 140f
        canvas.drawText("SOLLA Case #", 50f, startY, paintHeader)
        canvas.drawText("Client Name", 140f, startY, paintHeader)
        canvas.drawText("Region", 250f, startY, paintHeader)
        canvas.drawText("Phone", 330f, startY, paintHeader)
        canvas.drawText("Gender", 410f, startY, paintHeader)
        canvas.drawText("Type", 470f, startY, paintHeader)

        canvas.drawLine(50f, startY + 5, 545f, startY + 5, paintGrid)

        var currentY = startY + 20f
        for (i in beneficiaries.indices) {
            val b = beneficiaries[i]
            val clientTrunc = if (b.clientName.length > 18) b.clientName.substring(0, 16) + ".." else b.clientName
            val regionTrunc = b.region
            val typeTrunc = b.beneficiaryType

            canvas.drawText(b.sollaCaseNo, 50f, currentY, paintBody)
            canvas.drawText(clientTrunc, 140f, currentY, paintBody)
            canvas.drawText(regionTrunc, 250f, currentY, paintBody)
            canvas.drawText(b.clientPhone, 330f, currentY, paintBody)
            canvas.drawText(b.gender, 410f, currentY, paintBody)
            canvas.drawText(typeTrunc, 470f, currentY, paintBody)

            canvas.drawLine(50f, currentY + 5, 545f, currentY + 5, paintGrid)
            currentY += 20f

            if (currentY > 800f) {
                break
            }
        }

        canvas.drawText("Somaliland Lawyers Association © 2026. Confidential Legal Aid Document.", 180f, 825f, Paint().apply {
            textSize = 7f
            color = Color.LTGRAY
        })

        pdfDocument.finishPage(page)
        val outputStream = FileOutputStream(file)
        pdfDocument.writeTo(outputStream)
        pdfDocument.close()
        outputStream.close()
    }

    fun exportCasesToCsv(cases: List<LegalAidCase>, file: File) {
        val writer = FileWriter(file)
        // CSV Header
        writer.append("Case Number,Beneficiary ID,Client Name,Category,Description,Date Opened,Assigned Lawyer,Status,Hearing Dates,Outcome,Date Closed\n")

        for (c in cases) {
            writer.append("${escapeCsv(c.caseNumber)},")
            writer.append("${c.beneficiaryId},")
            writer.append("${escapeCsv(c.clientName)},")
            writer.append("${escapeCsv(c.caseCategory)},")
            writer.append("${escapeCsv(c.description)},")
            writer.append("${escapeCsv(c.dateOpened)},")
            writer.append("${escapeCsv(c.assignedLawyerName)},")
            writer.append("${escapeCsv(c.status)},")
            writer.append("${escapeCsv(c.hearingDates)},")
            writer.append("${escapeCsv(c.outcome)},")
            writer.append("${escapeCsv(c.dateClosed ?: "")}\n")
        }
        writer.flush()
        writer.close()
    }

    fun exportBeneficiariesToCsv(beneficiaries: List<Beneficiary>, file: File) {
        val writer = FileWriter(file)
        // CSV Header
        writer.append("SOLLA Case No,Client Name,Client Address,Client Phone,Gender,Region,Case Type,Court Level,Received Month,Status,Beneficiary Type,Submitted By\n")

        for (b in beneficiaries) {
            writer.append("${escapeCsv(b.sollaCaseNo)},")
            writer.append("${escapeCsv(b.clientName)},")
            writer.append("${escapeCsv(b.clientAddress)},")
            writer.append("${escapeCsv(b.clientPhone)},")
            writer.append("${escapeCsv(b.gender)},")
            writer.append("${escapeCsv(b.region)},")
            writer.append("${escapeCsv(b.caseType)},")
            writer.append("${escapeCsv(b.courtLevel)},")
            writer.append("${escapeCsv(b.receivedMonth)},")
            writer.append("${escapeCsv(b.status)},")
            writer.append("${escapeCsv(b.beneficiaryType)},")
            writer.append("${escapeCsv(b.submittedBy)}\n")
        }
        writer.flush()
        writer.close()
    }

    private fun escapeCsv(value: String): String {
        var cleanValue = value.replace("\n", " ").replace("\r", "")
        if (cleanValue.contains(",") || cleanValue.contains("\"")) {
            cleanValue = cleanValue.replace("\"", "\"\"")
            cleanValue = "\"$cleanValue\""
        }
        return cleanValue
    }
}
