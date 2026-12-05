package com.shardar.paymentpipeline.integration

import com.shardar.paymentpipeline.client.PaymentClient
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.context.annotation.Import
import kotlin.test.Test

/**
 * END-TO-END integration test.
 *
 * Boots the entire Spring application + a real Kafka container, then exercises
 * the full flow: HTTP POST → PaymentService → KafkaTemplate → payment.created topic
 * → both NotificationConsumer (real) and TestEventCapture (test-only).
 *
 * This is the test that proves your event-driven pipeline actually works end-to-end,
 * not just in isolated unit tests.
 *
 * ========== HOW TO RUN ==========
 *   ./gradlew test --tests PaymentPipelineIntegrationTest
 *
 * First run pulls apache/kafka:3.8.0 (~400 MB, one-time). Subsequent runs ~10-15 sec.
 *
 * ========== REQUIRES ==========
 *   - Docker running locally
 *   - PaymentService.createPayment() implemented (Phase 1 + 2 TODOs filled)
 *   - PaymentEventProducer.publish() implemented (Phase 2 TODO filled)
 *   - NotificationConsumer.notify() implemented (Phase 3 TODO filled)
 *
 * ========== TODO (YOUR assertions — one test per scenario) ==========
 *   1. happy path — valid POST → 201 + event lands in topic
 *   2. validation failure — negative amount → 400 + NO event published
 *   3. validation failure — missing field → 400 + NO event published
 *   4. validation failure — invalid currency → 400 + NO event published
 *   5. partition ordering — same paymentId always lands on same partition
 *   6. multiple payments — N requests → N events captured
 *   7. (advanced) consumer error recovery — if notify() throws, offset not advanced
 *
 * Assertion tooling:
 *   - Awaitility — poll for async event arrival (events arrive within ~100-500ms typically)
 *   - AssertJ / kotlin.test — fluent assertions on captured events
 *   - PaymentClient — drive the API from outside the JVM (realistic)
 *
 * Example skeleton (uncomment + adapt):
 *
 *   import org.awaitility.Awaitility.await
 *   import java.time.Duration
 *   import org.assertj.core.api.Assertions.assertThat
 *   import com.shardar.paymentpipeline.model.CreatePaymentRequest
 *   import com.shardar.paymentpipeline.model.Currency
 *   import java.math.BigDecimal
 *
 *   @Test
 *   fun `happy path — POST payment, event lands in topic`() {
 *       capture.clear()
 *       val client = PaymentClient("http://localhost:$port")
 *       val request = CreatePaymentRequest(
 *           amount = BigDecimal("100.00"),
 *           currency = Currency.GBP,
 *           fromAccount = "ACC-001",
 *           toAccount = "ACC-002",
 *           reference = "IT test"
 *       )
 *
 *       val response = client.createPayment(request)
 *
 *       assertThat(response.paymentId).isNotNull
 *       await().atMost(Duration.ofSeconds(10)).untilAsserted {
 *           assertThat(capture.allReceived()).hasSize(1)
 *           val event = capture.allReceived().first()
 *           assertThat(event.paymentId).isEqualTo(response.paymentId)
 *           assertThat(event.amount).isEqualByComparingTo(BigDecimal("100.00"))
 *           assertThat(event.currency).isEqualTo(Currency.GBP)
 *       }
 *   }
 *
 *   @Test
 *   fun `validation failure — negative amount returns 400 and publishes nothing`() {
 *       capture.clear()
 *       // TODO: use PaymentClient wrapped in try/catch, or RestClient directly
 *       //   to send a bad request and assert:
 *       //   - HTTP 400
 *       //   - capture.count() stays 0 after short wait
 *   }
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestEventCapture::class)
class PaymentPipelineIntegrationTest : AbstractKafkaIntegrationTest() {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var capture: TestEventCapture

    @Test
    fun `integration harness boots with real Kafka container`() {
        // Placeholder — proves the context loads with Testcontainers Kafka.
        // Replace this with real scenarios from the TODO list above.
        assert(port > 0) { "Random server port should have been assigned" }
    }
}
