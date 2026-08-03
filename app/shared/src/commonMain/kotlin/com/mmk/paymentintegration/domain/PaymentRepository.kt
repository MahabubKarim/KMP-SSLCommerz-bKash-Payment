package com.mmk.paymentintegration.domain

interface PaymentRepository {
    suspend fun initiatePayment(request: PaymentRequest): PaymentResponse
    suspend fun checkPaymentStatus(paymentId: String, method: String): PaymentStatus
}
