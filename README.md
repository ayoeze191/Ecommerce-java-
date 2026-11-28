# E-commerce Java API

Standalone Spring Boot 3 / Java 17 REST API for an e-commerce store. It uses PostgreSQL, JPA, validation, and bearer JWT authentication.

## Run it

```bash
cd ecommerce-java
docker compose up -d
DB_URL=jdbc:postgresql://localhost:5433/ecommercedb ./../mvnw spring-boot:run
```

The API starts on `http://localhost:8081`. Set `JWT_SECRET` to a strong 32+ character value outside development.

## API endpoints

| Area | Endpoints |
|---|---|
| Authentication | `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/me` |
| Categories | `GET /api/categories`, `GET /api/categories/{id}`, `POST`, `PUT`, `DELETE /api/categories/{id}` |
| Products | `GET /api/products?category=&search=`, `GET /api/products/{id}`, `POST`, `PUT`, `DELETE /api/products/{id}` |
| Cart | `GET /api/cart`, `POST /api/cart/items`, `PUT`, `DELETE /api/cart/items/{itemId}`, `DELETE /api/cart` |
| Orders | `POST /api/orders`, `GET /api/orders`, `GET /api/orders/{id}`, `GET /api/orders/admin/all`, `PATCH /api/orders/{id}/status` |
| Payments | `POST /api/payments`, `GET /api/payments`, `GET /api/payments/{id}` |

Public endpoints are product and category reads plus registration/login. Send `Authorization: Bearer <accessToken>` for account, cart, and order endpoints. Product/category writes and order administration require an account whose database `role` is `ADMIN`; registration deliberately creates `CUSTOMER` accounts only.

### Typical flow

1. Register or log in.
2. An administrator creates a category, then products.
3. A customer adds products to `/api/cart/items` with `{ "productId": 1, "quantity": 2 }`.
4. Checkout with `POST /api/orders` and `{ "shippingAddress": "12 Market Street, Lagos" }`. This validates and decrements stock, snapshots line-item prices, and empties the cart.
5. Pay with `POST /api/payments`, passing `{ "orderId": 1, "method": "PAYSTACK" }` plus a unique `Idempotency-Key` header. Repeating the same request/key returns the original payment instead of charging twice. This development implementation simulates capture and marks the order `PAID`; it has a deliberate provider adapter boundary and never accepts or stores raw card details.
