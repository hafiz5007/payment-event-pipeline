package com.shardar.paymentpipeline.event

import com.shardar.paymentpipeline.model.Currency
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * Event published to Kafka when a payment is successfully created.
 *
 * Topic: payment.created (see application.yml: app.kafka.topics.payment-created)
 *
 * Downstream consumers subscribe to react to this event:
 *   - NotificationConsumer (Phase 3)
 *   - (future) FraudCheckConsumer, ReconciliationConsumer, AuditConsumer
 *
 * Serialisation: JSON via Jackson (configured in application.yml).
 * The event is published with paymentId as the message KEY to guarantee
 * ordering per payment within a partition.
 *
 * TODO (your call — schema evolution concerns):
 *   - Add schema version field (e.g., val schemaVersion: Int = 1) for backwards compatibility
 *   - Add correlationId for cross-service tracing (propagate from HTTP request header)
 *   - Add eventId (UUID) separate from paymentId for idempotent consumers
 *   - Consider adding producer metadata (val source: String = "payment-api", val env: String)
 *   - If moving to Avro/Protobuf later, this class becomes the generated schema
 */
data class PaymentCreatedEvent(
    val paymentId: UUID,
    val amount: BigDecimal,
    val currency: Currency,
    val fromAccount: String,
    val toAccount: String,
    val reference: String?,
    val createdAt: Instant
)
