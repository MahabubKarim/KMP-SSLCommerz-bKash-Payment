package com.mmk.paymentintegration.domain

import com.mmk.paymentintegration.CommonSerializable
import kotlinx.serialization.Serializable

@Serializable
data class PaymentStatus(
    val status: String,
    val transactionId: String? = null,
    val amount: Double = 0.0,
    val paymentDate: String? = null
) : CommonSerializable
