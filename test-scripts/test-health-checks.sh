#!/bin/bash

# Test all service health checks
echo "Testing service health checks..."

services=(
  "8080:Email Ingestion Service"
  "8081:Threat Analysis Service" 
  "8082:Incident Management Service"
)

for service in "${services[@]}"; do
  port="${service%%:*}"
  name="${service##*:}"
  
  echo -e "\n🔍 Checking $name (port $port)..."
  
  RESPONSE=$(curl -s -w "HTTP_CODE:%{http_code}" http://localhost:$port/health)
  HTTP_CODE=$(echo $RESPONSE | grep -o "HTTP_CODE:[0-9]*" | cut -d: -f2)
  BODY=$(echo $RESPONSE | sed 's/HTTP_CODE:[0-9]*$//')
  
  if [ "$HTTP_CODE" = "200" ]; then
    echo "✅ $name is healthy"
    echo $BODY | jq '.' 2>/dev/null || echo $BODY
  else
    echo "❌ $name is unhealthy (HTTP $HTTP_CODE)"
    echo $BODY
  fi
done

echo -e "\n📊 Checking metrics endpoints..."
curl -s http://localhost:8080/prometheus | head -10
echo -e "\n..."
echo -e "\n🏥 Health check tests completed"