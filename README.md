# HA — Home & Appliances

Initial customer storefront implementation for the HA ecommerce demonstration.

## Current scope
- Responsive React + Vite storefront
- Product catalogue with category filtering and search
- Visible per-product stock quantities
- Cart quantity controls and stock limits
- Simulated checkout (no payment gateway)
- Order reference and confirmation summary
- Inventory deduction after simulated order placement
- Browser localStorage persistence for demo data

## Run locally
Requirements: Node.js 20+

```bash
npm install
npm run dev
```

## Build
```bash
npm run build
npm run preview
```

## Demo notes
This first slice uses browser localStorage and seeded demonstration products. It is not yet connected to Spring Boot or PostgreSQL. Stock validation is currently client-side and must be moved to transactional backend services before production use. Product images are remote demonstration assets and should be reviewed/replaced with licensed, verified catalogue imagery before commercial launch.

## Next implementation phase
1. Create Spring Boot API and PostgreSQL schema.
2. Add products, categories, inventory movements, customers, orders and order items.
3. Implement transactional checkout with server-side price and stock validation.
4. Replace localStorage product/cart persistence with API integration.
5. Add protected administration for product and stock management.