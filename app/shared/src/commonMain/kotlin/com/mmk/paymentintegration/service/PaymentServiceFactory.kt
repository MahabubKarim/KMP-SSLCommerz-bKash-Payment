package com.mmk.paymentintegration.service

/**
 * Factory to obtain an [IPaymentService] implementation for a given method name.
 *
 * The lookup is resilient: input is trimmed, lower-cased and common separators
 * are removed so callers can pass values like "SSLCommerz", "ssl-commerz",
 * " ssl_commerz ", or "bkash".
 */
class PaymentServiceFactory(
    private val sslCommerzService: SSLCommerzService,
    private val bkashService: BkashService
) {
    fun getPaymentService(method: String): IPaymentService {
        val normalized = method.trim().lowercase().replace("[^a-z0-9]".toRegex(), "")

        return when (normalized) {
            "sslcommerz", "ssl" -> sslCommerzService
            "bkash", "bk" -> bkashService
            else -> throw IllegalArgumentException(
                "Invalid payment method: '$method'. Supported: sslCommerz, bkash"
            )
        }
    }
}
