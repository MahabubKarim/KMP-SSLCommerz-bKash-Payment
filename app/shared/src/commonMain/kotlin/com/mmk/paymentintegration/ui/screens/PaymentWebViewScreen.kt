package com.mmk.paymentintegration.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mmk.paymentintegration.domain.PaymentRequest
import com.mmk.paymentintegration.service.SSLCommerzService
import com.mmk.paymentintegration.ui.components.PlatformWebView
import kotlin.time.Clock

@Composable
fun PaymentWebViewScreen(
    url: String,
    request: PaymentRequest,
    onNavigateToSuccess: (PaymentRequest, String) -> Unit,
    onNavigateToFailure: (String) -> Unit,
    onNavigateToCancelled: () -> Unit,
    onNavigateToRisk: () -> Unit,
    onEnableBack: () -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxSize().padding(top = 32.dp),
        color = MaterialTheme.colorScheme.background
    ) {
        PlatformWebView(
            url = url,
            onUrlChange = { newUrl ->
                when {
                    newUrl.startsWith(SSLCommerzService.SUCCESS_URL) -> {
                        val transactionId = newUrl.split("?").lastOrNull()
                            ?.split("&")
                            ?.find { it.startsWith("bank_tran_id=") }
                            ?.split("=")
                            ?.lastOrNull()
                            ?: "TXN-${Clock.System.now().toEpochMilliseconds().toString().takeLast(8)}"

                        if (newUrl.contains("risk", ignoreCase = true)) {
                            onNavigateToRisk()
                        } else {
                            onNavigateToSuccess(request, transactionId)
                        }
                    }
                    newUrl.startsWith(SSLCommerzService.FAIL_URL) -> {
                        onNavigateToFailure("Payment failed")
                    }
                    newUrl.startsWith(SSLCommerzService.CANCEL_URL) -> {
                        onNavigateToCancelled()
                    }
                }
            },
            onError = { _ ->
                onEnableBack()
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}
