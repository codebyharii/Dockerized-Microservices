#!/bin/bash
set -e

echo "=== Starting Build for All Microservice Docker Images ==="

SERVICES=("user-service" "product-service" "order-service" "notification-service" "api-gateway")

for service in "${SERVICES[@]}"; do
  echo "--> Building image for service: ${service}..."
  if [ "$service" = "api-gateway" ]; then
    docker build -t com.pipeline/api-gateway:latest -f ../services/api-gateway/Dockerfile ../services/api-gateway
  else
    docker build -t com.pipeline/${service}:latest -f ../services/${service}/Dockerfile ../services/${service}
  fi
  echo "--> Service ${service} built successfully."
done

echo "=== All Docker Images Built Successfully ==="
