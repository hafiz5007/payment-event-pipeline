# payment-event-pipeline

> 🚧 **Work in Progress** — Active development, not yet feature-complete.
> See [`DEVELOPMENT_PLAN.md`](./DEVELOPMENT_PLAN.md) for phased roadmap and current status.
> This is a portfolio-grade reference implementation being built in the open — each commit represents a deliberate step forward.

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
- [x] **Phase 1** — REST API + Client framework (skeletons — business logic TODO)
- [ ] **Phase 2** — Kafka producer
- [ ] **Phase 3** — Notification consumer
- [ ] **Phase 4** — Testcontainers integration test
- [ ] **Phase 5** — Observability + resilience (optional)
- [ ] **Phase 6** — CI/CD pipeline + Documentation polish

## 📡 API Endpoints

### POST /api/v1/payments

Create a new payment.

**Request:**
```json
{
  "amount": 100.00,
  "currency": "GBP",
  "fromAccount": "ACC-001",
  "toAccount": "ACC-002",
  "reference": "Test payment"
}
```

**Response (201 Created):**
```json
{
  "paymentId": "6b83295c-8172-4016-925e-0e9ba40dde16",
  "status": "ACCEPTED",
  "amount": 100.00,
  "currency": "GBP",
  "fromAccount": "ACC-001",
  "toAccount": "ACC-002",
  "reference": "Test payment",
  "createdAt": "2026-11-29T10:30:00Z"
}
```

**Error Response (400 Bad Request — RFC 7807 Problem Details):**
```json
{
  "type": "https://api.shardar.com/problems/validation-error",
  "title": "Validation Error",
  "status": 400,
  "detail": "One or more fields failed validation",
  "errors": {
    "amount": "amount must be greater than zero",
    "fromAccount": "fromAccount is required"
  }
}
```

### Try it with curl

```bash
# Happy path
curl -X POST http://localhost:8080/api/v1/payments \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 100.00,
    "currency": "GBP",
    "fromAccount": "ACC-001",
    "toAccount": "ACC-002",
    "reference": "Test payment"
  }'

# Validation error — negative amount
curl -X POST http://localhost:8080/api/v1/payments \
  -H "Content-Type: application/json" \
  -d '{
    "amount": -50.00,
    "currency": "GBP",
    "fromAccount": "ACC-001",
    "toAccount": "ACC-002"
  }'

# Validation error — missing required fields
curl -X POST http://localhost:8080/api/v1/payments \
  -H "Content-Type: application/json" \
  -d '{"amount": 100.00}'
```

See [`DEVELOPMENT_PLAN.md`](./DEVELOPMENT_PLAN.md) for details.

---

## 👤 Author

**Shardar Rahman** — Backend engineer specialising in regulated fintech (UK, 15+ years).
