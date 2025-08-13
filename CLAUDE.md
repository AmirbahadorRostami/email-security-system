# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Architecture Overview

This is a microservices-based email security scanning system with three main services:

- **Email Ingestion Service** (`email-ingestion-service/`): REST API that receives emails, stores them in PostgreSQL, and publishes Kafka events for downstream processing
- **Threat Analysis Service** (`threat-analysis-service/`): Consumes scan requests via Kafka, performs multi-threaded threat analysis (phishing, malware, spam), stores results in MongoDB
- **Incident Management Service** (`incident-managment-service/`): Manages security incidents related to threat detection

### Communication Flow
1. Emails arrive via REST API at Email Ingestion Service
2. Service publishes to Kafka topics: `email-received` and `email-scan-request`
3. Threat Analysis Service consumes scan requests and publishes analysis results
4. Incident Management Service handles security incident workflows

### Technology Stack
- **Framework**: Micronaut 4.9.2 with Java 21
- **Build Tool**: Gradle with Shadow plugin
- **Message Broker**: Apache Kafka with Kafka Streams
- **Databases**: PostgreSQL (email-ingestion), MongoDB (threat-analysis)
- **Security**: JWT authentication, Redis for caching/rate limiting

## Common Development Commands

### Building and Running
```bash
# Build a specific service
cd [service-name]
./gradlew build

# Run a service locally
./gradlew run

# Build Docker image
./gradlew dockerBuild

# Build native image with GraalVM
./gradlew nativeCompile
```

### Testing
```bash
# Run all tests
./gradlew test

# Run tests with continuous build
./gradlew test --continuous

# Run specific test class
./gradlew test --tests "EmailControllerTest"
```

### Gradle Tasks
```bash
# List available tasks
./gradlew tasks

# Clean build artifacts
./gradlew clean

# Generate fat JAR
./gradlew shadowJar
```

## Service-Specific Notes

### Email Ingestion Service
- **Package**: `com.security.emailingestionservice`
- **Main Class**: `Application.java`
- **Key Components**:
  - `EmailController`: REST endpoints for email operations
  - `EmailService`: Business logic and caching
  - `EmailEventProducer`: Kafka message publishing
  - `Email` entity with `EmailStatus` enum (PENDING, SCANNING, CLEAN, THREAT_DETECTED, QUARANTINED)

### Threat Analysis Service  
- **Package**: `com.example.threatanalysisservice`
- **Main Class**: `Application.java`
- **Key Components**:
  - `EmailScanConsumer`: Kafka consumer with group "threat-analysis-group"
  - `ThreatAnalyzer`: Parallel threat detection using CompletableFuture
  - Uses MongoDB for storing analysis results

### Incident Management Service
- **Package**: `com.security.incidentmanagmentservice`
- **Main Class**: `Application.java`
- **Key Components**:
  - `Incident` entity for tracking security incidents
  - Links to emails via `emailId` field

## Development Patterns

### Kafka Integration
- Producers use `@KafkaClient` interface with `@Topic` annotations
- Consumers use `@KafkaListener` with specific group IDs
- Event records follow naming pattern: `*Event.java`

### Data Access
- JPA repositories extending `CrudRepository`
- MongoDB Data repositories for document storage
- UUID primary keys across all entities

### Testing Infrastructure
- Micronaut Test Resources for automatic test containers
- Shared test server configuration enabled
- Application-specific test properties in `src/test/resources/`