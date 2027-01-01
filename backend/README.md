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

The first startup runs Flyway migration V1 and inserts eight demonstration products.

## Endpoints

- `GET /actuator/health`
- `GET /api/products`
- `GET /api/products?category=Refrigerators`
- `GET /api/products/{id}`
- `GET /api/categories`

API runs at `http://localhost:8080`. The Vite frontend at `http://localhost:5173` is allowed by default.

## Current scope

This phase provides product catalogue reads. Admin product management, customer/order persistence and transactional checkout are not implemented yet. Checkout must validate price and stock on the server and deduct stock in a database transaction before it can replace the frontend demo checkout.