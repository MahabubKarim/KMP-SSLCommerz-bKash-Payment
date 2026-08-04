package com.mmk.paymentintegration.ui.screens

import kotlinx.serialization.Serializable
import com.mmk.paymentintegration.domain.PaymentRequest
import androidx.navigation3.runtime.NavKey

@Serializable
sealed interface Route : NavKey

@Serializable
data object PaymentRoute : Route

@Serializable
data class ConfirmationRoute(val request: PaymentRequest) : Route

@Serializable
data class PaymentWebViewRoute(val url: String, val request: PaymentRequest) : Route

@Serializable
data class SuccessRoute(val request: PaymentRequest, val transactionId: String) : Route

@Serializable
data class FailureRoute(val errorMessage: String) : Route

@Serializable
data object CancelledRoute : Route

@Serializable
data object RiskRoute : Route
