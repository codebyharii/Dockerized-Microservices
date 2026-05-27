# REST API Documentation Reference

All requests going through Nginx API gateway (`http://localhost/`) are routed to microservices.

---

## 🔐 Authentication Scheme

For secured endpoints, pass the token inside the HTTP `Authorization` request header:
```http
Authorization: Bearer <your_token>
```

---

## 1. User & Auth REST API

Endpoints mapped to `user-service` via `/api/auth` or `/api/users`.

### `POST /api/auth/register`
- **Auth Required:** No
- **Payload Schema:**
  ```json
  {
    "username": "john_doe",
    "password": "mysecretpassword",
    "email": "john@example.com",
    "role": "ROLE_USER"
  }
  ```
- **Response (201 Created):**
  ```json
  {
    "id": 1,
    "username": "john_doe",
    "email": "john@example.com",
    "role": "ROLE_USER"
  }
  ```

### `POST /api/auth/login`
- **Auth Required:** No
- **Payload Schema:**
  ```json
  {
    "username": "john_doe",
    "password": "mysecretpassword"
  }
  ```
- **Response (200 OK):**
  ```json
  {
    "token": "eyJhbGciOiJIUzI1NiJ9.ey...",
    "user": {
      "id": 1,
      "username": "john_doe",
      "email": "john@example.com",
      "role": "ROLE_USER"
    }
  }
  ```

### `GET /api/users/{id}`
- **Auth Required:** Yes
- **Response (200 OK):**
  ```json
  {
    "id": 1,
    "username": "john_doe",
    "email": "john@example.com",
    "role": "ROLE_USER"
  }
  ```

---

## 2. Product Catalog REST API

Endpoints mapped to `product-service` via `/api/products`.

### `GET /api/products`
- **Auth Required:** No (Public)
- **Response (200 OK):**
  ```json
  [
    {
      "id": 1,
      "name": "Laptop",
      "description": "Pro developer notebook",
      "price": 1299.99,
      "quantity": 25
    }
  ]
  ```

### `POST /api/products`
- **Auth Required:** Yes (JWT Bearer)
- **Payload Schema:**
  ```json
  {
    "name": "Mechanical Keyboard",
    "description": "RGB backlight switch",
    "price": 89.99,
    "quantity": 100
  }
  ```
- **Response (201 Created):**
  ```json
  {
    "id": 2,
    "name": "Mechanical Keyboard",
    "description": "RGB backlight switch",
    "price": 89.99,
    "quantity": 100
  }
  ```

---

## 3. Order Lifecycle REST API

Endpoints mapped to `order-service` via `/api/orders`.

### `POST /api/orders`
- **Auth Required:** Yes (JWT Bearer)
- **Payload Schema:**
  ```json
  {
    "items": [
      {
        "productId": 1,
        "quantity": 2
      },
      {
        "productId": 2,
        "quantity": 1
      }
    ]
  }
  ```
- **Response (201 Created):**
  ```json
  {
    "id": 10,
    "username": "john_doe",
    "items": [
      {
        "id": 12,
        "productId": 1,
        "quantity": 2,
        "price": 1299.99
      },
      {
        "id": 13,
        "productId": 2,
        "quantity": 1,
        "price": 89.99
      }
    ],
    "totalAmount": 2689.97,
    "status": "PENDING",
    "orderDate": "2026-05-27T15:10:00"
  }
  ```

### `PUT /api/orders/{id}/cancel`
- **Auth Required:** Yes (JWT Bearer)
- **Response (200 OK):**
  ```json
  {
    "id": 10,
    "username": "john_doe",
    "status": "CANCELLED"
  }
  ```
