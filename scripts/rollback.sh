#!/bin/bash
set -e

echo "=== Rolling Back Microservices to Previous Stable Versions ==="

SERVICES=("user-service" "product-service" "order-service" "notification-service" "nginx")

for service in "${SERVICES[@]}"; do
  echo "--> Undoing deployment for ${service}..."
  kubectl rollout undo deployment/${service} -n microservices
  kubectl rollout status deployment/${service} -n microservices --timeout=2m
done

echo "=== Rollback Completed ==="
