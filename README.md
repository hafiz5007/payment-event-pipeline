# payment-event-pipeline

**Event-driven payment processing reference implementation using Spring Boot, Kotlin, and Apache Kafka.**

A portfolio-grade project demonstrating modern asynchronous payment architecture patterns used in regulated UK fintech. Payment events published to Kafka; downstream consumers react independently (notifications, future: fraud check, reconciliation, audit log).

---

## 🧰 Tech Stack

- **Kotlin 2.1** on **JDK 21** (virtual threads ready)
- **Spring Boot 3.4** + **Spring Kafka**
- **Apache Kafka 3.8** (KRaft mode, no Zookeeper)
- **Gradle Kotlin DSL** build
- **JUnit 5** + **Testcontainers** for integration testing
- **Micrometer + Prometheus** for observability

---

## 🏗️ Architecture

```
┌──────────────┐   HTTP POST /payments    ┌───────────────┐
│    Client    │ ────────────────────────▶│  Payment API  │
└──────────────┘                          └───────┬───────┘
                                                  │ publish
                                                  │ PaymentCreatedEvent
                                                  ▼
                                         ┌─────────────────┐
                                         │  Kafka Topic    │
                                         │ payment.created │
                                         └────────┬────────┘
                                                  │ subscribe
                                                  ▼
                                         ┌────────────────────┐
                                         │ Notification       │
                                         │ Consumer           │
                                         └────────────────────┘
```

See [`DEVELOPMENT_PLAN.md`](./DEVELOPMENT_PLAN.md) for phase-by-phase roadmap and design decisions.

---

## 🚀 Quick Start

### Prerequisites
- JDK 21 (auto-downloaded by Gradle toolchain if missing)
- Docker + Docker Compose
- IntelliJ IDEA (recommended) or any Kotlin-capable IDE

### Run locally

```bash
# 1. Start Kafka
docker compose up -d

# 2. Verify Kafka is up
docker compose ps

# 3. Run the application
./gradlew bootRun          # macOS / Linux
.\gradlew.bat bootRun      # Windows PowerShell

# 4. (Later phases) Send a test payment
curl -X POST http://localhost:8080/api/v1/payments \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 100.00,
    "currency": "GBP",
    "fromAccount": "ACC-001",
    "toAccount": "ACC-002",
    "reference": "Test payment"
  }'
```

### Run tests

```bash
./gradlew test
```

### Stop Kafka

```bash
docker compose down         # keep data
docker compose down -v      # wipe data
```

---

## 📂 Project Structure

```
payment-event-pipeline/
├── DEVELOPMENT_PLAN.md
├── README.md
├── docker-compose.yml
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── src/
    ├── main/
    │   ├── kotlin/com/shardar/paymentpipeline/
    │   │   └── PaymentPipelineApplication.kt
    │   └── resources/
    │       └── application.yml
    └── test/
        └── kotlin/com/shardar/paymentpipeline/
            └── PaymentPipelineApplicationTests.kt
```

Package structure will grow across phases:
- `api/` — REST controllers (Phase 1)
- `service/` — business logic (Phase 1)
- `model/` — DTOs (Phase 1)
- `event/` — Kafka event payloads (Phase 2)
- `kafka/` — producer + consumer configs (Phase 2 + 3)
- `client/` — standalone client (Phase 1)

---

## 🔭 Observability

Once running, metrics are exposed at:

```
http://localhost:8080/actuator/health
http://localhost:8080/actuator/metrics
http://localhost:8080/actuator/prometheus
```

---

## 📊 Phase Status

- [x] **Phase 0** — Project scaffolding
- [ ] **Phase 1** — REST API + Client framework
- [ ] **Phase 2** — Kafka producer
- [ ] **Phase 3** — Notification consumer
- [ ] **Phase 4** — Testcontainers integration test
- [ ] **Phase 5** — Observability + resilience (optional)
- [ ] **Phase 6** — Documentation polish

See [`DEVELOPMENT_PLAN.md`](./DEVELOPMENT_PLAN.md) for details.

---

## 👤 Author

**Shardar Rahman** — Backend engineer specialising in regulated fintech (UK, 15+ years).
