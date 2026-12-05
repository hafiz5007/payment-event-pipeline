package com.shardar.paymentpipeline.kafka

import com.shardar.paymentpipeline.event.PaymentCreatedEvent
import com.shardar.paymentpipeline.model.Currency
import kotlin.test.Test
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * Unit tests for NotificationConsumer.
 *
 * Unit tests here use MOCKED Acknowledgment — NOT a real Kafka broker.
 * For true end-to-end tests with a broker, see Phase 4 Testcontainers tests.
 *
 * TODO (your call — add tests for each behaviour):
 *   1. consume() calls notify() with the right event
 *   2. consume() calls ack.acknowledge() on success
 *   3. consume() does NOT call ack.acknowledge() when notify() throws
 *   4. consume() re-throws the exception so DefaultErrorHandler picks it up
 *   5. Headers (topic, partition, offset) are logged correctly
 *
 * Example setup (uncomment + adapt after you implement notify()):
 *
 *   import io.mockk.every
 *   import io.mockk.mockk
 *   import io.mockk.verify
 *   import io.mockk.just
 *   import io.mockk.Runs
 *   import org.springframework.kafka.support.Acknowledgment
 *   import kotlin.test.assertFailsWith
 *
 *   private val consumer = NotificationConsumer()
 *
 *   @Test
 *   fun `successful consume acknowledges`() {
 *       val event = sampleEvent()
 *       val ack = mockk<Acknowledgment>(relaxed = true)
 *
 *       consumer.consume(event, "payment.created", 0, 42L, ack)
 *
 *       verify { ack.acknowledge() }
 *   }
 *
 *   @Test
 *   fun `failed notification does not acknowledge`() {
 *       // Arrange: NotificationConsumer where notify() is wired to throw.
 *       // (Easier to test if you extract notify into a collaborator interface
 *       //  you can inject + mock.)
 *       val ack = mockk<Acknowledgment>(relaxed = true)
 *       val event = sampleEvent()
 *
 *       assertFailsWith<RuntimeException> {
 *           consumer.consume(event, "payment.created", 0, 42L, ack)
 *       }
 *
 *       verify(exactly = 0) { ack.acknowledge() }
 *   }
 *
 * NOTE: for testability, consider refactoring notify() into an injected
 * NotificationSender interface. Current design keeps notify() private, which
 * makes test 3 harder — a deliberate trade-off between simplicity and testability.
 */
class NotificationConsumerTest {

    @Test
    fun `consumer test skeleton`() {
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
