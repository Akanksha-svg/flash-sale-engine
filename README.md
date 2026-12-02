# Flash-Sale Order & Inventory Engine

A high-concurrency Spring Boot 4 / Java 21 REST service built to handle limited-stock product drops without overselling or duplicate charges.

## Key Features
- **Pessimistic Locking (`SELECT ... FOR UPDATE`)**: Serializes concurrent checkout transactions per product drop row so stock never drops below zero.
- **Idempotent Checkout (`Idempotency-Key` header)**: Safely handles network retries without creating duplicate orders.
- **Database-First Integrity**: Flyway migrations (`ddl-auto: validate`) paired with database `CHECK` and `UNIQUE` constraints.
- **RFC 7807 ProblemDetail Errors**: Consistent HTTP error responses via `@RestControllerAdvice`.
- **Testcontainers Concurrency Suite**: Spins up a real PostgreSQL instance and fires 50 virtual threads at 10 items to prove zero oversells.

## Quick Start

1. Start PostgreSQL:
   ```bash
   docker compose up -d
   ```

2. Run the application (with Maven installed, or add Maven Wrapper via `mvn wrapper:wrapper`):
   ```bash
   mvn spring-boot:run
   ```

3. Place an idempotent order:
   ```bash
   curl -i -X POST http://localhost:8080/api/v1/orders \
     -H "Content-Type: application/json" \
     -H "Idempotency-Key: req-abc-123" \
     -d '{"dropId":"11111111-1111-1111-1111-111111111111","customerEmail":"alex@example.com","quantity":2}'
   ```

4. Run the concurrency integration test (requires Docker):
   ```bash
   mvn test
   ```
