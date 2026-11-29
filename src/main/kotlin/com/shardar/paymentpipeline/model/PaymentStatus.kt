package com.shardar.paymentpipeline.model

/**
 * Lifecycle states for a payment.
 *
 * Phase 1 only needs ACCEPTED and REJECTED.
 * TODO (your call): add states as workflow grows (PROCESSING, SETTLED, REVERSED, FAILED, etc.)
 * Decide whether these are driven by the API layer or by downstream Kafka consumers.
 */
enum class PaymentStatus {
    ACCEPTED,
    REJECTED
}
