package com.mmk.paymentintegration.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mmk.paymentintegration.domain.PaymentRepository
import com.mmk.paymentintegration.domain.PaymentRequest
import com.mmk.paymentintegration.domain.PaymentResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PaymentViewModel(private val repository: PaymentRepository) : ViewModel() {
    private val _paymentResponse = MutableStateFlow<PaymentResponse?>(null)
    val paymentResponse: StateFlow<PaymentResponse?> = _paymentResponse

    fun initiatePayment(request: PaymentRequest) {
        viewModelScope.launch {
            val response = repository.initiatePayment(request)
            _paymentResponse.value = response
        }
    }
}
