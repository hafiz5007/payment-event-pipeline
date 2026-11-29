package com.shardar.paymentpipeline.model

import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * Outbound response after a payment is accepted (or rejected).
 *
 * Returned to the client synchronously — the Kafka event that fans out downstream
 * happens AFTER this response in Phase 2+.
 *
 * TODO (your call):
 *   - Decide whether paymentId generation lives in PaymentService (recommended) or DB layer.
 *   - Consider whether to include a `links` field for HATEOAS-style self-references.
 */
data class PaymentResponse(
    val paymentId: UUID,
    val status: PaymentStatus,
    val amount: BigDecimal,
    val currency: Currency,
    val fromAccount: String,
    val toAccount: String,
    val reference: String?,
    val createdAt: Instant
)
