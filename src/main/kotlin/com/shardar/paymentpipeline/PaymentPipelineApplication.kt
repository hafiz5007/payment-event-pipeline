package com.shardar.paymentpipeline

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

/**
 * Entry point for the Payment Event Pipeline.
 *
 * Responsibilities (at repo level):
 *   - Accepts payment creation requests via REST
 *   - Publishes PaymentCreatedEvent to Kafka
 *   - Consumes PaymentCreatedEvent in notification pipeline
 *
 * Phase 0 scope: boot only — no controllers / producers / consumers yet.
 * Those arrive in Phase 1, 2, and 3 respectively.
 */
@SpringBootApplication
class PaymentPipelineApplication

fun main(args: Array<String>) {
    runApplication<PaymentPipelineApplication>(*args)
}
