# Email Security System - Local Testing Guide

## Quick Start

### Option 1: Full Docker Setup (Recommended)
```bash
# Start all services with Docker Compose
docker-compose up -d

# Check service health
curl http://localhost:8080/health  # Email Ingestion Service
curl http://localhost:8081/health  # Threat Analysis Service  
curl http://localhost:8082/health  # Incident Management Service
```

### Option 2: Local Development Setup
```bash
# 1. Start infrastructure services only
docker-compose up -d postgres mongodb redis zookeeper kafka prometheus grafana

# 2. Build and run services individually
./gradlew clean build
cd email-ingestion-service && ./gradlew run &
cd ../threat-analysis-service && ./gradlew run &
cd ../incident-managment-service && ./gradlew run &
```

## Prerequisites

### Required Software
- **Java 21** (OpenJDK or Oracle JDK)
- **Docker & Docker Compose**
- **curl** (for testing)
- **jq** (optional, for JSON formatting)

### System Requirements
- **RAM**: 8GB minimum, 16GB recommended
- **CPU**: 4 cores minimum
- **Disk**: 10GB free space
- **Ports**: 5432, 6379, 8080-8082, 9090, 9092, 27017

## Step-by-Step Setup

### 1. Verify Prerequisites
```bash
# Check Java version
java -version  # Should be 21+

# Check Docker
docker --version
docker-compose --version

# Check available ports
netstat -tuln | grep -E ':(5432|6379|8080|8081|8082|9090|9092|27017)'
```

### 2. Start Infrastructure
```bash
# Start databases and message broker
docker-compose up -d postgres mongodb redis zookeeper kafka

# Wait for services to be ready (30-60 seconds)
docker-compose logs -f postgres mongodb redis kafka

# Verify infrastructure health
docker-compose ps
```

### 3. Build Applications
```bash
# Build all services
./gradlew clean build

# Or build individually
cd email-ingestion-service && ./gradlew clean build && cd ..
cd threat-analysis-service && ./gradlew clean build && cd ..
cd incident-managment-service && ./gradlew clean build && cd ..
```

### 4. Start Microservices

#### Option A: Docker (Production-like)
```bash
# Start all application services
docker-compose up -d email-ingestion-service threat-analysis-service incident-management-service

# View logs
docker-compose logs -f email-ingestion-service
```

#### Option B: Local JVM (Development)
```bash
# Terminal 1: Email Ingestion Service
cd email-ingestion-service
./gradlew run

# Terminal 2: Threat Analysis Service  
cd threat-analysis-service
./gradlew run

# Terminal 3: Incident Management Service
cd incident-managment-service
./gradlew run
```

### 5. Verify Services
```bash
# Health checks
curl -s http://localhost:8080/health | jq '.'
curl -s http://localhost:8081/health | jq '.'
curl -s http://localhost:8082/health | jq '.'

# Service info
curl -s http://localhost:8080/info | jq '.'
curl -s http://localhost:8081/info | jq '.'
curl -s http://localhost:8082/info | jq '.'
```

## Testing the Email Security Pipeline

### 1. Test Email Ingestion
```bash
# Submit a clean email
curl -X POST http://localhost:8080/api/emails \
  -H "Content-Type: application/json" \
  -d '{
    "sender": "user@company.com",
    "recipient": "admin@company.com", 
    "subject": "Monthly Report",
    "body": "Please find the attached monthly report for review.",
    "attachments": ["report.pdf"]
  }' | jq '.'
```

### 2. Test Threat Detection
```bash
# Submit a suspicious email
curl -X POST http://localhost:8080/api/emails \
  -H "Content-Type: application/json" \
  -d '{
    "sender": "urgent@suspicious.com",
    "recipient": "victim@company.com",
    "subject": "URGENT: Verify your account immediately!",
    "body": "Click here to verify your bank account or it will be suspended: http://phishing-site.com/verify",
    "attachments": []
  }' | jq '.'
```

### 3. Test Incident Management
```bash
# Create an incident
curl -X POST http://localhost:8082/api/incidents \
  -H "Content-Type: application/json" \
  -d '{
    "emailId": "123e4567-e89b-12d3-a456-426614174000",
    "threatType": "phishing",
    "severity": "HIGH"
  }' | jq '.'

# Get incidents by status
curl -s http://localhost:8082/api/incidents/status/OPEN | jq '.'

# Get incidents by severity
curl -s http://localhost:8082/api/incidents/severity/HIGH | jq '.'
```

## Advanced Testing Scenarios

### Load Testing
```bash
# Install Apache Bench (if not available)
# macOS: brew install httpie
# Ubuntu: sudo apt-get install apache2-utils

# Load test email ingestion
ab -n 100 -c 10 -T application/json -p test-email.json http://localhost:8080/api/emails
```

### Security Testing
```bash
# Test rate limiting
for i in {1..150}; do
  curl -s -o /dev/null -w "%{http_code}\n" http://localhost:8080/api/emails
done

# Test input validation
curl -X POST http://localhost:8080/api/emails \
  -H "Content-Type: application/json" \
  -d '{
    "sender": "invalid-email",
    "recipient": "",
    "subject": "Test",
    "body": "<script>alert(\"XSS\")</script>",
    "attachments": ["malware.exe"]
  }'
```

### Monitoring & Metrics
```bash
# Check Prometheus metrics
curl -s http://localhost:8080/prometheus | grep emails_processed

# Open monitoring dashboards
open http://localhost:9090  # Prometheus
open http://localhost:3000  # Grafana (admin/admin)
```

## Troubleshooting

### Common Issues

#### Services Won't Start
```bash
# Check logs for specific service
docker-compose logs email-ingestion-service

# Check resource usage
docker stats

# Restart a specific service
docker-compose restart email-ingestion-service
```

#### Database Connection Issues
```bash
# Test PostgreSQL connection
docker exec -it postgres psql -U postgres -d email_ingestion -c "\dt"

# Test MongoDB connection
docker exec -it mongodb mongosh -u admin -p password --authenticationDatabase admin
```

#### Kafka Issues
```bash
# Check Kafka topics
docker exec -it kafka kafka-topics --bootstrap-server localhost:9092 --list

# Check Kafka logs
docker-compose logs kafka
```

#### Port Conflicts
```bash
# Find processes using ports
lsof -i :8080
lsof -i :5432

# Kill processes if needed
sudo kill -9 <PID>
```

### Reset Everything
```bash
# Stop and remove all containers
docker-compose down -v

# Remove Docker images (optional)
docker-compose down --rmi all -v

# Clean build artifacts
./gradlew clean

# Restart fresh
docker-compose up -d
```

## Test Data & Scripts

### Sample Email Payloads

#### Clean Email
```json
{
  "sender": "colleague@company.com",
  "recipient": "me@company.com",
  "subject": "Project Update", 
  "body": "Here's the latest project status update.",
  "attachments": ["status.pdf"]
}
```

#### Phishing Email
```json
{
  "sender": "security@fake-bank.com",
  "recipient": "customer@company.com",
  "subject": "URGENT: Account Verification Required",
  "body": "Your account will be suspended. Click here immediately: http://evil.com/verify",
  "attachments": []
}
```

#### Spam Email
```json
{
  "sender": "deals@spam.com",
  "recipient": "victim@company.com", 
  "subject": "FREE MONEY!!! Limited Time Offer!!!",
  "body": "CONGRATULATIONS! You've won $1,000,000! Click here now!",
  "attachments": []
}
```

## Performance Expectations

### Expected Response Times
- **Email Ingestion**: < 200ms
- **Threat Analysis**: < 500ms  
- **Incident Creation**: < 100ms
- **Health Checks**: < 50ms

### Resource Usage
- **Email Ingestion Service**: ~512MB RAM
- **Threat Analysis Service**: ~768MB RAM
- **Incident Management Service**: ~512MB RAM
- **PostgreSQL**: ~256MB RAM
- **MongoDB**: ~512MB RAM
- **Redis**: ~64MB RAM
- **Kafka**: ~1GB RAM

## Next Steps

After successful local testing:
1. **Integration Testing**: Test the complete email-to-incident pipeline
2. **Performance Testing**: Load test with realistic email volumes
3. **Security Testing**: Penetration testing and vulnerability assessment
4. **Monitoring Setup**: Configure alerts and dashboards
5. **Production Deployment**: Deploy to staging/production environments

For additional help:
- Check service logs: `docker-compose logs <service-name>`
- Monitor metrics: `http://localhost:9090` (Prometheus)
- View dashboards: `http://localhost:3000` (Grafana)