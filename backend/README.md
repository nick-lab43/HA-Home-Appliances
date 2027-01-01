# HA backend API

Spring Boot REST API backed by PostgreSQL. Java 21 or newer and Docker are required.

## Start PostgreSQL

From the `backend` directory:

```bash
docker compose up -d
```

The database is exposed on host port 5433 to avoid colliding with other local PostgreSQL projects.

## Run the API

From the `backend` directory:

```bash
./mvnw spring-boot:run
```

If Maven Wrapper is not present, use `mvn spring-boot:run`.

Flyway migration V1 creates and seeds the product catalogue. Migration V2 creates persistent customer orders and order items.

## Endpoints

- `GET /actuator/health`
- `GET /api/products`
- `GET /api/products?category=Refrigerators`
- `GET /api/products/{id}`
- `GET /api/categories`
- `POST /api/orders` — create an order and deduct stock transactionally
- `POST /api/orders/{reference}/cancel` — cancel a placed order and restore its stock transactionally

API runs at `http://localhost:8080`. The Vite frontend at `http://localhost:5173` is allowed by default.

## Order rules

Checkout accepts customer details and product IDs/quantities. The backend ignores browser-supplied prices, reads current prices from PostgreSQL, locks product rows, checks availability and persists the order with item price snapshots. If any item is unavailable, the transaction rolls back and stock is unchanged.

Cancellation locks the order and each affected product, changes the order status from `PLACED` to `CANCELLED`, and restores each purchased quantity in the same transaction. Only placed orders can be cancelled, so repeated cancellation cannot restore stock twice. Unknown references return HTTP 404.

Payment is still simulated. Administrative order management and authentication are not implemented yet.
