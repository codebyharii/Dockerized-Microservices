# Local Workspace Setup Guide

Follow these instructions to get your local environment ready for microservice development.

---

## 🛠️ Prerequisites

Make sure the following tools are installed locally:
- **Java JDK 17** (Temurin is recommended)
- **Apache Maven 3.9+**
- **Docker 24.x+** and **Docker Compose v2+**
- **kubectl** CLI
- **curl** (for manual health checks)

---

## 💻 Step-by-Step Installation

### 1. Configure the Environment
Copy the sample environment variables file to create your active configurations:
```bash
cp .env.example .env
```
Edit `.env` and fill in credentials (e.g. database usernames/passwords, secrets).

### 2. Local Maven Compilation
Compile and run JUnit tests across all services to verify code integrity:
```bash
# Compile and test User-Service
cd services/user-service && mvn clean test

# Compile and test Product-Service
cd ../product-service && mvn clean test

# Compile and test Order-Service
cd ../order-service && mvn clean test

# Compile and test Notification-Service
cd ../notification-service && mvn clean test
```

### 3. Spin up local stack
Use Docker Compose to launch databases (Postgres, Redis), services, gateway (Nginx), and monitoring tools:
```bash
docker compose up -d --build
```

### 4. Verify System Health
Run the check script to ping health endpoints:
```bash
./scripts/health-check.sh
```

---

## 🧪 Local Testing Workflow

1. **Register user:** Send a `POST /api/auth/register` to get a new user account.
2. **Authenticate:** Send a `POST /api/auth/login` to obtain a JWT.
3. **Browse catalog:** Send a `GET /api/products` (public).
4. **Create product:** Send a `POST /api/products` using the JWT inside the `Authorization` header.
5. **Checkout:** Send a `POST /api/orders` to checkout products, triggering stock deductions and system notification logs.
