package com.shardar.paymentpipeline.kafka

import org.apache.kafka.clients.admin.NewTopic
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.config.TopicBuilder

/**
 * Kafka producer-side configuration.
 *
 * Note: ProducerFactory and KafkaTemplate beans are AUTO-CONFIGURED by Spring Boot
 * from the `spring.kafka.producer.*` properties in application.yml.
 * You do NOT need to declare them here — Spring handles it.
 *
 * This class exists to:
 *   1. Register the Kafka topics we need (via NewTopic beans — auto-created on app startup)
 *   2. House any producer-specific overrides if auto-config isn't enough
 *
 * Current topic registered:
 *   - payment.created (3 partitions, replication factor 1 for local dev)
 *
 * TODO (your call):
 *   - Adjust partitions based on expected QPS. 3 is a safe starting point.
 *     Rule of thumb: start partitions = (expected_throughput_MBps / consumer_throughput_MBps)
 *   - Bump replicas to 3 in production (local dev uses 1 since single broker)
 *   - Add retention policy if needed (e.g., configs {"retention.ms" = "604800000"} for 7 days)
 *   - Consider compaction for topics where latest-value-wins semantics apply
 *   - In Phase 5+ add a dead letter topic bean here (e.g., payment.created.DLT)
 */
@Configuration
class KafkaProducerConfig {

    @Bean
    fun paymentCreatedTopic(
        @Value("\${app.kafka.topics.payment-created}") topicName: String
    ): NewTopic = TopicBuilder.name(topicName)
        .partitions(3)
        .replicas(1)
        .build()

    /**
     * Dead letter topic for events that fail after all retries in NotificationConsumer.
     * Same partitions as main topic so ordering guarantees per key are preserved.
     * Longer retention — DLT messages need human attention, don't age out quickly.
     */
    @Bean
    fun paymentCreatedDltTopic(
        @Value("\${app.kafka.topics.payment-created}") topicName: String
    ): NewTopic = TopicBuilder.name("$topicName.DLT")
        .partitions(3)
        .replicas(1)
        .config("retention.ms", "2592000000") // 30 days — DLT retention
        .build()
}
