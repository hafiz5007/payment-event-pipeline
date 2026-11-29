# payment-event-pipeline — Development Plan

**Created:** 29 Nov 2026
**Status:** Planning phase
**Owner:** Shardar Rahman
**Target completion:** End of Dec 2026 (flexible)

---

## 🎯 WHAT THIS PROJECT IS

A **portfolio-grade reference implementation** of an event-driven payment processing pipeline using Kafka, Spring Boot, and modern engineering practices.

### What recruiters/interviewers will see when they open this repo
- A working Kafka-based event-driven system
- Clean separation of producer/consumer/API
- Real integration tests using Testcontainers
- Audit-grade logging suitable for regulated fintech
- Production patterns (retries, dead letter topics, observability)

### Why this specific project
- Every UK bank runs on event-driven payments architecture
- Fitch, HSBC, JPM, Barclays — all want engineers who've shipped Kafka
- Your current work (compliance, reconciliation agents) IS this pattern — this is the public version you can show
- Takes you from "I've seen Kafka in my job" to "here's my working Kafka project"

---

## 🧰 TECH STACK

| Layer | Choice | Why |
|---|---|---|
| Language | **Kotlin 2.1+** | Matches your current katas thread; concise; modern |
| Framework | **Spring Boot 3.4+** | Industry default for bank backends |
| Build | **Gradle Kotlin DSL** | Matches kotlin-katas repo |
| JVM | **JDK 21 LTS** | Virtual threads, matches modern bank stacks |
| Messaging | **Apache Kafka 3.x** | Industry standard |
| Kafka client | **Spring Kafka** | Idiomatic Spring integration |
| Local Kafka | **Docker Compose (KRaft mode)** | Single container, no Zookeeper |
| Tests | **JUnit 5 + Testcontainers** | Real Kafka in tests |
| Serialisation | **Jackson + Kotlin module** | JSON events (start simple; Avro/Protobuf later) |
| Observability | **Micrometer + Prometheus endpoint** | Production-ready metrics |
| Resilience | **Spring Kafka retry + DLT** | Built-in retry topic + dead letter topic |
| CI | **GitHub Actions** | Build + test + security scan on every push |
| CD | **Docker + GHCR + Kubernetes manifests** | Containerised + registry + deployable |
| Security scanning | **Dependabot + CodeQL + Trivy** | Free, GitHub-native, bank-grade signals |

### Why Kotlin (not Java)?
- Shorter code = clearer architectural intent for reviewers
- You're actively building Kotlin fluency via katas
- Same deployment story as Java (JVM)
- Can port to Java later as an exercise if you want BOTH versions in portfolio

---

## 🏗️ ARCHITECTURE OVERVIEW

```
┌──────────────┐   HTTP POST /payments    ┌───────────────┐
│    Client    │ ────────────────────────▶│  Payment API  │
│  (Kotlin)    │                          │ (Spring Boot) │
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

**Future extensions (post-MVP):**
- Fraud check consumer (parallel to notification)
- Reconciliation consumer (replays events for audit)
- Dead letter topic + retry topic
- Saga coordinator for payment reversals

---

## 📅 PHASE-BY-PHASE DEVELOPMENT PLAN

### 🟦 PHASE 0 — Project Scaffolding (1-2 hours)

**Deliverables:**
- [x] `build.gradle.kts` with all dependencies
- [x] `settings.gradle.kts` + `gradle.properties`
- [x] `.gitignore` updated for Gradle + IntelliJ + Kotlin
- [x] Project folder structure created
- [x] `docker-compose.yml` with local Kafka (KRaft mode, no Zookeeper)
- [x] `application.yml` with basic Spring + Kafka config
- [x] `PaymentPipelineApplication.kt` main class
- [ ] Verify `./gradlew bootRun` starts successfully
- [ ] Verify `docker compose up` starts Kafka locally

**CI seed (do in Phase 6A properly; mention in README now):**
- [ ] Create `.github/workflows/build.yml` placeholder — just checkout + echo "CI stub"
- [ ] Protect `main` branch (optional, GitHub settings)

**Success criteria:**
- Spring Boot app starts
- Kafka broker reachable at `localhost:9092`
- No code logic yet, just plumbing

---

### 🟦 PHASE 1 — REST API + Client Framework (2-3 hours)

**Deliverables:**
- [ ] `CreatePaymentRequest.kt` — DTO with amount, currency, from, to, reference
- [ ] `PaymentResponse.kt` — response DTO with paymentId, status, timestamp
- [ ] `PaymentController.kt` — `POST /api/v1/payments` endpoint (skeleton)
- [ ] `PaymentService.kt` — service layer (skeleton with TODO for business logic)
- [ ] `PaymentClient.kt` — standalone Kotlin client to call the API (demo tool)
- [ ] Jakarta Validation annotations on request DTO
- [ ] Global `@ExceptionHandler` for validation errors (Problem Details)
- [ ] Postman/curl examples in README

**Success criteria:**
- Can POST a payment via curl; receive a 201 response with payment ID
- Client class can be run standalone to fire a payment
- Validation errors return proper 400 responses

**Code YOU will write:**
- Payment ID generation strategy (UUID vs Snowflake)
- Validation logic
- Business rules (e.g., amount > 0, currency whitelist)
- The actual client invocation pattern

---

### 🟦 PHASE 2 — Kafka Producer Integration (2 hours)

**Deliverables:**
- [ ] `PaymentCreatedEvent.kt` — event payload class
- [ ] `KafkaProducerConfig.kt` — producer factory + KafkaTemplate bean
- [ ] `PaymentEventProducer.kt` — producer component wrapping KafkaTemplate
- [ ] Update `PaymentService.kt` to call producer after creating payment
- [ ] Topic creation on startup (`NewTopic` bean for `payment.created`)
- [ ] Idempotency config (`enable.idempotence=true`, `acks=all`)
- [ ] Log event publishing with correlation IDs

**Success criteria:**
- POST /payments publishes an event to `payment.created` topic
- Verifiable via Kafka CLI: `kafka-console-consumer.sh --topic payment.created`
- Producer failures logged and surfaced to caller

**Code YOU will write:**
- Event enrichment (add timestamps, correlation IDs)
- Error handling strategy if Kafka publish fails
- Transactional outbox pattern (optional, advanced)

---

### 🟦 PHASE 3 — Notification Consumer (2 hours)

**Deliverables:**
- [ ] `KafkaConsumerConfig.kt` — consumer factory config
- [ ] `NotificationConsumer.kt` — `@KafkaListener` on `payment.created` topic
- [ ] Logging of received events (no actual notification sending — simulated)
- [ ] Consumer group config
- [ ] Manual acknowledgement setup (not auto-commit)
- [ ] Error handler bean for deserialisation failures

**Success criteria:**
- POST /payments → event published → consumer logs received event end-to-end
- Consumer group visible in Kafka: `kafka-consumer-groups.sh --list`
- Restart consumer → re-reads from committed offset, no duplicates

**Code YOU will write:**
- The actual notification logic (email mock? webhook? log?)
- Retry / error handling strategy
- Any filtering logic (e.g., only notify payments above threshold)

---

### 🟦 PHASE 4 — Testcontainers Integration Test (2-3 hours)

**Deliverables:**
- [ ] `PaymentPipelineIntegrationTest.kt` — end-to-end test
- [ ] Testcontainers Kafka container setup with `@ServiceConnection`
- [ ] Test: POST payment → verify consumer received event (with `await` + assertion)
- [ ] Test: Invalid payment → verify 400 response + no event published
- [ ] Test: Consumer rejects malformed message → verify error handler fires
- [ ] CI-friendly (no manual Docker setup needed; Testcontainers handles it)

**Success criteria:**
- `./gradlew test` runs the integration test with real Kafka in Docker
- Tests pass on fresh machine with just Docker installed
- Test takes under 30 seconds

**Code YOU will write:**
- The assertion logic (Awaitility patterns)
- Any consumer-side test helpers
- Negative test cases

---

### 🟦 PHASE 5 — Observability + Resilience (3-4 hours) — OPTIONAL BUT HIGH-VALUE

**Deliverables:**
- [ ] Micrometer metrics on producer (count of published events, latency)
- [ ] Micrometer metrics on consumer (count of consumed events, lag)
- [ ] `/actuator/prometheus` endpoint exposed
- [ ] Spring Kafka retry topic configuration (`@RetryableTopic`)
- [ ] Dead letter topic for events that fail after all retries
- [ ] Health check for Kafka connection
- [ ] Structured JSON logging with correlation IDs

**Success criteria:**
- Metrics visible at `/actuator/prometheus`
- Deliberately crash a consumer → event retried N times → lands in DLT
- Logs show correlation ID flowing from HTTP request through Kafka to consumer

**Code YOU will write:**
- Custom metrics for business events (payments.by.currency, etc.)
- DLT monitoring strategy
- Alert thresholds documentation

---

### 🟦 PHASE 6 — CI/CD Pipeline + Documentation (4-6 hours)

**Why this phase is critical:** A repo WITHOUT a working CI badge looks like a prototype. A repo WITH green CI + Docker image + security scans looks like real engineering. This phase alone changes recruiter perception more than any single feature.

#### 6A — CI (Continuous Integration) — 2 hrs

- [ ] `.github/workflows/build.yml` — runs on push + PR
  - Checkout + setup JDK 21
  - Gradle cache
  - `./gradlew build` (compiles + runs unit tests)
  - Upload test report as artifact
- [ ] `.github/workflows/integration-test.yml` — runs Testcontainers tests
  - Needs Docker (available on `ubuntu-latest` runners by default)
  - Runs after unit tests pass
  - Uploads coverage report
- [ ] `.github/dependabot.yml` — weekly dependency PR scan
- [ ] `.github/workflows/codeql.yml` — static security analysis (free GitHub feature)
- [ ] README build badge: `![CI](https://github.com/<user>/payment-event-pipeline/actions/workflows/build.yml/badge.svg)`

#### 6B — CD (Containerisation) — 2 hrs

- [ ] Multi-stage `Dockerfile` — build stage + runtime stage, final image under 300 MB
- [ ] `.dockerignore` — excludes build output, docs, tests
- [ ] `.github/workflows/docker-publish.yml` — on push to main:
  - Build Docker image
  - Push to GitHub Container Registry (ghcr.io) — free for public repos
  - Tag with commit SHA + `latest`
- [ ] Add image badge to README
- [ ] Add Trivy vulnerability scan step (scans image for CVEs)

#### 6C — Documentation — 2 hrs

- [ ] README.md expanded with:
  - What problem this solves (business context)
  - Architecture diagram (Mermaid)
  - Quick start (`docker compose up` + `./gradlew bootRun`)
  - How to send a test payment
  - How to run tests (unit + integration)
  - Design decisions (why Kotlin, why KRaft, why manual ack)
  - CI/CD approach explained
- [ ] `docs/ARCHITECTURE.md` — deeper design notes
- [ ] `docs/RUNBOOK.md` — operational notes (how to debug consumer lag, how to replay a DLT)
- [ ] `docs/CICD.md` — explains the pipeline and security approach
- [ ] Repository badges (CI status, Docker image, Kotlin version, JDK version, licence)

**Success criteria:**
- Green CI badge on README (on every push, tests run and pass)
- Docker image published to ghcr.io; anyone can `docker pull ghcr.io/<user>/payment-event-pipeline:latest`
- Dependabot catches outdated deps automatically
- CodeQL + Trivy run on every push; no high-severity findings
- A recruiter could `git clone`, run `docker compose up` + `./gradlew bootRun`, and see it work in under 5 minutes

---

### 🟦 PHASE 7 — Advanced Extensions (OPTIONAL, future weeks)

Only do these if you have time AND want to show deeper patterns:

- [ ] **Fraud check consumer** — second consumer group on same topic (fan-out demo)
- [ ] **Reconciliation consumer** — replays events, writes to audit DB
- [ ] **Saga pattern** — payment reversal flow with compensating events
- [ ] **Transactional outbox** — guarantees event publish via DB transaction
- [ ] **Avro schema registry** — moves from JSON to schema-validated events
- [ ] **Multi-datacenter replication** — MirrorMaker 2 example

Each adds ~1 day. Skip unless interviewer-facing deadline forces it.

---

### 🟦 PHASE 8 — Deployment Simulation (OPTIONAL, 4-6 hours)

**Goal:** Prove you can deploy — without paying for a cloud cluster.

- [ ] `deploy/kubernetes/deployment.yaml` — Kubernetes Deployment
- [ ] `deploy/kubernetes/service.yaml` — ClusterIP + Ingress
- [ ] `deploy/kubernetes/configmap.yaml` — app config
- [ ] `deploy/kubernetes/kafka.yaml` — Kafka Strimzi operator OR plain StatefulSet
- [ ] `deploy/helm/` — Helm chart wrapping all manifests (optional)
- [ ] `docs/DEPLOYMENT.md` — explains how to deploy locally to `kind` or `minikube`
- [ ] Screenshot of running pods in README (proves it actually works)

**Deployment target options (pick cheapest):**
- `kind` (Kubernetes IN Docker) — free, runs on your laptop, perfect for demo
- `minikube` — free, local
- Google Cloud Run — free tier, actual cloud
- Fly.io — free tier for small apps
- Civo — £5/month cheapest managed K8s

**Interview answer when asked:** *"Deployed to kind locally and documented production deployment patterns. Didn't burn cloud money on a demo project."*

---

## 📦 FILE STRUCTURE (TARGET STATE)

```
payment-event-pipeline/
├── DEVELOPMENT_PLAN.md               ← this file
├── README.md
├── GETTING_STARTED.md
├── .gitignore
├── .dockerignore                     ← Phase 6B
├── Dockerfile                        ← Phase 6B
├── docker-compose.yml
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradle/                           ← wrapper
│   └── wrapper/
├── gradlew
├── gradlew.bat
├── docs/
│   ├── ARCHITECTURE.md               ← Phase 6C
│   ├── RUNBOOK.md                    ← Phase 6C
│   ├── CICD.md                       ← Phase 6C
│   └── DEPLOYMENT.md                 ← Phase 8
├── .github/
│   ├── dependabot.yml                ← Phase 6A
│   └── workflows/
│       ├── build.yml                 ← Phase 6A (unit tests)
│       ├── integration-test.yml      ← Phase 6A (Testcontainers)
│       ├── docker-publish.yml        ← Phase 6B (GHCR + Trivy)
│       └── codeql.yml                ← Phase 6A (security)
├── deploy/                           ← Phase 8
│   ├── kubernetes/
│   │   ├── deployment.yaml
│   │   ├── service.yaml
│   │   ├── configmap.yaml
│   │   └── kafka.yaml
│   └── helm/
│       └── payment-event-pipeline/
├── src/
│   ├── main/
│   │   ├── kotlin/
│   │   │   └── com/shardar/paymentpipeline/
│   │   │       ├── PaymentPipelineApplication.kt
│   │   │       ├── api/
│   │   │       │   └── PaymentController.kt
│   │   │       ├── service/
│   │   │       │   └── PaymentService.kt
│   │   │       ├── model/
│   │   │       │   ├── CreatePaymentRequest.kt
│   │   │       │   └── PaymentResponse.kt
│   │   │       ├── event/
│   │   │       │   └── PaymentCreatedEvent.kt
│   │   │       ├── kafka/
│   │   │       │   ├── KafkaProducerConfig.kt
│   │   │       │   ├── KafkaConsumerConfig.kt
│   │   │       │   ├── PaymentEventProducer.kt
│   │   │       │   └── NotificationConsumer.kt
│   │   │       └── client/
│   │   │           └── PaymentClient.kt
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       ├── kotlin/
│       │   └── com/shardar/paymentpipeline/
│       │       ├── PaymentPipelineApplicationTests.kt
│       │       └── integration/
│       │           └── PaymentPipelineIntegrationTest.kt
│       └── resources/
│           └── application-test.yml
```

---

## ⏰ REALISTIC TIME BUDGET

**Total MVP (Phases 0-4):** ~10-12 hours
**Portfolio-polished (Phases 0-6 incl. CI/CD):** ~18-22 hours
**With deployment simulation (Phases 0-6 + 8):** ~24-28 hours
**Advanced (all phases):** ~30-35 hours

### Suggested session schedule

| Session | Duration | Phase |
|---|---|---|
| 1 | 2 hrs | Phase 0 scaffolding |
| 2 | 2 hrs | Phase 1 API + Client |
| 3 | 2 hrs | Phase 2 Producer |
| 4 | 2 hrs | Phase 3 Consumer |
| 5 | 2-3 hrs | Phase 4 Testcontainers |
| 6 | 2-3 hrs | Phase 5 Observability (optional) |
| 7 | 2 hrs | Phase 6A — CI workflow + badges |
| 8 | 2 hrs | Phase 6B — Dockerfile + GHCR publish |
| 9 | 2 hrs | Phase 6C — Documentation polish |
| 10 | 4-6 hrs | Phase 8 — K8s manifests + kind demo (optional) |

**Spread over 4-5 weeks at 2 sessions/week = finished by mid-Jan 2027.**

---

## 🚦 SCOPE BOUNDARIES — WHAT'S IN / OUT

### IN scope (MVP)
- ✅ Single-topic event flow
- ✅ One producer, one consumer
- ✅ JSON serialisation
- ✅ Testcontainers integration test
- ✅ Basic observability

### OUT of scope (don't let yourself get distracted)
- ❌ Real database (use in-memory for Phase 1-4)
- ❌ Authentication / authorisation
- ❌ UI / frontend
- ❌ Deployment to cloud
- ❌ Multiple microservices (single Spring Boot app contains both producer + consumer)
- ❌ Perfect error handling (good enough for portfolio, not production)

### Possibly IN scope (if time permits)
- 🟡 Dead letter topic (Phase 5)
- 🟡 Retry topic (Phase 5)
- 🟡 Multiple consumers (Phase 7)

---

## 🧠 KEY DECISIONS TO MAKE BEFORE PHASE 1

Decide these NOW so you don't bikeshed later:

| Decision | Options | Recommended |
|---|---|---|
| Package base | `com.shardar.paymentpipeline` / `io.github.shardar.paymentpipeline` | `com.shardar.paymentpipeline` |
| Payment ID format | UUID / Snowflake / sequential | **UUID** (simplest, good enough) |
| Currency handling | String code / Currency enum / Money class | **Currency enum** (compile-time safety) |
| Amount type | Double / BigDecimal / Long cents | **BigDecimal** (standard for money) |
| Topic naming | `payment-created` / `payment.created` | **payment.created** (dotted convention) |
| Spring Boot version | 3.3.x / 3.4.x | **3.4.x** (latest stable) |
| Kotlin version | 2.0.x / 2.1.x | **2.1.x** (matches kotlin-katas) |

**Lock these in before Phase 0 ends.** Change later = refactor pain.

---

## 💼 INTERVIEW TALKING POINTS (once this ships)

When a recruiter/interviewer asks about this project:

### Opening line
> *"I built it to show modern event-driven payment architecture — not just REST calls between services. Spring Boot producer publishes payment events to Kafka; a notification consumer reacts asynchronously. Integration tests use Testcontainers to spin up real Kafka in Docker, so the tests exercise the real wire protocol rather than mocks."*

### If asked "why Kotlin not Java"
> *"The code is more concise — the architectural intent reads clearly. Kotlin runs identically on the JVM, so there's no operational difference. I can do it in Java too; the decision was pedagogical, not technical."*

### If asked "what's missing from production-readiness"
> *"Three things: a transactional outbox for exactly-once publish guarantees, schema registry (probably Avro) instead of JSON for contract evolution, and a proper DLT monitoring pipeline. All intentionally deferred — this is a reference implementation, not a product."*

### If asked "why Testcontainers over embedded Kafka"
> *"Embedded Kafka drifted from real Kafka behaviour too often — I've seen production bugs that embedded missed. Testcontainers runs the actual broker image, so if it passes locally it passes in production. The 30-second startup cost is worth it."*

### If asked "walk me through your CI/CD pipeline"
> *"Three GitHub Actions workflows. The first runs on every push and PR — Gradle build, unit tests, test report upload. The second runs integration tests with Testcontainers (Docker is available on GitHub-hosted runners by default). The third builds a multi-stage Dockerfile, pushes to GitHub Container Registry, and runs Trivy for CVE scanning. Dependabot handles weekly dependency updates, CodeQL runs static security analysis on every PR. For CD, I kept it practical — Kubernetes manifests and a Helm chart in the repo, deployable to `kind` locally for demo. I didn't burn cloud money on a portfolio project."*

### If asked "would you do CI/CD differently at a bank"
> *"Yes — several differences. In a regulated context I'd add: SBOM generation (CycloneDX) for supply chain compliance, signed images with cosign, separate workflows for infra changes with required approvals, deployment gates tied to change management tickets, and segregated runners for prod builds. The portfolio repo shows the engineering shape; a bank CI/CD adds compliance scaffolding on top."*

---

## ✅ PHASE COMPLETION CHECKLIST

Mark these as you progress:

- [ ] Phase 0 — Scaffolding complete
- [ ] Phase 1 — REST API + Client complete
- [ ] Phase 2 — Kafka producer wired
- [ ] Phase 3 — Notification consumer wired
- [ ] Phase 4 — Testcontainers integration test passing
- [ ] Phase 5 — Observability + resilience (optional)
- [ ] Phase 6A — GitHub Actions CI + badges
- [ ] Phase 6B — Dockerfile + GHCR image publish + Trivy scan
- [ ] Phase 6C — Documentation (README, ARCHITECTURE, RUNBOOK, CICD)
- [ ] Phase 7 — Advanced extensions (very optional)
- [ ] Phase 8 — Kubernetes deployment demo (optional, high-value for CV)

**Minimum portfolio-ready state:** Phases 0-4 + 6A + 6C
**Recommended for CV submissions:** Phases 0-4 + 6A + 6B + 6C
**Maximum CV impact:** Phases 0-6 + 8

Once Phase 6B is done (CI badge green + Docker image published), you can confidently link this repo in CV + LinkedIn bio.

---

## 🎯 ONE SENTENCE TO ANCHOR

> **"Minimal viable, portfolio-polished, interview-defensible. Not production-grade — but reads like a Lead engineer built it."**

---

## 🟢 IMMEDIATE NEXT STEP

**Confirm the key decisions above (package name, Spring Boot version, etc.)** — then Phase 0 scaffolding can start.

Once you give the green light on the plan, I'll write the framework code (build files, structure, config classes, empty controller/producer/consumer/client classes with TODOs where you write the logic).

**No business logic from me. Only the scaffolding you asked for.**

---

*Last updated: 29 Nov 2026 · Shardar Rahman · payment-event-pipeline development plan*
