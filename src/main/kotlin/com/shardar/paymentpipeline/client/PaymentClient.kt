package com.shardar.paymentpipeline.client

import com.shardar.paymentpipeline.model.CreatePaymentRequest
import com.shardar.paymentpipeline.model.PaymentResponse
import org.springframework.http.MediaType
import org.springframework.web.client.RestClient

/**
 * Standalone HTTP client for the Payment API.
 *
 * This is a DEMO / INTEGRATION client — NOT a Spring bean.
 * Deliberate: a real external caller runs in a different JVM, so the client
 * must stand alone. Useful for:
 *   - Smoke testing a running instance
 *   - Load testing scripts
 *   - Integration test fixtures that drive the API from outside
 *
 * Usage (Kotlin):
 *   val client = PaymentClient("http://localhost:8080")
 *   val response = client.createPayment(request)
 *
 * TODO (your call):
 *   - Add correlation-ID header on every request (UUID per call)
 *   - Add retry with exponential backoff (e.g., 3 attempts on 5xx)
 *   - Add timeout configuration (connect + read)
 *   - Add idempotency-key header once API supports it
 *   - Consider swapping RestClient for WebClient if you want async/reactive
 */
class PaymentClient(baseUrl: String = DEFAULT_BASE_URL) {

    private val restClient: RestClient = RestClient.builder()
        .baseUrl(baseUrl)
        .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
        .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
        .build()

    /**
     * POST /api/v1/payments
     *
     * TODO: wrap in try/catch and convert HTTP error bodies (ProblemDetail) into
     * typed exceptions you can handle at the caller.
     */
    fun createPayment(request: CreatePaymentRequest): PaymentResponse {
        return restClient.post()
            .uri("/api/v1/payments")
            .body(request)
            .retrieve()
            .body(PaymentResponse::class.java)
            ?: error("Payment API returned empty body")
    }

    companion object {
        const val DEFAULT_BASE_URL = "http://localhost:8080"
    }
}

/**
 * Standalone demo runner — invoke from IntelliJ Run menu or:
 *   ./gradlew -q run --args="demo"   (not wired up by default — add application plugin if you want)
 *
 * Prerequisites to run this against a live instance:
 *   1. docker compose up -d        (start Kafka)
 *   2. ./gradlew bootRun           (start Spring Boot app)
 *   3. Run this main() from IntelliJ
 *
 * TODO: implement your demo flow below. Example to get started:
 *
 *   val client = PaymentClient()
 *   val request = CreatePaymentRequest(
 *       amount      = java.math.BigDecimal("100.00"),
 *       currency    = com.shardar.paymentpipeline.model.Currency.GBP,
 *       fromAccount = "ACC-001",
 *       toAccount   = "ACC-002",
 *       reference   = "Demo payment ${java.time.LocalDateTime.now()}"
 *   )
 *   val response = client.createPayment(request)
 *   println("Created payment: $response")
 */
fun main() {
    println("TODO: implement demo flow in PaymentClient.main()")
    println("See top-of-file documentation for example usage.")
}
