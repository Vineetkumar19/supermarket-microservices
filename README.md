# Supermarket Microservices

A supermarket backend built as **4 Spring Boot microservices + an API Gateway**, with an Angular frontend.
Each service has its own PostgreSQL database.

## Architecture

```
Angular (4200) → API Gateway (8080) → grocery-service (8081) → grocery_db
                                    → stock-service   (8082) → stock_db
                                    → cart-service    (8083) → cart_db
                                    → billing-service (8084) → billing_db
```

| Service | Port | Database | Job |
|---|---|---|---|
| api-gateway | 8080 | – | single entry point, routing, CORS |
| grocery-service | 8081 | grocery_db | products (soft delete) |
| stock-service | 8082 | stock_db | stock per product per location |
| cart-service | 8083 | cart_db | shopping cart |
| billing-service | 8084 | billing_db | checkout and bill history |
| frontend | 4200 | – | Angular UI |

**Service-to-service calls (OpenFeign):**
- stock → grocery (product exists?)
- cart → grocery (name + price)
- billing → cart (get items, clear cart)
- billing → stock (reduce stock)

## Tech stack
- Java 21, Spring Boot 4.2, Maven
- Spring Cloud Gateway, OpenFeign
- Spring Data JPA (Hibernate), PostgreSQL 18, Flyway
- Jakarta Validation, Lombok, springdoc-openapi (Swagger)
- Angular 22, Tailwind CSS

## Key features
- Database per service
- Flyway versioned migrations create the tables on startup
- Request/Response DTOs with validation
- Global exception handler with one error format (400 / 404 / 409 / 503 / 500)
- Pessimistic locking on stock reduction (no overselling)
- Transactional checkout: stock reduce is all-or-nothing
- Soft delete for products; name and price snapshots in cart and bills

## How to run

**1. Database (once):** run the scripts in `database/` as the postgres superuser.
They create one user and one database per service.

**2. Start the services** (one terminal each, in this order):
```
cd grocery-service  && mvnw spring-boot:run
cd stock-service    && mvnw spring-boot:run
cd cart-service     && mvnw spring-boot:run
cd billing-service  && mvnw spring-boot:run
cd api-gateway      && mvnw spring-boot:run
```

**3. Start the frontend:**
```
cd frontend
npm install
npm start
```
Open http://localhost:4200

## API documentation (Swagger)
- Grocery: http://localhost:8081/swagger-ui.html
- Stock: http://localhost:8082/swagger-ui.html
- Cart: http://localhost:8083/swagger-ui.html
- Billing: http://localhost:8084/swagger-ui.html

A Postman collection is in `postman/Supermarket.postman_collection.json`.

## Endpoints

| Service | Method | URL |
|---|---|---|
| Grocery | GET / POST | `/api/groceries` |
| Grocery | GET / PUT / DELETE | `/api/groceries/{id}` |
| Stock | GET / POST | `/api/stocks` |
| Stock | GET / PUT / DELETE | `/api/stocks/{id}` |
| Stock | PATCH | `/api/stocks/{id}/reduce?quantity=` |
| Stock | PUT | `/api/stocks/reduce` (used by billing) |
| Cart | GET / POST / DELETE | `/api/cart` |
| Cart | PUT / DELETE | `/api/cart/{id}` |
| Billing | POST | `/api/billing/checkout` |
| Billing | GET | `/api/billing`, `/api/billing/{id}` |