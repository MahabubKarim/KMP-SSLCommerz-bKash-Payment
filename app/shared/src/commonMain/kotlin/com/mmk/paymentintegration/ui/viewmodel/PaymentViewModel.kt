package com.mmk.paymentintegration.ui.viewmodel

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.mmk.paymentintegration.domain.PaymentRepository
import com.mmk.paymentintegration.domain.PaymentRequest
import com.mmk.paymentintegration.domain.PaymentResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PaymentViewModel(private val repository: PaymentRepository) : ScreenModel {
    private val _paymentResponse = MutableStateFlow<PaymentResponse?>(null)
    val paymentResponse: StateFlow<PaymentResponse?> = _paymentResponse

    fun initiatePayment(request: PaymentRequest) {
        screenModelScope.launch {
            val response = repository.initiatePayment(request)
            _paymentResponse.value = response
        }
    }
}
