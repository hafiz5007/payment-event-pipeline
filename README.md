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
- [x] **Phase 2** — Kafka producer scaffolding (publish logic TODO)
- [x] **Phase 3** — Notification consumer scaffolding (notify logic TODO)
- [x] **Phase 4** — Testcontainers integration test scaffolding (assertions TODO)
- [x] **Phase 5** — Observability + resilience (metrics, DLT, correlation IDs, structured logs)
- [ ] **Phase 6** — CI/CD pipeline + Documentation polish

## 🔭 Observability (Phase 5)

### Metrics (Prometheus)

Scrape at `http://localhost:8080/actuator/prometheus`.

Custom business metrics:
| Metric | Type | What it measures |
|---|---|---|
| `payments_events_published_total` | Counter | Successful publishes |
| `payments_events_publish_duration_seconds` | Timer (p50/p95/p99) | Publish latency |
| `payments_events_publish_failures_total` | Counter | Failed publishes |
| `payments_events_published_by_currency_total` | Counter (tagged by currency) | Per-currency volume |
| `payments_events_consumed_total` | Counter | Successful consumes |
| `payments_events_consume_duration_seconds` | Timer (p50/p95/p99) | Consume + process latency |
| `payments_notifications_failures_total` | Counter | Notification dispatch failures |
| `payments_events_dlt_total` | Counter | Events routed to dead letter topic |

Plus Spring Boot built-ins: HTTP request metrics, JVM memory, GC, Kafka client metrics.

### Correlation IDs

Every HTTP request gets an `X-Correlation-ID`:
- Supplied by caller → used as-is
- Not supplied → UUID generated

The ID flows through: HTTP → MDC → Kafka header → consumer MDC → logs.

Try it:
```powershell
curl -X POST http://localhost:8080/api/v1/payments `
  -H "Content-Type: application/json" `
  -H "X-Correlation-ID: trace-abc-123" `
  -d '{\"amount\":100,\"currency\":\"GBP\",\"fromAccount\":\"A\",\"toAccount\":\"B\"}'
```

Every log line for this request will show `[trace-abc-123]`.

### Dead Letter Topic

Events that fail after 5 retries (exponential 1s → 30s) land in `payment.created.DLT`:

```powershell
docker exec -it payment-pipeline-kafka `
  /opt/kafka/bin/kafka-console-consumer.sh `
  --bootstrap-server localhost:9092 `
  --topic payment.created.DLT --from-beginning
```

Headers on DLT messages contain the original failure cause (`kafka_dlt-exception-message`, `kafka_dlt-original-offset`, etc.).

### Health checks

- `/actuator/health` — overall UP/DOWN
- `/actuator/health/kafka` — Kafka broker reachability
- `/actuator/health/liveness` — process alive (Kubernetes liveness probe)
- `/actuator/health/readiness` — ready to serve traffic (readiness probe)

## 🧪 Running Integration Tests (Phase 4)

Boots a real Kafka container via Testcontainers, exercises the full flow.

### Prerequisites
- Docker running
- Phases 1-3 TODO code implemented

### Run

```powershell
# All tests (unit + integration)
.\gradlew.bat test

# Integration tests only
.\gradlew.bat test --tests "*IntegrationTest"

# Single scenario
.\gradlew.bat test --tests "PaymentPipelineIntegrationTest.happy path*"
```

### Expected behaviour
- First run: pulls `apache/kafka:3.8.0` image (~400 MB, ~30 sec)
- Subsequent runs: container starts in ~5-10 sec, tests finish in ~15-20 sec total
- No manual Docker setup needed — Testcontainers starts + stops the container automatically

### CI compatibility
GitHub Actions `ubuntu-latest` runners include Docker by default, so `./gradlew test` runs cleanly in CI with no extra setup. Phase 6A will wire this into GitHub Actions.

## 🔁 End-to-End Flow Verification (after Phase 3)

Once `PaymentService`, `PaymentEventProducer.publish()`, and `NotificationConsumer.notify()` are implemented:

### Full flow in 2 terminals

```powershell
# Terminal 1 — start everything
docker compose up -d
.\gradlew.bat bootRun

# Terminal 2 — send a payment
curl -X POST http://localhost:8080/api/v1/payments `
  -H "Content-Type: application/json" `
  -d '{\"amount\":250.00,\"currency\":\"GBP\",\"fromAccount\":\"ACC-001\",\"toAccount\":\"ACC-002\",\"reference\":\"Test\"}'
```

### Expected sequence in bootRun logs

```
PaymentService  : Creating payment amount=250.00 currency=GBP from=ACC-001 to=ACC-002
PaymentEventProducer : Publishing PaymentCreatedEvent topic=payment.created paymentId=<uuid>
PaymentEventProducer : Published paymentId=<uuid> partition=X offset=Y
NotificationConsumer : Received event topic=payment.created partition=X offset=Y paymentId=<uuid>
NotificationConsumer : NOTIFY: payment <uuid> for 250.00 GBP from ACC-001 to ACC-002
NotificationConsumer : Acknowledged paymentId=<uuid>
```

If you see the producer publish AND the consumer receive within milliseconds, the pipeline is working end-to-end.

### Inspect consumer group / offsets

```powershell
docker exec -it payment-pipeline-kafka `
  /opt/kafka/bin/kafka-consumer-groups.sh `
  --bootstrap-server localhost:9092 `
  --describe --group notification-consumer
```

Shows partition assignment, current offset, log-end offset, lag. Lag = 0 means fully caught up.

## 🧪 Verifying the Kafka Producer (Phase 2)

Once you've implemented `PaymentService.createPayment()` and `PaymentEventProducer.publish()`:

### 1. Start Kafka + run the app
```powershell
docker compose up -d
.\gradlew.bat bootRun
```

### 2. Watch the topic in a second terminal
```powershell
docker exec -it payment-pipeline-kafka `
  /opt/kafka/bin/kafka-console-consumer.sh `
  --bootstrap-server localhost:9092 `
  --topic payment.created `
  --from-beginning `
  --property print.key=true `
  --property print.headers=true
```

### 3. Send a payment (third terminal)
```powershell
curl -X POST http://localhost:8080/api/v1/payments `
  -H "Content-Type: application/json" `
  -d '{\"amount\":100.00,\"currency\":\"GBP\",\"fromAccount\":\"ACC-001\",\"toAccount\":\"ACC-002\"}'
```

### Expected
- API returns 201 Created + PaymentResponse JSON
- Console consumer prints the JSON event with paymentId as the key
- App logs show `"Published paymentId=... partition=X offset=Y"`

### Troubleshooting
- **Topic doesn't exist** → check `KafkaProducerConfig` NewTopic bean is registered
- **NullPointerException on send** → check `spring.kafka.producer.value-serializer` in application.yml
- **Connection refused** → Kafka container not up; run `docker compose ps` to verify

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
