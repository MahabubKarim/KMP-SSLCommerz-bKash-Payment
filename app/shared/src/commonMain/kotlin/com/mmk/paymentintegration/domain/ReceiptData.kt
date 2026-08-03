package com.mmk.paymentintegration.domain

import kotlinx.serialization.Serializable

@Serializable
data class ReceiptData(
    val transactionId: String,
    val orderId: String,
    val amount: Double,
    val currency: String,
    val date: String,
    val customerName: String,
    val customerPhone: String,
    val productName: String
)
