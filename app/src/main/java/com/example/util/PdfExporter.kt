package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.HistoryRecord
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExporter {
    fun exportHistoryToPdf(context: Context, historyList: List<HistoryRecord>) {
        if (historyList.isEmpty()) {
            Toast.makeText(context, "Histórico vazio. Nada para exportar.", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val pdfDocument = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            var pageNumber = 1

            var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            var page = pdfDocument.startPage(pageInfo)
            var canvas = page.canvas

            val titlePaint = Paint().apply {
                color = android.graphics.Color.rgb(0, 34, 4) // Deep hunter green matching app styling
                textSize = 15f
                isFakeBoldText = true
                isAntiAlias = true
            }

            val subtitlePaint = Paint().apply {
                color = android.graphics.Color.rgb(100, 110, 100)
                textSize = 9f
                isAntiAlias = true
            }

            val headerPaint = Paint().apply {
                color = android.graphics.Color.rgb(50, 50, 50)
                textSize = 9f
                isFakeBoldText = true
                isAntiAlias = true
            }

            val textPaint = Paint().apply {
                color = android.graphics.Color.BLACK
                textSize = 8f
                isAntiAlias = true
            }

            val linePaint = Paint().apply {
                color = android.graphics.Color.rgb(220, 220, 220)
                strokeWidth = 1f
            }

            var yPosition = 60f

            // Title
            canvas.drawText("RELATÓRIO DE HISTÓRICO DE LEITURAS", 40f, yPosition, titlePaint)
            yPosition += 20f

            val todayStr = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())
            canvas.drawText("Gerado em: $todayStr • Coletor PDA MT90", 40f, yPosition, subtitlePaint)
            yPosition += 35f

            // Table headers
            canvas.drawText("Data", 40f, yPosition, headerPaint)
            canvas.drawText("Operador", 110f, yPosition, headerPaint)
            canvas.drawText("Meta", 240f, yPosition, headerPaint)
            canvas.drawText("Master", 290f, yPosition, headerPaint)
            canvas.drawText("Leituras", 340f, yPosition, headerPaint)
            canvas.drawText("Entrega", 395f, yPosition, headerPaint)
            canvas.drawText("Ativo", 450f, yPosition, headerPaint)
            canvas.drawText("Humor", 505f, yPosition, headerPaint)

            yPosition += 10f
            canvas.drawLine(40f, yPosition, 555f, yPosition, linePaint)
            yPosition += 20f

            val moodLabels = listOf("Péssimo", "Ruim", "Normal", "Bom", "Excelente")

            for (record in historyList) {
                if (yPosition > pageHeight - 60f) {
                    pdfDocument.finishPage(page)
                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    yPosition = 60f

                    // Redraw header on subsequent pages
                    canvas.drawText("RELATÓRIO DE HISTÓRICO DE LEITURAS (Cont.)", 40f, yPosition, titlePaint)
                    yPosition += 30f
                    canvas.drawText("Data", 40f, yPosition, headerPaint)
                    canvas.drawText("Operador", 110f, yPosition, headerPaint)
                    canvas.drawText("Meta", 240f, yPosition, headerPaint)
                    canvas.drawText("Master", 290f, yPosition, headerPaint)
                    canvas.drawText("Leituras", 340f, yPosition, headerPaint)
                    canvas.drawText("Entrega", 395f, yPosition, headerPaint)
                    canvas.drawText("Ativo", 450f, yPosition, headerPaint)
                    canvas.drawText("Humor", 505f, yPosition, headerPaint)

                    yPosition += 10f
                    canvas.drawLine(40f, yPosition, 555f, yPosition, linePaint)
                    yPosition += 20f
                }

                // Draw values
                canvas.drawText(record.date, 40f, yPosition, textPaint)
                
                // Crop operator layout safe size
                val rawOp = record.operatorName.uppercase()
                val printOp = if (rawOp.length > 22) rawOp.substring(0, 20) + ".." else rawOp
                canvas.drawText(printOp, 110f, yPosition, textPaint)
                canvas.drawText(record.meta.toString(), 240f, yPosition, textPaint)
                canvas.drawText(record.master.toString(), 290f, yPosition, textPaint)
                canvas.drawText(record.totalScans.toString(), 340f, yPosition, textPaint)
                canvas.drawText("%.1f%%".format(record.deliveryPercentage), 395f, yPosition, textPaint)
                canvas.drawText(record.activeTime, 450f, yPosition, textPaint)
                
                val mIdx = record.moodIndex.coerceIn(0, 4)
                canvas.drawText(moodLabels[mIdx], 505f, yPosition, textPaint)

                yPosition += 15f
                canvas.drawLine(40f, yPosition, 555f, yPosition, linePaint)
                yPosition += 15f
            }

            pdfDocument.finishPage(page)

            // Save document into file system
            val cacheFile = File(context.cacheDir, "historico_leituras.pdf")
            val outputStream = FileOutputStream(cacheFile)
            pdfDocument.writeTo(outputStream)
            outputStream.flush()
            outputStream.close()
            pdfDocument.close()

            // Open share chooser
            val authority = "${context.packageName}.fileprovider"
            val uri = FileProvider.getUriForFile(context, authority, cacheFile)
            
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Histórico de Leituras PDA")
                putExtra(Intent.EXTRA_TEXT, "Segue em anexo o arquivo PDF com o histórico de leituras do coletor PDA MT90.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            
            val chooser = Intent.createChooser(intent, "Compartilhar Histórico PDF").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Erro ao exportar PDF: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }
}
