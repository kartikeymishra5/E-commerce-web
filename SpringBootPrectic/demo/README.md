# E-Commerce Backend

Monolithic Spring Boot backend for an e-commerce application with JWT security, role-based authorization, MySQL, JPA, validation, Swagger UI, and layered architecture.

## Tech Stack

- Spring Boot 3.x
- Spring Data JPA
- Spring Security with JWT
- MySQL
- Maven
- Swagger UI via springdoc-openapi

## Features

- User registration and login
- BCrypt password encryption
- Product CRUD
- Cart management
- Order placement from cart
- Simulated payment flow
- Role-based access control for `USER` and `ADMIN`
- DTO-based REST APIs
- Global exception handling
- Bean validation with `@Valid`
- SLF4J logging

## Project Structure

```text
src/main/java/com/example/demo
├── config
│   ├── AdminBootstrapRunner.java
│   ├── BootstrapProperties.java
│   ├── JwtProperties.java
│   ├── SecurityConfig.java
│   └── SwaggerConfig.java
├── controller
│   ├── AuthController.java
│   ├── CartController.java
│   ├── OrderController.java
│   ├── PaymentController.java
│   └── ProductController.java
├── dto
│   ├── auth
│   ├── cart
│   ├── order
│   ├── payment
│   └── product
├── entity
│   ├── AppUser.java
│   ├── CartItem.java
│   ├── Order.java
│   ├── OrderItem.java
│   ├── Payment.java
│   ├── Product.java
│   └── enums
├── exception
│   ├── ApiError.java
│   ├── BadRequestException.java
│   ├── DuplicateResourceException.java
│   ├── GlobalExceptionHandler.java
│   ├── InsufficientStockException.java
│   └── ResourceNotFoundException.java
├── repository
├── security
└── service
└── entity
    ├── AppUser.java
    ├── CartItem.java
    ├── Order.java
    ├── OrderItem.java
    ├── OrderStatus.java
    ├── Payment.java
    ├── PaymentStatus.java
    ├── Product.java
    └── Role.java
```

## Configuration

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```

JWT and bootstrap admin settings are also configured there:

- `app.jwt.secret`
- `app.jwt.expiration-ms`
- `app.bootstrap.admin-name`
- `app.bootstrap.admin-email`
- `app.bootstrap.admin-password`

## Run

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

## Swagger UI

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api-docs`

## Default Admin

The app auto-creates an admin user on startup if it does not already exist:

- Email: `admin@example.com`
- Password: `Admin@12345`

## API Endpoints

### Authentication

- `POST /api/auth/register`
- `POST /api/auth/login`

### Products

- `GET /api/products`
- `GET /api/products/{id}`
- `POST /api/products` `ADMIN`
- `PUT /api/products/{id}` `ADMIN`
- `DELETE /api/products/{id}` `ADMIN`

### Cart

- `GET /api/cart`
- `POST /api/cart/items`
- `DELETE /api/cart/items/{productId}`

### Orders

- `POST /api/orders/place`
- `GET /api/orders/my`
- `GET /api/orders/{orderId}`
- `GET /api/orders` `ADMIN`
- `PATCH /api/orders/{orderId}/status` `ADMIN`

### Payments

- `POST /api/payments/{orderId}`
- `GET /api/payments/{orderId}`

## Sample Postman Requests

### 1) Register User

**Request**

- Method: `POST`
- URL: `http://localhost:8080/api/auth/register`
- Body:

```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "Password@123"
}
```

### 2) Login

**Request**

- Method: `POST`
- URL: `http://localhost:8080/api/auth/login`
- Body:

```json
{
  "email": "john@example.com",
  "password": "Password@123"
}
```

**Response**

- Copy the `accessToken` and send it as:

```text
Authorization: Bearer <token>
```

### 3) Create Product `ADMIN`

**Request**

- Method: `POST`
- URL: `http://localhost:8080/api/products`
- Headers:

```text
Authorization: Bearer <admin-token>
Content-Type: application/json
```

- Body:

```json
{
  "name": "iPhone 15",
  "description": "Latest Apple smartphone",
  "price": 79999.00,
  "quantity": 10,
  "category": "Electronics"
}
```

### 4) Add Product to Cart

**Request**

- Method: `POST`
- URL: `http://localhost:8080/api/cart/items`
- Headers:

```text
Authorization: Bearer <user-token>
Content-Type: application/json
```

- Body:

```json
{
  "productId": 1,
  "quantity": 2
}
```

### 5) View Cart

**Request**

- Method: `GET`
- URL: `http://localhost:8080/api/cart`
- Headers:

```text
Authorization: Bearer <user-token>
```

### 6) Place Order

**Request**

- Method: `POST`
- URL: `http://localhost:8080/api/orders/place`
- Headers:

```text
Authorization: Bearer <user-token>
```

### 7) Simulate Payment

**Request**

- Method: `POST`
- URL: `http://localhost:8080/api/payments/1`
- Headers:

```text
Authorization: Bearer <user-token>
Content-Type: application/json
```

- Body:

```json
{
  "forceSuccess": true
}
```

### 8) Update Order Status `ADMIN`

**Request**

- Method: `PATCH`
- URL: `http://localhost:8080/api/orders/1/status`
- Headers:

```text
Authorization: Bearer <admin-token>
Content-Type: application/json
```

- Body:

```json
{
  "status": "SHIPPED"
}
```

## Notes

- All secured endpoints require a valid JWT.
- Passwords are stored using BCrypt.
- Cart checkout decreases product stock during order placement.
- Payment is simulated and can be forced to `SUCCESS` or `FAILED` from the request body.
