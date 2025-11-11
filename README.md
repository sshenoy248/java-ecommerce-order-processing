# Spring Boot Orders (Minimal)

A minimal Spring Boot + PostgreSQL implementation for an E‑commerce Order Processing backend (create/get/list/update-status/cancel) with a 5‑minute background job that promotes `PENDING → PROCESSING`.

## Requirements
- Java 17+
- Maven 3.9+
- PostgreSQL 14+

## Database quickstart
```sql
-- create a local db and user
CREATE DATABASE orders;
CREATE USER orders WITH PASSWORD 'orders';
GRANT ALL PRIVILEGES ON DATABASE orders TO orders;
```

## Run locally
```bash
./mvnw spring-boot:run
# or: mvn spring-boot:run
```

Configure DB in `src/main/resources/application.yml` if needed.

## REST Endpoints
- `POST /orders` (Idempotency-Key header supported)
- `GET /orders/{id}`
- `GET /orders?status=PENDING`
- `PATCH /orders/{id}/status` (body: `{ "toStatus": "SHIPPED" }`)
- `POST /orders/{id}/cancel`

## cURL smoke tests
```bash
# Create
curl -s -X POST http://localhost:8080/orders   -H 'Content-Type: application/json'   -H 'Idempotency-Key: demo-1'   -d '{
    "customerId": 42,
    "currency": "USD",
    "items": [
      {"productId":11,"sku":"TSHIRT-BLK-M","unitPriceCents":1999,"quantity":2},
      {"productId":22,"sku":"MUG-STD","unitPriceCents":1299,"quantity":1}
    ]
  }' | jq .

# Get
curl -s http://localhost:8080/orders/1 | jq .

# List
curl -s 'http://localhost:8080/orders?status=PENDING' | jq .

# Update status
curl -s -X PATCH http://localhost:8080/orders/1/status   -H 'Content-Type: application/json'   -d '{ "toStatus":"SHIPPED" }' | jq .

# Cancel (will 409 if not PENDING)
curl -i -X POST http://localhost:8080/orders/1/cancel
```

## Notes
- Uses Flyway migration `V1__init.sql` to create tables/enums.
- `@Scheduled` job runs every 5 minutes. Adjust cron in `PendingToProcessingJob` if you like.
- Simple idempotency via unique `idempotency_key` on orders.
- For real auth, add Spring Security + JWT and derive `customerId` from the token.
