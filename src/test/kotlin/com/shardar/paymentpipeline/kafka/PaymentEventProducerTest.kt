package com.shardar.paymentpipeline.kafka

import com.shardar.paymentpipeline.event.PaymentCreatedEvent
import com.shardar.paymentpipeline.model.Currency
import kotlin.test.Test
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * Unit tests for PaymentEventProducer.
 *
 * Unit tests here use MOCKED KafkaTemplate — NOT a real broker.
 * For end-to-end tests with a real broker, see Phase 4 Testcontainers integration tests.
 *
 * TODO (your call — add tests for each behaviour):
 *   - publish() calls kafkaTemplate.send with correct topic, key, and value
 *   - key equals paymentId.toString()
 *   - publish() returns the CompletableFuture from kafkaTemplate
 *   - .whenComplete callback logs success (SendResult received)
 *   - .whenComplete callback logs error (exception received)
 *
 * Suggested stack: MockK (Kotlin-idiomatic mocking) or Mockito.
 *
 * Example setup (uncomment + adapt once you've written publish() logic):
 *
 *   import io.mockk.every
 *   import io.mockk.mockk
 *   import io.mockk.verify
 *   import org.springframework.kafka.core.KafkaTemplate
 *   import org.springframework.kafka.support.SendResult
 *   import java.util.concurrent.CompletableFuture
 *
 *   private val kafkaTemplate = mockk<KafkaTemplate<String, Any>>()
 *   private val producer = PaymentEventProducer(kafkaTemplate, "payment.created")
 *
 *   @Test
 *   fun `publish sends to correct topic with paymentId as key`() {
 *       val event = sampleEvent()
 *       val mockFuture = CompletableFuture.completedFuture(mockk<SendResult<String, Any>>(relaxed = true))
 *       every { kafkaTemplate.send("payment.created", event.paymentId.toString(), event) } returns mockFuture
 *
 *       producer.publish(event)
 *
 *       verify { kafkaTemplate.send("payment.created", event.paymentId.toString(), event) }
 *   }
 */
class PaymentEventProducerTest {

    @Test
    fun `producer test skeleton`() {
        // Placeholder — see top-of-file TODO list for suggested tests.
    }

    private fun sampleEvent(): PaymentCreatedEvent = PaymentCreatedEvent(
        paymentId = UUID.randomUUID(),
        amount = BigDecimal("100.00"),
        currency = Currency.GBP,
        fromAccount = "ACC-001",
        toAccount = "ACC-002",
        reference = "Test",
        createdAt = Instant.now()
    )
}
