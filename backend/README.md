# HA backend API

Spring Boot REST API backed by PostgreSQL. Java 21 or newer and Docker are required.

## Configuration

Copy `.env.example` into your deployment environment and configure the database, frontend origin, and administrator credentials. `ADMIN_USERNAME` and `ADMIN_PASSWORD` are required; the API intentionally refuses to start without them. Use a unique, long password and HTTPS in production. Never commit real credentials.

The current MVP uses Spring Security HTTP Basic authentication with a BCrypt-encoded, environment-configured administrator account. It is a single administrator account held in application memory, not a multi-user account management system.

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

## Public endpoints

- `GET /actuator/health`
- `GET /api/products`
- `GET /api/products?category=Refrigerators`
- `GET /api/products/{id}`
- `GET /api/categories`
- `POST /api/orders` — create an order and deduct stock transactionally

## Administrator endpoints

All administrator endpoints require HTTP Basic credentials configured through `ADMIN_USERNAME` and `ADMIN_PASSWORD`.

- `GET /api/admin/me` — validate credentials and return the administrator identity.
- `GET /api/admin/dashboard` — order counts, placed order value, product count and low-stock count.
- `GET /api/admin/orders` — recent orders and customer/order details.
- `POST /api/orders/{reference}/cancel` — cancel a placed order and restore its stock transactionally.

The React administrator portal is available at `/admin`. It uses the configured API base URL and keeps its Basic credential only in session storage for the current browser tab. Deploy the frontend and API over HTTPS.

## Order rules

Checkout accepts customer details and product IDs/quantities. The backend ignores browser-supplied prices, reads current prices from PostgreSQL, locks product rows, checks availability and persists the order with item price snapshots. If any item is unavailable, the transaction rolls back and stock is unchanged.

Cancellation locks the order and each affected product, changes the order status from `PLACED` to `CANCELLED`, and restores each purchased quantity in the same transaction. Only placed orders can be cancelled, so repeated cancellation cannot restore stock twice. Unknown references return HTTP 404.

Payment is still simulated. Product creation/editing and multi-user administrator management are not implemented yet.
