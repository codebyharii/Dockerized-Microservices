# 🚀 Dockerized Microservices Deployment Pipeline

![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.x-green?style=flat-square&logo=springboot)
![Docker](https://img.shields.io/badge/Docker-24.x-blue?style=flat-square&logo=docker)
![Kubernetes](https://img.shields.io/badge/Kubernetes-1.29-blue?style=flat-square&logo=kubernetes)
![GitHub Actions](https://img.shields.io/badge/CI%2FCD-GitHub%20Actions-black?style=flat-square&logo=githubactions)
![Redis](https://img.shields.io/badge/Cache-Redis-red?style=flat-square&logo=redis)
![Nginx](https://img.shields.io/badge/Gateway-Nginx-green?style=flat-square&logo=nginx)
![Status](https://img.shields.io/badge/Status-In%20Progress-yellow?style=flat-square)

> A production-grade, containerized microservices architecture built with Spring Boot, orchestrated via Kubernetes, and automated end-to-end through GitHub Actions CI/CD pipelines.

---

## 📌 Table of Contents

- [Overview](#-overview)
- [Architecture Diagram](#-architecture-diagram)
- [Key Highlights](#-key-highlights)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Microservices Breakdown](#-microservices-breakdown)
- [Docker & Multi-Stage Build](#-docker--multi-stage-build)
- [Docker Compose Setup](#-docker-compose-setup)
- [Kubernetes Deployment](#-kubernetes-deployment)
- [CI/CD Pipeline](#-cicd-pipeline)
- [Environment Variables](#-environment-variables)
- [Health Checks & Monitoring](#-health-checks--monitoring)
- [Getting Started](#-getting-started)
- [API Endpoints](#-api-endpoints)
- [Contributing](#-contributing)
- [License](#-license)

---

## 📖 Overview

This project demonstrates a fully containerized microservices deployment pipeline designed for real-world production use cases. Each service is independently deployable, scalable, and monitored — connected via an Nginx API gateway and backed by PostgreSQL and Redis.

The pipeline includes:
- **Containerization** with Docker (multi-stage builds for 40% smaller images)
- **Local orchestration** with Docker Compose (5+ services, setup in under 5 minutes)
- **Production orchestration** with Kubernetes (Deployments, Services, ConfigMaps, Secrets)
- **Full CI/CD** via GitHub Actions (build → scan → push → deploy)
- **Observability** with Prometheus + Grafana log aggregation

---

## 🏗️ Architecture Diagram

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

---

## ✨ Key Highlights

| Feature | Detail |
|---|---|
| 🐳 Multi-Stage Docker Build | Reduced image size by **40%** using builder + runtime separation |
| ⚡ Docker Compose | Spun up 5+ services in **~5 minutes** vs. 2-hour manual setup |
| 🔄 GitHub Actions CI/CD | Automated build → security scan → registry push on every commit |
| 🔒 Security Scanning | Trivy + Docker Scout integrated into the pipeline |
| 🩺 Health Checks | `/actuator/health` with liveness and readiness probes |
| 📊 Monitoring | Prometheus metrics + Grafana dashboards + centralized log aggregation |
| ☸️ Kubernetes Ready | Deployments, Services, HPA, ConfigMaps, Secrets, Ingress |
| 🔁 Resource Limits | CPU/Memory limits and requests defined per pod |

---

## 🛠️ Tech Stack

**Backend**
- Java 17
- Spring Boot 3.2.x
- Spring Data JPA
- Spring Security (JWT)
- Spring Actuator
- Hibernate

**Infrastructure**
- Docker 24.x + Docker Compose v2
- Kubernetes 1.29 (kubectl, Helm)
- Nginx (Reverse Proxy / API Gateway)
- GitHub Container Registry (GHCR)

**Database & Cache**
- PostgreSQL 15
- Redis 7.x

**CI/CD & DevOps**
- GitHub Actions
- Trivy (container security scanning)
- Docker Scout

**Monitoring**
- Prometheus
- Grafana
- Spring Boot Actuator

---

## 📁 Project Structure

Refer to the repository structure details in the guides.

---

## 🔬 Microservices Breakdown

| Service | Port | Responsibility | DB | Cache |
|---|---|---|---|---|
| `user-service` | 8081 | Auth, JWT, User CRUD | PostgreSQL | Redis |
| `product-service` | 8082 | Product catalog, search | PostgreSQL | Redis |
| `order-service` | 8083 | Order lifecycle management | PostgreSQL | — |
| `notification-service` | 8084 | Email/push notification events | — | — |
| `api-gateway (nginx)` | 80/443 | Routing, load balancing, SSL | — | — |

---

## 🐳 Docker & Multi-Stage Build

Each Spring Boot service uses a **multi-stage Dockerfile** to minimize the final image size by **~40%**.

```dockerfile
# ─── Stage 1: Builder ───────────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn clean package -DskipTests -q

# ─── Stage 2: Runtime ───────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine AS runtime
WORKDIR /app

# Non-root user for security best practices
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8081

HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
  CMD wget --quiet --tries=1 --spider http://localhost:8081/actuator/health || exit 1

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
```

---

## 🧩 Docker Compose Setup

Docker Compose brings up the **entire stack in under 5 minutes**:

```
Services Included:
  ✅ user-service       (Spring Boot)
  ✅ product-service    (Spring Boot)
  ✅ order-service      (Spring Boot)
  ✅ notification-service (Spring Boot)
  ✅ postgres           (PostgreSQL 15)
  ✅ redis              (Redis 7 Alpine)
  ✅ nginx              (API Gateway)
  ✅ prometheus         (Metrics)
  ✅ grafana            (Dashboards)
```

---

## ☸️ Kubernetes Deployment

Production-grade manifests include Deployments, Services, ConfigMaps, Secrets, HPAs, and Ingress routing rules.

---

## 🚀 Getting Started

### Prerequisites

- Docker `24.x+` and Docker Compose `v2+`
- Java `17+` and Maven `3.9+`
- `kubectl` configured (for K8s deployment)
- Git

Refer to [local-setup.md](docs/local-setup.md) and [deployment-guide.md](docs/deployment-guide.md) for full commands.
