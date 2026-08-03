package com.mmk.paymentintegration.service

import com.mmk.paymentintegration.domain.PaymentRequest
import com.mmk.paymentintegration.domain.PaymentResponse
import com.mmk.paymentintegration.domain.PaymentStatus

interface IPaymentService {
    suspend fun initiatePayment(request: PaymentRequest): PaymentResponse
    suspend fun checkPaymentStatus(paymentId: String): PaymentStatus
}
