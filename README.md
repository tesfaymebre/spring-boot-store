# Store API

A RESTful e-commerce backend built with Spring Boot. It provides user authentication, product catalog management, shopping carts, order history, and Stripe-powered checkout.

## Features

- **Authentication** — JWT access tokens with HTTP-only refresh-token cookies
- **User management** — Registration, profile updates, password changes, role-based access (`USER`, `ADMIN`)
- **Product catalog** — CRUD operations with category filtering
- **Shopping cart** — Guest-friendly cart API (no auth required) with add, update, and remove items
- **Orders** — Order creation at checkout with payment status tracking
- **Payments** — Stripe Checkout sessions and webhook handling
- **Database migrations** — Versioned schema via Flyway
- **API docs** — Interactive OpenAPI/Swagger UI

## Tech Stack

| Layer | Technology |
|-------|------------|
| Runtime | Java 17 |
| Framework | Spring Boot 3.4 |
| Security | Spring Security + JWT (jjwt) |
| Persistence | Spring Data JPA, MySQL |
| Migrations | Flyway |
| Mapping | MapStruct |
| Payments | Stripe Java SDK |
| API docs | springdoc-openapi |
| Templates | Thymeleaf (home page) |

## Prerequisites

- **Java 17+**
- **Maven 3.8+**
- **MySQL 8+** running locally (or reachable remotely for production)
- **Stripe account** (for checkout and webhooks)

## Getting Started

### 1. Clone and configure environment

Copy the example env file and fill in your secrets:

```bash
cp .env.example .env
```

Required variables:

| Variable | Description |
|----------|-------------|
| `JWT_SECRET_KEY` | Secret used to sign JWT tokens (use a long, random string) |
| `STRIPE_SECRET_KEY` | Stripe secret API key (`sk_test_...` or `sk_live_...`) |
| `STRIPE_WEBHOOK_SECRET` | Stripe webhook signing secret (`whsec_...`) |

The app loads `.env` automatically via [spring-dotenv](https://github.com/paulschwarz/spring-dotenv).

### 2. Configure the database

The **dev** profile (active by default) expects MySQL at `localhost:3306` with database `store_api`. Update credentials in `src/main/resources/application-dev.yaml` if needed:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/store_api?createDatabaseIfNotExist=true
    username: root
    password: your-password
```

Flyway runs migrations automatically on startup. You can also run them manually:

```bash
mvn flyway:migrate
```

### 3. Run the application

```bash
mvn spring-boot:run
```

The server starts on **http://localhost:8080** (Spring Boot default).

### 4. Explore the API

Open Swagger UI:

**http://localhost:8080/swagger-ui/index.html**

## Profiles

| Profile | Purpose |
|---------|---------|
| `dev` | Local development — SQL logging enabled, hardcoded DB credentials |
| `prod` | Production — datasource URL from `SPRING_DATASOURCE_URL` env var |

Switch profiles:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--spring.profiles.active=prod
```

Production also requires:

| Variable | Description |
|----------|-------------|
| `SPRING_DATASOURCE_URL` | Full JDBC URL for MySQL |

## Authentication

Most endpoints require a Bearer token in the `Authorization` header:

```
Authorization: Bearer <access_token>
```

### Login flow

1. **Register** — `POST /users` (public)
2. **Login** — `POST /auth/login` with email and password
   - Returns an access token in the response body
   - Sets an HTTP-only `refreshToken` cookie scoped to `/auth/refresh`
3. **Refresh** — `POST /auth/refresh` (uses the cookie, no body required)
4. **Current user** — `GET /auth/me` (requires access token)

Access tokens expire after **15 minutes** (900 seconds). Refresh tokens expire after **7 days**.

### Public endpoints

These do not require authentication:

| Method | Path |
|--------|------|
| `POST` | `/users` |
| `POST` | `/auth/login` |
| `POST` | `/auth/refresh` |
| `POST` | `/checkout/webhook` |
| `*` | `/carts/**` |

Admin-only routes (`/admin/**`) require the `ADMIN` role.

## API Overview

### Auth — `/auth`

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| `POST` | `/auth/login` | No | Login and receive access token |
| `POST` | `/auth/refresh` | Cookie | Refresh access token |
| `GET` | `/auth/me` | Yes | Get current authenticated user |

### Users — `/users`

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| `GET` | `/users` | Yes | List users (optional `?sort=name`) |
| `GET` | `/users/{id}` | Yes | Get user by ID |
| `POST` | `/users` | No | Register a new user |
| `PUT` | `/users/{id}` | Yes | Update user |
| `DELETE` | `/users/{id}` | Yes | Delete user |
| `POST` | `/users/{id}/change-password` | Yes | Change password |

### Products — `/products`

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| `GET` | `/products` | Yes | List products (optional `?categoryId=`) |
| `GET` | `/products/{id}` | Yes | Get product by ID |
| `POST` | `/products` | Yes | Create product |
| `PUT` | `/products/{id}` | Yes | Update product |
| `DELETE` | `/products/{id}` | Yes | Delete product |

### Cart — `/carts`

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| `POST` | `/carts` | No | Create a new cart |
| `GET` | `/carts/{cartId}` | No | Get cart with items |
| `POST` | `/carts/{cartId}/items` | No | Add product to cart |
| `PUT` | `/carts/{cartId}/items/{productId}` | No | Update item quantity |
| `DELETE` | `/carts/{cartId}/items/{productId}` | No | Remove item from cart |
| `DELETE` | `/carts/{cartId}/items` | No | Clear all items |

### Checkout — `/checkout`

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| `POST` | `/checkout` | Yes | Create order and Stripe checkout session |
| `POST` | `/checkout/webhook` | No | Stripe webhook (signature verified) |

Checkout request body:

```json
{
  "cartId": "550e8400-e29b-41d4-a716-446655440000"
}
```

Response:

```json
{
  "orderId": 1,
  "checkoutUrl": "https://checkout.stripe.com/..."
}
```

### Orders — `/orders`

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| `GET` | `/orders` | Yes | List orders for the current user |
| `GET` | `/orders/{orderId}` | Yes | Get order details |

### Admin — `/admin`

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| `GET` | `/admin/hello` | Admin | Admin health check |

## Stripe Setup

1. Create a [Stripe account](https://dashboard.stripe.com/register) and copy your test secret key into `.env`.
2. For local webhook testing, use the [Stripe CLI](https://stripe.com/docs/stripe-cli):

```bash
stripe listen --forward-to localhost:8080/checkout/webhook
```

Copy the webhook signing secret (`whsec_...`) into `.env` as `STRIPE_WEBHOOK_SECRET`.

3. Set `websiteUrl` in your profile config — used as the success/cancel redirect base URL after checkout.

## Project Structure

```
src/main/java/com/codewithmosh/store/
├── config/          # Security and JWT configuration
├── controllers/     # REST endpoints
├── dtos/            # Request/response data transfer objects
├── entities/        # JPA entities
├── exceptions/      # Custom exceptions
├── filters/         # JWT and logging filters
├── mappers/         # MapStruct entity ↔ DTO mappers
├── payments/        # Stripe checkout integration
├── repositories/    # Spring Data JPA repositories
├── services/        # Business logic
└── validation/      # Custom validators

src/main/resources/
├── application.yaml
├── application-dev.yaml
├── application-prod.yaml
├── db/migration/    # Flyway SQL migrations
└── templates/       # Thymeleaf views
```

## Database Schema

Flyway migrations create and evolve these tables:

- **V1** — `users`, `products`, `categories`, `profiles`, `addresses`, `wishlist`
- **V2** — `carts`, `cart_items`
- **V3** — `role` column on `users`
- **V4** — `orders`, `order_items`

## Running Tests

```bash
mvn test
```

## Building for Production

```bash
mvn clean package -DskipTests
java -jar target/store-1.0.0.jar --spring.profiles.active=prod
```

Ensure all environment variables (`JWT_SECRET_KEY`, `STRIPE_SECRET_KEY`, `STRIPE_WEBHOOK_SECRET`, `SPRING_DATASOURCE_URL`) are set before starting.

## License

This project is provided as a starter template for learning and building e-commerce APIs with Spring Boot.
