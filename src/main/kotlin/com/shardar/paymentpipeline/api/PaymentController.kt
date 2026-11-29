package com.shardar.paymentpipeline.api

import com.shardar.paymentpipeline.model.CreatePaymentRequest
import com.shardar.paymentpipeline.model.PaymentResponse
import com.shardar.paymentpipeline.service.PaymentService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * REST controller for the Payments API.
 *
 * Thin orchestration layer — delegates all business logic to PaymentService.
 * The controller's job is HTTP concerns only: routing, status codes, content negotiation.
 *
 * Endpoint:
 *   POST /api/v1/payments
 *       Request:  CreatePaymentRequest (validated via @Valid)
 *       Response: 201 Created + PaymentResponse
 *       Errors:   400 Bad Request (validation) → handled by GlobalExceptionHandler
 *
 * TODO (your call):
 *   - Add GET /api/v1/payments/{id} to retrieve a payment by ID (needs persistence first).
 *   - Add GET /api/v1/payments to list payments (needs persistence first).
 *   - Add idempotency-key header support (prevents duplicate on retry).
 */
@RestController
@RequestMapping("/api/v1/payments")
class PaymentController(private val paymentService: PaymentService) {

    @PostMapping
    fun create(@Valid @RequestBody request: CreatePaymentRequest): ResponseEntity<PaymentResponse> {
        val response = paymentService.createPayment(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }
}
