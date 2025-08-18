#!/bin/bash

# Run all tests for email security system
echo "🚀 Starting comprehensive email security system tests..."

# Check if services are running
echo -e "\n🔧 Checking prerequisites..."

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
  echo "❌ Docker is not running. Please start Docker first."
  exit 1
fi

# Check if services are accessible
if ! curl -s http://localhost:8080/health > /dev/null; then
  echo "❌ Email Ingestion Service not accessible. Please start services first."
  echo "Run: docker-compose up -d"
  exit 1
fi

echo "✅ Prerequisites check passed"

# Make scripts executable
chmod +x test-scripts/*.sh

# Run health checks first
echo -e "\n" && ./test-scripts/test-health-checks.sh

# Test clean email
echo -e "\n" && ./test-scripts/test-clean-email.sh

# Wait a bit for processing
sleep 2

# Test threat detection
echo -e "\n" && ./test-scripts/test-phishing-email.sh
sleep 2
echo -e "\n" && ./test-scripts/test-spam-email.sh  
sleep 2
echo -e "\n" && ./test-scripts/test-malware-email.sh

# Test incident management
sleep 3
echo -e "\n" && ./test-scripts/test-incident-management.sh

# Test validation errors
echo -e "\n🔒 Testing input validation..."
VALIDATION_RESPONSE=$(curl -s -X POST http://localhost:8080/api/emails \
  -H "Content-Type: application/json" \
  -d '{
    "sender": "invalid-email",
    "recipient": "",
    "subject": "Test",
    "body": "<script>alert(\"XSS\")</script>",
    "attachments": ["malware.exe"]
  }')

echo "Validation test response:"
echo $VALIDATION_RESPONSE | jq '.' 2>/dev/null || echo $VALIDATION_RESPONSE

# Performance test (basic)
echo -e "\n⚡ Running basic performance test..."
start_time=$(date +%s)
for i in {1..10}; do
  curl -s http://localhost:8080/health > /dev/null
done
end_time=$(date +%s)
duration=$((end_time - start_time))
echo "✅ 10 health check requests completed in ${duration} seconds"

echo -e "\n🎉 All tests completed!"
echo -e "\n📊 Check monitoring dashboards:"
echo "   Prometheus: http://localhost:9090"
echo "   Grafana: http://localhost:3000 (admin/admin)"
echo -e "\n📈 Check metrics:"
echo "   curl http://localhost:8080/prometheus | grep emails"