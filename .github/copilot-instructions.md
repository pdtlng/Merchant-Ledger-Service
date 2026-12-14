# Merchant Ledger Service instructions

## Project conventions
- This is a Maven Spring Boot 3 Java 17 service.
- Keep HTTP concerns in `src/main/java/com/pdtlng/merchantledger/api`, domain/JPA types in `domain`, persistence in `repository`, and orchestration in `service`.
- Use constructor injection; prefer immutable response/request records for API DTOs.
- Use Jakarta Validation on request DTOs and RFC 7807 problem responses for API errors.
- Use `BigDecimal` for money and store amounts with four fractional digits.
- Preserve idempotency: `externalReference` is unique per merchant and duplicate identical entries must not change balances twice.
- Apply ledger balance changes and entry inserts in a transaction, and keep account row locking in the repository/service boundary.

## API changes
- Version public routes under `/api/v1`.
- Return appropriate 2xx/4xx statuses and include validation constraints in DTOs.
- Keep `merchantId`, `accountId`, `currency`, and `externalReference` identifiers out of generated log data.

## Testing
- Add focused Spring integration tests under `src/test/java/com/pdtlng/merchantledger`.
- Run `mvn test` after code or configuration changes.
- Verify credit/debit balance changes and idempotent retries for ledger behavior changes.

## Configuration
- Keep local defaults compatible with H2.
- Externalize database credentials and infrastructure settings through environment variables.
