package com.shardar.paymentpipeline.service

import com.shardar.paymentpipeline.model.CreatePaymentRequest
import com.shardar.paymentpipeline.model.PaymentResponse
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

/**
 * Payment domain service — business logic lives HERE, not in the controller.
 *
 * Phase 1 scope: accept a request, build a response. No persistence, no Kafka yet.
 * Phase 2 will add: publish PaymentCreatedEvent after successful creation.
 *
 * TODO — Phase 1 (YOU write this):
 *   1. Generate payment ID. Recommendation: UUID.randomUUID() for now.
 *      Alternative: Snowflake / ULID if you want sortable IDs later.
 *   2. Apply business rules (examples — adapt to your domain):
 *        - amount upper bound (e.g., no single payment > £1,000,000)
 *        - fromAccount != toAccount
 *        - currency whitelist per route (e.g., GBP only for UK-to-UK)
 *        - reference format if domain-specific
 *      Throw IllegalArgumentException with a clear message on violation —
 *      GlobalExceptionHandler will map it to a 400 Problem Detail.
 *   3. Build and return PaymentResponse with status = ACCEPTED.
 *
 * TODO — Phase 2 (don't do yet):
 *   4. Inject PaymentEventProducer (constructor arg).
 *   5. After building the response, publish PaymentCreatedEvent to Kafka.
 *   6. Handle publish failures — decide: fail the request, or log + accept?
 *
 * TODO — Phase 3+ (don't do yet):
 *   7. Persist payment to DB (if you add one).
 *   8. Correlation ID propagation.
 *   9. Metrics (Micrometer counter for payments by currency).
 */
@Service
class PaymentService {

    private val log = LoggerFactory.getLogger(PaymentService::class.java)

    fun createPayment(request: CreatePaymentRequest): PaymentResponse {
        log.debug("Creating payment: amount={} currency={} from={} to={}",
            request.amount, request.currency, request.fromAccount, request.toAccount)

        // TODO (Phase 1): Your business logic here.
        //   See top-of-file comment for step-by-step suggestions.

        TODO("Phase 1 — implement payment creation logic")
    }
}
