package com.mmk.paymentintegration

import platform.UIKit.*
import platform.Foundation.*
import platform.CoreGraphics.*
import platform.UserNotifications.*
import com.mmk.paymentintegration.domain.PaymentRequest
import kotlinx.cinterop.*

class IOSPlatform: Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
}

actual fun getPlatform(): Platform = IOSPlatform()

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
actual fun downloadReceipt(request: PaymentRequest, transactionId: String) {
    val pdfData = NSMutableData()
    val pageWidth = 400.0
    val pageHeight = 700.0
    val pageRect = CGRectMake(0.0, 0.0, pageWidth, pageHeight)

    UIGraphicsBeginPDFContextToData(pdfData, pageRect, null)
    UIGraphicsBeginPDFPage()

    // Background
    UIColor.whiteColor.setFill()
    UIRectFill(pageRect)

    // Header (Teal color)
    val headerRect = CGRectMake(0.0, 0.0, pageWidth, 120.0)
    UIColor.colorWithRed(0.0, 0.5, 0.5, 1.0).setFill()
    UIRectFill(headerRect)

    fun drawText(text: String, x: Double, y: Double, font: UIFont, color: UIColor) {
        val nsText = NSString.create(string = text)
        val attrs = mapOf<Any?, Any?>(
            NSFontAttributeName to font,
            NSForegroundColorAttributeName to color
        )
        nsText.drawAtPoint(CGPointMake(x, y), withAttributes = attrs)
    }

    drawText("United Finance PLC", 20.0, 40.0, UIFont.boldSystemFontOfSize(24.0), UIColor.whiteColor)
    drawText("Official Payment Receipt", 20.0, 75.0, UIFont.systemFontOfSize(14.0), UIColor.whiteColor)

    val badgeColor = UIColor.colorWithRed(0.298, 0.686, 0.314, 1.0)
    badgeColor.setFill()
    val badgeRect = CGRectMake(pageWidth - 60.0, 40.0, 40.0, 40.0)
    UIBezierPath.bezierPathWithOvalInRect(badgeRect).fill()
    drawText("✔", pageWidth - 48.0, 48.0, UIFont.boldSystemFontOfSize(20.0), UIColor.whiteColor)

    drawText("৳ ${request.amount}", 20.0, 160.0, UIFont.boldSystemFontOfSize(36.0), UIColor.blackColor)
    drawText("Transaction Successful", 20.0, 205.0, UIFont.systemFontOfSize(14.0), UIColor.grayColor)

    val linePath = UIBezierPath.bezierPath()
    linePath.moveToPoint(CGPointMake(20.0, 230.0))
    linePath.addLineToPoint(CGPointMake(pageWidth - 20.0, 230.0))
    UIColor.lightGrayColor.setStroke()
    linePath.setLineWidth(1.0)
    linePath.stroke()

    var y = 260.0
    val lineSpacing = 35.0

    fun drawDetail(label: String, value: String) {
        drawText(label, 20.0, y, UIFont.systemFontOfSize(12.0), UIColor.grayColor)
        drawText(value, 150.0, y, UIFont.boldSystemFontOfSize(12.0), UIColor.blackColor)
        y += lineSpacing
    }

    drawDetail("Transaction ID", transactionId)
    drawDetail("Order ID", request.orderId)
    
    val formatter = NSDateFormatter()
    formatter.dateFormat = "dd MMM yyyy, hh:mm a"
    drawDetail("Date/Time", formatter.stringFromDate(NSDate()))
    drawDetail("Customer", request.customerName)
    drawDetail("Phone", request.customerPhone)
    drawDetail("Product", request.productName)

    val footerLinePath = UIBezierPath.bezierPath()
    footerLinePath.moveToPoint(CGPointMake(20.0, 630.0))
    footerLinePath.addLineToPoint(CGPointMake(pageWidth - 20.0, 630.0))
    UIColor.lightGrayColor.setStroke()
    footerLinePath.stroke()

    drawText("Thank you for choosing United Finance", 80.0, 650.0, UIFont.systemFontOfSize(11.0), UIColor.grayColor)

    UIGraphicsEndPDFContext()

    // Save to temp file
    val fileName = "UF_Receipt_${transactionId}.pdf"
    val tempDir = NSTemporaryDirectory()
    val filePath = tempDir + fileName
    pdfData.writeToFile(filePath, true)
    val fileUrl = NSURL.fileURLWithPath(filePath)

    // Notify User
    val content = UNMutableNotificationContent()
    content.setTitle("Receipt Downloaded")
    content.setBody("Receipt for $transactionId is ready.")
    val request = UNNotificationRequest.requestWithIdentifier("receipt_done", content, null)
    UNUserNotificationCenter.currentNotificationCenter().addNotificationRequest(request, null)

    // Open/Share PDF
    val window = UIApplication.sharedApplication.keyWindow
    val rootVC = window?.rootViewController
    if (rootVC != null) {
        val activityController = UIActivityViewController(listOf(fileUrl), null)
        rootVC.presentViewController(activityController, true, null)
    }
}
