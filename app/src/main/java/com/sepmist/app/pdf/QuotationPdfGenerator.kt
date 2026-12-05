package com.sepmist.app.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.sepmist.app.data.local.entity.CompanySettingsEntity
import com.sepmist.app.data.local.entity.QuotationItemEntity
import com.sepmist.app.domain.calculation.CurrencyFormatter
import com.sepmist.app.domain.calculation.NumberToWordsConverter
import com.sepmist.app.domain.calculation.PricingCalculator
import com.sepmist.app.domain.model.QuotationWithItems
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class QuotationPdfGenerator(private val context: Context) {

    private val PAGE_WIDTH = 595 // A4 standard width in points
    private val PAGE_HEIGHT = 842 // A4 standard height in points
    private val MARGIN = 36f

    suspend fun generatePdf(
        quotationWithItems: QuotationWithItems,
        companySettings: CompanySettingsEntity,
        isInterstate: Boolean = false
    ): Result<File> = withContext(Dispatchers.IO) {
        val document = PdfDocument()
        val quotation = quotationWithItems.quotation
        val items = quotationWithItems.items

        val pricing = PricingCalculator.calculateQuotation(items, quotation.taxRate, isInterstate)

        try {
            var currentPageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, currentPageNumber).create()
            var page = document.startPage(pageInfo)
            var canvas = page.canvas

            val paint = Paint(Paint.ANTI_ALIAS_FLAG)

            // Draw Header
            var currentY = drawHeader(canvas, paint, companySettings, quotation)

            // Draw Bill To Box
            currentY = drawBillTo(canvas, paint, quotation, currentY)

            // Draw Table Header
            currentY = drawTableHeader(canvas, paint, currentY)

            // Draw Rows
            val itemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 8.5f
                color = Color.rgb(23, 32, 51)
            }
            val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 8.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                color = Color.rgb(20, 38, 61)
            }
            val subTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 7.5f
                color = Color.rgb(102, 112, 133)
            }

            for (index in items.indices) {
                val item = items[index]
                val rowHeight = calculateRowHeight(item)

                // Check if row fits on current page
                if (currentY + rowHeight > PAGE_HEIGHT - 180) {
                    drawPageNumber(canvas, paint, currentPageNumber)
                    document.finishPage(page)

                    currentPageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, currentPageNumber).create()
                    page = document.startPage(pageInfo)
                    canvas = page.canvas

                    currentY = MARGIN + 20
                    currentY = drawTableHeader(canvas, paint, currentY)
                }

                currentY = drawItemRow(canvas, item, index + 1, currentY, boldPaint, itemPaint, subTextPaint)
            }

            // Check if totals fit
            if (currentY + 160 > PAGE_HEIGHT - MARGIN) {
                drawPageNumber(canvas, paint, currentPageNumber)
                document.finishPage(page)

                currentPageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, currentPageNumber).create()
                page = document.startPage(pageInfo)
                canvas = page.canvas
                currentY = MARGIN + 20
            }

            // Draw Financial Totals Box
            currentY = drawFinancialTotals(canvas, paint, pricing, quotation, currentY)

            // Draw Terms & Conditions and Signature
            drawTermsAndSignature(canvas, paint, companySettings, currentY)

            // Draw final page footer
            drawPageNumber(canvas, paint, currentPageNumber)
            document.finishPage(page)

            // Save PDF to app cache / documents directory
            val pdfDir = File(context.filesDir, "quotations").apply { if (!exists()) mkdirs() }
            val fileName = "Quotation_${quotation.quotationNumber.replace("/", "_")}.pdf"
            val pdfFile = File(pdfDir, fileName)

            FileOutputStream(pdfFile).use { out ->
                document.writeTo(out)
            }
            document.close()

            Result.success(pdfFile)
        } catch (e: Exception) {
            e.printStackTrace()
            try { document.close() } catch (ignored: Exception) {}
            Result.failure(e)
        }
    }

    private fun drawHeader(canvas: Canvas, paint: Paint, settings: CompanySettingsEntity, quotation: com.sepmist.app.data.local.entity.QuotationEntity): Float {
        var y = MARGIN

        // Brand Banner Bar
        paint.color = Color.rgb(20, 38, 61) // Primary Navy
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 4, paint)
        y += 18

        // Company Name
        paint.color = Color.rgb(20, 38, 61)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 15f
        canvas.drawText(settings.companyName, MARGIN, y, paint)

        // Title on right side
        paint.textSize = 14f
        paint.color = Color.rgb(37, 99, 235) // Accent Blue
        val titleText = "TAX QUOTATION"
        val titleWidth = paint.measureText(titleText)
        canvas.drawText(titleText, PAGE_WIDTH - MARGIN - titleWidth, y, paint)

        y += 13
        // Company Tagline
        paint.color = Color.rgb(102, 112, 133)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 8.5f
        canvas.drawText(settings.tagLine, MARGIN, y, paint)

        // Quotation Number & Date on right
        paint.color = Color.rgb(23, 32, 51)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        val qNum = "Quote #: ${quotation.quotationNumber}"
        canvas.drawText(qNum, PAGE_WIDTH - MARGIN - paint.measureText(qNum), y, paint)

        y += 12
        // Company Address Line 1
        paint.color = Color.rgb(102, 112, 133)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText(settings.address.take(65), MARGIN, y, paint)

        val dateStr = "Date: " + SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(quotation.createdAt))
        canvas.drawText(dateStr, PAGE_WIDTH - MARGIN - paint.measureText(dateStr), y, paint)

        y += 11
        // GSTIN & Phone
        val regStr = "GSTIN: ${settings.gstin} | PAN: ${settings.pan}"
        canvas.drawText(regStr, MARGIN, y, paint)

        val statusStr = "Status: ${quotation.status}"
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.color = if (quotation.status == "FINALIZED") Color.rgb(22, 132, 91) else Color.rgb(220, 38, 38)
        canvas.drawText(statusStr, PAGE_WIDTH - MARGIN - paint.measureText(statusStr), y, paint)

        y += 11
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.color = Color.rgb(102, 112, 133)
        canvas.drawText("Email: ${settings.email} | Phone: ${settings.phone}", MARGIN, y, paint)

        y += 14
        // Divider line
        paint.color = Color.rgb(226, 232, 240)
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, paint)
        y += 10

        return y
    }

    private fun drawBillTo(canvas: Canvas, paint: Paint, quotation: com.sepmist.app.data.local.entity.QuotationEntity, startY: Float): Float {
        var y = startY
        val boxHeight = 54f

        // Bill To Box Background
        paint.color = Color.rgb(244, 246, 248)
        canvas.drawRoundRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + boxHeight), 4f, 4f, paint)

        paint.color = Color.rgb(226, 232, 240)
        paint.style = Paint.Style.STROKE
        canvas.drawRoundRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + boxHeight), 4f, 4f, paint)
        paint.style = Paint.Style.FILL

        y += 14
        paint.color = Color.rgb(20, 38, 61)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 8.5f
        canvas.drawText("QUOTATION PREPARED FOR:", MARGIN + 10, y, paint)

        y += 12
        paint.color = Color.rgb(23, 32, 51)
        val clientLine = if (quotation.clientName.isNotBlank() || quotation.clientCompany.isNotBlank()) {
            listOfNotNull(quotation.clientName.ifBlank { null }, quotation.clientCompany.ifBlank { null }).joinToString(" - ")
        } else {
            "Valued Industrial Client"
        }
        canvas.drawText(clientLine, MARGIN + 10, y, paint)

        y += 11
        paint.color = Color.rgb(102, 112, 133)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        val contactInfo = listOfNotNull(
            quotation.clientPhone.ifBlank { null },
            quotation.clientEmail.ifBlank { null },
            quotation.siteAddress.ifBlank { null }
        ).joinToString(" | ")
        canvas.drawText(if (contactInfo.isNotBlank()) contactInfo else "Site visit details / client contact on file", MARGIN + 10, y, paint)

        return startY + boxHeight + 12
    }

    private fun drawTableHeader(canvas: Canvas, paint: Paint, startY: Float): Float {
        val y = startY
        val headerHeight = 22f

        paint.color = Color.rgb(20, 38, 61) // Primary Navy
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + headerHeight, paint)

        paint.color = Color.WHITE
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 8f

        val textY = y + 14
        canvas.drawText("#", MARGIN + 4, textY, paint)
        canvas.drawText("Item Description & Specifications", MARGIN + 26, textY, paint)
        canvas.drawText("Qty / Unit", MARGIN + 270, textY, paint)
        canvas.drawText("Rate (INR)", MARGIN + 335, textY, paint)
        canvas.drawText("Disc.", MARGIN + 405, textY, paint)
        canvas.drawText("Line Total (INR)", MARGIN + 450, textY, paint)

        return y + headerHeight
    }

    private fun calculateRowHeight(item: QuotationItemEntity): Float {
        var lines = 2
        if (item.specificationSnapshot.isNotBlank()) lines += 1
        return lines * 13f + 10f
    }

    private fun drawItemRow(
        canvas: Canvas,
        item: QuotationItemEntity,
        srNo: Int,
        startY: Float,
        boldPaint: Paint,
        itemPaint: Paint,
        subTextPaint: Paint
    ): Float {
        var y = startY + 12
        val rowHeight = calculateRowHeight(item)

        // Draw alternating background
        val bgPaint = Paint().apply {
            color = if (srNo % 2 == 0) Color.rgb(250, 251, 252) else Color.WHITE
        }
        canvas.drawRect(MARGIN, startY, PAGE_WIDTH - MARGIN, startY + rowHeight, bgPaint)

        // Sr No
        canvas.drawText("%02d".format(srNo), MARGIN + 4, y, itemPaint)

        // Item Name
        canvas.drawText(item.productNameSnapshot, MARGIN + 26, y, boldPaint)

        // Qty & Unit
        val qtyStr = "%,.1f %s".format(item.quantity, item.unitSnapshot)
        canvas.drawText(qtyStr, MARGIN + 270, y, itemPaint)

        // Unit Rate
        val rateStr = CurrencyFormatter.formatInr(item.unitPriceSnapshot).replace("₹", "").trim()
        canvas.drawText(rateStr, MARGIN + 335, y, itemPaint)

        // Discount
        val discStr = if (item.discountAmount > 0) CurrencyFormatter.formatInr(item.discountAmount).replace("₹", "").trim() else "-"
        canvas.drawText(discStr, MARGIN + 405, y, itemPaint)

        // Line Total
        val totalStr = CurrencyFormatter.formatInr(item.lineTotal).replace("₹", "").trim()
        canvas.drawText(totalStr, MARGIN + 450, y, boldPaint)

        y += 11
        // Code and Variant info
        val varStr = "Code: ${item.productCodeSnapshot} | Variant: ${item.variantDescriptionSnapshot} | Mat: ${item.materialSnapshot}"
        canvas.drawText(varStr.take(65), MARGIN + 26, y, subTextPaint)

        // Specs if present
        if (item.specificationSnapshot.isNotBlank()) {
            y += 10
            canvas.drawText("Specs: " + item.specificationSnapshot.take(75), MARGIN + 26, y, subTextPaint)
        }

        // Bottom border line
        val borderPaint = Paint().apply { color = Color.rgb(235, 238, 242) }
        canvas.drawLine(MARGIN, startY + rowHeight, PAGE_WIDTH - MARGIN, startY + rowHeight, borderPaint)

        return startY + rowHeight
    }

    private fun drawFinancialTotals(
        canvas: Canvas,
        paint: Paint,
        pricing: com.sepmist.app.domain.model.PricingBreakdown,
        quotation: com.sepmist.app.data.local.entity.QuotationEntity,
        startY: Float
    ): Float {
        var y = startY + 12
        val left = PAGE_WIDTH - MARGIN - 210
        val right = PAGE_WIDTH - MARGIN

        // Summary box
        val boxHeight = if (pricing.isInterstate) 75f else 90f
        paint.color = Color.rgb(248, 250, 252)
        canvas.drawRoundRect(RectF(left, y, right, y + boxHeight), 4f, 4f, paint)
        paint.color = Color.rgb(226, 232, 240)
        paint.style = Paint.Style.STROKE
        canvas.drawRoundRect(RectF(left, y, right, y + boxHeight), 4f, 4f, paint)
        paint.style = Paint.Style.FILL

        y += 14
        paint.textSize = 8.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.color = Color.rgb(71, 84, 103)

        // Subtotal
        canvas.drawText("Gross Subtotal:", left + 10, y, paint)
        drawRightAlignedText(canvas, paint, CurrencyFormatter.formatInr(pricing.subtotal), right - 10, y)

        if (pricing.discountTotal > BigDecimal.ZERO) {
            y += 12
            canvas.drawText("Total Discount:", left + 10, y, paint)
            drawRightAlignedText(canvas, paint, "- " + CurrencyFormatter.formatInr(pricing.discountTotal), right - 10, y)
        }

        if (pricing.isInterstate) {
            y += 12
            canvas.drawText("IGST (${pricing.taxRate}%):", left + 10, y, paint)
            drawRightAlignedText(canvas, paint, CurrencyFormatter.formatInr(pricing.igstAmount), right - 10, y)
        } else {
            y += 12
            val halfRate = pricing.taxRate.divide(BigDecimal(2), 2, java.math.RoundingMode.HALF_UP)
            canvas.drawText("CGST ($halfRate%):", left + 10, y, paint)
            drawRightAlignedText(canvas, paint, CurrencyFormatter.formatInr(pricing.cgstAmount), right - 10, y)

            y += 12
            canvas.drawText("SGST ($halfRate%):", left + 10, y, paint)
            drawRightAlignedText(canvas, paint, CurrencyFormatter.formatInr(pricing.sgstAmount), right - 10, y)
        }

        y += 14
        // Grand Total Row
        paint.color = Color.rgb(20, 38, 61)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 10f
        canvas.drawText("Grand Total:", left + 10, y, paint)
        drawRightAlignedText(canvas, paint, CurrencyFormatter.formatInr(pricing.grandTotal), right - 10, y)

        // Left side Amount in words
        val wordsY = startY + 16
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.color = Color.rgb(20, 38, 61)
        canvas.drawText("Amount Chargeable (in words):", MARGIN, wordsY, paint)

        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.color = Color.rgb(23, 32, 51)
        canvas.drawText(pricing.grandTotalInWords.take(55), MARGIN, wordsY + 12, paint)

        return startY + boxHeight + 16
    }

    private fun drawTermsAndSignature(canvas: Canvas, paint: Paint, settings: CompanySettingsEntity, startY: Float) {
        var y = startY + 6

        // Terms Header
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 8f
        paint.color = Color.rgb(20, 38, 61)
        canvas.drawText("Commercial Terms & Conditions:", MARGIN, y, paint)

        // Signature on right
        val signX = PAGE_WIDTH - MARGIN - 160
        canvas.drawText("For ${settings.companyName}", signX, y, paint)

        y += 11
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 7f
        paint.color = Color.rgb(102, 112, 133)

        val terms = settings.standardTerms.split("\n").take(5)
        for (term in terms) {
            canvas.drawText(term.take(65), MARGIN, y, paint)
            y += 9
        }

        // Signature line
        val signY = startY + 50
        paint.color = Color.rgb(200, 205, 215)
        canvas.drawLine(signX, signY, PAGE_WIDTH - MARGIN, signY, paint)

        paint.color = Color.rgb(20, 38, 61)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 7.5f
        canvas.drawText("Authorized Signatory", signX + 25, signY + 12, paint)
    }

    private fun drawPageNumber(canvas: Canvas, paint: Paint, pageNum: Int) {
        paint.color = Color.rgb(152, 162, 179)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 7.5f
        val footerText = "Generated by SepMist Industrial Platform | Page $pageNum"
        val textWidth = paint.measureText(footerText)
        canvas.drawText(footerText, (PAGE_WIDTH.toFloat() - textWidth) / 2f, PAGE_HEIGHT.toFloat() - 16f, paint)
    }

    private fun drawRightAlignedText(canvas: Canvas, paint: Paint, text: String, x: Float, y: Float) {
        val width = paint.measureText(text)
        canvas.drawText(text, x - width, y, paint)
    }
}
