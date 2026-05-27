#!/bin/bash
set -e

echo "=== Deploying Microservices Stack to Kubernetes ==="

# 1. Apply Namespace
echo "--> Creating Namespace..."
kubectl apply -f ../infrastructure/kubernetes/namespaces/

# 2. Apply ConfigMaps and Secrets
echo "--> Applying Configs and Secrets..."
kubectl apply -f ../infrastructure/kubernetes/configmaps/
kubectl apply -f ../infrastructure/kubernetes/secrets/

# 3. Apply Deployments and Services
echo "--> Applying Deployments and Services..."
kubectl apply -f ../infrastructure/kubernetes/deployments/
kubectl apply -f ../infrastructure/kubernetes/services/

# 4. Apply Ingress and HPAs
echo "--> Applying Ingress Rules and Pod Autoscalers..."
kubectl apply -f ../infrastructure/kubernetes/ingress/
kubectl apply -f ../infrastructure/kubernetes/hpa/

# 5. Check Rollout Statuses
echo "--> Verifying rollout status..."
kubectl rollout status deployment/user-service -n microservices --timeout=2m
kubectl rollout status deployment/product-service -n microservices --timeout=2m
kubectl rollout status deployment/order-service -n microservices --timeout=2m

echo "=== Kubernetes Deployment Finished Successfully ==="
