# Brokerage Firm API

Spring Boot backend API for brokerage employees to manage customer stock orders.

## Requirements

- Java 17+
- Maven 3.8+ (or use included `./mvnw` wrapper)

## Build

```bash
./mvnw clean package
```

## Run

```bash
./mvnw spring-boot:run
```

The application starts on `http://localhost:8080`.

## Authentication

All endpoints require HTTP Basic authentication:

| Username | Password |
|----------|----------|
| admin    | admin    |

Example:

```bash
curl -u admin:admin http://localhost:8080/api/assets?customerId=C001
```

## API Endpoints

### Create Order

```bash
curl -u admin:admin -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "C001",
    "assetName": "THYAO",
    "orderSide": "BUY",
    "size": 10,
    "price": 250.50
  }'
```

- **BUY**: reserves TRY (`size × price`)
- **SELL**: reserves the named asset (`size` shares)
- Orders are created with `PENDING` status

### List Orders

```bash
curl -u admin:admin "http://localhost:8080/api/orders?customerId=C001&startDate=2026-01-01T00:00:00&endDate=2026-12-31T23:59:59"
```

Optional filters: `status`, `assetName`, `orderSide`

### Cancel Order

```bash
curl -u admin:admin -X DELETE http://localhost:8080/api/orders/1
```

Only `PENDING` orders can be canceled. Reserved balance is released back to the customer.

### List Assets

```bash
curl -u admin:admin "http://localhost:8080/api/assets?customerId=C001"
```

## Sample Data

Two customers are seeded on startup:

| Customer | Assets |
|----------|--------|
| C001     | TRY 100,000 · THYAO 500 · GARAN 1,000 |
| C002     | TRY 50,000 · ASELS 200 |

## H2 Console

Available at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:brokerage`).

## Test

```bash
./mvnw test
```

Unit tests cover order creation, cancellation, balance reservation/release, and validation rules.

## Project Structure

```
src/main/java/com/brokerage/
├── config/        Security configuration
├── controller/    REST endpoints
├── domain/        Entities and enums
├── dto/           Request/response records
├── exception/     Error handling
├── repository/    JPA repositories
└── service/       Business logic
```
