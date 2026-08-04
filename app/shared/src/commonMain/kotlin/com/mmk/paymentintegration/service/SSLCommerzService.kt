package com.mmk.paymentintegration.service

import com.mmk.paymentintegration.domain.PaymentRequest
import com.mmk.paymentintegration.domain.PaymentResponse
import com.mmk.paymentintegration.domain.PaymentStatus
import io.ktor.client.*
import io.ktor.client.request.forms.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.json.*
import kotlin.text.get

class SSLCommerzService(private val client: HttpClient) : IPaymentService {

    /*private val storeId = "mmk68da57a70d89b"
    private val storePassword = "mmk68da57a70d89b@ssl"*/

    private val storeId = "unite6a70234ccc246"
    private val storePassword = "ab519de2b2014417b5cd480616155918"
    private val baseUrl = "https://sandbox.sslcommerz.com"

    companion object {
        const val SUCCESS_URL = "https://sandbox-gw.sslcommerz.com/success"
        const val FAIL_URL = "https://sandbox-gw.sslcommerz.com/fail"
        const val CANCEL_URL = "https://sandbox-gw.sslcommerz.com/cancel"
    }

    override suspend fun initiatePayment(request: PaymentRequest): PaymentResponse {
        val formParams = parameters {
            append("store_id", storeId)
            append("store_passwd", storePassword)
            append("total_amount", request.amount.toString())
            append("currency", request.currency)
            append("tran_id", request.orderId)
            append("success_url", SUCCESS_URL)
            append("fail_url", FAIL_URL)
            append("cancel_url", CANCEL_URL)
            append("cus_name", request.customerName)
            append("cus_email", request.customerEmail)
            append("cus_phone", request.customerPhone)
            append("cus_add1", request.customerAddress ?: "")
            append("product_category", request.productCategory ?: "")
            append("product_name", request.productName)
        }

        println("SSLCommerz Request Payload:")
        formParams.entries().forEach { (key, values) ->
            println("$key: ${values.joinToString()}")
        }

        val browserUrl = URLBuilder("$baseUrl/gwprocess/v4/api.php").apply {
            parameters.appendAll(formParams)
        }.buildString()
        println("Full URL for browser testing (GET equivalent): $browserUrl")

        return try {
            val response = client.submitForm(
                url = "$baseUrl/gwprocess/v4/api.php",
                formParameters = formParams
            )
            val content = response.bodyAsText()
            val json = Json.parseToJsonElement(content).jsonObject
            if (json["status"]?.jsonPrimitive?.content == "SUCCESS") {
                PaymentResponse(
                    success = true,
                    paymentUrl = json["GatewayPageURL"]?.jsonPrimitive?.content,
                    paymentId = json["sessionkey"]?.jsonPrimitive?.content
                )
            } else {
                PaymentResponse(success = false, message = json["failedreason"]?.jsonPrimitive?.content)
            }
        } catch (e: Exception) {
            PaymentResponse(success = false, message = e.message)
        }
    }

    override suspend fun checkPaymentStatus(paymentId: String): PaymentStatus {
        return PaymentStatus(status = "UNKNOWN")
    }
}
