# Architectural Design Record (ADR)

This document details the architectural design decisions for the Dockerized Microservices Deployment Pipeline.

## System Topology
```
                        ┌──────────────────────────────────────┐
                        │           GitHub Actions CI/CD        │
                        │  Build → Scan → Push → Deploy         │
                        └────────────────┬─────────────────────┘
                                         │
                        ┌────────────────▼─────────────────────┐
                        │         Container Registry            │
                        │         (GitHub GHCR / DockerHub)     │
                        └────────────────┬─────────────────────┘
                                         │
              ┌──────────────────────────▼──────────────────────────┐
              │                  Kubernetes Cluster                   │
              │                                                       │
              │   ┌─────────────┐      ┌───────────────────────┐    │
              │   │  Nginx      │─────▶│  API Gateway Service  │    │
              │   │  Ingress    │      └──────────┬────────────┘    │
              │   └─────────────┘                 │                  │
              │              ┌────────────────────┼────────────┐     │
              │              ▼                    ▼            ▼     │
              │   ┌──────────────┐  ┌─────────────────┐  ┌────────┐ │
              │   │ User Service │  │ Product Service  │  │ Order  │ │
              │   │ :8081        │  │ :8082            │  │ Service│ │
              │   └──────┬───────┘  └────────┬─────────┘  └───┬───┘ │
              │          │                   │                 │     │
              │          └─────────┬─────────┘                │     │
              │                   ▼                            │     │
              │        ┌──────────────────┐                    │     │
              │        │   PostgreSQL DB   │◀───────────────────┘     │
              │        │   :5432           │                          │
              │        └──────────────────┘                          │
              │                   ┌──────────────┐                   │
              │                   │  Redis Cache │                   │
              │                   │  :6379        │                   │
              │                   └──────────────┘                   │
              │        ┌──────────────────────────────────┐          │
              │        │  Prometheus + Grafana Monitoring  │          │
              │        └──────────────────────────────────┘          │
              └─────────────────────────────────────────────────────┘
```

## Microservices Breakdown

### 1. API Gateway (`nginx`)
- **Port:** `80` (HTTP) / `443` (HTTPS)
- **Role:** Handles reverse proxy routing to target services by URL context path, manages keep-alive connection headers, enforces gzip compression, and isolates backend service ports from outer networks.

### 2. User Service
- **Port:** `8081`
- **Database:** PostgreSQL (`users` table)
- **Caching:** Redis (`users` cache with 10m TTL)
- **Authentication:** Spring Security with JSON Web Token (JWT) signatures. Registers users (hashes passwords using BCrypt) and issues signed claims tokens.

### 3. Product Service
- **Port:** `8082`
- **Database:** PostgreSQL (`products` table)
- **Caching:** Redis (`products` and `products_list` caches with 5m TTL)
- **Security:** Requires validated JWT headers for mutating actions (`POST`, `PUT`, `DELETE`), but allows public read calls (`GET`).

### 4. Order Service
- **Port:** `8083`
- **Database:** PostgreSQL (`orders` and `order_items` tables)
- **Communication:** Integrates Spring WebClient to check product pricing/stocks from `product-service` and post notification triggers asynchronously to `notification-service`.

### 5. Notification Service
- **Port:** `8084`
- **Role:** Simple endpoint receiving message payloads to mock SMS/Email dispatches (logs dispatches to stdout console).

---

## Technical Rationale

1. **Shared vs Isolated Database:** The services connect to a database schema under PostgreSQL, keeping data tables structurally separated (e.g. `users`, `products`, `orders`). In enterprise instances, separate DB hosts are deployed per domain boundary to eliminate hard linkages.
2. **Caching Strategy:** Caching (Redis) is utilized in read-heavy domains (`user-service` and `product-service`). Mutative writes trigger explicit cache evictions to prevent dirty reads.
3. **Observability:** Actuator expose endpoints `/actuator/prometheus` scraping. Metrics are centralized to visualize active heaps, HTTP error counts, latency curves, and active DB connections.
