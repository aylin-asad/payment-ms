# payment-ms

Java 21 · Spring Boot 3.4.5 · Spring Cloud 2024.0.1 · OpenFeign · PostgreSQL 16 · Gradle 8.12.1 · Swagger

Stores payments only in paymentdb. Account information is retrieved over HTTP through AccountClient. There is no cross-service database connection or JPA relationship; accountId is a scalar Long.

## Run

Start account-ms first (follow its README), then in this directory:

```bash
cp .env.example .env
docker compose up --build -d
docker compose logs -f payment-ms
```

Windows PowerShell: `Copy-Item .env.example .env`. Stop following logs using Ctrl+C after Started PaymentApplication appears.

- Swagger UI: http://localhost:8082/swagger-ui.html
- OpenAPI: http://localhost:8082/v3/api-docs
- PostgreSQL: localhost:5433, paymentdb; default postgres/postgres.
- Account service address inside Docker: http://host.docker.internal:8081 (extra_hosts handles Linux Docker Engine).
- Stop without deleting data: `docker compose down`.

## Acceptance demonstration

Login in account-ms Swagger: http://localhost:8081/swagger-ui.html, email aylin@example.com, password Password123!. Copy accessToken. Open payment Swagger and use Authorize, paste only token.

POST /api/payments:
```json
{
  "accountNumber": "AZ0000000000000001",
  "amount": 25.50,
  "currency": "AZN",
  "description": "Demo payment"
}
```

| Scenario | Modification | Expected |
|---|---|---|
| Valid account | Body above, valid JWT | 201, COMPLETED, accountId=1 |
| No token | Logout in payment Swagger | 401 relayed from account-ms |
| Invalid token | Authorize with invalid token | 401 |
| Missing account | AZ9999999999999999 | 404, Hesab tapılmadı |
| Blocked account | AZ0000000000000003 | 400 |
| Currency mismatch | Account 1, USD | 400 |
| Closed account | AZ0000000000000006, USD | 400 |
| Invalid amount | amount=0 | 400 |
| Service outage | docker stop account-ms, send valid request | 503 |

Restart afterward via `docker start account-ms`. Inspect payments:
```bash
docker exec payment-db psql -U postgres -d paymentdb -c "SELECT id,account_id,account_number,amount,currency,status FROM payments ORDER BY id DESC;"
```

GET /api/payments/{id} retrieves one record; GET /api/payments?accountNumber=AZ0000000000000001 lists the account's payments. The assignment requires JWT relay specifically for POST, so GET reads are not independently authenticated in this teaching implementation. Do not expose this example publicly.

### Request ID

Send POST with an Authorization header and `X-Request-Id: demo-trace-001` in Postman, or omit the ID to generate it automatically. The response includes the ID. Verify both logs:
```bash
docker logs payment-ms 2>&1 | grep demo-trace-001
docker logs account-ms 2>&1 | grep demo-trace-001
```
PowerShell: replace grep with Select-String. The supplied ID is copied unchanged; when absent, the payment filter assigns a UUID which the interceptor forwards.

### Why token relay works

1. PaymentController validates the request DTO, calls PaymentService.
2. AccountClient makes GET /api/accounts/by-number/{accountNumber}; it has 3-second connect/read timeouts and no retries.
3. The client-specific RequestInterceptor reads the original servlet request via RequestContextHolder. It copies Authorization and X-Request-Id. Missing Authorization is not invented.
4. account-ms checks JWT and returns account details or a JSON error.
5. AccountErrorDecoder maps HTTP errors to domain exceptions and reads remote JSON message. RetryableException (e.g. connection refused/timeout) is handled separately as 503.
6. PaymentService checks ACTIVE status and currency; only then saves COMPLETED payment.
7. GlobalExceptionHandler emits the uniform JSON structure.

AccountClientConfig is intentionally not annotated @Configuration, so it only affects this Feign client. BASIC Feign logging is enabled for that client only (bonus).

## Test

```bash
./gradlew test
./gradlew bootJar
```

Windows: `gradlew.bat test`. Tests include ErrorDecoder unit test and HTTP integration tests against WireMock with H2. They exercise 201, 401, 403, 404, 400, 503, token relay and correlation IDs. For full Docker acceptance, follow the scenarios above.

For local Java development, start payment-db with `docker compose up -d payment-db`, ensure account-ms runs on localhost:8081 and use `./gradlew bootRun`. ACCOUNT_SERVICE_URL defaults to http://localhost:8081 outside Docker.

## Scope

Seed data contains 20 historical payments matched to the eight seeded accounts in account-ms. Payments are simulated records; no debit or transfer occurs. Optional ownership, debit, circuit breaker and Flyway are intentionally not included. The bonus features included are client-specific logging and automated tests.

Push this project as a separate GitHub repository; include Gradle wrapper and source files, but not .env or build outputs.

## Postman collection

Import `acceptance.postman_collection.json` into Postman. Run the folder "Run while both services are up" in collection order; login requests store their JWTs automatically. For the separate outage folder, stop account-ms first and restart it after the scenario. The response assertions show the expected HTTP statuses.

## Verification performed

Built successfully using Gradle 8.12.1 and Java 21. All six payment-side automated tests passed (one ErrorDecoder unit test and five WireMock integration tests). Both packaged services were also run against independent real PostgreSQL 16.8 databases. Live HTTP checks passed for 201, 401, 403 (account role check), 404, 400, and 503 after stopping account-ms; Swagger loaded, seeded data initialized, payment ID 21 had accountId=1, and the same request ID appeared in both service logs. Docker itself was unavailable, so the actual Compose startup/networking still needs checking on the submission machine.
