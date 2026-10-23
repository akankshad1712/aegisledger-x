# Architecture

## Current implemented slice

AegisLedger X currently implements a Spring Boot modular backend with:
- REST API and bean validation
- PostgreSQL persistence and Flyway schema migration
- transaction creation with idempotency-key handling
- a two-entry journal for a same-currency transfer
- audit event history
- journal invariant verification endpoint
- correlation ID propagation in response headers and logs
- integration tests using H2

## Current request flow

1. Validate the request shape.
2. Check whether the idempotency key already exists.
3. Validate source/destination accounts and currency.
4. Persist the transaction.
5. Persist one debit and one credit journal entry in the same database transaction.
6. Persist an audit event.
7. Return the transaction representation.

## Important limitations

This starter implementation is not a complete banking ledger and does not model available balances, overdrafts, holds, settlement, reversals, FX, authorization, Kafka delivery, fault injection or deterministic replay. The journal records transfer sides for verification; it does not yet enforce account balance availability. Add those capabilities only with corresponding tests and documentation.
