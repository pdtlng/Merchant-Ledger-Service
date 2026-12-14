# Merchant-Ledger-Service

Transactional merchant ledger microservice for account balance updates received from a Payment Orchestrator.

## Run

```bash
mvn spring-boot:run
```

The service starts on port `8080` and uses an in-memory H2 database by default.

## API

- `POST /api/v1/accounts` creates a merchant account.
- `GET /api/v1/merchants/{merchantId}/accounts/{accountId}` reads an account balance.
- `POST /api/v1/ledger/entries` applies a `CREDIT` or `DEBIT` entry.
- `GET /api/v1/merchants/{merchantId}/accounts/{accountId}/entries` lists account entries.
- `GET /actuator/health` reports service health.

Ledger entries are idempotent per merchant and `externalReference`. Repeating an identical entry returns the original entry without changing the balance.

Example account:

```json
{"merchantId":"merchant-1","accountId":"settlement","currency":"USD"}
```

Example ledger entry:

```json
{
  "merchantId": "merchant-1",
  "accountId": "settlement",
  "externalReference": "payment-100",
  "entryType": "CREDIT",
  "amount": 125.50,
  "currency": "USD",
  "description": "Payment captured"
}
```

## Configuration

Set `DATABASE_URL`, `DATABASE_USERNAME`, and `DATABASE_PASSWORD` to use PostgreSQL or another JDBC database.

## Test

```bash
mvn test
```
