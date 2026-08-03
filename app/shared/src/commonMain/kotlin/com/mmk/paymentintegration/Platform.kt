package com.mmk.paymentintegration

import com.mmk.paymentintegration.domain.PaymentRequest

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect fun downloadReceipt(request: PaymentRequest, transactionId: String)
