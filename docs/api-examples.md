# API examples

Demo accounts are seeded by the initial database migration.

## List demo accounts

```bash
curl -s http://localhost:8080/api/v1/accounts
```

Use the returned account UUIDs for a transfer.

## Create a transaction

```bash
curl -i -X POST http://localhost:8080/api/v1/transactions \
  -H 'Content-Type: application/json' \
  -H 'X-Correlation-Id: demo-transfer-001' \
  -d '{
    "idempotencyKey": "demo-key-0001",
    "sourceAccountId": "10000000-0000-0000-0000-000000000001",
    "destinationAccountId": "10000000-0000-0000-0000-000000000002",
    "amount": 125.50,
    "currency": "USD",
    "description": "Portfolio demonstration transfer"
  }'
```

## Inspect journal and verification

```bash
curl -s http://localhost:8080/api/v1/transactions/<TRANSACTION_UUID>/journal
curl -s http://localhost:8080/api/v1/transactions/<TRANSACTION_UUID>/verification
curl -s http://localhost:8080/api/v1/transactions/<TRANSACTION_UUID>/timeline
```

## Health

```bash
curl -s http://localhost:8080/actuator/health
```

These examples target the local demo environment only. Do not use real financial data.
