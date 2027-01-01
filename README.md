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
- Browser localStorage persistence for the demonstration.

Run it from the repository root:

```bash
npm install
npm run dev
```

## Backend

The Spring Boot API currently provides:
- PostgreSQL connection configuration.
- Flyway-managed product catalogue schema and eight seed products.
- Product listing, category filtering, product detail and category endpoints.
- CORS configuration for the local Vite frontend.

See [backend/README.md](backend/README.md) for setup and API details.

## Important implementation boundary

The storefront still uses browser localStorage for its product and order state. The backend catalogue is the new source of truth being introduced, but the frontend has not yet been connected to it. Checkout, server-side stock validation, transactional inventory deduction, persistent orders and admin authentication remain future implementation work. Do not treat the current demonstration checkout as production-ready.

## Technology

- React 18, Vite 6, Tailwind CSS
- Java 21, Spring Boot 3.5
- PostgreSQL 16, Spring Data JPA, Flyway
- South African rand (ZAR)
