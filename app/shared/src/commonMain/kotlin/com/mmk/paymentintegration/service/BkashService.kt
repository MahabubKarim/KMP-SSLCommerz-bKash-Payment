package com.mmk.paymentintegration.service

import com.mmk.paymentintegration.domain.PaymentRequest
import com.mmk.paymentintegration.domain.PaymentResponse
import com.mmk.paymentintegration.domain.PaymentStatus
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.util.encodeBase64
import kotlinx.serialization.json.*
import kotlin.text.get

class BkashService(private val client: HttpClient) : IPaymentService {
    private val appKey = "your_app_key"
    private val appSecret = "your_app_secret"
    private val baseUrl = "https://tokenized.sandbox.bka.sh/v1.2.0-beta"

    private var token: String? = null

    private suspend fun getToken(): String? {
        if (token != null) return token
       /* val auth = io.ktor.util.encodeBase64("$appKey:$appSecret")
        val response = client.post("$baseUrl/tokenized/checkout/token/grant") {
            header("Authorization", "Basic $auth")
            contentType(ContentType.Application.Json)
            setBody(buildJsonObject {
                put("app_key", appKey)
                put("app_secret", appSecret)
            })
        }*/
        //val json = Json.parseToJsonElement(response.bodyAsText()).jsonObject
        // token = json["id_token"]?.jsonPrimitive?.content
        token = ""
        return token
    }

    override suspend fun initiatePayment(request: PaymentRequest): PaymentResponse {
        return try {
            val authToken = getToken() ?: return PaymentResponse(success = false, message = "Token failed")
            val response = client.post("$baseUrl/tokenized/checkout/create") {
                header("Authorization", "Bearer $authToken")
                header("X-APP-Key", appKey)
                contentType(ContentType.Application.Json)
                setBody(buildJsonObject {
                    put("mode", "0011")
                    put("payerReference", request.customerPhone)
                    put("callbackURL", "https://yourdomain.com/payment/bkash/callback")
                    put("amount", request.amount.toString())
                    put("currency", request.currency)
                    put("intent", "sale")
                    put("merchantInvoiceNumber", request.orderId)
                })
            }
            val json = Json.parseToJsonElement(response.bodyAsText()).jsonObject
            if (json["statusCode"]?.jsonPrimitive?.content == "0000") {
                PaymentResponse(
                    success = true,
                    paymentUrl = json["bkashURL"]?.jsonPrimitive?.content,
                    paymentId = json["paymentID"]?.jsonPrimitive?.content
                )
            } else {
                PaymentResponse(success = false, message = json["statusMessage"]?.jsonPrimitive?.content)
            }
        } catch (e: Exception) {
            PaymentResponse(success = false, message = e.message)
        }
    }

    override suspend fun checkPaymentStatus(paymentId: String): PaymentStatus {
        return PaymentStatus(status = "UNKNOWN")
    }
}
