package com.mmk.paymentintegration

import com.mmk.paymentintegration.domain.PaymentRequest
import java.awt.Desktop
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class JVMPlatform: Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
}

actual fun getPlatform(): Platform = JVMPlatform()

actual fun downloadReceipt(request: PaymentRequest, transactionId: String) {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    val dateStr = sdf.format(Date())

    val htmlContent = """
        <!DOCTYPE html>
        <html>
        <head>
            <style>
                body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; margin: 0; padding: 20px; background-color: #f4f4f4; }
                .receipt-container { background: white; max-width: 400px; margin: auto; border-radius: 8px; overflow: hidden; box-shadow: 0 4px 15px rgba(0,0,0,0.1); }
                .header { background-color: #008080; color: white; padding: 20px; position: relative; }
                .header h1 { margin: 0; font-size: 22px; }
                .header p { margin: 5px 0 0 0; font-size: 14px; opacity: 0.8; }
                .success-badge { position: absolute; top: 20px; right: 20px; background: #4CAF50; color: white; width: 40px; height: 40px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 24px; }
                .content { padding: 20px; }
                .amount { font-size: 32px; font-weight: bold; margin: 20px 0 5px 0; color: #333; }
                .status { color: #888; font-size: 14px; margin-bottom: 20px; }
                .divider { border-top: 1px solid #eee; margin: 20px 0; }
                .detail-row { display: flex; justify-content: space-between; margin-bottom: 15px; font-size: 13px; }
                .detail-label { color: #777; }
                .detail-value { font-weight: 600; color: #333; }
                .footer { padding: 20px; text-align: center; border-top: 1px dashed #ddd; color: #888; font-size: 12px; }
            </style>
        </head>
        <body>
            <div class="receipt-container">
                <div class="header">
                    <h1>United Finance PLC</h1>
                    <p>Official Payment Receipt</p>
                    <div class="success-badge">✔</div>
                </div>
                <div class="content">
                    <div class="amount">৳ ${request.amount}</div>
                    <div class="status">Transaction Successful</div>
                    <div class="divider"></div>
                    
                    <div class="detail-row">
                        <span class="detail-label">Transaction ID</span>
                        <span class="detail-value">$transactionId</span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">Order ID</span>
                        <span class="detail-value">${request.orderId}</span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">Date/Time</span>
                        <span class="detail-value">$dateStr</span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">Customer</span>
                        <span class="detail-value">${request.customerName}</span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">Phone</span>
                        <span class="detail-value">${request.customerPhone}</span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">Product</span>
                        <span class="detail-value">${request.productName}</span>
                    </div>
                </div>
                <div class="footer">
                    <p>Thank you for choosing United Finance</p>
                    <p>This is a computer generated receipt.</p>
                </div>
            </div>
        </body>
        </html>
    """.trimIndent()

    try {
        val tempDir = System.getProperty("java.io.tmpdir")
        val file = File(tempDir, "UF_Receipt_${transactionId}.html")
        file.writeText(htmlContent)
        
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(file)
        } else {
            println("Desktop is not supported. Receipt saved at: ${file.absolutePath}")
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
