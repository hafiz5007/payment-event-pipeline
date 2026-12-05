package com.shardar.paymentpipeline.kafka

import com.shardar.paymentpipeline.event.PaymentCreatedEvent
import com.shardar.paymentpipeline.observability.CorrelationIdConstants
import com.shardar.paymentpipeline.observability.PaymentMetrics
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.beans.factory.annotation.Value
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.support.SendResult
import org.springframework.stereotype.Component
import java.util.concurrent.CompletableFuture

/**
 * Produces PaymentCreatedEvent messages to Kafka.
 *
 * Phase 5 upgrades:
 *   - Injected PaymentMetrics — record publish counter, latency, failures
 *   - Correlation ID propagation — pulls from MDC, attaches as Kafka header
 *   - Per-currency tagged counter
 *
 * Message key = paymentId.toString() — ordering per payment within partition.
 *
 * TODO (YOUR code — Phase 5 additions, on top of Phase 2 publish logic):
 *   1. Record metrics (uncomment lines in the method body)
 *   2. Attach correlation-id header to the ProducerRecord
 *   3. Attach schema-version header for forward compatibility
 *
 * === Example of a Phase 5-complete publish() ===
 *
 *   fun publish(event: PaymentCreatedEvent): CompletableFuture<SendResult<String, Any>> {
 *       val key = event.paymentId.toString()
 *       val correlationId = MDC.get(CorrelationIdConstants.MDC_KEY)
 *
 *       val record = ProducerRecord<String, Any>(topic, null, key, event).apply {
 *           correlationId?.let { headers().add(CorrelationIdConstants.KAFKA_HEADER, it.toByteArray()) }
 *           headers().add("schema-version", "1".toByteArray())
 *       }
 *
 *       return metrics.publishTimer.recordCallable {
 *           val future = kafkaTemplate.send(record)
 *           future.whenComplete { result, ex ->
 *               if (ex != null) {
 *                   metrics.publishFailureCounter.increment()
 *                   log.error("Failed to publish paymentId={}", event.paymentId, ex)
 *               } else {
 *                   metrics.publishedCounter.increment()
 *                   metrics.publishedByCurrency(event.currency.name).increment()
 *                   log.info("Published paymentId={} partition={} offset={}",
 *                       event.paymentId, result.recordMetadata.partition(), result.recordMetadata.offset())
 *               }
 *           }
 *           future
 *       }!!
 *   }
 */
@Component
class PaymentEventProducer(
    private val kafkaTemplate: KafkaTemplate<String, Any>,
    private val metrics: PaymentMetrics,
    @Value("\${app.kafka.topics.payment-created}") private val topic: String
) {

    private val log = LoggerFactory.getLogger(PaymentEventProducer::class.java)

    fun publish(event: PaymentCreatedEvent): CompletableFuture<SendResult<String, Any>> {
        val correlationId = MDC.get(CorrelationIdConstants.MDC_KEY)
        log.debug(
            "Publishing PaymentCreatedEvent topic={} paymentId={} correlationId={}",
            topic, event.paymentId, correlationId
        )

        // TODO (your code — see top-of-file example for full Phase 5 implementation):
        //   - Build ProducerRecord with correlation-id header
        //   - Wrap send() in metrics.publishTimer.recordCallable { ... }
        //   - On success: metrics.publishedCounter.increment() + tagged counter
        //   - On failure: metrics.publishFailureCounter.increment()

        TODO("Phase 2+5 — implement publish with metrics + headers (see top-of-file example)")
    }
}
