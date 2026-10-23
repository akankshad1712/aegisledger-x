<div align="center">

# ◈ AEGISLEDGER X

### Distributed Financial Transaction Integrity Lab

**Build for correctness. Test the failure. Verify the outcome.**

A Java backend portfolio project focused on financial transaction integrity, idempotent requests, double-entry journal records, audit history and invariant verification.

[![Java 17](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![JUnit 5](https://img.shields.io/badge/JUnit-5-25A162?style=for-the-badge&logo=junit5&logoColor=white)](https://junit.org/junit5/)

**Created by Akanksha Deshmukh**  
[akankshadeshmukh651@gmail.com](mailto:akankshadeshmukh651@gmail.com) · [GitHub](https://github.com/akankshad1712)

</div>

---

## ✦ What is AegisLedger X?

AegisLedger X is a runnable Java/Spring Boot backend demonstrating a focused slice of financial transaction engineering. It accepts a transfer request, checks account and currency rules, persists the transaction and its debit/credit journal entries atomically, records an audit event, and exposes an endpoint that verifies journal balance.

The project is intentionally honest about scope: the **core REST and database slice is implemented**, while Kafka-based processing, deterministic replay, fault injection and a frontend dashboard are future extensions rather than claimed features.

## ◈ Implemented features

| Feature | What it does |
|---|---|
| Transaction REST API | Create and retrieve demo transfer transactions |
| Idempotency | Repeated identical requests return the original transaction; conflicting reuse is rejected |
| Double-entry journal | Writes one debit and one credit entry for each accepted transfer |
| Atomic persistence | Transaction, journal entries and audit event use one database transaction |
| Account/currency checks | Requires existing source and destination accounts with matching currencies |
| Verification endpoint | Checks expected journal count and equality of total debits and credits |
| Audit timeline | Exposes the transaction's recorded audit events |
| Correlation IDs | Accepts or generates `X-Correlation-Id` and returns it in the response |
| Database migrations | Flyway manages the PostgreSQL schema |
| Automated tests | Integration tests cover balanced posting and idempotency behaviour |
| Container setup | Docker Compose starts PostgreSQL and the API |
| CI workflow | GitHub Actions runs Maven build and tests |

## ◈ Architecture

```mermaid
flowchart LR
    C["REST Client"] --> API["Spring Boot API"]
    API --> S["Transaction Service"]
    S --> DB[("PostgreSQL")]
    S --> J["Journal Entries"]
    S --> A["Audit Events"]
    S --> V["Invariant Verification"]
    DB --> F["Flyway Migrations"]
    API --> O["Actuator Health"]
```

### Stack

- **Java 17** — application language.
- **Spring Boot 3.3** — REST API, validation and application configuration.
- **Spring Data JPA / Hibernate** — persistence mapping.
- **PostgreSQL 16** — durable relational database.
- **Flyway** — schema migration.
- **JUnit 5 and AssertJ** — automated tests.
- **H2** — isolated test database profile.
- **Docker / Docker Compose** — local runtime.
- **GitHub Actions** — CI workflow.
- **Spring Boot Actuator** — health endpoint.

## ✦ Quick start

### Requirements

Install JDK 17+, Maven 3.9+, Docker and Docker Compose.

### Option A — run everything with Docker

```bash
cp .env.example .env
docker compose up --build
```

API base URL: `http://localhost:8080`

Health check: `http://localhost:8080/actuator/health`

> The default credentials are for local development only. Change them before exposing the service anywhere beyond your own machine.

### Option B — run the API locally

Start PostgreSQL first, create a database and user matching your environment, then set variables:

```bash
export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=aegisledger
export DB_USER=aegisledger
export DB_PASSWORD=change-me-local-only
mvn clean verify
mvn spring-boot:run
```

The Flyway migration creates the schema and three synthetic USD demo accounts.

## ◈ Try the API

### 1. List demo accounts

```bash
curl http://localhost:8080/api/v1/accounts
```

### 2. Create a transfer

```bash
curl -X POST http://localhost:8080/api/v1/transactions \
  -H 'Content-Type: application/json' \
  -H 'X-Correlation-Id: portfolio-demo-001' \
  -d '{
    "idempotencyKey": "portfolio-demo-key-001",
    "sourceAccountId": "10000000-0000-0000-0000-000000000001",
    "destinationAccountId": "10000000-0000-0000-0000-000000000002",
    "amount": 125.50,
    "currency": "USD",
    "description": "Synthetic portfolio demonstration"
  }'
```

Save the returned transaction `id` for the next requests.

### 3. Inspect the journal, verification and timeline

```bash
curl http://localhost:8080/api/v1/transactions/<TRANSACTION_UUID>/journal
curl http://localhost:8080/api/v1/transactions/<TRANSACTION_UUID>/verification
curl http://localhost:8080/api/v1/transactions/<TRANSACTION_UUID>/timeline
```

### API reference

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/v1/accounts` | List synthetic demo accounts |
| `POST` | `/api/v1/transactions` | Create or idempotently retrieve a transfer |
| `GET` | `/api/v1/transactions/{id}` | Retrieve a transaction |
| `GET` | `/api/v1/transactions/{id}/journal` | Retrieve journal entries |
| `GET` | `/api/v1/transactions/{id}/timeline` | Retrieve audit timeline |
| `GET` | `/api/v1/transactions/{id}/verification` | Verify journal invariants |
| `GET` | `/actuator/health` | Application health |

## ✦ Example verification response

```json
{
  "transactionId": "generated-transaction-uuid",
  "valid": true,
  "journalEntryCount": 2,
  "totalDebits": "125.50",
  "totalCredits": "125.50",
  "findings": []
}
```

The UUID above is illustrative. A running application returns actual generated IDs.

## ◈ Run tests

```bash
mvn clean verify
```

The integration tests use H2 so the core transaction tests can run without a local PostgreSQL instance. PostgreSQL-specific migration and runtime behaviour should also be tested in Docker before a release.

## ◈ Repository map

```text
src/main/java/dev/akanksha/aegisledger/
├── api/          # REST controllers, request/response models, error handling
├── config/       # Correlation ID filter
├── domain/       # JPA entities and transaction status
├── repository/   # Spring Data repositories
└── service/      # Transaction posting and invariant verification

src/main/resources/
├── application.yml
├── logback-spring.xml
└── db/migration/ # PostgreSQL schema and demo accounts

src/test/
└── java/         # Integration tests

docs/
├── architecture.md
├── invariants.md
└── api-examples.md
```

## ✦ Current scope and next engineering milestones

The implemented version is a functional portfolio foundation, not a production banking system. These are **not yet implemented**:

- Kafka event streaming and transactional outbox publisher.
- Balance availability, holds, reversals and settlement.
- Distributed recovery coordinator and deterministic replay.
- Fault-injection engine and model-based testing.
- Authentication/authorization and a hardened security configuration.
- React/TypeScript investigation dashboard.
- Reproducible load testing and published benchmark reports.

These should be added in deliberate increments with tests and updated documentation. Do not claim them on a resume until they are implemented and verified.

## ◈ Security and responsible use

- Uses synthetic demo accounts only.
- Not affiliated with or endorsed by Citi or any financial institution.
- Not intended for real money, real customer data or production banking use.
- Change local demo credentials before exposing services.
- Review security, access control, monitoring, resilience and deployment settings before any public deployment.

## ✦ About

**Akanksha Deshmukh**  
Java Backend Development · Financial Systems Engineering

- Email: [akankshadeshmukh651@gmail.com](mailto:akankshadeshmukh651@gmail.com)
- GitHub: [akankshad1712](https://github.com/akankshad1712)

*Build deliberately. Test the invariants. Document the evidence.*

---

<div align="center">

**AEGISLEDGER X** · *A financial integrity engineering portfolio*

</div>

## ◈ Portfolio positioning — read before publishing

This repository is a **working backend foundation**, not a production banking system. It is designed to be extended through explicit engineering milestones. Do not describe Kafka, distributed sagas, a fraud ML model, multi-region failover, or the dashboard mockup as implemented capabilities unless you build and test them.

### Engineering roadmap

| Milestone | Engineering objective | Evidence to publish |
|---|---|---|
| M1 — Integrity core *(included)* | REST transfer API, persistence, idempotency, journal records, audit trail, invariant verification | Integration tests and API examples |
| M2 — Concurrency hardening | Account-level locking, concurrent duplicate-request tests, balance reservation and insufficient-funds rules | Reproducible race-condition tests |
| M3 — Reliable event delivery | Transactional outbox, event schema/versioning, retry policy and dead-letter handling | Outbox migration, worker, failure tests |
| M4 — Reconciliation & replay | Immutable ledger checks, reconciliation reports, deterministic replay from stored events | Sample mismatch report and replay tests |
| M5 — Risk controls | Configurable velocity/amount rules, explainable risk decisions and audit evidence | Rule tests and decision traces |
| M6 — Operations | Metrics, structured logs, trace propagation, dashboards and alert thresholds | Local observability stack and runbook |
| M7 — Delivery quality | API contract tests, load tests, threat model, dependency scanning and CI gates | CI reports and documented limits |

### Dashboard concept

The file [`docs/assets/aegisledger-dashboard-concept.png`](docs/assets/aegisledger-dashboard-concept.png) is a visual design concept for a future UI. It is **not** a screenshot of a running frontend, and its figures are illustrative. The current deliverable is the backend API described above.

### Before you push to GitHub

1. Run `mvn clean verify` and fix any failing tests in your environment.
2. Run `docker compose up --build` and check `/actuator/health`.
3. Test the API examples in `docs/api-examples.md`.
4. Replace local-only credentials and review `.env` handling; never commit secrets.
5. Add screenshots only after a real UI exists, and label mockups as concepts.
6. Keep the README's implemented/planned distinction accurate as the code evolves.

**Important:** This project is a portfolio learning system using synthetic data. It is not certified for real-money movement, regulated financial services, or production banking workloads.
