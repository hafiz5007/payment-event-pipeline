package com.shardar.paymentpipeline

import org.springframework.boot.test.context.SpringBootTest
import kotlin.test.Test

/**
 * Smoke test: verifies the Spring application context loads cleanly.
 *
 * Phase 0 baseline — confirms dependencies wire correctly and
 * nothing fails at bean initialisation.
 *
 * NOTE: This test will try to connect to Kafka on startup. For Phase 0
 * either run against a local Kafka (docker compose up) OR this test
 * will be adjusted in Phase 4 to use Testcontainers.
 */
@SpringBootTest
class PaymentPipelineApplicationTests {

    @Test
    fun `context loads`() {
        // Empty on purpose — SpringBootTest already loads the context.
        // Failure here means a bean failed to wire.
    }
}
