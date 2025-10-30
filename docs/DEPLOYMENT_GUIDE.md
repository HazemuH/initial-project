# Deployment Guide - BIOMEDILAB API

## Table of Contents
1. [Deployment Overview](#deployment-overview)
2. [Environment Setup](#environment-setup)
3. [Docker Deployment](#docker-deployment)
4. [Kubernetes Deployment](#kubernetes-deployment)
5. [Cloud Deployment](#cloud-deployment)
6. [Database Migration](#database-migration)
7. [Configuration Management](#configuration-management)
8. [Monitoring Setup](#monitoring-setup)
9. [Backup and Recovery](#backup-and-recovery)
10. [Troubleshooting](#troubleshooting)

## Deployment Overview

> Last updated: August 2025

### Architecture Components
```
┌─────────────────────────────────────────────────────────┐
│                   Load Balancer                          │
│                 (NGINX/HAProxy/ALB)                      │
└─────────────────────────────────────────────────────────┘
                            │
        ┌───────────────────┴───────────────────┐
        │                                       │
┌───────────────┐                     ┌───────────────┐
│   Gateway     │                     │   Gateway     │
│  Instance 1   │                     │  Instance 2   │
└───────────────┘                     └───────────────┘
        │                                       │
        └───────────────────┬───────────────────┘
                            │
┌─────────────────────────────────────────────────────────┐
│                    Data Layer                            │
├─────────────┬─────────────┬─────────────┬──────────────┤
│ PostgreSQL  │    Redis    │  RabbitMQ   │     LDAP     │
│  (Primary)  │  (Cluster)  │  (Cluster)  │   (Server)   │
└─────────────┴─────────────┴─────────────┴──────────────┘
```

### Deployment Checklist
- [ ] Infrastructure provisioned
- [ ] Security groups configured
- [ ] SSL certificates ready
- [ ] Database initialized
- [ ] Environment variables set
- [ ] Monitoring configured
- [ ] Backup strategy implemented
- [ ] Rollback plan prepared

## Environment Setup

### System Requirements
| Component | Development | Staging | Production |
|-----------|-------------|---------|------------|
| CPU | 2 cores | 4 cores | 8 cores |
| RAM | 4 GB | 8 GB | 16 GB |
| Storage | 20 GB | 50 GB | 100 GB |
| Java | OpenJDK 21 | OpenJDK 21 | OpenJDK 21 |
| OS | Ubuntu 20.04+ | Ubuntu 20.04+ | Ubuntu 20.04+ |

### Environment Variables
```bash
# Application
export SPRING_PROFILES_ACTIVE=prod
export SERVER_PORT=8080
export MANAGEMENT_PORT=8081

# Database
export DB_HOST=postgres.internal
export DB_PORT=5432
export DB_NAME=biomedilab_api
export DB_USERNAME=biomedilab_user
export DB_PASSWORD=<secure_password>

# Redis
export REDIS_HOST=redis.internal
export REDIS_PORT=6379
export REDIS_PASSWORD=<secure_password>

# RabbitMQ
export RABBITMQ_HOST=rabbitmq.internal
export RABBITMQ_PORT=5672
export RABBITMQ_USERNAME=biomedilab_user
export RABBITMQ_PASSWORD=<secure_password>

# LDAP
export LDAP_URL=ldap://ldap.internal:389
export LDAP_BASE=dc=biomedilab,dc=co,dc=id
export LDAP_USERNAME=cn=admin,dc=biomedilab,dc=co,dc=id
export LDAP_PASSWORD=<secure_password>

# JWT
export JWT_SECRET=<minimum_32_character_secret>
export JWT_ISSUER=biomedilab-api
export JWT_ACCESS_TOKEN_VALIDITY=900
export JWT_REFRESH_TOKEN_VALIDITY=86400

# Security
export ALLOWED_ORIGINS=https://app.biomedilab.co.id
export SESSION_TIMEOUT=1800
export MAX_FAILED_ATTEMPTS=5
```

## Docker Deployment

### Multi-Stage Dockerfile
```dockerfile
# Build stage
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app

# Copy gradle files
COPY gradle gradle
COPY gradlew .
COPY build.gradle .
COPY settings.gradle .

# Download dependencies
RUN ./gradlew dependencies --no-daemon

# Copy source
COPY src src

# Build application
RUN ./gradlew build -x test --no-daemon

# Runtime stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Create user
RUN addgroup -g 1000 spring && \
    adduser -u 1000 -G spring -s /bin/sh -D spring

# Install health check tools
RUN apk add --no-cache curl

# Copy artifact
COPY --from=builder /app/build/libs/*.jar app.jar

# Set ownership
RUN chown -R spring:spring /app

# Switch to non-root user
USER spring:spring

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# Expose ports
EXPOSE 8080 8081

# JVM options
ENV JAVA_OPTS="-XX:+UseContainerSupport \
  -XX:MaxRAMPercentage=75.0 \
  -XX:+UseG1GC \
  -XX:+HeapDumpOnOutOfMemoryError \
  -XX:HeapDumpPath=/tmp"

# Run application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

### Docker Compose
```yaml
version: '3.8'

services:
  gateway:
    build:
      context: .
      dockerfile: Dockerfile
    container_name: biomedilab-api-gateway
    restart: unless-stopped
    ports:
      - "8080:8080"
      - "8081:8081"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - DB_HOST=postgres
      - REDIS_HOST=redis
      - RABBITMQ_HOST=rabbitmq
    depends_on:
      postgres:
        condition: service_healthy
      redis:
        condition: service_healthy
      rabbitmq:
        condition: service_healthy
    networks:
      - biomedilab-network
    volumes:
      - ./logs:/app/logs
      - ./config:/app/config:ro
    deploy:
      resources:
        limits:
          cpus: '2'
          memory: 2G
        reservations:
          cpus: '1'
          memory: 1G

  postgres:
    image: postgres:16-alpine
    container_name: biomedilab-postgres
    restart: unless-stopped
    environment:
      POSTGRES_DB: biomedilab_api
      POSTGRES_USER: biomedilab_user
      POSTGRES_PASSWORD: ${DB_PASSWORD}
      POSTGRES_INITDB_ARGS: "--encoding=UTF-8 --lc-collate=C --lc-ctype=C"
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
      - ./db/init:/docker-entrypoint-initdb.d:ro
    networks:
      - biomedilab-network
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U biomedilab_user -d biomedilab_api"]
      interval: 10s
      timeout: 5s
      retries: 5

  redis:
    image: redis:7-alpine
    container_name: biomedilab-redis
    restart: unless-stopped
    command: >
      redis-server
      --requirepass ${REDIS_PASSWORD}
      --maxmemory 512mb
      --maxmemory-policy allkeys-lru
      --appendonly yes
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    networks:
      - biomedilab-network
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 10s
      timeout: 5s
      retries: 5

  rabbitmq:
    image: rabbitmq:3.12-management-alpine
    container_name: biomedilab-rabbitmq
    restart: unless-stopped
    environment:
      RABBITMQ_DEFAULT_USER: biomedilab_user
      RABBITMQ_DEFAULT_PASS: ${RABBITMQ_PASSWORD}
      RABBITMQ_DEFAULT_VHOST: biomedilab_vhost
    ports:
      - "5672:5672"
      - "15672:15672"
    volumes:
      - rabbitmq_data:/var/lib/rabbitmq
    networks:
      - biomedilab-network
    healthcheck:
      test: ["CMD", "rabbitmq-diagnostics", "ping"]
      interval: 10s
      timeout: 5s
      retries: 5

networks:
  biomedilab-network:
    driver: bridge

volumes:
  postgres_data:
  redis_data:
  rabbitmq_data:
```

## Kubernetes Deployment

### Namespace and ConfigMap
```yaml
apiVersion: v1
kind: Namespace
metadata:
  name: biomedilab-api
---
apiVersion: v1
kind: ConfigMap
metadata:
  name: biomedilab-api-config
  namespace: biomedilab-api
data:
  application.yml: |
    spring:
      profiles:
        active: kubernetes
      datasource:
        url: jdbc:postgresql://postgres-service:5432/biomedilab_api
      redis:
        host: redis-service
        port: 6379
      rabbitmq:
        host: rabbitmq-service
        port: 5672
    management:
      endpoints:
        web:
          exposure:
            include: health,info,metrics,prometheus
```

### Deployment
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: biomedilab-api-gateway
  namespace: biomedilab-api
  labels:
    app: biomedilab-api-gateway
    version: v1
spec:
  replicas: 3
  selector:
    matchLabels:
      app: biomedilab-api-gateway
  template:
    metadata:
      labels:
        app: biomedilab-api-gateway
        version: v1
      annotations:
        prometheus.io/scrape: "true"
        prometheus.io/port: "8081"
        prometheus.io/path: "/actuator/prometheus"
    spec:
      serviceAccountName: biomedilab-api-sa
      securityContext:
        runAsNonRoot: true
        runAsUser: 1000
        fsGroup: 1000
      containers:
      - name: gateway
        image: biomedilab-api-gateway:latest
        imagePullPolicy: Always
        ports:
        - name: http
          containerPort: 8080
          protocol: TCP
        - name: management
          containerPort: 8081
          protocol: TCP
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "kubernetes"
        - name: DB_PASSWORD
          valueFrom:
            secretKeyRef:
              name: biomedilab-api-secrets
              key: db-password
        - name: REDIS_PASSWORD
          valueFrom:
            secretKeyRef:
              name: biomedilab-api-secrets
              key: redis-password
        - name: JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: biomedilab-api-secrets
              key: jwt-secret
        resources:
          requests:
            memory: "1Gi"
            cpu: "500m"
          limits:
            memory: "2Gi"
            cpu: "1000m"
        livenessProbe:
          httpGet:
            path: /actuator/health/liveness
            port: management
          initialDelaySeconds: 120
          periodSeconds: 30
          timeoutSeconds: 5
          failureThreshold: 3
        readinessProbe:
          httpGet:
            path: /actuator/health/readiness
            port: management
          initialDelaySeconds: 30
          periodSeconds: 10
          timeoutSeconds: 5
          failureThreshold: 3
        volumeMounts:
        - name: config
          mountPath: /app/config
          readOnly: true
        - name: logs
          mountPath: /app/logs
      volumes:
      - name: config
        configMap:
          name: biomedilab-api-config
      - name: logs
        emptyDir: {}
```

### Service and Ingress
```yaml
apiVersion: v1
kind: Service
metadata:
  name: biomedilab-api-service
  namespace: biomedilab-api
  labels:
    app: biomedilab-api-gateway
spec:
  type: ClusterIP
  ports:
  - name: http
    port: 80
    targetPort: 8080
  - name: management
    port: 8081
    targetPort: 8081
  selector:
    app: biomedilab-api-gateway
---
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: biomedilab-api-ingress
  namespace: biomedilab-api
  annotations:
    kubernetes.io/ingress.class: nginx
    cert-manager.io/cluster-issuer: letsencrypt-prod
    nginx.ingress.kubernetes.io/ssl-redirect: "true"
    nginx.ingress.kubernetes.io/force-ssl-redirect: "true"
    nginx.ingress.kubernetes.io/proxy-body-size: "10m"
    nginx.ingress.kubernetes.io/rate-limit: "100"
spec:
  tls:
  - hosts:
    - api.biomedilab.co.id
    secretName: biomedilab-api-tls
  rules:
  - host: api.biomedilab.co.id
    http:
      paths:
      - path: /
        pathType: Prefix
        backend:
          service:
            name: biomedilab-api-service
            port:
              number: 80
```

### Horizontal Pod Autoscaler
```yaml
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: biomedilab-api-hpa
  namespace: biomedilab-api
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: biomedilab-api-gateway
  minReplicas: 3
  maxReplicas: 10
  metrics:
  - type: Resource
    resource:
      name: cpu
      target:
        type: Utilization
        averageUtilization: 70
  - type: Resource
    resource:
      name: memory
      target:
        type: Utilization
        averageUtilization: 80
  behavior:
    scaleDown:
      stabilizationWindowSeconds: 300
      policies:
      - type: Percent
        value: 50
        periodSeconds: 60
    scaleUp:
      stabilizationWindowSeconds: 60
      policies:
      - type: Percent
        value: 100
        periodSeconds: 60
```

## Cloud Deployment

### AWS Deployment

#### ECS Task Definition
```json
{
  "family": "biomedilab-api-gateway",
  "networkMode": "awsvpc",
  "requiresCompatibilities": ["FARGATE"],
  "cpu": "1024",
  "memory": "2048",
  "containerDefinitions": [
    {
      "name": "gateway",
      "image": "your-ecr-repo/biomedilab-api-gateway:latest",
      "portMappings": [
        {
          "containerPort": 8080,
          "protocol": "tcp"
        }
      ],
      "environment": [
        {
          "name": "SPRING_PROFILES_ACTIVE",
          "value": "aws"
        }
      ],
      "secrets": [
        {
          "name": "DB_PASSWORD",
          "valueFrom": "arn:aws:secretsmanager:region:account:secret:biomedilab-api/db-password"
        },
        {
          "name": "JWT_SECRET",
          "valueFrom": "arn:aws:secretsmanager:region:account:secret:biomedilab-api/jwt-secret"
        }
      ],
      "logConfiguration": {
        "logDriver": "awslogs",
        "options": {
          "awslogs-group": "/ecs/biomedilab-api-gateway",
          "awslogs-region": "ap-southeast-1",
          "awslogs-stream-prefix": "ecs"
        }
      },
      "healthCheck": {
        "command": ["CMD-SHELL", "curl -f http://localhost:8080/actuator/health || exit 1"],
        "interval": 30,
        "timeout": 5,
        "retries": 3,
        "startPeriod": 120
      }
    }
  ]
}
```

#### CloudFormation Template
```yaml
AWSTemplateFormatVersion: '2010-09-09'
Description: 'BIOMEDILAB API Infrastructure'

Parameters:
  Environment:
    Type: String
    Default: production
    AllowedValues: [development, staging, production]

Resources:
  # VPC
  VPC:
    Type: AWS::EC2::VPC
    Properties:
      CidrBlock: 10.0.0.0/16
      EnableDnsHostnames: true
      EnableDnsSupport: true
      Tags:
        - Key: Name
          Value: !Sub biomedilab-api-${Environment}-vpc

  # RDS PostgreSQL
  Database:
    Type: AWS::RDS::DBInstance
    Properties:
      DBInstanceIdentifier: !Sub biomedilab-api-${Environment}-db
      DBName: biomedilab_api
      Engine: postgres
      EngineVersion: '16.1'
      DBInstanceClass: db.t3.large
      AllocatedStorage: 100
      StorageType: gp3
      StorageEncrypted: true
      MasterUsername: biomedilab_user
      MasterUserPassword: !Ref DBPassword
      VPCSecurityGroups:
        - !Ref DatabaseSecurityGroup
      DBSubnetGroupName: !Ref DBSubnetGroup
      BackupRetentionPeriod: 30
      PreferredBackupWindow: "03:00-04:00"
      PreferredMaintenanceWindow: "sun:04:00-sun:05:00"
      EnableCloudwatchLogsExports:
        - postgresql

  # ElastiCache Redis
  RedisCluster:
    Type: AWS::ElastiCache::CacheCluster
    Properties:
      CacheClusterId: !Sub biomedilab-api-${Environment}-redis
      Engine: redis
      EngineVersion: '7.0'
      CacheNodeType: cache.r6g.large
      NumCacheNodes: 1
      CacheSubnetGroupName: !Ref RedisSubnetGroup
      VpcSecurityGroupIds:
        - !Ref RedisSecurityGroup
      SnapshotRetentionLimit: 7
      PreferredMaintenanceWindow: "sun:05:00-sun:06:00"

  # Application Load Balancer
  LoadBalancer:
    Type: AWS::ElasticLoadBalancingV2::LoadBalancer
    Properties:
      Name: !Sub biomedilab-api-${Environment}-alb
      Type: application
      Scheme: internet-facing
      SecurityGroups:
        - !Ref LoadBalancerSecurityGroup
      Subnets:
        - !Ref PublicSubnet1
        - !Ref PublicSubnet2
      Tags:
        - Key: Name
          Value: !Sub biomedilab-api-${Environment}-alb
```

### Azure Deployment

#### Container Instances
```json
{
  "$schema": "https://schema.management.azure.com/schemas/2019-04-01/deploymentTemplate.json#",
  "contentVersion": "1.0.0.0",
  "parameters": {
    "containerGroupName": {
      "type": "string",
      "defaultValue": "biomedilab-api-gateway"
    }
  },
  "resources": [
    {
      "type": "Microsoft.ContainerInstance/containerGroups",
      "apiVersion": "2021-09-01",
      "name": "[parameters('containerGroupName')]",
      "location": "[resourceGroup().location]",
      "properties": {
        "containers": [
          {
            "name": "gateway",
            "properties": {
              "image": "your-acr.azurecr.io/biomedilab-api-gateway:latest",
              "ports": [
                {
                  "port": 8080,
                  "protocol": "TCP"
                }
              ],
              "resources": {
                "requests": {
                  "memoryInGB": 2,
                  "cpu": 1
                }
              },
              "environmentVariables": [
                {
                  "name": "SPRING_PROFILES_ACTIVE",
                  "value": "azure"
                }
              ]
            }
          }
        ],
        "osType": "Linux",
        "ipAddress": {
          "type": "Public",
          "ports": [
            {
              "port": 8080,
              "protocol": "TCP"
            }
          ]
        }
      }
    }
  ]
}
```

## Database Migration

### Flyway Configuration
```yaml
spring:
  flyway:
    enabled: true
    baseline-on-migrate: true
    baseline-version: 0
    locations:
      - classpath:db/migration/DDL
      - classpath:db/migration/DML
      - classpath:db/migration/Repeatable
    placeholders:
      superadmin_username: ${SUPERADMIN_USERNAME:superadmin}
      superadmin_email: ${SUPERADMIN_EMAIL:admin@biomedilab.co.id}
      superadmin_password_hash: ${SUPERADMIN_PASSWORD_HASH}
```

### Migration Scripts
```sql
-- V1_0__create_users_table.sql
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_status ON users(status);

-- V2_0__create_sessions_table.sql
CREATE TABLE user_sessions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id),
    session_id VARCHAR(255) UNIQUE NOT NULL,
    access_token TEXT,
    refresh_token TEXT,
    ip_address INET,
    user_agent TEXT,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_session_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_sessions_user_id ON user_sessions(user_id);
CREATE INDEX idx_sessions_session_id ON user_sessions(session_id);
CREATE INDEX idx_sessions_expires_at ON user_sessions(expires_at);
```

### Migration Execution
```bash
# Run migrations
./gradlew flywayMigrate

# Validate migrations
./gradlew flywayValidate

# Show migration info
./gradlew flywayInfo

# Repair migrations (use with caution)
./gradlew flywayRepair

# Clean database (DANGER: removes all objects)
# ./gradlew flywayClean
```

## Configuration Management

### Spring Cloud Config
```yaml
# bootstrap.yml
spring:
  application:
    name: biomedilab-api-gateway
  cloud:
    config:
      uri: http://config-server:8888
      fail-fast: true
      retry:
        initial-interval: 1000
        max-attempts: 6
        max-interval: 2000
        multiplier: 1.1
```

### Vault Integration
```java
@Configuration
@EnableConfigurationProperties
public class VaultConfig {
    
    @Bean
    public VaultTemplate vaultTemplate() {
        VaultEndpoint endpoint = VaultEndpoint.from(URI.create(vaultUrl));
        
        ClientAuthentication authentication = new TokenAuthentication(vaultToken);
        
        return new VaultTemplate(endpoint, authentication);
    }
    
    @Bean
    public PropertySource<?> vaultPropertySource(VaultTemplate vaultTemplate) {
        return new VaultPropertySource(vaultTemplate, "secret/biomedilab-api");
    }
}
```

### Environment-Specific Configs
```yaml
# application-dev.yml
logging:
  level:
    com.biomedilab: DEBUG
    org.springframework.security: DEBUG

# application-prod.yml
logging:
  level:
    com.biomedilab: INFO
    org.springframework.security: WARN
    
server:
  compression:
    enabled: true
    mime-types: application/json,application/xml,text/html,text/xml,text/plain
```

## Monitoring Setup

### Prometheus Configuration
```yaml
# prometheus.yml
global:
  scrape_interval: 15s
  evaluation_interval: 15s

scrape_configs:
  - job_name: 'biomedilab-api-gateway'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['gateway-1:8081', 'gateway-2:8081']
    relabel_configs:
      - source_labels: [__address__]
        target_label: instance
        regex: '([^:]+):.*'
```

### Grafana Dashboard
```json
{
  "dashboard": {
    "title": "BIOMEDILAB API Gateway",
    "panels": [
      {
        "title": "Request Rate",
        "targets": [
          {
            "expr": "rate(http_server_requests_seconds_count[5m])",
            "legendFormat": "{{method}} {{uri}}"
          }
        ]
      },
      {
        "title": "Response Time",
        "targets": [
          {
            "expr": "http_server_requests_seconds{quantile=\"0.99\"}",
            "legendFormat": "p99 {{method}} {{uri}}"
          }
        ]
      },
      {
        "title": "Error Rate",
        "targets": [
          {
            "expr": "rate(http_server_requests_seconds_count{status=~\"5..\"}[5m])",
            "legendFormat": "5xx errors"
          }
        ]
      }
    ]
  }
}
```

### ELK Stack Setup
```yaml
# logstash.conf
input {
  beats {
    port => 5044
  }
}

filter {
  if [fields][service] == "biomedilab-api" {
    json {
      source => "message"
    }
    
    date {
      match => [ "timestamp", "ISO8601" ]
    }
    
    mutate {
      add_field => {
        "environment" => "%{[fields][environment]}"
        "instance" => "%{[fields][instance]}"
      }
    }
  }
}

output {
  elasticsearch {
    hosts => ["elasticsearch:9200"]
    index => "biomedilab-api-%{+YYYY.MM.dd}"
  }
}
```

## Backup and Recovery

### Database Backup
```bash
#!/bin/bash
# backup-database.sh

TIMESTAMP=$(date +%Y%m%d_%H%M%S)
BACKUP_DIR="/backup/postgres"
DB_NAME="biomedilab_api"

# Create backup
pg_dump -h $DB_HOST -U $DB_USER -d $DB_NAME -Fc -f "$BACKUP_DIR/biomedilab_api_$TIMESTAMP.dump"

# Encrypt backup
gpg --encrypt --recipient backup@biomedilab.co.id "$BACKUP_DIR/biomedilab_api_$TIMESTAMP.dump"

# Upload to S3
aws s3 cp "$BACKUP_DIR/biomedilab_api_$TIMESTAMP.dump.gpg" "s3://biomedilab-api-backups/postgres/"

# Cleanup old backups
find $BACKUP_DIR -name "*.dump*" -mtime +30 -delete
```

### Application State Backup
```bash
#!/bin/bash
# backup-application.sh

# Redis backup
redis-cli --rdb /backup/redis/dump.rdb
aws s3 cp /backup/redis/dump.rdb "s3://biomedilab-api-backups/redis/dump_$(date +%Y%m%d).rdb"

# Configuration backup
tar -czf /backup/config/config_$(date +%Y%m%d).tar.gz /app/config
aws s3 cp /backup/config/config_$(date +%Y%m%d).tar.gz "s3://biomedilab-api-backups/config/"
```

### Disaster Recovery
```bash
#!/bin/bash
# disaster-recovery.sh

# Restore database
LATEST_BACKUP=$(aws s3 ls s3://biomedilab-api-backups/postgres/ | sort | tail -n 1 | awk '{print $4}')
aws s3 cp "s3://biomedilab-api-backups/postgres/$LATEST_BACKUP" /tmp/
gpg --decrypt /tmp/$LATEST_BACKUP > /tmp/restore.dump
pg_restore -h $DB_HOST -U $DB_USER -d $DB_NAME -c /tmp/restore.dump

# Restore Redis
LATEST_REDIS=$(aws s3 ls s3://biomedilab-api-backups/redis/ | sort | tail -n 1 | awk '{print $4}')
aws s3 cp "s3://biomedilab-api-backups/redis/$LATEST_REDIS" /tmp/dump.rdb
redis-cli --rdb /tmp/dump.rdb

# Restart applications
kubectl rollout restart deployment/biomedilab-api-gateway -n biomedilab-api
```

## Troubleshooting

### Common Issues

#### Application Won't Start
```bash
# Check logs
kubectl logs -f deployment/biomedilab-api-gateway -n biomedilab-api

# Check events
kubectl get events -n biomedilab-api --sort-by='.lastTimestamp'

# Describe pod
kubectl describe pod <pod-name> -n biomedilab-api
```

#### Database Connection Issues
```bash
# Test connection
psql -h postgres-service -U biomedilab_user -d biomedilab_api -c "SELECT 1"

# Check service
kubectl get svc postgres-service -n biomedilab-api

# Check endpoints
kubectl get endpoints postgres-service -n biomedilab-api
```

#### Memory Issues
```bash
# Check memory usage
kubectl top pods -n biomedilab-api

# Get heap dump
kubectl exec <pod-name> -n biomedilab-api -- jmap -dump:format=b,file=/tmp/heap.bin 1
kubectl cp <pod-name>:/tmp/heap.bin ./heap.bin -n biomedilab-api

# Analyze with Eclipse MAT or similar tool
```

### Performance Tuning

#### JVM Options
```bash
# Optimized JVM flags
JAVA_OPTS="-server \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -XX:+UseStringDeduplication \
  -XX:+ParallelRefProcEnabled \
  -XX:MaxRAMPercentage=75.0 \
  -XX:InitialRAMPercentage=50.0 \
  -XX:+HeapDumpOnOutOfMemoryError \
  -XX:HeapDumpPath=/tmp \
  -XX:+ExitOnOutOfMemoryError \
  -Djava.security.egd=file:/dev/./urandom \
  -Dfile.encoding=UTF-8 \
  -Duser.timezone=UTC"
```

#### Database Tuning
```sql
-- Connection pool optimization
ALTER SYSTEM SET max_connections = 200;
ALTER SYSTEM SET shared_buffers = '4GB';
ALTER SYSTEM SET effective_cache_size = '12GB';
ALTER SYSTEM SET work_mem = '16MB';
ALTER SYSTEM SET maintenance_work_mem = '256MB';

-- Query optimization
CREATE INDEX CONCURRENTLY idx_users_created_at ON users(created_at);
CREATE INDEX CONCURRENTLY idx_sessions_user_expires ON user_sessions(user_id, expires_at);
```

---

**Version**: 1.0.0  
**Last Updated**: November 2024  
**Maintained By**: Biomedilab DevOps Team 