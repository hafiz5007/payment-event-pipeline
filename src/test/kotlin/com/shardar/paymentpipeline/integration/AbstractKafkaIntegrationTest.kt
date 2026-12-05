package com.shardar.paymentpipeline.integration

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.test.context.ActiveProfiles
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.kafka.KafkaContainer
import org.testcontainers.utility.DockerImageName

/**
 * Base class for Kafka-backed integration tests.
 *
 * Boots a REAL Kafka broker (Apache Kafka 3.8, KRaft mode) inside Docker
 * via Testcontainers. Spring Boot's @ServiceConnection auto-binds the
 * ephemeral broker URL to spring.kafka.bootstrap-servers — no manual
 * property plumbing needed.
 *
 * ========== HOW IT WORKS ==========
 *
 * - @Testcontainers triggers lifecycle management for @Container fields
 * - @Container + @JvmStatic (companion object) = container starts ONCE per JVM,
 *   shared across all integration test classes that extend this.
 *   (Significantly faster than one container per test class.)
 * - @ServiceConnection replaces the old @DynamicPropertySource boilerplate —
 *   Spring Boot sees the KafkaContainer and configures itself automatically.
 * - @ActiveProfiles("test") pulls in application-test.yml overrides (random group-id, etc.)
 *
 * ========== EXTENDING THIS CLASS ==========
 *
 * class MyIntegrationTest : AbstractKafkaIntegrationTest() {
 *     @Autowired lateinit var someBean: SomeBean
 *
 *     @Test
 *     fun `my test`() { ... }
 * }
 *
 * ========== REQUIREMENTS ==========
 * - Docker must be running on the test machine
 * - First run pulls apache/kafka:3.8.0 (~400 MB, one-time)
 * - CI runners (GitHub Actions `ubuntu-latest`) have Docker available by default
 *
 * ========== TODO (your call) ==========
 *   - Add more containers here if you grow the stack (Postgres, Redis)
 *   - Consider .withReuse(true) + testcontainers.properties for even faster local iteration
 *   - If tests become slow, add @DirtiesContext.ClassMode.AFTER_CLASS sparingly — NOT by default
 */
@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
abstract class AbstractKafkaIntegrationTest {

    companion object {
        @Container
        @ServiceConnection
        @JvmStatic
        val kafka: KafkaContainer = KafkaContainer(
            DockerImageName.parse("apache/kafka:3.8.0")
        )
    }
}
