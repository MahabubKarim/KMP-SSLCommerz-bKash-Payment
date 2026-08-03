package com.mmk.paymentintegration.data.repository

import com.mmk.paymentintegration.domain.PaymentRepository
import com.mmk.paymentintegration.domain.PaymentRequest
import com.mmk.paymentintegration.domain.PaymentResponse
import com.mmk.paymentintegration.domain.PaymentStatus
import com.mmk.paymentintegration.service.PaymentServiceFactory

class PaymentRepositoryImpl(
    private val paymentServiceFactory: PaymentServiceFactory
) : PaymentRepository {
    override suspend fun initiatePayment(request: PaymentRequest): PaymentResponse {
        val service = paymentServiceFactory.getPaymentService(request.paymentMethod)
        return service.initiatePayment(request)
    }

    override suspend fun checkPaymentStatus(paymentId: String, method: String): PaymentStatus {
        val service = paymentServiceFactory.getPaymentService(method)
        return service.checkPaymentStatus(paymentId)
    }
}
