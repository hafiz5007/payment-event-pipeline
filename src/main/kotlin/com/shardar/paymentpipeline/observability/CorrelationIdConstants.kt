package com.shardar.paymentpipeline.observability

/**
 * Shared constants for correlation ID propagation across HTTP, Kafka, and logs.
 *
 * Correlation ID flow:
 *   Inbound HTTP → CorrelationIdFilter extracts/generates → MDC
 *   PaymentEventProducer reads MDC → writes to Kafka header
 *   NotificationConsumer reads Kafka header → writes to MDC
 *   Logback pattern renders MDC value in every log line
 *
 * Result: a single request's correlation ID appears in every log statement
 * across API, producer, consumer. Essential for debugging in production.
 */
object CorrelationIdConstants {
    /** HTTP header name for correlation ID (both inbound and outbound) */
    const val HEADER_NAME: String = "X-Correlation-ID"

    /** Key used in SLF4J MDC — referenced in logback-spring.xml pattern */
    const val MDC_KEY: String = "correlationId"

    /** Kafka message header name for correlation ID propagation */
    const val KAFKA_HEADER: String = "correlation-id"
}
