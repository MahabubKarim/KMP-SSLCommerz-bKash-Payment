package com.mmk.paymentintegration

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.content.FileProvider
import com.mmk.paymentintegration.domain.PaymentRequest
import org.koin.core.context.GlobalContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

actual fun getPlatform(): Platform = AndroidPlatform()

private const val CHANNEL_ID = "receipt_download"
private const val NOTIFICATION_ID = 1001

actual fun downloadReceipt(request: PaymentRequest, transactionId: String) {
    val context = GlobalContext.get().get<Context>()
    val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())
    val tag = "AndroidPlatform"
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    // Create Notification Channel for API 26+
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(CHANNEL_ID, "Receipt Download", NotificationManager.IMPORTANCE_LOW)
        notificationManager.createNotificationChannel(channel)
    }

    val builder = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.stat_sys_download)
        .setContentTitle("Downloading Receipt")
        .setContentText("Generating PDF for $transactionId")
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .setOngoing(true)
        .setProgress(0, 0, true)

    notificationManager.notify(NOTIFICATION_ID, builder.build())

    val pdfDocument = PdfDocument()
    try {
        val pageWidth = 300
        val pageHeight = 600
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint()

        // Draw background
        paint.color = Color.WHITE
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), paint)

        // Header (Teal color)
        paint.color = Color.parseColor("#008080")
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 100f, paint)

        paint.color = Color.WHITE
        paint.textSize = 22f
        paint.isFakeBoldText = true
        canvas.drawText("United Finance PLC", 20f, 50f, paint)

        paint.textSize = 14f
        paint.isFakeBoldText = false
        canvas.drawText("Official Payment Receipt", 20f, 75f, paint)

        // Success Badge (Checkmark)
        paint.color = Color.parseColor("#4CAF50")
        canvas.drawCircle(260f, 50f, 20f, paint)
        paint.color = Color.WHITE
        paint.textSize = 18f
        canvas.drawText("✔", 252f, 57f, paint)

        // Main Amount Display
        paint.color = Color.BLACK
        paint.textSize = 36f
        paint.isFakeBoldText = true
        val amountText = "৳ ${request.amount}"
        canvas.drawText(amountText, 20f, 160f, paint)

        paint.textSize = 14f
        paint.isFakeBoldText = false
        paint.color = Color.GRAY
        canvas.drawText("Transaction Successful", 20f, 190f, paint)

        // Horizontal line
        paint.color = Color.LTGRAY
        paint.strokeWidth = 1f
        canvas.drawLine(20f, 210f, 280f, 210f, paint)

        // Details Section
        var y = 250f
        val lineSpacing = 35f
        paint.textSize = 12f

        fun drawDetail(label: String, value: String) {
            paint.color = Color.GRAY
            paint.isFakeBoldText = false
            canvas.drawText(label, 20f, y, paint)
            paint.color = Color.BLACK
            paint.isFakeBoldText = true
            canvas.drawText(value, 130f, y, paint)
            y += lineSpacing
        }

        drawDetail("Transaction ID", transactionId)
        drawDetail("Order ID", request.orderId)
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        drawDetail("Date/Time", sdf.format(Date()))
        drawDetail("Customer", request.customerName)
        drawDetail("Phone", request.customerPhone)
        drawDetail("Product", request.productName)

        // Footer
        paint.color = Color.LTGRAY
        canvas.drawLine(20f, 530f, 280f, 530f, paint)
        paint.color = Color.GRAY
        paint.textSize = 11f
        paint.isFakeBoldText = false
        canvas.drawText("Thank you for choosing United Finance", 50f, 560f, paint)
        canvas.drawText("This is a computer generated receipt.", 55f, 580f, paint)

        pdfDocument.finishPage(page)

        val fileName = "UF_Receipt_${transactionId}.pdf"
        var pdfUri: Uri? = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            pdfUri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            pdfUri?.let {
                context.contentResolver.openOutputStream(it)?.use { outputStream ->
                    pdfDocument.writeTo(outputStream)
                }
            }
        } else {
            val downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadDir.exists()) downloadDir.mkdirs()
            val file = File(downloadDir, fileName)
            FileOutputStream(file).use { outputStream ->
                pdfDocument.writeTo(outputStream)
            }
            pdfUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }

        if (pdfUri != null) {
            builder.setContentText("Download Complete")
                .setProgress(0, 0, false)
                .setOngoing(false)
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
            notificationManager.notify(NOTIFICATION_ID, builder.build())

            mainHandler.post {
                Toast.makeText(context, "Receipt downloaded", Toast.LENGTH_SHORT).show()
                openPdf(context, pdfUri)
            }
        }
    } catch (e: Exception) {
        Log.e(tag, "Error generating receipt: ${e.message}", e)
        builder.setContentText("Download Failed")
            .setProgress(0, 0, false)
            .setOngoing(false)
        notificationManager.notify(NOTIFICATION_ID, builder.build())
        mainHandler.post {
            Toast.makeText(context, "Failed to download receipt", Toast.LENGTH_SHORT).show()
        }
    } finally {
        pdfDocument.close()
    }
}

private fun openPdf(context: Context, uri: Uri) {
    try {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "No PDF viewer found", Toast.LENGTH_SHORT).show()
    }
}
