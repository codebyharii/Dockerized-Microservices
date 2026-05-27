# Deployment Operations Guide

This guide walks through deploying the Dockerized microservices stack to local and Kubernetes environments.

---

## 1. Local Compose Deployments

### Build and Launch
Build the code and spin up the databases, caching, and services in the background:
```bash
docker compose up -d --build
```

### Inspect Container States
Verify all containers are up and running:
```bash
docker compose ps
```

### Review Logs
Review runtime log output for any service:
```bash
docker compose logs -f user-service
```

---

## 2. Kubernetes Deployments

### Apply Manifests
Deploy the core infrastructure namespace, secrets, database dependencies, configmaps, deployments, services, ingress policies, and HPA:
```bash
./scripts/deploy-k8s.sh
```

Or run manually:
```bash
kubectl apply -f infrastructure/kubernetes/namespaces/
kubectl apply -f infrastructure/kubernetes/configmaps/
kubectl apply -f infrastructure/kubernetes/secrets/
kubectl apply -f infrastructure/kubernetes/deployments/
kubectl apply -f infrastructure/kubernetes/services/
kubectl apply -f infrastructure/kubernetes/ingress/
kubectl apply -f infrastructure/kubernetes/hpa/
```

### Verify Running Status
```bash
kubectl get pods -n microservices
kubectl get svc -n microservices
```

---

## 3. Rolling Updates & Rollback

### Trigger a Rolling Update
To push code changes to a service:
1. Rebuild and push the Docker image with a new version tag (e.g. `v1.0.1`).
2. Update the deployment image tag:
   ```bash
   kubectl set image deployment/user-service user-service=ghcr.io/com.pipeline/user-service:v1.0.1 -n microservices
   ```
3. Watch the rollout:
   ```bash
   kubectl rollout status deployment/user-service -n microservices
   ```

### Rolling Back Changes
If the deployment introduces issues:
```bash
./scripts/rollback.sh
```
This triggers an automatic rollout reversal of Kubernetes deployments.
