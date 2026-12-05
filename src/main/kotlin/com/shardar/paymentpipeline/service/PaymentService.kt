package com.shardar.paymentpipeline.service

import com.shardar.paymentpipeline.kafka.PaymentEventProducer
import com.shardar.paymentpipeline.model.CreatePaymentRequest
import com.shardar.paymentpipeline.model.PaymentResponse
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

/**
 * Payment domain service — business logic lives HERE, not in the controller.
 *
 * Phase 1 scope: accept a request, build a response.
 * Phase 2 scope: additionally publish PaymentCreatedEvent to Kafka after successful creation.
 *                PaymentEventProducer is now wired in via constructor injection.
 *
 * ────────────────────────────────────────────────────────────────────────────
 * TODO — Phase 1 (YOU write this — still pending):
 *   1. Generate payment ID. Recommendation: UUID.randomUUID() for now.
 *      Alternative: Snowflake / ULID if you want sortable IDs later.
 *   2. Apply business rules (examples — adapt to your domain):
 *        - amount upper bound (e.g., no single payment > £1,000,000)
 *        - fromAccount != toAccount
 *        - currency whitelist per route (e.g., GBP only for UK-to-UK)
 *        - reference format if domain-specific
 *      Throw IllegalArgumentException with a clear message on violation —
 *      GlobalExceptionHandler will map it to a 400 Problem Detail.
 *   3. Build PaymentResponse with status = ACCEPTED and createdAt = Instant.now().
 * ────────────────────────────────────────────────────────────────────────────
 * TODO — Phase 2 (YOU write this):
 *   4. AFTER building the response, build a PaymentCreatedEvent from the same data.
 *   5. Call paymentEventProducer.publish(event) — returns CompletableFuture.
 *   6. Decide strategy:
 *        A) Fire-and-forget — don't wait for ack (fastest, risk: lost on broker outage)
 *        B) Wait for ack — .get() with timeout (slower, safer)
 *      For Phase 2 start with (A). Upgrade to transactional outbox in Phase 7.
 *   7. Return PaymentResponse.
 * ────────────────────────────────────────────────────────────────────────────
 * TODO — Phase 3+ (don't do yet):
 *   8. Persist payment to DB (if you add one).
 *   9. Correlation ID propagation (HTTP header → MDC → Kafka header).
 *  10. Metrics (Micrometer counter for payments by currency).
 * ────────────────────────────────────────────────────────────────────────────
 */
@Service
class PaymentService(
    private val paymentEventProducer: PaymentEventProducer
) {

    private val log = LoggerFactory.getLogger(PaymentService::class.java)

    fun createPayment(request: CreatePaymentRequest): PaymentResponse {
        log.debug(
            "Creating payment amount={} currency={} from={} to={}",
            request.amount, request.currency, request.fromAccount, request.toAccount
        )

        // TODO (Phase 1): Your business logic here.
        //   See top-of-file comment for step-by-step suggestions.

        // TODO (Phase 2): After building response, publish event:
        //   val event = PaymentCreatedEvent(
        //       paymentId = response.paymentId,
        //       amount = response.amount,
        //       currency = response.currency,
        //       fromAccount = response.fromAccount,
        //       toAccount = response.toAccount,
        //       reference = response.reference,
        //       createdAt = response.createdAt
        //   )
        //   paymentEventProducer.publish(event)   // fire-and-forget (strategy A)

        TODO("Phases 1 + 2 — implement payment creation + event publish")
    }
}
