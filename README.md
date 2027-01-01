# HA — Home & Appliances

HA is a demonstration ecommerce storefront for home appliances, built with React and Vite, with a Spring Boot and PostgreSQL API.

## Repository structure

- `src/` — React customer storefront.
- `backend/` — Spring Boot REST API, PostgreSQL setup and Flyway database migrations.
- `.github/workflows/` — automated frontend and backend build checks.

## Frontend

The current React storefront includes:
- Product catalogue with category filtering and search.
- Visible per-product stock quantities.
- Cart quantity controls and stock limits.
- Simulated checkout with order reference and confirmation.
- Browser localStorage persistence for the demonstration cart.

## Backend

The Spring Boot API currently provides:
- PostgreSQL connection configuration.
- Flyway-managed product catalogue schema and eight seed products.
- Product listing, category filtering, product detail and category endpoints.
- Order creation with server-calculated prices and totals.
- Transactional stock deduction with row-level product locks.
- Persistent order and order-item records.
- CORS configuration for the local Vite frontend.

See [backend/README.md](backend/README.md) for setup and API details.

## Important implementation boundary

The storefront now loads its product catalogue from `GET /api/products` through `src/api/products.js`. Set `VITE_API_BASE_URL` to the deployed backend origin when building the frontend; the default is `http://localhost:8080` for development. The cart remains in browser localStorage. Checkout now posts to `POST /api/orders`; the backend calculates prices, validates stock, locks product rows, deducts inventory and persists the order and item snapshots in one database transaction. Payment options remain simulations; no payment provider is connected. Order cancellation/restocking, admin order views and admin authentication are not implemented yet.

## Technology

- React 18, Vite 6, Tailwind CSS
- Java 21, Spring Boot 3.5
- PostgreSQL 16, Spring Data JPA, Flyway
- South African rand (ZAR)
