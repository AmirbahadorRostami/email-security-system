# Email Security System - Production Deployment Guide

## Overview
This guide provides instructions for deploying the email security microservices system to production.

## Architecture
- **Email Ingestion Service** (Port 8080): Handles incoming emails, validation, and publishing scan requests
- **Threat Analysis Service** (Port 8081): Analyzes emails for threats using ML and rule-based detection
- **Incident Management Service** (Port 8082): Manages security incidents and response workflows

## Prerequisites
- Docker and Docker Compose
- PostgreSQL 15+
- MongoDB 7.0+
- Redis 7+
- Apache Kafka
- Minimum 8GB RAM, 4 CPU cores

## Production Configuration

### Environment Variables
Set these environment variables before deployment:

```bash
# Database Configuration
export DB_USERNAME=your_db_user
export DB_PASSWORD=your_secure_password
export MONGODB_URI=mongodb://admin:password@mongodb:27017/threat_analysis?authSource=admin
export REDIS_URI=redis://redis:6379

# Kafka Configuration
export KAFKA_SERVERS=your-kafka-cluster:9092

# Security
export JWT_SECRET=your-very-secure-jwt-secret-256-bits

# Application Limits
export MAX_EMAIL_SIZE=25MB
export RATE_LIMIT_PER_MINUTE=100
```

### SSL/TLS Configuration
1. Generate SSL certificates for each service
2. Update application.yml with SSL configuration:
```yaml
micronaut:
  ssl:
    enabled: true
    keyStore:
      path: classpath:keystore.p12
      password: ${SSL_KEYSTORE_PASSWORD}
      type: PKCS12
```

## Deployment Steps

### 1. Build Applications
```bash
# Build all services
./gradlew clean build

# Alternatively, build individual services
cd email-ingestion-service && ./gradlew clean build
cd threat-analysis-service && ./gradlew clean build
cd incident-managment-service && ./gradlew clean build
```

### 2. Deploy with Docker Compose
```bash
# Start infrastructure services first
docker-compose up -d postgres mongodb redis zookeeper kafka

# Wait for services to be healthy, then start applications
docker-compose up -d email-ingestion-service threat-analysis-service incident-management-service

# Start monitoring
docker-compose up -d prometheus grafana
```

### 3. Verify Deployment
```bash
# Check service health
curl http://localhost:8080/health
curl http://localhost:8081/health
curl http://localhost:8082/health

# Check metrics
curl http://localhost:8080/metrics
curl http://localhost:9090 # Prometheus
curl http://localhost:3000 # Grafana (admin/admin)
```

## Security Features

### Authentication & Authorization
- JWT-based authentication
- Role-based access control
- Rate limiting per client IP
- Input validation and sanitization

### Data Protection
- PostgreSQL with encrypted connections
- MongoDB with authentication
- Redis with secure configuration
- Kafka with SASL/SSL (recommended for production)

### Monitoring & Alerting
- Health checks for all services
- Circuit breakers for resilience
- Prometheus metrics collection
- Grafana dashboards
- Custom alert rules

## Threat Detection Capabilities

### Email Analysis
- **Phishing Detection**: Keyword analysis, URL inspection, sender reputation
- **Malware Detection**: Attachment scanning, suspicious link detection
- **Spam Detection**: Content analysis, sender patterns, reputation scoring

### Advanced Features
- Real-time threat scoring
- Incident auto-assignment
- Escalation workflows
- Threat intelligence integration

## Scaling Considerations

### Horizontal Scaling
```yaml
# Scale individual services
docker-compose up -d --scale email-ingestion-service=3
docker-compose up -d --scale threat-analysis-service=2
docker-compose up -d --scale incident-management-service=2
```

### Database Optimization
- PostgreSQL connection pooling
- MongoDB replica sets
- Redis clustering
- Kafka partitioning strategy

## Backup & Recovery

### Database Backups
```bash
# PostgreSQL backup
pg_dump -h localhost -U postgres email_ingestion > backup.sql

# MongoDB backup
mongodump --host localhost:27017 --db threat_analysis --out backup/
```

### Configuration Backups
- Application configurations
- SSL certificates
- Environment variables
- Docker configurations

## Troubleshooting

### Common Issues
1. **Service Not Starting**: Check logs with `docker-compose logs <service-name>`
2. **Database Connection**: Verify connection strings and credentials
3. **Kafka Issues**: Ensure topics are created and accessible
4. **Memory Issues**: Monitor JVM heap usage and adjust limits

### Log Locations
- Application logs: `/app/logs/` in containers
- Docker logs: `docker logs <container-name>`
- System logs: `/var/log/` on host

## Performance Tuning

### JVM Options
```bash
-XX:+UseG1GC
-XX:MaxRAMPercentage=75
-XX:+HeapDumpOnOutOfMemoryError
-XX:HeapDumpPath=/app/logs/
```

### Database Tuning
- PostgreSQL: Adjust `shared_buffers`, `work_mem`
- MongoDB: Configure `wiredTigerCacheSizeGB`
- Redis: Set `maxmemory` and eviction policy

## Maintenance

### Regular Tasks
- Monitor disk space and logs
- Update security certificates
- Review and rotate secrets
- Update threat detection rules
- Backup critical data

### Updates
- Use blue-green deployment for zero downtime
- Test updates in staging environment first
- Monitor metrics during deployment

## Support & Monitoring

### Key Metrics to Monitor
- Email processing rate
- Threat detection accuracy
- Response times
- Error rates
- Resource utilization

### Alerting Rules
- High error rates (>5%)
- Slow response times (>2s)
- High memory usage (>85%)
- Database connection failures
- Kafka lag

For additional support, check the logs and monitoring dashboards first, then refer to the individual service documentation.