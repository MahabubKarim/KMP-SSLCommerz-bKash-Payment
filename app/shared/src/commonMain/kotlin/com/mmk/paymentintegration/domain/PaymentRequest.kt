package com.mmk.paymentintegration.domain

import com.mmk.paymentintegration.CommonSerializable
import kotlinx.serialization.Serializable

@Serializable
data class PaymentRequest(
    val orderId: String,
    val amount: Double,
    val customerName: String,
    val customerEmail: String,
    val customerPhone: String,
    val paymentMethod: String,
    val productName: String,
    val productCategory: String? = null,
    val currency: String = "BDT",
    val customerAddress: String? = null
) : CommonSerializable
