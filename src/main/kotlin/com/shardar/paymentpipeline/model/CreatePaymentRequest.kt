package com.shardar.paymentpipeline.model

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Digits
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.math.BigDecimal

/**
 * Inbound request for creating a payment.
 *
 * Field-level validation handled by Jakarta Validation annotations below.
 * Business-level validation (e.g., account exists, balance sufficient, currency allowed for route)
 * belongs in PaymentService — NOT here.
 *
 * TODO (your call):
 *   - Tighten / loosen the DecimalMin and Size constraints to match your business rules.
 *   - Consider adding @Pattern for account number formats if you adopt a standard (IBAN, sort code).
 *   - Decide whether reference should be mandatory in your domain.
 */
data class CreatePaymentRequest(

    @field:NotNull(message = "amount is required")
    @field:DecimalMin(value = "0.01", message = "amount must be greater than zero")
    @field:Digits(integer = 15, fraction = 2, message = "amount must have max 2 decimal places")
    val amount: BigDecimal,

    @field:NotNull(message = "currency is required")
    val currency: Currency,

    @field:NotBlank(message = "fromAccount is required")
    @field:Size(min = 3, max = 50, message = "fromAccount must be 3-50 characters")
    val fromAccount: String,

    @field:NotBlank(message = "toAccount is required")
    @field:Size(min = 3, max = 50, message = "toAccount must be 3-50 characters")
    val toAccount: String,

    @field:Size(max = 140, message = "reference must be 140 characters or fewer")
    val reference: String? = null
)
