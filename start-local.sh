#!/bin/bash

# Local development startup script
echo "🚀 Starting Email Security System locally..."

# Check prerequisites
echo "🔧 Checking prerequisites..."

if ! command -v java &> /dev/null; then
    echo "❌ Java not found. Please install Java 21+"
    exit 1
fi

if ! command -v docker &> /dev/null; then
    echo "❌ Docker not found. Please install Docker"
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo "❌ Docker Compose not found. Please install Docker Compose"
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | grep -oP 'version "?(1\.)?(\d+)')
if [ "$JAVA_VERSION" -lt 21 ]; then
    echo "❌ Java 21+ required. Found Java $JAVA_VERSION"
    exit 1
fi

echo "✅ Prerequisites satisfied"

# Build applications
echo -e "\n🔨 Building applications..."
./gradlew clean build

if [ $? -ne 0 ]; then
    echo "❌ Build failed"
    exit 1
fi

echo "✅ Build completed"

# Start infrastructure
echo -e "\n🐳 Starting infrastructure services..."
docker-compose up -d postgres mongodb redis zookeeper kafka prometheus grafana

# Wait for infrastructure to be ready
echo "⏳ Waiting for infrastructure to be ready..."
sleep 30

# Check infrastructure health
echo "🔍 Checking infrastructure health..."
docker-compose ps

# Start application services
echo -e "\n🚀 Starting application services..."
docker-compose up -d email-ingestion-service threat-analysis-service incident-management-service

# Wait for applications to start
echo "⏳ Waiting for applications to start..."
sleep 20

# Health check
echo -e "\n🏥 Performing health checks..."
services=("8080:Email Ingestion" "8081:Threat Analysis" "8082:Incident Management")

for service in "${services[@]}"; do
    port="${service%%:*}"
    name="${service##*:}"
    
    echo -n "Checking $name... "
    if curl -s http://localhost:$port/health > /dev/null; then
        echo "✅ Healthy"
    else
        echo "❌ Not responding"
    fi
done

echo -e "\n🎉 Email Security System is running!"
echo -e "\n📋 Service URLs:"
echo "   Email Ingestion Service: http://localhost:8080"
echo "   Threat Analysis Service: http://localhost:8081"
echo "   Incident Management Service: http://localhost:8082"
echo "   Prometheus: http://localhost:9090"
echo "   Grafana: http://localhost:3000 (admin/admin)"

echo -e "\n🧪 Run tests:"
echo "   ./test-scripts/run-all-tests.sh"

echo -e "\n🛑 Stop services:"
echo "   docker-compose down"
echo "   docker-compose down -v  # (removes data volumes)"