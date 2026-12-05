package com.shardar.paymentpipeline.integration

import com.shardar.paymentpipeline.event.PaymentCreatedEvent
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.kafka.annotation.KafkaListener
import java.util.concurrent.ConcurrentLinkedQueue

/**
 * Test-only consumer that captures every PaymentCreatedEvent published to
 * the payment.created topic — regardless of what the real NotificationConsumer does.
 *
 * Why a SEPARATE consumer (not the real one)?
 *   - Different group-id → gets its own copy of every message
 *   - Real NotificationConsumer behaviour is untouched (we can still assert on its side)
 *   - Assertions can poll the capture queue via Awaitility
 *
 * Usage in a test:
 *
 *   @Autowired lateinit var capture: TestEventCapture
 *
 *   @Test
 *   fun `event lands in topic`() {
 *       // POST payment
 *       // ...
 *       Awaitility.await().atMost(10, SECONDS).untilAsserted {
 *           val received = capture.allReceived()
 *           assertThat(received).hasSize(1)
 *           assertThat(received.first().paymentId).isEqualTo(expectedId)
 *       }
 *   }
 *
 * TODO (your call):
 *   - If you want strict typing per test, add typed sub-queues (events per currency, etc.)
 *   - If you want latency metrics, add timestamps to captures
 *   - For load tests, swap ConcurrentLinkedQueue → something bounded
 */
@TestConfiguration
class TestEventCapture {

    private val received = ConcurrentLinkedQueue<PaymentCreatedEvent>()

    @KafkaListener(
        topics = ["\${app.kafka.topics.payment-created}"],
        groupId = "it-capture-${'$'}{random.uuid}"
    )
    fun capture(event: PaymentCreatedEvent) {
        received.add(event)
    }

    fun allReceived(): List<PaymentCreatedEvent> = received.toList()

    fun clear() = received.clear()

    fun count(): Int = received.size

    @Bean
    fun testEventCapture(): TestEventCapture = this
}
