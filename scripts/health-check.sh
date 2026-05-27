#!/bin/bash

echo "=== Querying Health of Microservices ==="

endpoints=(
  "http://localhost:8081/actuator/health|User-Service"
  "http://localhost:8082/actuator/health|Product-Service"
  "http://localhost:8083/actuator/health|Order-Service"
  "http://localhost:8084/actuator/health|Notification-Service"
)

failure=0

for item in "${endpoints[@]}"; do
  url="${item%%|*}"
  name="${item##*|}"

  echo -n "Checking ${name} (${url})... "
  
  response=$(curl -s -o /dev/null -w "%{http_code}" "$url" || echo "000")
  
  if [ "$response" -eq 200 ]; then
    echo "HEALTHY"
  else
    echo "UNHEALTHY (HTTP $response)"
    failure=1
  fi
done

if [ "$failure" -eq 0 ]; then
  echo "=== All services are Healthy! ==="
  exit 0
else
  echo "=== One or more services are Unhealthy! ==="
  exit 1
fi
