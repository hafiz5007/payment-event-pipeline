package com.shardar.paymentpipeline.kafka

import com.shardar.paymentpipeline.observability.PaymentMetrics
import org.apache.kafka.common.TopicPartition
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer
import org.springframework.kafka.listener.DefaultErrorHandler
import org.springframework.kafka.support.serializer.DeserializationException
import org.springframework.util.backoff.ExponentialBackOff

/**
 * Kafka consumer-side configuration.
 *
 * Phase 5 upgrades:
 *   - Replaced log-only recoverer with DeadLetterPublishingRecoverer
 *     → failed messages (after retries) land in payment.created.DLT topic
 *   - Switched from FixedBackOff to ExponentialBackOff (1s → 2s → 4s → 8s, cap 30s)
 *   - DLT counter increment via PaymentMetrics
 *
 * === Full flow for a failing message ===
 *   1. NotificationConsumer throws an exception
 *   2. DefaultErrorHandler catches it, waits 1s, redelivers
 *   3. If it fails again, waits 2s, redelivers (max 5 attempts)
 *   4. If it still fails, DeadLetterPublishingRecoverer sends the record
 *      to payment.created.DLT (same partition, preserving ordering)
 *   5. Original message is acknowledged so consumer can move on
 *
 * === DLT operational practices ===
 *   - Monitor DLT lag separately — events there need human attention
 *   - Replay DLT messages back to the main topic once the root cause is fixed
 *     (e.g., via a Kafka Connect task or a manual admin script)
 *   - Alert on DLT counter growth rate (metrics.dltCounter > N/hour)
 *
 * TODO (your call):
 *   - Add RetryableTopic annotation alternative (declarative retry topics)
 *     — trade-off: harder to debug than imperative DefaultErrorHandler
 *   - Consider separate retry topics (payment.created.RETRY.1s, .4s, .10s)
 *     for stateful retries that survive consumer restarts
 *   - Add ErrorHandlingDeserializer wrapping JsonDeserializer to prevent
 *     a single poison message from blocking the partition
 */
@Configuration
class KafkaConsumerConfig {

    private val log = LoggerFactory.getLogger(KafkaConsumerConfig::class.java)

    /**
     * Routes failed messages to <topic>.DLT with the same partition.
     * KafkaTemplate is auto-wired by Spring Boot.
     */
    @Bean
    fun deadLetterPublishingRecoverer(
        kafkaTemplate: KafkaTemplate<String, Any>,
        metrics: PaymentMetrics
    ): DeadLetterPublishingRecoverer = DeadLetterPublishingRecoverer(kafkaTemplate) { record, _ ->
        metrics.dltCounter.increment()
        log.warn(
            "Routing to DLT topic={}.DLT partition={} offset={} key={}",
            record.topic(), record.partition(), record.offset(), record.key()
        )
        TopicPartition("${record.topic()}.DLT", record.partition())
    }

    /**
     * Retry strategy: exponential backoff 1s → 2s → 4s → 8s (cap 30s), max 5 attempts.
     * After max attempts, hands the record to the DLT recoverer.
     * Deserialisation errors skip retries (they'd fail again every time).
     */
    @Bean
    fun kafkaErrorHandler(recoverer: DeadLetterPublishingRecoverer): DefaultErrorHandler {
        val backoff = ExponentialBackOff(1000L, 2.0).apply {
            maxInterval = 30_000L
            maxElapsedTime = 60_000L
        }

        val handler = DefaultErrorHandler(recoverer, backoff)
        handler.addNotRetryableExceptions(DeserializationException::class.java)
        return handler
    }
}
