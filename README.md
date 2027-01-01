# HA — Home & Appliances

HA is a demonstration ecommerce storefront for home appliances, built with React and Vite, with a Spring Boot and PostgreSQL API.

## Repository structure

- `src/` — React customer storefront and administrator portal.
- `backend/` — Spring Boot REST API, PostgreSQL setup and Flyway database migrations.
- `.github/workflows/` — automated frontend and backend build checks.

## Customer storefront

- Product catalogue with category filtering and search.
- Visible per-product stock quantities.
- Cart quantity controls and stock limits.
- Simulated checkout with order reference and confirmation.
- Browser localStorage persistence for the demonstration cart.

## Administrator portal

Open `/admin` to access the administrator sign-in and dashboard. The dashboard shows order counts, placed order value, low-stock count and recent orders. Administrators can cancel placed orders; stock is restored transactionally.

Administrator credentials are supplied to the backend using `ADMIN_USERNAME` and `ADMIN_PASSWORD`. They are not stored in source control. The MVP currently uses one environment-configured administrator account and HTTP Basic authentication. Use HTTPS in production.

## Backend

- PostgreSQL with Flyway-managed schema and eight seed products.
- Product listing, category filtering, product detail and category endpoints.
- Server-priced checkout with row-level stock locks.
- Persistent order and item snapshots.
- Transactional order cancellation and stock restoration.
- Protected administrator identity, dashboard and order-list endpoints.

See [backend/README.md](backend/README.md) for configuration and API details.

## Implementation boundaries

The storefront loads products from `GET /api/products`. Checkout posts to `POST /api/orders`; the backend calculates prices, validates stock, locks product rows, deducts inventory and persists the order and item snapshots in one database transaction. Payment options remain simulations; no payment provider is connected. Administrator product creation/editing and multi-user administrator management are not implemented.

## Technology

- React 18, Vite 6, Tailwind CSS
- Java 21, Spring Boot 3.5, Spring Security
- PostgreSQL 16, Spring Data JPA, Flyway
- South African rand (ZAR)
