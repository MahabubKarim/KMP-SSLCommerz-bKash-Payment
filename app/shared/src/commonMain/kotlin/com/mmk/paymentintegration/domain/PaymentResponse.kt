package com.mmk.paymentintegration.domain

import com.mmk.paymentintegration.CommonSerializable
import kotlinx.serialization.Serializable

@Serializable
data class PaymentResponse(
    val success: Boolean,
    val paymentUrl: String? = null,
    val paymentId: String? = null,
    val message: String? = null
) : CommonSerializable
