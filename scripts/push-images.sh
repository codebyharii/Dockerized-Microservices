#!/bin/bash
set -e

REGISTRY=${REGISTRY:-ghcr.io}
ORG=${ORG:-com.pipeline}
TAG=${IMAGE_TAG:-latest}

echo "=== Tagging and Pushing Microservice Images to ${REGISTRY} ==="

SERVICES=("user-service" "product-service" "order-service" "notification-service" "api-gateway")

for service in "${SERVICES[@]}"; do
  echo "--> Processing service: ${service}..."
  docker tag com.pipeline/${service}:latest ${REGISTRY}/${ORG}/${service}:${TAG}
  docker push ${REGISTRY}/${ORG}/${service}:${TAG}
done

echo "=== All Docker Images Pushed Successfully ==="
