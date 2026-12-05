package com.shardar.paymentpipeline.observability

import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.MeterRegistry
import io.micrometer.core.instrument.Timer
import org.springframework.stereotype.Component

/**
 * Centralised Micrometer metrics for the payment pipeline.
 *
 * All metrics are exposed via /actuator/prometheus (and /actuator/metrics for manual inspection).
 * Scrape with Prometheus, visualise in Grafana, alert in whatever you use.
 *
 * ========== METRIC NAMING CONVENTION ==========
 * Format: payments.<component>.<measurement>
 *   - payments.events.published        → total events published
 *   - payments.events.publish.duration → p50/p99 publish latency
 *   - payments.events.consumed         → total events consumed
 *   - payments.notifications.failures  → failed notification attempts
 *
 * Follow Prometheus convention: dots in Micrometer map to underscores on the /prometheus endpoint.
 *   payments.events.published  →  payments_events_published_total
 *
 * ========== USAGE ==========
 * Inject into producer / consumer:
 *   @Autowired lateinit var metrics: PaymentMetrics
 *
 * Increment counter:
 *   metrics.publishedCounter.increment()
 *
 * Record timer (recommended Kotlin pattern):
 *   metrics.publishTimer.recordCallable { someOperation() }
 *
 * Tagged counter (per currency):
 *   metrics.publishedByCurrency("GBP").increment()
 *
 * ========== TODO (your call) ==========
 *   - Add histograms (via Timer.builder().publishPercentileHistogram())
 *   - Add SLO buckets (via Timer.builder().serviceLevelObjectives(Duration.ofMillis(...)))
 *   - Add gauges for queue depth if you add in-memory buffering
 *   - Decide metric cardinality limits — tags like currency OK (3-10 values),
 *     tags like paymentId are NOT OK (unbounded)
 */
@Component
class PaymentMetrics(private val registry: MeterRegistry) {

    // ═══════════════ PRODUCER METRICS ═══════════════

    /** Total events published to Kafka (successful send) */
    val publishedCounter: Counter = Counter.builder("payments.events.published")
        .description("Total PaymentCreatedEvents published to Kafka")
        .register(registry)

    /** Latency distribution of publish operations */
    val publishTimer: Timer = Timer.builder("payments.events.publish.duration")
        .description("Time taken to publish a PaymentCreatedEvent")
        .publishPercentiles(0.5, 0.95, 0.99)
        .register(registry)

    /** Count of publish failures */
    val publishFailureCounter: Counter = Counter.builder("payments.events.publish.failures")
        .description("Number of publish attempts that failed")
        .register(registry)

    // ═══════════════ CONSUMER METRICS ═══════════════

    /** Total events consumed from Kafka */
    val consumedCounter: Counter = Counter.builder("payments.events.consumed")
        .description("Total PaymentCreatedEvents consumed from Kafka")
        .register(registry)

    /** Latency of the full consume + process cycle */
    val consumeTimer: Timer = Timer.builder("payments.events.consume.duration")
        .description("Time taken to consume and process a PaymentCreatedEvent")
        .publishPercentiles(0.5, 0.95, 0.99)
        .register(registry)

    /** Count of notification send failures */
    val notifyFailureCounter: Counter = Counter.builder("payments.notifications.failures")
        .description("Number of notification dispatch failures")
        .register(registry)

    /** Count of events routed to the dead letter topic (set from the DLT recoverer) */
    val dltCounter: Counter = Counter.builder("payments.events.dlt")
        .description("Number of events routed to the dead letter topic")
        .register(registry)

    // ═══════════════ TAGGED METRIC HELPERS ═══════════════

    /**
     * Tagged counter for published events by currency.
     * Low cardinality (3-10 currency values) — safe to tag.
     */
    fun publishedByCurrency(currency: String): Counter =
        Counter.builder("payments.events.published.by_currency")
            .tag("currency", currency)
            .register(registry)
}
