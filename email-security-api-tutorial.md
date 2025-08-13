# Email Threat Detection System - End-to-End Tutorial

## Project Overview
Build a microservices-based email security scanning system that processes emails, detects threats, and manages security incidents. This mimics real-world email security platforms.

### Architecture Components
- **Email Ingestion Service**: Receives and processes incoming emails
- **Threat Analysis Service**: Analyzes emails for malicious content
- **Incident Management Service**: Tracks and manages security incidents
- **Apache Kafka**: Message broker for async communication
- **PostgreSQL**: Primary database
- **Redis**: Caching and rate limiting

## Prerequisites & Setup

### Required Software
```bash
# Install Java 17 or 21
sdk install java 21.0.1-tem

# Install Micronaut CLI
sdk install micronaut

# Install Docker & Docker Compose
# Install kubectl and minikube (for local Kubernetes)
# Install Helm (for Kubernetes deployments)
```

### Project Structure
```
email-security-system/
├── email-ingestion-service/
├── threat-analysis-service/
├── incident-management-service/
├── docker-compose.yml
├── k8s/
│   ├── deployments/
│   ├── services/
│   └── configmaps/
└── helm-charts/
```

## Step 1: Create the Email Ingestion Service

### 1.1 Initialize Micronaut Project
```bash
mn create-app com.security.email-ingestion-service \
    --features=kafka,data-jpa,postgres,redis-lettuce,security-jwt,graalvm \
    --build=gradle \
    --lang=java
```

### 1.2 Domain Model
```java
// src/main/java/com/security/domain/Email.java

```

### 1.3 Repository Layer
```java
// src/main/java/com/security/repository/EmailRepository.java


### 1.4 Kafka Producer Configuration
```java
// src/main/java/com/security/kafka/EmailEventProducer.java
@KafkaClient
public interface EmailEventProducer {
    
    @Topic("email-received")
    void sendEmailReceived(@KafkaKey String emailId, EmailReceivedEvent event);
    
    @Topic("email-scan-request")
    void requestScan(@KafkaKey String emailId, ScanRequestEvent event);
}

// Event DTOs
@Serdeable
public record EmailReceivedEvent(
    String emailId,
    String sender,
    String recipient,
    String subject,
    Instant receivedAt
) {}
```

### 1.5 REST API Controller
```

### 1.6 Service Layer with Caching
```java
// src/main/java/com/security/service/EmailService.java
```

## Step 2: Create the Threat Analysis Service

### 2.2 Kafka Consumer for Threat Analysis
```java
// src/main/java/com/security/kafka/EmailScanConsumer.java

```

### 2.3 Threat Analysis Engine
```java
// src/main/java/com/security/service/ThreatAnalyzer.java

```

## Step 3: Create the Incident Management Service

### 3.1 Initialize Service

### 3.2 Incident Domain Model
```java
```

### 3.3 GraphQL API
```java
// src/main/java/com/security/graphql/IncidentResolver.java

```

## Step 4: Application Configuration

### 4.1 application.yml for Email Ingestion Service
```yaml
micronaut:
  application:
    name: email-ingestion-service
  server:
    port: 8080
    
datasources:
  default:
    url: jdbc:postgresql://${DB_HOST:localhost}:5432/email_db
    driverClassName: org.postgresql.Driver
    username: ${DB_USER:postgres}
    password: ${DB_PASSWORD:password}
    
jpa:
  default:
    properties:
      hibernate:
        hbm2ddl:
          auto: update
        show_sql: false
        
kafka:
  bootstrap:
    servers: ${KAFKA_BROKERS:localhost:9092}
  producers:
    default:
      retries: 3
      acks: all
      compression-type: snappy
      
redis:
  uri: redis://${REDIS_HOST:localhost}:6379
  
security:
  authentication: bearer
  token:
    jwt:
      signatures:
        secret:
          generator:
            secret: ${JWT_SECRET:your-256-bit-secret}
```

## Step 5: AWS Infrastructure Setup

### 5.1 AWS Services Architecture
```
┌─────────────────────────────────────────────────────────────┐
│                     Route 53 (DNS)                          │
└─────────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────────────────────────────────────┐
│                    CloudFront (CDN)                         │
└─────────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────────────────────────────────────┐
│              Application Load Balancer (ALB)                │
└─────────────────────────────────────────────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        │                     │                     │
┌───────▼──────┐    ┌─────────▼──────┐    ┌───────▼──────┐
│  ECS Fargate │    │  ECS Fargate   │    │  ECS Fargate │
│   Service 1  │    │   Service 2    │    │   Service 3  │
└──────────────┘    └────────────────┘    └──────────────┘
        │                     │                     │
        └─────────────────────┼─────────────────────┘
                              │
    ┌───────────┬─────────────┼─────────────┬───────────┐
    │           │             │             │           │
┌───▼───┐  ┌───▼────┐  ┌─────▼─────┐  ┌───▼───┐  ┌────▼────┐
│  RDS  │  │DynamoDB│  │ElastiCache│  │  S3   │  │  MSK    │
└───────┘  └────────┘  └───────────┘  └───────┘  └─────────┘
```

### 5.2 Terraform Infrastructure as Code

#### Main Terraform Configuration
```hcl
# terraform/main.tf
terraform {
  required_version = ">= 1.0"
  
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }
  
  backend "s3" {
    bucket         = "email-security-terraform-state"
    key            = "infrastructure/terraform.tfstate"
    region         = "us-east-1"
    encrypt        = true
    dynamodb_table = "terraform-state-lock"
  }
}

provider "aws" {
  region = var.aws_region
  
  default_tags {
    tags = {
      Project     = "EmailSecurity"
      Environment = var.environment
      ManagedBy   = "Terraform"
    }
  }
}
```

#### VPC and Networking
```hcl
# terraform/modules/networking/main.tf
module "vpc" {
  source = "terraform-aws-modules/vpc/aws"
  
  name = "${var.project_name}-vpc"
  cidr = "10.0.0.0/16"
  
  azs             = data.aws_availability_zones.available.names
  private_subnets = ["10.0.1.0/24", "10.0.2.0/24", "10.0.3.0/24"]
  public_subnets  = ["10.0.101.0/24", "10.0.102.0/24", "10.0.103.0/24"]
  
  enable_nat_gateway = true
  enable_vpn_gateway = true
  enable_dns_hostnames = true
  
  tags = {
    "kubernetes.io/cluster/${var.cluster_name}" = "shared"
  }
}

# Application Load Balancer
resource "aws_lb" "main" {
  name               = "${var.project_name}-alb"
  internal           = false
  load_balancer_type = "application"
  security_groups    = [aws_security_group.alb.id]
  subnets           = module.vpc.public_subnets
  
  enable_deletion_protection = var.environment == "production"
  enable_http2              = true
  
  access_logs {
    bucket  = aws_s3_bucket.alb_logs.bucket
    enabled = true
  }
}
```

#### ECS Cluster and Services
```hcl
# terraform/modules/ecs/main.tf
resource "aws_ecs_cluster" "main" {
  name = "${var.project_name}-cluster"
  
  setting {
    name  = "containerInsights"
    value = "enabled"
  }
  
  configuration {
    execute_command_configuration {
      logging = "OVERRIDE"
      
      log_configuration {
        cloud_watch_log_group_name = aws_cloudwatch_log_group.ecs_exec.name
      }
    }
  }
}

# Task Definition for Email Ingestion Service
resource "aws_ecs_task_definition" "email_ingestion" {
  family                   = "email-ingestion-service"
  network_mode            = "awsvpc"
  requires_compatibilities = ["FARGATE"]
  cpu                     = var.task_cpu
  memory                  = var.task_memory
  execution_role_arn      = aws_iam_role.ecs_execution.arn
  task_role_arn           = aws_iam_role.ecs_task.arn
  
  container_definitions = jsonencode([
    {
      name  = "email-ingestion"
      image = "${aws_ecr_repository.email_ingestion.repository_url}:${var.image_tag}"
      
      portMappings = [
        {
          containerPort = 8080
          protocol      = "tcp"
        }
      ]
      
      environment = [
        {
          name  = "SPRING_PROFILES_ACTIVE"
          value = var.environment
        },
        {
          name  = "AWS_REGION"
          value = var.aws_region
        }
      ]
      
      secrets = [
        {
          name      = "DB_PASSWORD"
          valueFrom = aws_secretsmanager_secret.db_password.arn
        },
        {
          name      = "JWT_SECRET"
          valueFrom = aws_secretsmanager_secret.jwt_secret.arn
        }
      ]
      
      logConfiguration = {
        logDriver = "awslogs"
        options = {
          "awslogs-group"         = aws_cloudwatch_log_group.email_ingestion.name
          "awslogs-region"        = var.aws_region
          "awslogs-stream-prefix" = "ecs"
        }
      }
      
      healthCheck = {
        command     = ["CMD-SHELL", "curl -f http://localhost:8080/health || exit 1"]
        interval    = 30
        timeout     = 5
        retries     = 3
        startPeriod = 60
      }
    }
  ])
}

# ECS Service with Auto Scaling
resource "aws_ecs_service" "email_ingestion" {
  name            = "email-ingestion-service"
  cluster         = aws_ecs_cluster.main.id
  task_definition = aws_ecs_task_definition.email_ingestion.arn
  desired_count   = var.min_capacity
  launch_type     = "FARGATE"
  
  network_configuration {
    subnets          = module.vpc.private_subnets
    security_groups  = [aws_security_group.ecs_service.id]
    assign_public_ip = false
  }
  
  load_balancer {
    target_group_arn = aws_lb_target_group.email_ingestion.arn
    container_name   = "email-ingestion"
    container_port   = 8080
  }
  
  service_registries {
    registry_arn = aws_service_discovery_service.email_ingestion.arn
  }
  
  deployment_circuit_breaker {
    enable   = true
    rollback = true
  }
}

# Auto Scaling
resource "aws_appautoscaling_target" "ecs_target" {
  max_capacity       = var.max_capacity
  min_capacity       = var.min_capacity
  resource_id        = "service/${aws_ecs_cluster.main.name}/${aws_ecs_service.email_ingestion.name}"
  scalable_dimension = "ecs:service:DesiredCount"
  service_namespace  = "ecs"
}

resource "aws_appautoscaling_policy" "cpu_scaling" {
  name               = "cpu-autoscaling"
  policy_type        = "TargetTrackingScaling"
  resource_id        = aws_appautoscaling_target.ecs_target.resource_id
  scalable_dimension = aws_appautoscaling_target.ecs_target.scalable_dimension
  service_namespace  = aws_appautoscaling_target.ecs_target.service_namespace
  
  target_tracking_scaling_policy_configuration {
    predefined_metric_specification {
      predefined_metric_type = "ECSServiceAverageCPUUtilization"
    }
    target_value = 70.0
  }
}
```

#### Database Infrastructure
```hcl
# terraform/modules/database/main.tf
# RDS PostgreSQL for relational data
resource "aws_db_instance" "postgres" {
  identifier     = "${var.project_name}-postgres"
  engine         = "postgres"
  engine_version = "15.4"
  instance_class = var.db_instance_class
  
  allocated_storage     = 100
  storage_encrypted     = true
  storage_type         = "gp3"
  iops                 = 3000
  
  db_name  = "email_security"
  username = "dbadmin"
  password = random_password.db_password.result
  
  vpc_security_group_ids = [aws_security_group.rds.id]
  db_subnet_group_name   = aws_db_subnet_group.main.name
  
  backup_retention_period = 30
  backup_window          = "03:00-04:00"
  maintenance_window     = "sun:04:00-sun:05:00"
  
  enabled_cloudwatch_logs_exports = ["postgresql"]
  
  deletion_protection = var.environment == "production"
  skip_final_snapshot = var.environment != "production"
  
  tags = {
    Name = "${var.project_name}-postgres"
  }
}

# DynamoDB for NoSQL data
resource "aws_dynamodb_table" "email_metadata" {
  name           = "${var.project_name}-email-metadata"
  billing_mode   = "PAY_PER_REQUEST"
  hash_key       = "email_id"
  range_key      = "timestamp"
  
  attribute {
    name = "email_id"
    type = "S"
  }
  
  attribute {
    name = "timestamp"
    type = "N"
  }
  
  attribute {
    name = "sender"
    type = "S"
  }
  
  global_secondary_index {
    name            = "sender-timestamp-index"
    hash_key        = "sender"
    range_key       = "timestamp"
    projection_type = "ALL"
  }
  
  stream_enabled   = true
  stream_view_type = "NEW_AND_OLD_IMAGES"
  
  point_in_time_recovery {
    enabled = true
  }
  
  server_side_encryption {
    enabled = true
  }
  
  tags = {
    Name = "${var.project_name}-email-metadata"
  }
}

# ElastiCache Redis for caching
resource "aws_elasticache_replication_group" "redis" {
  replication_group_id       = "${var.project_name}-redis"
  replication_group_description = "Redis cluster for email security system"
  
  engine               = "redis"
  engine_version      = "7.0"
  node_type           = var.cache_node_type
  number_cache_clusters = var.environment == "production" ? 3 : 1
  
  port = 6379
  
  subnet_group_name = aws_elasticache_subnet_group.main.name
  security_group_ids = [aws_security_group.redis.id]
  
  at_rest_encryption_enabled = true
  transit_encryption_enabled = true
  auth_token                = random_password.redis_auth.result
  
  automatic_failover_enabled = var.environment == "production"
  multi_az_enabled          = var.environment == "production"
  
  snapshot_retention_limit = 5
  snapshot_window         = "03:00-05:00"
  
  log_delivery_configuration {
    destination      = aws_cloudwatch_log_group.redis_slow_log.name
    destination_type = "cloudwatch-logs"
    log_format      = "json"
    log_type        = "slow-log"
  }
  
  tags = {
    Name = "${var.project_name}-redis"
  }
}
```

#### S3 and Storage
```hcl
# terraform/modules/storage/main.tf
# S3 bucket for email attachments
resource "aws_s3_bucket" "email_attachments" {
  bucket = "${var.project_name}-email-attachments-${var.environment}"
  
  tags = {
    Name = "${var.project_name}-email-attachments"
  }
}

resource "aws_s3_bucket_versioning" "email_attachments" {
  bucket = aws_s3_bucket.email_attachments.id
  
  versioning_configuration {
    status = "Enabled"
  }
}

resource "aws_s3_bucket_encryption" "email_attachments" {
  bucket = aws_s3_bucket.email_attachments.id
  
  rule {
    apply_server_side_encryption_by_default {
      sse_algorithm = "AES256"
    }
  }
}

resource "aws_s3_bucket_lifecycle_configuration" "email_attachments" {
  bucket = aws_s3_bucket.email_attachments.id
  
  rule {
    id     = "archive-old-attachments"
    status = "Enabled"
    
    transition {
      days          = 30
      storage_class = "STANDARD_IA"
    }
    
    transition {
      days          = 90
      storage_class = "GLACIER"
    }
    
    expiration {
      days = 365
    }
  }
}

# S3 bucket for CloudWatch logs
resource "aws_s3_bucket" "logs" {
  bucket = "${var.project_name}-logs-${var.environment}"
  
  tags = {
    Name = "${var.project_name}-logs"
  }
}
```

#### MSK (Managed Kafka)
```hcl
# terraform/modules/msk/main.tf
resource "aws_msk_cluster" "kafka" {
  cluster_name           = "${var.project_name}-kafka"
  kafka_version         = "3.5.1"
  number_of_broker_nodes = var.environment == "production" ? 3 : 1
  
  broker_node_group_info {
    instance_type   = var.kafka_instance_type
    client_subnets  = module.vpc.private_subnets
    security_groups = [aws_security_group.msk.id]
    
    storage_info {
      ebs_storage_info {
        volume_size = 100
        provisioned_throughput {
          enabled           = true
          volume_throughput = 250
        }
      }
    }
  }
  
  encryption_info {
    encryption_in_transit {
      client_broker = "TLS"
      in_cluster    = true
    }
    
    encryption_at_rest_kms_key_arn = aws_kms_key.kafka.arn
  }
  
  logging_info {
    broker_logs {
      cloudwatch_logs {
        enabled   = true
        log_group = aws_cloudwatch_log_group.msk.name
      }
      
      s3 {
        enabled = true
        bucket  = aws_s3_bucket.msk_logs.id
        prefix  = "broker-logs"
      }
    }
  }
  
  tags = {
    Name = "${var.project_name}-kafka"
  }
}
```

### 5.3 Docker Containerization for ECS
```dockerfile
# Multi-stage build for GraalVM native image
FROM ghcr.io/graalvm/graalvm-ce:ol9-java21 AS graalvm
RUN microdnf install -y findutils
WORKDIR /app
COPY build/libs/*-all.jar application.jar
RUN native-image \
    --no-fallback \
    -cp application.jar \
    -H:Name=application \
    -H:Class=com.security.Application

# Runtime stage
FROM oraclelinux:9-slim
WORKDIR /app
COPY --from=graalvm /app/application /app/application
EXPOSE 8080
CMD ["./application"]
```

### 5.2 docker-compose.yml for Local Development
```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: email_db
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: password
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
      
  mongodb:
    image: mongo:6
    ports:
      - "27017:27017"
    volumes:
      - mongo_data:/data/db
      
  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
      
  zookeeper:
    image: confluentinc/cp-zookeeper:7.5.0
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181
      ZOOKEEPER_TICK_TIME: 2000
      
  kafka:
    image: confluentinc/cp-kafka:7.5.0
    depends_on:
      - zookeeper
    ports:
      - "9092:9092"
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://localhost:9092
      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1
      
  email-ingestion:
    build: ./email-ingestion-service
    ports:
      - "8080:8080"
    environment:
      DB_HOST: postgres
      KAFKA_BROKERS: kafka:9092
      REDIS_HOST: redis
    depends_on:
      - postgres
      - kafka
      - redis
      
  threat-analysis:
    build: ./threat-analysis-service
    ports:
      - "8081:8080"
    environment:
      KAFKA_BROKERS: kafka:9092
      MONGO_URI: mongodb://mongodb:27017/threats
    depends_on:
      - kafka
      - mongodb
      
  incident-management:
    build: ./incident-management-service
    ports:
      - "8082:8080"
    environment:
      DB_HOST: postgres
      KAFKA_BROKERS: kafka:9092
    depends_on:
      - postgres
      - kafka

volumes:
  postgres_data:
  mongo_data:
```

### 5.3 Docker Containerization for ECS
```dockerfile
# Multi-stage build optimized for AWS ECS
FROM public.ecr.aws/amazoncorretto/amazoncorretto:21-al2023 AS builder

WORKDIR /app
COPY gradlew .
COPY gradle gradle
COPY build.gradle settings.gradle ./
RUN ./gradlew dependencies --no-daemon

COPY src src
RUN ./gradlew build --no-daemon

# Runtime stage using AWS Corretto
FROM public.ecr.aws/amazoncorretto/amazoncorretto:21-al2023-headless

# Install AWS CLI for S3 operations
RUN yum install -y aws-cli && \
    yum clean all

WORKDIR /app
COPY --from=builder /app/build/libs/*-all.jar application.jar

# Add CloudWatch agent for enhanced monitoring
ADD https://s3.amazonaws.com/amazoncloudwatch-agent/amazon_linux/amd64/latest/amazon-cloudwatch-agent.rpm /tmp/
RUN rpm -U /tmp/amazon-cloudwatch-agent.rpm && \
    rm /tmp/amazon-cloudwatch-agent.rpm

EXPOSE 8080

# Use AWS ECS task role for credentials
ENV AWS_DEFAULT_REGION=us-east-1
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+UseG1GC"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar application.jar"]
```

## Step 6: Jenkins CI/CD Pipeline

### 6.1 Jenkinsfile for Multi-branch Pipeline
```groovy
// Jenkinsfile
@Library('shared-pipeline-library') _

pipeline {
    agent {
        label 'docker-agent'
    }
    
    environment {
        AWS_REGION = 'us-east-1'
        ECR_REGISTRY = "${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com"
        SONAR_HOST = credentials('sonar-host-url')
        SONAR_TOKEN = credentials('sonar-token')
    }
    
    options {
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timeout(time: 1, unit: 'HOURS')
        timestamps()
        parallelsAlwaysFailFast()
    }
    
    stages {
        stage('Setup') {
            steps {
                script {
                    // Set build description
                    currentBuild.description = "Branch: ${env.BRANCH_NAME}"
                    
                    // Clean workspace
                    cleanWs()
                    checkout scm
                }
            }
        }
        
        stage('Quality Gates') {
            parallel {
                stage('Unit Tests') {
                    steps {
                        sh './gradlew test jacocoTestReport'
                        junit 'build/test-results/test/*.xml'
                        
                        publishHTML(target: [
                            reportDir: 'build/reports/tests/test',
                            reportFiles: 'index.html',
                            reportName: 'Unit Test Report'
                        ])
                    }
                }
                
                stage('Integration Tests') {
                    steps {
                        sh './gradlew integrationTest'
                        junit 'build/test-results/integrationTest/*.xml'
                    }
                }
                
                stage('Code Analysis') {
                    steps {
                        withSonarQubeEnv('SonarQube') {
                            sh """
                                ./gradlew sonarqube \
                                    -Dsonar.projectKey=email-security-${env.SERVICE_NAME} \
                                    -Dsonar.host.url=${SONAR_HOST} \
                                    -Dsonar.login=${SONAR_TOKEN} \
                                    -Dsonar.branch.name=${env.BRANCH_NAME}
                            """
                        }
                        
                        timeout(time: 10, unit: 'MINUTES') {
                            waitForQualityGate abortPipeline: true
                        }
                    }
                }
                
                stage('Security Scan') {
                    steps {
                        // OWASP Dependency Check
                        sh './gradlew dependencyCheckAnalyze'
                        
                        publishHTML(target: [
                            reportDir: 'build/reports/dependency-check',
                            reportFiles: 'dependency-check-report.html',
                            reportName: 'OWASP Dependency Check'
                        ])
                        
                        // Trivy security scan
                        sh '''
                            trivy fs --severity HIGH,CRITICAL \
                                    --format json \
                                    --output trivy-report.json \
                                    .
                        '''
                    }
                }
            }
        }
        
        stage('Build & Push Docker Images') {
            when {
                anyOf {
                    branch 'main'
                    branch 'develop'
                    branch pattern: "release/.*", comparator: "REGEXP"
                }
            }
            steps {
                script {
                    // Login to ECR
                    sh """
                        aws ecr get-login-password --region ${AWS_REGION} | \
                        docker login --username AWS --password-stdin ${ECR_REGISTRY}
                    """
                    
                    // Build and tag images for each service
                    def services = ['email-ingestion', 'threat-analysis', 'incident-management']
                    def imageTag = "${env.BUILD_NUMBER}-${env.GIT_COMMIT[0..7]}"
                    
                    services.each { service ->
                        dir("${service}-service") {
                            sh """
                                docker build -t ${service}:${imageTag} .
                                docker tag ${service}:${imageTag} \
                                    ${ECR_REGISTRY}/${service}:${imageTag}
                                docker tag ${service}:${imageTag} \
                                    ${ECR_REGISTRY}/${service}:latest
                                docker push ${ECR_REGISTRY}/${service}:${imageTag}
                                docker push ${ECR_REGISTRY}/${service}:latest
                            """
                            
                            // Scan image with Trivy
                            sh """
                                trivy image --severity HIGH,CRITICAL \
                                    ${ECR_REGISTRY}/${service}:${imageTag}
                            """
                        }
                    }
                }
            }
        }
        
        stage('Deploy to Dev') {
            when {
                branch 'develop'
            }
            steps {
                script {
                    deployToECS('dev', "${env.BUILD_NUMBER}-${env.GIT_COMMIT[0..7]}")
                }
            }
        }
        
        stage('Deploy to Staging') {
            when {
                branch pattern: "release/.*", comparator: "REGEXP"
            }
            steps {
                script {
                    deployToECS('staging', "${env.BUILD_NUMBER}-${env.GIT_COMMIT[0..7]}")
                    
                    // Run smoke tests
                    sh './scripts/smoke-tests.sh staging'
                }
            }
        }
        
        stage('Deploy to Production') {
            when {
                branch 'main'
            }
            steps {
                input message: 'Deploy to production?', ok: 'Deploy'
                
                script {
                    // Blue-Green Deployment
                    blueGreenDeploy('production', "${env.BUILD_NUMBER}-${env.GIT_COMMIT[0..7]}")
                    
                    // Run smoke tests
                    sh './scripts/smoke-tests.sh production'
                    
                    // Monitor deployment
                    monitorDeployment('production')
                }
            }
        }
    }
    
    post {
        always {
            // Collect test results
            junit allowEmptyResults: true, testResults: '**/build/test-results/**/*.xml'
            
            // Archive artifacts
            archiveArtifacts artifacts: '**/build/libs/*.jar', fingerprint: true
            
            // Clean up Docker images
            sh 'docker system prune -f'
        }
        
        success {
            slackSend(
                color: 'good',
                message: "✅ Build Successful: ${env.JOB_NAME} - ${env.BUILD_NUMBER}"
            )
        }
        
        failure {
            slackSend(
                color: 'danger',
                message: "❌ Build Failed: ${env.JOB_NAME} - ${env.BUILD_NUMBER}"
            )
            
            // Send email notification
            emailext(
                subject: "Build Failed: ${env.JOB_NAME} - ${env.BUILD_NUMBER}",
                body: "Check console output at ${env.BUILD_URL}",
                to: 'dev-team@company.com'
            )
        }
    }
}

// Helper function for ECS deployment
def deployToECS(environment, imageTag) {
    sh """
        # Update task definition
        aws ecs register-task-definition \
            --family email-security-${environment} \
            --cli-input-json file://ecs/task-definitions/${environment}.json
        
        # Update service with new task definition
        aws ecs update-service \
            --cluster email-security-${environment} \
            --service email-ingestion \
            --task-definition email-security-${environment} \
            --force-new-deployment
        
        # Wait for deployment to complete
        aws ecs wait services-stable \
            --cluster email-security-${environment} \
            --services email-ingestion
    """
}

// Blue-Green deployment function
def blueGreenDeploy(environment, imageTag) {
    sh """
        # Create new target group (Green)
        GREEN_TG_ARN=\$(aws elbv2 create-target-group \
            --name email-security-green-${BUILD_NUMBER} \
            --protocol HTTP \
            --port 8080 \
            --vpc-id ${VPC_ID} \
            --query 'TargetGroups[0].TargetGroupArn' \
            --output text)
        
        # Deploy to green environment
        aws ecs update-service \
            --cluster email-security-${environment} \
            --service email-ingestion-green \
            --task-definition email-security-${environment}:${imageTag}
        
        # Run health checks
        ./scripts/health-check.sh \$GREEN_TG_ARN
        
        # Switch traffic to green
        aws elbv2 modify-listener \
            --listener-arn ${LISTENER_ARN} \
            --default-actions Type=forward,TargetGroupArn=\$GREEN_TG_ARN
        
        # Monitor for 5 minutes
        sleep 300
        
        # If successful, update blue environment
        aws ecs update-service \
            --cluster email-security-${environment} \
            --service email-ingestion-blue \
            --task-definition email-security-${environment}:${imageTag}
    """
}

def monitorDeployment(environment) {
    sh """
        # Check CloudWatch alarms
        aws cloudwatch describe-alarms \
            --alarm-name-prefix email-security-${environment} \
            --state-value ALARM \
            --query 'MetricAlarms[?StateValue==`ALARM`]'
        
        # Check ECS service metrics
        aws cloudwatch get-metric-statistics \
            --namespace AWS/ECS \
            --metric-name CPUUtilization \
            --dimensions Name=ServiceName,Value=email-ingestion \
                        Name=ClusterName,Value=email-security-${environment} \
            --start-time \$(date -u -d '5 minutes ago' +%Y-%m-%dT%H:%M:%S) \
            --end-time \$(date -u +%Y-%m-%dT%H:%M:%S) \
            --period 60 \
            --statistics Average
    """
}
```

### 6.2 Jenkins Shared Library
```groovy
// vars/deployToAWS.groovy
def call(Map config) {
    pipeline {
        agent any
        
        stages {
            stage('Terraform Plan') {
                steps {
                    dir('terraform') {
                        sh """
                            terraform init -backend-config="key=${config.environment}/terraform.tfstate"
                            terraform plan -var="environment=${config.environment}" \
                                          -var="image_tag=${config.imageTag}" \
                                          -out=tfplan
                        """
                    }
                }
            }
            
            stage('Terraform Apply') {
                when {
                    expression { config.autoApprove == true }
                }
                steps {
                    dir('terraform') {
                        sh 'terraform apply tfplan'
                    }
                }
            }
        }
    }
}
```

## Step 7: CloudWatch Monitoring & Observability

### 7.1 CloudWatch Configuration
```yaml
# cloudwatch-config.json
{
  "agent": {
    "metrics_collection_interval": 60,
    "run_as_user": "root"
  },
  "logs": {
    "logs_collected": {
      "files": {
        "collect_list": [
          {
            "file_path": "/var/log/application/*.log",
            "log_group_name": "/aws/ecs/email-security",
            "log_stream_name": "{instance_id}/application",
            "timestamp_format": "%Y-%m-%d %H:%M:%S"
          }
        ]
      }
    }
  },
  "metrics": {
    "namespace": "EmailSecurity",
    "metrics_collected": {
      "cpu": {
        "measurement": [
          {
            "name": "cpu_usage_idle",
            "rename": "CPU_IDLE",
            "unit": "Percent"
          }
        ],
        "metrics_collection_interval": 60
      },
      "disk": {
        "measurement": [
          {
            "name": "used_percent",
            "rename": "DISK_USED",
            "unit": "Percent"
          }
        ],
        "metrics_collection_interval": 60,
        "resources": ["*"]
      },
      "mem": {
        "measurement": [
          {
            "name": "mem_used_percent",
            "rename": "MEM_USED",
            "unit": "Percent"
          }
        ],
        "metrics_collection_interval": 60
      }
    }
  }
}
```

### 7.2 Custom CloudWatch Metrics in Code
```java
// AWS CloudWatch Integration
@Singleton
public class CloudWatchMetricsService {
    
    private final CloudWatchAsyncClient cloudWatch;
    private final String namespace = "EmailSecurity";
    
    @Inject
    public CloudWatchMetricsService() {
        this.cloudWatch = CloudWatchAsyncClient.builder()
            .region(Region.US_EAST_1)
            .build();
    }
    
    public CompletableFuture<Void> recordEmailProcessed(String emailType, double processingTime) {
        PutMetricDataRequest request = PutMetricDataRequest.builder()
            .namespace(namespace)
            .metricData(
                MetricDatum.builder()
                    .metricName("EmailProcessed")
                    .dimensions(
                        Dimension.builder()
                            .name("EmailType")
                            .value(emailType)
                            .build(),
                        Dimension.builder()
                            .name("Environment")
                            .value(System.getenv("ENVIRONMENT"))
                            .build()
                    )
                    .value(1.0)
                    .unit(StandardUnit.COUNT)
                    .timestamp(Instant.now())
                    .build(),
                MetricDatum.builder()
                    .metricName("ProcessingTime")
                    .dimensions(
                        Dimension.builder()
                            .name("EmailType")
                            .value(emailType)
                            .build()
                    )
                    .value(processingTime)
                    .unit(StandardUnit.MILLISECONDS)
                    .timestamp(Instant.now())
                    .build()
            )
            .build();
            
        return cloudWatch.putMetricData(request)
            .thenAccept(response -> log.debug("Metrics sent to CloudWatch"));
    }
    
    public CompletableFuture<Void> recordThreatDetected(
        String threatType, 
        String severity, 
        double threatScore
    ) {
        MetricDatum metric = MetricDatum.builder()
            .metricName("ThreatDetected")
            .dimensions(
                Dimension.builder().name("ThreatType").value(threatType).build(),
                Dimension.builder().name("Severity").value(severity).build()
            )
            .value(threatScore)
            .unit(StandardUnit.NONE)
            .timestamp(Instant.now())
            .build();
            
        return cloudWatch.putMetricData(
            PutMetricDataRequest.builder()
                .namespace(namespace)
                .metricData(metric)
                .build()
        ).thenAccept(response -> {
            // Trigger alarm if high severity
            if ("HIGH".equals(severity) || "CRITICAL".equals(severity)) {
                triggerAlarm(threatType, severity, threatScore);
            }
        });
    }
}
```

### 7.3 CloudWatch Alarms (Terraform)
```hcl
# terraform/modules/monitoring/alarms.tf
resource "aws_cloudwatch_metric_alarm" "high_cpu" {
  alarm_name          = "${var.project_name}-high-cpu"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = "2"
  metric_name        = "CPUUtilization"
  namespace          = "AWS/ECS"
  period             = "300"
  statistic          = "Average"
  threshold          = "80"
  alarm_description  = "This metric monitors ECS cpu utilization"
  alarm_actions      = [aws_sns_topic.alerts.arn]
  
  dimensions = {
    ServiceName = aws_ecs_service.email_ingestion.name
    ClusterName = aws_ecs_cluster.main.name
  }
}

resource "aws_cloudwatch_metric_alarm" "high_threat_rate" {
  alarm_name          = "${var.project_name}-high-threat-rate"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = "1"
  metric_name        = "ThreatDetected"
  namespace          = "EmailSecurity"
  period             = "300"
  statistic          = "Sum"
  threshold          = "100"
  alarm_description  = "Alert when threat detection rate is high"
  alarm_actions      = [aws_sns_topic.security_alerts.arn]
  
  dimensions = {
    Severity = "HIGH"
  }
}

resource "aws_cloudwatch_dashboard" "main" {
  dashboard_name = "${var.project_name}-dashboard"
  
  dashboard_body = jsonencode({
    widgets = [
      {
        type = "metric"
        properties = {
          metrics = [
            ["AWS/ECS", "CPUUtilization", { stat = "Average" }],
            [".", "MemoryUtilization", { stat = "Average" }]
          ]
          period = 300
          stat   = "Average"
          region = var.aws_region
          title  = "ECS Resource Utilization"
        }
      },
      {
        type = "metric"
        properties = {
          metrics = [
            ["EmailSecurity", "EmailProcessed", { stat = "Sum" }],
            [".", "ProcessingTime", { stat = "Average" }]
          ]
          period = 300
          stat   = "Sum"
          region = var.aws_region
          title  = "Email Processing Metrics"
        }
      }
    ]
  })
}
```



## Step 9: React Dashboard (Nice to Have)

### 9.1 Simple Monitoring Dashboard
```jsx
// dashboard/src/App.jsx
import React, { useState, useEffect } from 'react';
import { LineChart, Line, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip } from 'recharts';
import { Card, Grid, Typography, Alert } from '@mui/material';

function EmailSecurityDashboard() {
    const [metrics, setMetrics] = useState({});
    const [threats, setThreats] = useState([]);
    const [incidents, setIncidents] = useState([]);
    
    useEffect(() => {
        // Fetch data from API Gateway
        const fetchData = async () => {
            const metricsRes = await fetch('/api/v1/metrics');
            const threatsRes = await fetch('/api/v1/threats/recent');
            const incidentsRes = await fetch('/api/v1/incidents');
            
            setMetrics(await metricsRes.json());
            setThreats(await threatsRes.json());
            setIncidents(await incidentsRes.json());
        };
        
        fetchData();
        const interval = setInterval(fetchData, 30000); // Refresh every 30s
        
        return () => clearInterval(interval);
    }, []);
    
    return (
        <div style={{ padding: 20 }}>
            <Typography variant="h4">Email Security Dashboard</Typography>
            
            <Grid container spacing={3} style={{ marginTop: 20 }}>
                <Grid item xs={12} md={6}>
                    <Card style={{ padding: 20 }}>
                        <Typography variant="h6">Email Processing Rate</Typography>
                        <LineChart width={500} height={300} data={metrics.processingRate}>
                            <CartesianGrid strokeDasharray="3 3" />
                            <XAxis dataKey="timestamp" />
                            <YAxis />
                            <Tooltip />
                            <Line type="monotone" dataKey="rate" stroke="#8884d8" />
                        </LineChart>
                    </Card>
                </Grid>
                
                <Grid item xs={12} md={6}>
                    <Card style={{ padding: 20 }}>
                        <Typography variant="h6">Threat Detection</Typography>
                        <BarChart width={500} height={300} data={threats}>
                            <CartesianGrid strokeDasharray="3 3" />
                            <XAxis dataKey="type" />
                            <YAxis />
                            <Tooltip />
                            <Bar dataKey="count" fill="#ff7300" />
                        </BarChart>
                    </Card>
                </Grid>
                
                <Grid item xs={12}>
                    <Card style={{ padding: 20 }}>
                        <Typography variant="h6">Recent Incidents</Typography>
                        {incidents.map(incident => (
                            <Alert 
                                key={incident.id} 
                                severity={incident.severity.toLowerCase()}
                                style={{ marginTop: 10 }}
                            >
                                {incident.description} - {incident.timestamp}
                            </Alert>
                        ))}
                    </Card>
                </Grid>
            </Grid>
        </div>
    );
}

export default EmailSecurityDashboard;
```

## Step 10: IAM Roles and Security Best Practices

### 10.1 IAM Roles Configuration (Terraform)
```hcl
# terraform/modules/iam/main.tf
# ECS Task Execution Role
resource "aws_iam_role" "ecs_execution" {
  name = "${var.project_name}-ecs-execution-role"
  
  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Action = "sts:AssumeRole"
        Effect = "Allow"
        Principal = {
          Service = "ecs-tasks.amazonaws.com"
        }
      }
    ]
  })
}

resource "aws_iam_role_policy_attachment" "ecs_execution" {
  role       = aws_iam_role.ecs_execution.name
  policy_arn = "arn:aws:iam::aws:policy/service-role/AmazonECSTaskExecutionRolePolicy"
}

# ECS Task Role with least privilege
resource "aws_iam_role" "ecs_task" {
  name = "${var.project_name}-ecs-task-role"
  
  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Action = "sts:AssumeRole"
        Effect = "Allow"
        Principal = {
          Service = "ecs-tasks.amazonaws.com"
        }
      }
    ]
  })
}

# S3 access policy
resource "aws_iam_policy" "s3_access" {
  name = "${var.project_name}-s3-access"
  
  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Effect = "Allow"
        Action = [
          "s3:GetObject",
          "s3:PutObject",
          "s3:DeleteObject"
        ]
        Resource = [
          "${aws_s3_bucket.email_attachments.arn}/*"
        ]
      },
      {
        Effect = "Allow"
        Action = [
          "s3:ListBucket"
        ]
        Resource = [
          aws_s3_bucket.email_attachments.arn
        ]
      }
    ]
  })
}

# DynamoDB access policy
resource "aws_iam_policy" "dynamodb_access" {
  name = "${var.project_name}-dynamodb-access"
  
  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Effect = "Allow"
        Action = [
          "dynamodb:GetItem",
          "dynamodb:PutItem",
          "dynamodb:Query",
          "dynamodb:Scan",
          "dynamodb:UpdateItem",
          "dynamodb:DeleteItem"
        ]
        Resource = [
          aws_dynamodb_table.email_metadata.arn,
          "${aws_dynamodb_table.email_metadata.arn}/index/*"
        ]
      }
    ]
  })
}

# Secrets Manager access
resource "aws_iam_policy" "secrets_access" {
  name = "${var.project_name}-secrets-access"
  
  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Effect = "Allow"
        Action = [
          "secretsmanager:GetSecretValue"
        ]
        Resource = [
          aws_secretsmanager_secret.db_password.arn,
          aws_secretsmanager_secret.jwt_secret.arn
        ]
      }
    ]
  })
}

# Attach policies to task role
resource "aws_iam_role_policy_attachment" "task_policies" {
  for_each = {
    s3       = aws_iam_policy.s3_access.arn
    dynamodb = aws_iam_policy.dynamodb_access.arn
    secrets  = aws_iam_policy.secrets_access.arn
    xray     = "arn:aws:iam::aws:policy/AWSXRayDaemonWriteAccess"
  }
  
  role       = aws_iam_role.ecs_task.name
  policy_arn = each.value
}

# Jenkins deployment role
resource "aws_iam_role" "jenkins_deploy" {
  name = "${var.project_name}-jenkins-deploy-role"
  
  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Effect = "Allow"
        Principal = {
          AWS = "arn:aws:iam::${var.jenkins_account_id}:role/jenkins-master"
        }
        Action = "sts:AssumeRole"
      }
    ]
  })
}

resource "aws_iam_policy" "jenkins_deploy" {
  name = "${var.project_name}-jenkins-deploy-policy"
  
  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Effect = "Allow"
        Action = [
          "ecs:UpdateService",
          "ecs:RegisterTaskDefinition",
          "ecs:DescribeServices",
          "ecs:DescribeTasks",
          "ecs:ListTasks"
        ]
        Resource = "*"
      },
      {
        Effect = "Allow"
        Action = [
          "ecr:GetAuthorizationToken",
          "ecr:BatchCheckLayerAvailability",
          "ecr:GetDownloadUrlForLayer",
          "ecr:PutImage",
          "ecr:InitiateLayerUpload",
          "ecr:UploadLayerPart",
          "ecr:CompleteLayerUpload"
        ]
        Resource = "*"
      }
    ]
  })
}
```

### 10.2 AWS SDK Integration in Java
```java
// AWS Service Clients Configuration
@Factory
public class AWSClientsFactory {
    
    @Singleton
    @Bean
    public S3Client s3Client() {
        return S3Client.builder()
            .region(Region.of(System.getenv("AWS_REGION")))
            .credentialsProvider(ContainerCredentialsProvider.builder().build())
            .build();
    }
    
    @Singleton
    @Bean
    public DynamoDbClient dynamoDbClient() {
        return DynamoDbClient.builder()
            .region(Region.of(System.getenv("AWS_REGION")))
            .credentialsProvider(ContainerCredentialsProvider.builder().build())
            .build();
    }
    
    @Singleton
    @Bean
    public SecretsManagerClient secretsManagerClient() {
        return SecretsManagerClient.builder()
            .region(Region.of(System.getenv("AWS_REGION")))
            .credentialsProvider(ContainerCredentialsProvider.builder().build())
            .build();
    }
    
    @Singleton
    @Bean
    public SqsAsyncClient sqsAsyncClient() {
        return SqsAsyncClient.builder()
            .region(Region.of(System.getenv("AWS_REGION")))
            .credentialsProvider(ContainerCredentialsProvider.builder().build())
            .build();
    }
}

// S3 Service Implementation
@Singleton
public class S3AttachmentService {
    
    private final S3Client s3Client;
    private final String bucketName;
    
    @Inject
    public S3AttachmentService(S3Client s3Client) {
        this.s3Client = s3Client;
        this.bucketName = System.getenv("S3_BUCKET_NAME");
    }
    
    public CompletableFuture<String> uploadAttachment(
        String emailId, 
        byte[] content, 
        String contentType
    ) {
        String key = String.format("attachments/%s/%s", 
            emailId, UUID.randomUUID());
        
        PutObjectRequest request = PutObjectRequest.builder()
            .bucket(bucketName)
            .key(key)
            .contentType(contentType)
            .serverSideEncryption(ServerSideEncryption.AES256)
            .metadata(Map.of(
                "email-id", emailId,
                "upload-time", Instant.now().toString()
            ))
            .build();
            
        return CompletableFuture.supplyAsync(() -> {
            s3Client.putObject(request, RequestBody.fromBytes(content));
            return key;
        });
    }
    
    public CompletableFuture<byte[]> downloadAttachment(String key) {
        GetObjectRequest request = GetObjectRequest.builder()
            .bucket(bucketName)
            .key(key)
            .build();
            
        return CompletableFuture.supplyAsync(() -> {
            try (ResponseInputStream<GetObjectResponse> response = 
                    s3Client.getObject(request)) {
                return response.readAllBytes();
            } catch (IOException e) {
                throw new RuntimeException("Failed to download attachment", e);
            }
        });
    }
}

// DynamoDB Service Implementation
@Singleton
public class DynamoDbEmailMetadataService {
    
    private final DynamoDbClient dynamoDbClient;
    private final String tableName;
    
    @Inject
    public DynamoDbEmailMetadataService(DynamoDbClient dynamoDbClient) {
        this.dynamoDbClient = dynamoDbClient;
        this.tableName = System.getenv("DYNAMODB_TABLE_NAME");
    }
    
    public CompletableFuture<Void> saveMetadata(EmailMetadata metadata) {
        Map<String, AttributeValue> item = Map.of(
            "email_id", AttributeValue.builder().s(metadata.getEmailId()).build(),
            "timestamp", AttributeValue.builder().n(
                String.valueOf(metadata.getTimestamp().toEpochMilli())
            ).build(),
            "sender", AttributeValue.builder().s(metadata.getSender()).build(),
            "threat_score", AttributeValue.builder().n(
                String.valueOf(metadata.getThreatScore())
            ).build(),
            "metadata", AttributeValue.builder().m(
                convertToAttributeValueMap(metadata.getAdditionalData())
            ).build()
        );
        
        PutItemRequest request = PutItemRequest.builder()
            .tableName(tableName)
            .item(item)
            .build();
            
        return CompletableFuture.runAsync(() -> 
            dynamoDbClient.putItem(request)
        );
    }
    
    public CompletableFuture<List<EmailMetadata>> queryBySender(
        String sender, 
        Instant startTime, 
        Instant endTime
    ) {
        Map<String, AttributeValue> expressionValues = Map.of(
            ":sender", AttributeValue.builder().s(sender).build(),
            ":start", AttributeValue.builder().n(
                String.valueOf(startTime.toEpochMilli())
            ).build(),
            ":end", AttributeValue.builder().n(
                String.valueOf(endTime.toEpochMilli())
            ).build()
        );
        
        QueryRequest request = QueryRequest.builder()
            .tableName(tableName)
            .indexName("sender-timestamp-index")
            .keyConditionExpression(
                "sender = :sender AND #ts BETWEEN :start AND :end"
            )
            .expressionAttributeNames(Map.of("#ts", "timestamp"))
            .expressionAttributeValues(expressionValues)
            .build();
            
        return CompletableFuture.supplyAsync(() -> {
            QueryResponse response = dynamoDbClient.query(request);
            return response.items().stream()
                .map(this::convertToEmailMetadata)
                .collect(Collectors.toList());
        });
    }
}
```

## Step 11: Cost Optimization Strategies

### 11.1 AWS Cost Monitoring
```hcl
# terraform/modules/cost-optimization/main.tf
# Budget alerts
resource "aws_budgets_budget" "monthly" {
  name              = "${var.project_name}-monthly-budget"
  budget_type       = "COST"
  limit_amount      = var.monthly_budget_limit
  limit_unit        = "USD"
  time_unit         = "MONTHLY"
  
  notification {
    comparison_operator        = "GREATER_THAN"
    threshold                  = 80
    threshold_type            = "PERCENTAGE"
    notification_type         = "ACTUAL"
    subscriber_email_addresses = var.budget_alert_emails
  }
  
  cost_filters = {
    Service = "Amazon Elastic Container Service"
  }
}

# Scheduled scaling for non-production environments
resource "aws_autoscaling_schedule" "scale_down_nights" {
  count = var.environment != "production" ? 1 : 0
  
  scheduled_action_name  = "scale-down-nights"
  min_size              = 0
  max_size              = 1
  desired_capacity      = 0
  recurrence           = "0 22 * * MON-FRI"  # 10 PM weekdays
  autoscaling_group_name = aws_autoscaling_group.ecs.name
}

resource "aws_autoscaling_schedule" "scale_up_mornings" {
  count = var.environment != "production" ? 1 : 0
  
  scheduled_action_name  = "scale-up-mornings"
  min_size              = 2
  max_size              = 5
  desired_capacity      = 2
  recurrence           = "0 7 * * MON-FRI"  # 7 AM weekdays
  autoscaling_group_name = aws_autoscaling_group.ecs.name
}

# Spot instances for non-critical workloads
resource "aws_ecs_capacity_provider" "spot" {
  name = "${var.project_name}-spot-capacity-provider"
  
  auto_scaling_group_provider {
    auto_scaling_group_arn = aws_autoscaling_group.ecs_spot.arn
    
    managed_scaling {
      status                    = "ENABLED"
      target_capacity          = 100
      minimum_scaling_step_size = 1
      maximum_scaling_step_size = 10
    }
    
    managed_termination_protection = "DISABLED"
  }
}
```

### 11.2 Cost-Optimized Application Configuration
```java
// Cost-aware caching strategy
@Singleton
public class CostOptimizedCacheService {
    
    private final RedisClient redisClient;
    private final MeterRegistry meterRegistry;
    
    @Scheduled(fixedDelay = "1h")
    public void analyzeCacheEfficiency() {
        // Monitor cache hit rates
        double hitRate = meterRegistry.get("cache.hits").gauge().value() /
                        meterRegistry.get("cache.requests").gauge().value();
        
        if (hitRate < 0.5) {
            // Low hit rate, consider reducing cache size
            log.warn("Cache hit rate below 50%: {}", hitRate);
            adjustCacheSize(CacheAdjustment.DECREASE);
        }
    }
    
    @Scheduled(cron = "0 0 * * *")  // Daily at midnight
    public void cleanupExpiredData() {
        // Remove old data to reduce storage costs
        CompletableFuture.allOf(
            cleanupS3Attachments(),
            cleanupDynamoDbRecords(),
            cleanupCloudWatchLogs()
        ).join();
    }
    
    private CompletableFuture<Void> cleanupS3Attachments() {
        // Move old attachments to Glacier or delete
        return CompletableFuture.runAsync(() -> {
            ListObjectsV2Request request = ListObjectsV2Request.builder()
                .bucket(bucketName)
                .prefix("attachments/")
                .build();
                
            s3Client.listObjectsV2(request).contents().stream()
                .filter(object -> isOlderThan(object.lastModified(), 30))
                .forEach(object -> moveToGlacier(object.key()));
        });
    }
}
```

## Step 12: Production Deployment Guide

### 12.1 Pre-deployment Checklist
```bash
#!/bin/bash
# pre-deployment-check.sh

echo "Running pre-deployment checks..."

# Check AWS credentials
aws sts get-caller-identity > /dev/null 2>&1
if [ $? -ne 0 ]; then
    echo "❌ AWS credentials not configured"
    exit 1
fi

# Validate Terraform
cd terraform
terraform fmt -check
terraform validate

# Check Docker images
docker images | grep email-security
if [ $? -ne 0 ]; then
    echo "❌ Docker images not built"
    exit 1
fi

# Run security scan
trivy fs --severity HIGH,CRITICAL .

# Check database migrations
flyway validate -url=jdbc:postgresql://localhost:5432/email_db

# Verify secrets in AWS Secrets Manager
aws secretsmanager get-secret-value --secret-id email-security/db-password > /dev/null 2>&1
aws secretsmanager get-secret-value --secret-id email-security/jwt-secret > /dev/null 2>&1

echo "✅ All pre-deployment checks passed"
```

### 12.2 Deployment Script
```bash
#!/bin/bash
# deploy.sh

ENVIRONMENT=$1
VERSION=$2

if [ -z "$ENVIRONMENT" ] || [ -z "$VERSION" ]; then
    echo "Usage: ./deploy.sh <environment> <version>"
    exit 1
fi

echo "Deploying version $VERSION to $ENVIRONMENT..."

# Build and push Docker images
./scripts/build-images.sh $VERSION

# Deploy infrastructure with Terraform
cd terraform
terraform workspace select $ENVIRONMENT
terraform apply -var="image_tag=$VERSION" -auto-approve

# Update ECS services
aws ecs update-service \
    --cluster email-security-$ENVIRONMENT \
    --service email-ingestion \
    --force-new-deployment

aws ecs update-service \
    --cluster email-security-$ENVIRONMENT \
    --service threat-analysis \
    --force-new-deployment

aws ecs update-service \
    --cluster email-security-$ENVIRONMENT \
    --service incident-management \
    --force-new-deployment

# Wait for services to stabilize
aws ecs wait services-stable \
    --cluster email-security-$ENVIRONMENT \
    --services email-ingestion threat-analysis incident-management

# Run smoke tests
./scripts/smoke-tests.sh $ENVIRONMENT

echo "✅ Deployment complete"
```

## Interview Preparation - AWS Focus

### Key AWS Services Knowledge

#### ECS & Fargate
- **Container orchestration** without managing EC2 instances
- **Task definitions** define container specifications
- **Services** maintain desired number of tasks
- **Auto-scaling** based on CPU, memory, or custom metrics
- **Blue-green deployments** with ALB target groups

#### DynamoDB
- **Partition key** and **sort key** design patterns
- **Global Secondary Indexes** for alternative query patterns
- **DynamoDB Streams** for event-driven architectures
- **On-demand vs provisioned** capacity modes
- **Point-in-time recovery** and backups

#### S3
- **Storage classes** (Standard, IA, Glacier)
- **Lifecycle policies** for cost optimization
- **Versioning** and **MFA delete** for protection
- **Pre-signed URLs** for temporary access
- **S3 Transfer Acceleration** for faster uploads

#### ElastiCache
- **Redis vs Memcached** use cases
- **Cluster mode** for horizontal scaling
- **Backup and restore** capabilities
- **Security groups** and **encryption** at rest/in transit

#### CloudWatch
- **Custom metrics** via PutMetricData API
- **Log groups** and **log streams** organization
- **Metric filters** for extracting metrics from logs
- **Alarms** with SNS integration
- **CloudWatch Insights** for log analysis

### Common Interview Questions

**Q: How do you handle secrets in AWS?**
A: Use AWS Secrets Manager for database credentials and API keys, with automatic rotation. Use IAM roles for service-to-service authentication. Store sensitive configuration in Parameter Store with encryption.

**Q: How would you optimize costs in this architecture?**
A: Use Fargate Spot for non-critical workloads, implement auto-scaling with scheduled scaling for predictable patterns, use S3 lifecycle policies to move old data to cheaper storage classes, enable DynamoDB auto-scaling or on-demand pricing, and use Reserved Instances or Savings Plans for baseline capacity.

**Q: How do you ensure high availability?**
A: Deploy across multiple availability zones, use ALB for load balancing, implement health checks and auto-recovery, use RDS Multi-AZ for database HA, configure DynamoDB global tables for multi-region, and implement circuit breakers in application code.

**Q: Explain your monitoring strategy**
A: Use CloudWatch for metrics and logs, implement distributed tracing with X-Ray, create custom metrics for business KPIs, set up alarms for critical thresholds, use CloudWatch Dashboards for visualization, and integrate with incident management tools.

**Q: How do you handle CI/CD with AWS?**
A: Use Jenkins with AWS plugins for deployment, store artifacts in S3 or ECR, use IAM roles for secure access, implement blue-green deployments with ECS, use CodeDeploy for EC2 deployments, and integrate with CloudWatch for deployment monitoring.

This updated tutorial now fully aligns with the AWS-centric job requirements, demonstrating expertise in the specific services and tools mentioned in the job description.

## Testing Strategy

### Unit Testing
```java
@MicronautTest
class EmailServiceTest {
    @Inject
    EmailService emailService;
    
    @MockBean(EmailRepository.class)
    EmailRepository mockRepository() {
        return Mockito.mock(EmailRepository.class);
    }
    
    @Test
    void testProcessEmail() {
        // Given
        EmailRequest request = new EmailRequest(/*...*/);
        
        // When
        EmailResponse response = emailService.processEmail(request).block();
        
        // Then
        assertNotNull(response);
        assertEquals(EmailStatus.PENDING, response.getStatus());
    }
}
```

### Integration Testing with Testcontainers
```java
@MicronautTest
@Testcontainers
class KafkaIntegrationTest {
    @Container
    static KafkaContainer kafka = new KafkaContainer(
        DockerImageName.parse("confluentinc/cp-kafka:7.5.0")
    );
    
    @Test
    void testKafkaMessaging() {
        // Test Kafka producer and consumer
    }
}
```

## Troubleshooting Guide

### Common Issues and Solutions

1. **Kafka Connection Issues**
   - Check Kafka broker addresses in configuration
   - Verify network policies allow communication
   - Check Kafka logs: `kubectl logs kafka-0`

2. **Database Connection Pool Exhaustion**
   - Increase connection pool size in application.yml
   - Check for connection leaks
   - Monitor with: `SELECT * FROM pg_stat_activity`

3. **High Memory Usage**
   - Profile with VisualVM or async-profiler
   - Adjust JVM heap settings
   - Consider using GraalVM native image

4. **Slow API Response Times**
   - Enable query logging to identify slow queries
   - Add appropriate database indexes
   - Implement caching strategies
   - Use reactive programming patterns

## Performance Optimization Tips

1. **Database Optimization**
   - Add indexes on frequently queried columns
   - Use database connection pooling (HikariCP)
   - Implement read replicas for read-heavy workloads

2. **Kafka Optimization**
   - Tune producer batch size and linger.ms
   - Configure appropriate consumer group settings
   - Use compression (snappy or lz4)

3. **Application Optimization**
   - Use GraalVM native images for faster startup
   - Implement proper caching strategies
   - Use virtual threads (Java 21+) for better concurrency

## Key Learning Points for Interview

### Micronaut Framework Benefits
- Fast startup time and low memory footprint
- Built-in dependency injection without reflection
- Native cloud support (service discovery, distributed configuration)
- Excellent GraalVM native image support
- Built-in support for reactive programming

### Kafka in Email Security Context
- Decouples email ingestion from processing
- Enables real-time threat detection pipeline
- Provides reliable message delivery with configurable guarantees
- Supports replay for reprocessing emails
- Enables event sourcing for audit trails

### Microservices Best Practices Demonstrated
- Service isolation and single responsibility
- Async communication via message broker
- Proper error handling and circuit breakers
- Comprehensive monitoring and observability
- Security at every layer (authentication, authorization, encryption)

### Production-Ready Features
- Health checks and readiness probes
- Horizontal pod autoscaling based on metrics
- Distributed tracing with OpenTelemetry
- Centralized logging with ELK stack
- Rate limiting and DDoS protection
- Graceful shutdown handling
- Blue-green deployment capability

## Advanced Topics for Deep Understanding

### 1. Kafka Deep Dive for Email Security

#### Topic Design Strategy
```yaml
# Kafka topics configuration
topics:
  email-received:
    partitions: 10
    replication-factor: 3
    retention.ms: 604800000  # 7 days
    
  email-scan-request:
    partitions: 5
    replication-factor: 3
    
  threat-detected:
    partitions: 3
    replication-factor: 3
    retention.ms: 2592000000  # 30 days
    
  email-quarantine:
    partitions: 3
    replication-factor: 3
```

#### Consumer Group Management
```java
// Implementing idempotent processing
@KafkaListener(
    groupId = "threat-analysis-group",
    offsetReset = OffsetReset.EARLIEST,
    offsetStrategy = OffsetStrategy.SYNC_PER_RECORD
)
public class IdempotentEmailProcessor {
    
    private final ProcessedMessageCache cache;
    
    @Topic("email-scan-request")
    public void process(
        @KafkaKey String emailId,
        ScanRequestEvent event,
        @Header("kafka_receivedTimestamp") long timestamp
    ) {
        // Check if already processed (idempotency)
        if (cache.hasProcessed(emailId, timestamp)) {
            log.info("Skipping duplicate message: {}", emailId);
            return;
        }
        
        try {
            // Process the message
            processEmail(event);
            
            // Mark as processed
            cache.markProcessed(emailId, timestamp);
            
        } catch (RetryableException e) {
            // Let Kafka retry
            throw e;
        } catch (Exception e) {
            // Send to DLQ
            sendToDeadLetterQueue(emailId, event, e);
        }
    }
}
```

#### Kafka Streams for Real-time Analytics
```java
@Factory
public class ThreatAnalyticsStream {
    
    @Singleton
    @Bean
    public KafkaStreams threatAnalyticsStream(
        @Value("${kafka.bootstrap.servers}") String bootstrapServers
    ) {
        Properties props = new Properties();
        props.put(StreamsConfig.APPLICATION_ID_CONFIG, "threat-analytics");
        props.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        
        StreamsBuilder builder = new StreamsBuilder();
        
        // Stream processing topology
        KStream<String, ThreatEvent> threats = builder.stream("threat-detected");
        
        // Window aggregation for threat trends
        KTable<Windowed<String>, Long> threatCounts = threats
            .selectKey((k, v) -> v.getThreatType())
            .groupByKey()
            .windowedBy(TimeWindows.of(Duration.ofMinutes(5)))
            .count(Materialized.as("threat-counts-store"));
        
        // Alert on high threat rates
        threatCounts.toStream()
            .filter((window, count) -> count > 100)
            .to("high-threat-alerts");
        
        return new KafkaStreams(builder.build(), props);
    }
}
```

### 2. Advanced Database Patterns

#### CQRS Implementation
```java
// Command side - Write model
@Repository
public interface EmailCommandRepository extends CrudRepository<Email, UUID> {
    // Write operations only
}

// Query side - Read model
@Repository  
public interface EmailQueryRepository {
    @Query(value = """
        SELECT e.*, 
               t.threat_score,
               t.threat_types,
               i.incident_id
        FROM emails e
        LEFT JOIN threat_analysis t ON e.id = t.email_id
        LEFT JOIN incidents i ON e.id = i.email_id
        WHERE e.received_at > :startDate
        ORDER BY t.threat_score DESC
        """, nativeQuery = true)
    List<EmailThreatView> findRecentThreats(@Param("startDate") Instant startDate);
}

// Event sourcing for audit trail
@Entity
@Table(name = "email_events")
public class EmailEvent {
    @Id
    @GeneratedValue
    private Long sequenceId;
    
    private UUID emailId;
    private String eventType;
    private String eventData;
    private Instant occurredAt;
    private String userId;
}
```

#### Database Migration with Flyway
```sql
-- V1__create_email_tables.sql
CREATE TABLE emails (
    id UUID PRIMARY KEY,
    sender VARCHAR(255) NOT NULL,
    recipient VARCHAR(255) NOT NULL,
    subject TEXT,
    body TEXT,
    status VARCHAR(50) NOT NULL,
    threat_score DECIMAL(3,2),
    received_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_emails_sender ON emails(sender);
CREATE INDEX idx_emails_status ON emails(status);
CREATE INDEX idx_emails_threat_score ON emails(threat_score) WHERE threat_score > 0.5;

-- V2__add_partitioning.sql
-- Partition by month for better performance
CREATE TABLE emails_2024_01 PARTITION OF emails
    FOR VALUES FROM ('2024-01-01') TO ('2024-02-01');
```

### 3. Advanced Security Implementation

#### JWT with Refresh Tokens
```java
@Controller("/api/v1/auth")
public class AuthController {
    
    @Post("/login")
    public LoginResponse login(@Body @Valid LoginRequest request) {
        // Authenticate user
        User user = authService.authenticate(
            request.getEmail(), 
            request.getPassword()
        );
        
        // Generate tokens
        String accessToken = jwtGenerator.generateAccessToken(user);
        String refreshToken = jwtGenerator.generateRefreshToken(user);
        
        // Store refresh token
        refreshTokenRepository.save(
            new RefreshToken(refreshToken, user.getId(), 
                Instant.now().plus(7, ChronoUnit.DAYS))
        );
        
        return new LoginResponse(accessToken, refreshToken);
    }
    
    @Post("/refresh")
    public TokenResponse refresh(@Body RefreshRequest request) {
        RefreshToken stored = refreshTokenRepository
            .findByToken(request.getRefreshToken())
            .orElseThrow(() -> new UnauthorizedException());
            
        if (stored.isExpired()) {
            throw new UnauthorizedException("Refresh token expired");
        }
        
        String newAccessToken = jwtGenerator.generateAccessToken(
            userRepository.findById(stored.getUserId()).get()
        );
        
        return new TokenResponse(newAccessToken);
    }
}
```

#### API Rate Limiting with Redis
```java
@Singleton
@Interceptor
public class RateLimitInterceptor {
    
    private final RedisClient redisClient;
    private static final int MAX_REQUESTS = 100;
    private static final Duration WINDOW = Duration.ofMinutes(1);
    
    @Override
    public Object intercept(InvocationContext context) {
        HttpRequest<?> request = getRequest(context);
        String clientId = extractClientId(request);
        
        String key = "rate_limit:" + clientId;
        
        return redisClient.connect()
            .reactive()
            .eval(
                """
                local current = redis.call('incr', KEYS[1])
                if current == 1 then
                    redis.call('expire', KEYS[1], ARGV[1])
                end
                return current
                """,
                ScriptOutputType.INTEGER,
                new String[]{key},
                String.valueOf(WINDOW.getSeconds())
            )
            .flatMap(count -> {
                if (count > MAX_REQUESTS) {
                    return Mono.error(new RateLimitExceededException());
                }
                return Mono.fromCallable(() -> context.proceed());
            });
    }
}
```

### 4. Observability and Monitoring

#### Distributed Tracing with OpenTelemetry
```java
@Singleton
public class TracingConfiguration {
    
    @Bean
    public OpenTelemetry openTelemetry() {
        Resource resource = Resource.getDefault()
            .merge(Resource.create(Attributes.of(
                ResourceAttributes.SERVICE_NAME, "email-ingestion-service",
                ResourceAttributes.SERVICE_VERSION, "1.0.0"
            )));
            
        SdkTracerProvider tracerProvider = SdkTracerProvider.builder()
            .addSpanProcessor(BatchSpanProcessor.builder(
                OtlpGrpcSpanExporter.builder()
                    .setEndpoint("http://jaeger:4317")
                    .build()
            ).build())
            .setResource(resource)
            .build();
            
        return OpenTelemetrySdk.builder()
            .setTracerProvider(tracerProvider)
            .setPropagators(ContextPropagators.create(
                W3CTraceContextPropagator.getInstance()
            ))
            .buildAndRegisterGlobal();
    }
}

// Usage in service
@Singleton
public class EmailServiceWithTracing {
    
    private final Tracer tracer;
    
    public Mono<EmailResponse> processEmail(EmailRequest request) {
        Span span = tracer.spanBuilder("process-email")
            .setAttribute("email.sender", request.getSender())
            .setAttribute("email.size", request.getBody().length())
            .startSpan();
            
        try (Scope scope = span.makeCurrent()) {
            // Process email
            return doProcess(request)
                .doOnSuccess(response -> {
                    span.setAttribute("email.id", response.getId());
                    span.setStatus(StatusCode.OK);
                })
                .doOnError(error -> {
                    span.recordException(error);
                    span.setStatus(StatusCode.ERROR);
                })
                .doFinally(signal -> span.end());
        }
    }
}
```

#### Custom Prometheus Metrics
```java
@Singleton
public class EmailMetrics {
    
    private final Counter emailsProcessed;
    private final Histogram processingDuration;
    private final Gauge queueSize;
    
    public EmailMetrics(MeterRegistry registry) {
        this.emailsProcessed = Counter.builder("emails.processed")
            .description("Total emails processed")
            .tag("service", "ingestion")
            .register(registry);
            
        this.processingDuration = Histogram.builder("email.processing.duration")
            .description("Email processing duration in seconds")
            .sla(Duration.ofMillis(100), Duration.ofMillis(500), Duration.ofSeconds(1))
            .register(registry);
            
        this.queueSize = Gauge.builder("email.queue.size", this, EmailMetrics::getCurrentQueueSize)
            .description("Current email queue size")
            .register(registry);
    }
    
    public void recordProcessing(Runnable process) {
        Timer.Sample sample = Timer.start();
        try {
            process.run();
            emailsProcessed.increment();
        } finally {
            sample.stop(processingDuration);
        }
    }
}
```

### 5. Testing Strategies

#### Contract Testing with Pact
```java
@PactTestFor(providerName = "threat-analysis-service")
@MicronautTest
public class EmailIngestionPactTest {
    
    @Pact(consumer = "email-ingestion-service")
    public RequestResponsePact createPact(PactDslWithProvider builder) {
        return builder
            .given("An email needs threat analysis")
            .uponReceiving("A scan request")
            .path("/api/v1/scan")
            .method("POST")
            .body("""
                {
                    "emailId": "123e4567-e89b-12d3-a456-426614174000",
                    "content": "suspicious content"
                }
                """)
            .willRespondWith()
            .status(200)
            .body("""
                {
                    "threatScore": 0.85,
                    "threats": ["phishing", "malware"]
                }
                """)
            .toPact();
    }
}
```

#### Load Testing with Gatling
```scala
class EmailIngestionLoadTest extends Simulation {
  
  val httpProtocol = http
    .baseUrl("http://localhost:8080")
    .acceptHeader("application/json")
    .contentTypeHeader("application/json")
    
  val emailFeeder = csv("emails.csv").random
  
  val scn = scenario("Email Processing Load Test")
    .feed(emailFeeder)
    .exec(http("Submit Email")
      .post("/api/v1/emails")
      .body(StringBody("""
        {
          "sender": "${sender}",
          "recipient": "${recipient}",
          "subject": "${subject}",
          "body": "${body}"
        }
      """)).asJson
      .check(status.is(201))
      .check(jsonPath("$.id").saveAs("emailId"))
    )
    .pause(1)
    .exec(http("Check Status")
      .get("/api/v1/emails/${emailId}")
      .check(status.is(200))
    )
    
  setUp(
    scn.inject(
      rampUsersPerSec(10) to 100 during (30 seconds),
      constantUsersPerSec(100) during (60 seconds),
      rampUsersPerSec(100) to 10 during (30 seconds)
    )
  ).protocols(httpProtocol)
   .assertions(
     global.responseTime.max.lt(2000),
     global.successfulRequests.percent.gt(99)
   )
}
```
