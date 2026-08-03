package com.mmk.paymentintegration.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.mmk.paymentintegration.domain.PaymentRequest
import com.mmk.paymentintegration.service.SSLCommerzService
import com.mmk.paymentintegration.ui.components.PlatformWebView
import kotlin.time.Clock

data class PaymentWebViewScreen(
    val paymentUrl: String,
    val paymentRequest: PaymentRequest
) : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow

        Surface(
            modifier = Modifier.fillMaxSize().padding(top = 32.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            PlatformWebView(
                url = paymentUrl,
                onUrlChange = { url ->
                    when {
                        url.startsWith(SSLCommerzService.SUCCESS_URL) -> {
                            // Extract bank_tran_id if available, else generate one
                            val transactionId = url.split("?").lastOrNull()
                                ?.split("&")
                                ?.find { it.startsWith("bank_tran_id=") }
                                ?.split("=")
                                ?.lastOrNull()
                                ?: "TXN-${Clock.System.now().toEpochMilliseconds().toString().takeLast(8)}"

                            if (url.contains("risk", ignoreCase = true)) {
                                navigator.replace(RiskScreen())
                            } else {
                                navigator.replace(SuccessScreen(paymentRequest, transactionId))
                            }
                        }
                        url.startsWith(SSLCommerzService.FAIL_URL) -> {
                            navigator.replace(FailureScreen())
                        }
                        url.startsWith(SSLCommerzService.CANCEL_URL) -> {
                            navigator.replace(CancelledScreen())
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
