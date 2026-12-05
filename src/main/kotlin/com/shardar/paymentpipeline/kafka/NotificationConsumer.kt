package com.shardar.paymentpipeline.kafka

import com.shardar.paymentpipeline.event.PaymentCreatedEvent
import com.shardar.paymentpipeline.observability.CorrelationIdConstants
import com.shardar.paymentpipeline.observability.PaymentMetrics
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.Acknowledgment
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.handler.annotation.Header
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.stereotype.Component

/**
 * Consumer: notification pipeline.
 *
 * Phase 5 upgrades:
 *   - Correlation ID extracted from Kafka header → set in MDC for consumer logs
 *   - PaymentMetrics injected — record consumed counter, latency, failures
 *   - MDC cleaned up in finally block to prevent cross-message leakage
 *
 * Previous Phase 3 design points still apply:
 *   - Manual acknowledgement (only after successful notify())
 *   - Per-partition ordering preserved (paymentId key)
 *   - Failures re-thrown → DefaultErrorHandler retries → DLT after max attempts
 *
 * ========== TODO (YOUR code) ==========
 *
 * 1. Implement notify() — see Phase 3 options (log-only is simplest)
 *
 * 2. Record metrics (uncomment in method body):
 *      - metrics.consumedCounter.increment() on receive
 *      - metrics.consumeTimer.record { ... } wrapping the process
 *      - metrics.notifyFailureCounter.increment() on exception
 *
 * 3. Extract correlation-id header into MDC (uncomment in method body)
 *
 * === Example of a Phase 5-complete consume() ===
 *
 *   fun consume(
 *       @Payload event: PaymentCreatedEvent,
 *       @Header(KafkaHeaders.RECEIVED_TOPIC) topic: String,
 *       @Header(KafkaHeaders.RECEIVED_PARTITION) partition: Int,
 *       @Header(KafkaHeaders.OFFSET) offset: Long,
 *       @Header(value = CorrelationIdConstants.KAFKA_HEADER, required = false) correlationIdHeader: ByteArray?,
 *       ack: Acknowledgment
 *   ) {
 *       val correlationId = correlationIdHeader?.decodeToString() ?: "unknown"
 *       MDC.put(CorrelationIdConstants.MDC_KEY, correlationId)
 *
 *       metrics.consumedCounter.increment()
 *
 *       try {
 *           metrics.consumeTimer.recordCallable {
 *               log.info("Received paymentId={} partition={} offset={}", event.paymentId, partition, offset)
 *               notify(event)
 *               ack.acknowledge()
 *           }
 *       } catch (ex: Exception) {
 *           metrics.notifyFailureCounter.increment()
 *           log.error("Processing failed paymentId={}", event.paymentId, ex)
 *           throw ex
 *       } finally {
 *           MDC.remove(CorrelationIdConstants.MDC_KEY)
 *       }
 *   }
 */
@Component
class NotificationConsumer(
    private val metrics: PaymentMetrics
) {

    private val log = LoggerFactory.getLogger(NotificationConsumer::class.java)

    @KafkaListener(
        topics = ["\${app.kafka.topics.payment-created}"],
        groupId = "\${spring.kafka.consumer.group-id}"
    )
    fun consume(
        @Payload event: PaymentCreatedEvent,
        @Header(KafkaHeaders.RECEIVED_TOPIC) topic: String,
        @Header(KafkaHeaders.RECEIVED_PARTITION) partition: Int,
        @Header(KafkaHeaders.OFFSET) offset: Long,
        @Header(value = CorrelationIdConstants.KAFKA_HEADER, required = false) correlationIdHeader: ByteArray?,
        ack: Acknowledgment
    ) {
        val correlationId = correlationIdHeader?.decodeToString() ?: "unknown"
        MDC.put(CorrelationIdConstants.MDC_KEY, correlationId)

        log.info(
            "Received event topic={} partition={} offset={} paymentId={} amount={} currency={}",
            topic, partition, offset, event.paymentId, event.amount, event.currency
        )

        try {
            // TODO (YOUR code):
            //   metrics.consumedCounter.increment()
            //   metrics.consumeTimer.recordCallable {
            //       notify(event)
            //       ack.acknowledge()
            //   }

            notify(event)
            ack.acknowledge()
            log.debug("Acknowledged paymentId={}", event.paymentId)
        } catch (ex: Exception) {
            // metrics.notifyFailureCounter.increment()  // TODO: uncomment after wiring metrics
            log.error("Processing failed for paymentId={} — will retry via error handler", event.paymentId, ex)
            throw ex
        } finally {
            MDC.remove(CorrelationIdConstants.MDC_KEY)
        }
    }

    /**
     * Dispatch the notification for a payment event.
     * TODO (YOUR code — Phase 3): implement delivery mechanism.
     */
    private fun notify(event: PaymentCreatedEvent) {
        TODO("Phase 3 — implement notification delivery")
    }
}
