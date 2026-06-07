# Crop Deal Microservices - Deployment & Operations Guide

## Quick Reference

| Document | Purpose |
|----------|---------|
| [DESIGN_DIAGRAMS.md](DESIGN_DIAGRAMS.md) | Visual architecture, use cases, sequence, ER diagrams |
| [TECHNICAL_DESIGN_DOCUMENT.md](TECHNICAL_DESIGN_DOCUMENT.md) | Complete system design, patterns, implementation details |
| [API_REFERENCE.md](API_REFERENCE.md) | All API endpoints with request/response examples |
| [DEPLOYMENT_GUIDE.md](DEPLOYMENT_GUIDE.md) | Deployment procedures and operations (this doc) |

---

## System Architecture Overview

### High-Level Picture
```
┌──────────────────────────────────────────┐
│         Client Layer                     │
│  (Web, Mobile, Desktop Apps)             │
└──────────────────┬───────────────────────┘
                   │
┌──────────────────┴───────────────────────┐
│         API Gateway (8080)               │
│    JWT Validation + Service Routing      │
└──────────────────┬───────────────────────┘
                   │
        ┌──────────┼──────────┬──────────┬──────────────┐
        │          │          │          │              │
    ┌───▼──┐ ┌────▼────┐ ┌────▼────┐ ┌──▼────┐ ┌──────▼─────┐
    │Auth  │ │Farmer   │ │Dealer   │ │Trans  │ │Admin      │
    │Svc   │ │Service  │ │Service  │ │Service│ │Service    │
    │8085  │ │8081     │ │8082     │ │8083   │ │8084       │
    └───┬──┘ └───┬────┘ └────┬────┘ └──┬────┘ └───┬───────┘
        │        │           │         │          │
        └────────┼───────────┼─────────┼──────────┘
                 │           │         │
            ┌────▼───────────▼─────────▼─────┐
            │ Eureka Service Discovery (8761)│
            └────────────────────────────────┘
                 │           │         │
         ┌───────▼────┐ ┌────▼────┐ ┌─▼────────┐
         │MySQL DBs   │ │RabbitMQ │ │Redis     │
         │(5 total)   │ │(5672)   │ │(6379)    │
         └────────────┘ └─────────┘ └──────────┘
```

---

## Environment Setup

### 1. Local Development Setup

#### Prerequisites
```bash
# Check Java version (must be 17+)
java -version
> openjdk version "17.0.1" 2021-10-19

# Check Maven version (must be 3.6.3+)
mvn --version
> Apache Maven 3.9.9

# Verify MySQL is installed and running
mysql --version
> mysql  Ver 8.0.23 for Linux

# Verify RabbitMQ is installed and running
rabbitmq-plugins list | grep enabled
```

#### Database Setup
```bash
# Login to MySQL
mysql -u root -p
# Enter password: Praneeth@123

# Create databases
CREATE DATABASE authdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE farmerdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE dealerdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE transactiondb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE admindb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# Verify databases created
SHOW DATABASES;

# Exit MySQL
EXIT;
```

#### RabbitMQ Setup
```bash
# Verify RabbitMQ is running
sudo systemctl status rabbitmq-server

# Access Management Console
# URL: http://localhost:15672
# Default User: guest / Password: guest

# Create virtual host (optional, for multi-tenancy)
sudo rabbitmqctl add_vhost cropdeal
sudo rabbitmqctl set_permissions -p cropdeal guest ".*" ".*" ".*"
```

#### Build Configuration
```bash
# From project root
mvn clean install -DskipTests

# Build specific service
mvn clean package -pl auth-service -DskipTests

# Build all with tests
mvn clean install

# Build with code coverage
mvn clean install jacoco:report
```

---

## Local Development - Running Services

### Option 1: Run All Services (Parallel - Recommended)

```bash
# Terminal 1: Eureka Server
cd c:\Users\saiprane\project
mvn -pl eureka-server spring-boot:run

# Wait 15 seconds for Eureka to start fully
# Check: http://localhost:8761/eureka/web

# Terminal 2: Auth Service
mvn -pl auth-service spring-boot:run

# Terminal 3: API Gateway
mvn -pl api-gateway spring-boot:run

# Terminal 4: Farmer Service
mvn -pl farmer-service spring-boot:run

# Terminal 5: Dealer Service
mvn -pl dealer-service spring-boot:run

# Terminal 6: Transaction Service
mvn -pl transaction-service spring-boot:run

# Terminal 7: Admin Service
mvn -pl admin-service spring-boot:run

# All services should now be running
```

### Option 2: Run Using PowerShell Script

```powershell
# Use the run-project.ps1 script if available
.\run-project.ps1
```

### Option 3: Docker Compose (Recommended for Staging)

```bash
# Start all services with dependencies
docker-compose up -d

# Check service status
docker-compose ps

# View logs
docker-compose logs -f api-gateway

# Stop all services
docker-compose down -v
```

---

## Service Startup Order

```
1. MySQL (prerequisite)
   ↓
2. RabbitMQ (prerequisite)
   ↓
3. Eureka Server (port 8761) - waits 2 minutes before ready
   ↓
4. Auth Service (port 8085) - registers with Eureka
5. API Gateway (port 8080) - registers with Eureka
6. Farmer Service (port 8081) - registers with Eureka
7. Dealer Service (port 8082) - registers with Eureka
8. Transaction Service (port 8083) - registers with Eureka
9. Admin Service (port 8084) - registers with Eureka
   ↓
All services ready to accept requests via API Gateway
```

**Important:** Steps 4-9 can be started in parallel once Eureka is ready.

---

## Verification Checklist

After starting all services, verify health:

### 1. Eureka Dashboard
```
URL: http://localhost:8761
Expected: Dashboard showing 6 registered instances
- auth-service (8085)
- api-gateway (8080)
- farmer-service (8081)
- dealer-service (8082)
- transaction-service (8083)
- admin-service (8084)
```

### 2. API Gateway Health
```bash
curl http://localhost:8080/actuator/health

Response: 
{
  "status": "UP"
}
```

### 3. Test Authentication Endpoint
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@cropdeal.com",
    "password": "Admin@123"
  }'

Response should contain JWT token
```

### 4. Swagger API Docs
```
- auth-service: http://localhost:8085/swagger-ui.html
- farmer-service: http://localhost:8081/swagger-ui.html
- dealer-service: http://localhost:8082/swagger-ui.html
- transaction-service: http://localhost:8083/swagger-ui.html
- admin-service: http://localhost:8084/swagger-ui.html
```

---

## Testing the System

### Test Data Setup

```bash
# 1. Register a Farmer
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "farmer1@example.com",
    "password": "Farmer@123",
    "role": "FARMER"
  }'

# Save the userId from response

# 2. Register a Dealer
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "dealer1@example.com",
    "password": "Dealer@123",
    "role": "DEALER"
  }'

# Save the userId from response

# 3. Login as Farmer (get JWT token)
FARMER_TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "farmer1@example.com",
    "password": "Farmer@123"
  }' | jq -r '.token')

# 4. Create Farmer Profile
curl -X POST http://localhost:8080/api/farmers \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $FARMER_TOKEN" \
  -d '{
    "name": "Rajesh Kumar",
    "location": "Punjab",
    "contactNumber": "+91-9876543210"
  }'

# 5. Publish a Crop
curl -X POST http://localhost:8080/api/crops \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $FARMER_TOKEN" \
  -d '{
    "farmerId": "<farmerId>",
    "cropName": "Basmati Rice",
    "type": "RICE",
    "pricePerUnit": 45.50,
    "quantity": 1000,
    "unit": "KG"
  }'

# 6. Login as Dealer and make payment flow...
```

---

## Production Deployment

### 1. Docker Build

```bash
# Build Docker images for all services
docker build -f auth-service/Dockerfile -t cropdeal/auth-service:v1.0.0 .
docker build -f farmer-service/Dockerfile -t cropdeal/farmer-service:v1.0.0 .
docker build -f dealer-service/Dockerfile -t cropdeal/dealer-service:v1.0.0 .
docker build -f transaction-service/Dockerfile -t cropdeal/transaction-service:v1.0.0 .
docker build -f admin-service/Dockerfile -t cropdeal/admin-service:v1.0.0 .
docker build -f api-gateway/Dockerfile -t cropdeal/api-gateway:v1.0.0 .
docker build -f eureka-server/Dockerfile -t cropdeal/eureka-server:v1.0.0 .

# Push to container registry
docker push cropdeal/auth-service:v1.0.0
# Repeat for all services
```

### 2. Kubernetes Deployment

```bash
# Create namespace
kubectl create namespace cropdeal

# Create ConfigMap for environment variables
kubectl apply -f k8s/configmap.yml -n cropdeal

# Create Secrets for sensitive data
kubectl apply -f k8s/secrets.yml -n cropdeal

# Deploy databases
kubectl apply -f k8s/mysql-statefulset.yml -n cropdeal
kubectl apply -f k8s/rabbitmq-statefulset.yml -n cropdeal

# Deploy services
kubectl apply -f k8s/eureka-deployment.yml -n cropdeal
kubectl apply -f k8s/auth-deployment.yml -n cropdeal
kubectl apply -f k8s/api-gateway-deployment.yml -n cropdeal
kubectl apply -f k8s/farmer-deployment.yml -n cropdeal
kubectl apply -f k8s/dealer-deployment.yml -n cropdeal
kubectl apply -f k8s/transaction-deployment.yml -n cropdeal
kubectl apply -f k8s/admin-deployment.yml -n cropdeal

# Create Ingress
kubectl apply -f k8s/ingress.yml -n cropdeal

# Verify deployments
kubectl get deployments -n cropdeal
kubectl get pods -n cropdeal
```

### 3. AWS Deployment

```bash
# Using AWS ECS
docker push cropdeal/auth-service:v1.0.0 <aws-ecr-url>/auth-service

# Register ECS task definition
aws ecs register-task-definition --cli-input-json file://task-definition.json

# Create ECS service
aws ecs create-service \
  --cluster cropdeal-cluster \
  --service-name auth-service \
  --task-definition auth-service:1

# Scale service
aws ecs update-service \
  --cluster cropdeal-cluster \
  --service auth-service \
  --desired-count 3
```

---

## Monitoring & Troubleshooting

### 1. Health Checks

```bash
# General health
curl http://localhost:8080/actuator/health
curl http://localhost:8085/actuator/health

# Liveness (for Kubernetes)
curl http://localhost:8080/actuator/health/liveness

# Readiness (for Kubernetes)
curl http://localhost:8080/actuator/health/readiness

# Service metrics
curl http://localhost:8080/actuator/metrics
```

### 2. Log Analysis

```bash
# Follow logs in real-time
tail -f logs/api-gateway.log

# Search for errors
grep "ERROR" logs/*.log

# Check specific service logs
cat logs/transaction-service.log | grep "PaymentEvent"

# Count errors per service
for file in logs/*.log; do 
  echo "$file: $(grep -c 'ERROR' $file)"; 
done
```

### 3. Common Issues & Solutions

#### Issue: Eureka not registering services
```
Symptom: Services not appearing in Eureka dashboard
Solution:
- Verify Eureka server is running on 8761
- Check network connectivity between services
- Verify eureka.client.service-url.defaultZone in application.yml
- Restart services after Eureka is fully ready
```

#### Issue: JWT validation failures
```
Symptom: 401 Unauthorized on protected endpoints
Solution:
- Verify JWT secret matches between auth-service and gateway
- Check token hasn't expired (default: 24 hours)
- Ensure Authorization header format: "Bearer <token>"
- Verify X-Auth-User header is being set by gateway
```

#### Issue: Database connection failures
```
Symptom: Connection refused, database errors
Solution:
- Verify MySQL running: mysql -u root -p (password: Praneeth@123)
- Check databases exist: SHOW DATABASES;
- Verify datasource URL in application.yml
- Check connection pool settings if timeout errors
```

#### Issue: RabbitMQ message not delivery
```
Symptom: Events not processed by subscribers
Solution:
- Verify RabbitMQ running on 5672
- Check management console: http://localhost:15672
- Verify @RabbitListener annotations in services
- Check exchange/queue/routing-key configuration
```

### 4. Performance Monitoring

```bash
# Monitor JVM metrics
curl http://localhost:8080/actuator/metrics/jvm.memory.usage

# Monitor request throughput
curl http://localhost:8080/actuator/metrics/http.server.requests

# Custom application metrics
curl http://localhost:8083/actuator/metrics/payments.processed
```

---

## Database Schema Management

### Automatic Schema Creation (Default)
```yaml
# This is the default configuration in application.yml
spring:
  jpa:
    hibernate:
      ddl-auto: update
```

### Optional: Liquibase for Version Control
```bash
# Add Liquibase dependency
# Create changelog files
# Run migrations: mvn liquibase:update
```

### Backup & Recovery

```bash
# Backup single database
mysqldump -u root -p authdb > backup_authdb_$(date +%Y%m%d).sql

# Backup all databases
mysqldump -u root -p --all-databases > backup_all_$(date +%Y%m%d).sql

# Restore database
mysql -u root -p < backup_authdb_20240507.sql
```

---

## Scaling & Load Testing

### Horizontal Scaling

```yaml
# kubernetes/deployment.yaml
replicas: 3  # Run 3 instances per service

resources:
  requests:
    memory: "512Mi"
    cpu: "250m"
  limits:
    memory: "1Gi"
    cpu: "500m"
```

### Load Testing

```bash
# Using Apache JMeter or similar
# Gatling test plan for transaction processing

# Simple load test with curl
for i in {1..1000}; do
  curl -s http://localhost:8080/api/farmers &
done
wait

# Monitor system resources during load
top -p $(pidof java)
```

---

## Rollback Procedures

### Service Rollback

```bash
# Kubernetes rollback
kubectl rollout history deployment/auth-service -n cropdeal
kubectl rollout undo deployment/auth-service -n cropdeal --to-revision=2

# Docker container rollback
docker service update --image <registry>/auth-service:previous-tag auth-service
```

### Database Rollback

```bash
# Restore from backup
mysql -u root -p < backup_authdb_previous.sql

# Or use Liquibase rollback
mvn liquibase:rollback -Dliquibase.rollbackCount=1
```

---

## Incident Response

### Service Down Protocol

```
1. Immediate Actions (0-5 min)
   - Alert team
   - Check service logs for errors
   - Verify database connectivity
   - Check RabbitMQ status

2. Investigation (5-15 min)
   - Review recent changes/deployments
   - Check infrastructure (CPU, memory, disk)
   - Monitor error rates across services
   - Check external dependencies

3. Mitigation (15-30 min)
   - Scale service if resource constrained
   - Restart service if hung
   - Failover to backup instance
   - Roll back recent changes if applicable

4. Recovery (30+ min)
   - Root cause analysis
   - Permanent fix implementation
   - Deployment of fix
   - Verification and communication
   - Post-incident review
```

---

## Maintenance Windows

### Scheduled Maintenance

```bash
# 1. Notify users (via status page)
# 2. Stop accepting new requests (circuit breaker)
# 3. Drain in-flight requests (graceful shutdown)

# Graceful shutdown: sends SIGTERM signal
# Services have 30 seconds to complete work

# 4. Update service
# 5. Run database migrations if needed
# 6. Restart services in correct order
# 7. Verify health checks
# 8. Resume accepting requests
```

---

## Backup & Disaster Recovery

### Backup Strategy

```
Daily:
  - Database backups at 2 AM UTC
  - Store in S3 with versioning
  - Retention: 30 days

Weekly:
  - Complete application state snapshot
  - Store in S3
  - Retention: 1 year

Monthly:
  - Disaster recovery drill
  - Test restoration from backup
```

### RTO/RPO Targets

```
RTO (Recovery Time Objective): 1 hour
RPO (Recovery Point Objective): 1 hour
```

---

## Release Management

### Version Management

```
Version format: Major.Minor.Patch (e.g., 1.2.3)

Major (1.x.x): Breaking changes
Minor (x.1.x): New features, backward compatible
Patch (x.x.1): Bug fixes only

Current version: 0.0.1-SNAPSHOT (development)
First production release: 1.0.0
```

### Release Checklist

```
[ ] Code complete and merged to main
[ ] All tests passing (unit + integration)
[ ] Code coverage > 80%
[ ] Sonar quality gates passed
[ ] Security scan passed
[ ] Performance test passed
[ ] Documentation updated
[ ] Release notes prepared
[ ] Deployment plan reviewed
[ ] Rollback plan prepared
[ ] Release approved by tech lead
[ ] Build Docker images tagged with version
[ ] Deployment to staging
[ ] Smoke test in staging
[ ] Approval for production
[ ] Deploy to production
[ ] Monitor for 2 hours
[ ] Update status page
[ ] Create post-release checklist
```

---

## Support & Escalation

### Support Levels

**Level 1 (Tier-1 Support):**
- Response time: 30 minutes
- Handles: Password resets, basic account issues

**Level 2 (Tier-2 Engineering):**
- Response time: 15 minutes
- Handles: Service issues, configuration problems

**Level 3 (Tier-3 Architecture):**
- Response time: 5 minutes
- Handles: Critical incidents, infrastructure failures

### Escalation Path
```
Support Request
    ↓
Tier-1 (Initial triage)
    ↓
Unable to resolve? → Tier-2
    ↓
Critical severity? → Tier-3
    ↓
Requires architecture change? → Design review
```

---

## Contact & Documentation

- **Tech Lead:** [contact info]
- **DevOps Team:** [contact info]
- **Architecture Team:** [contact info]
- **On-Call Rotation:** [schedule link]

---

**Last Updated:** May 2024  
**Maintained By:** DevOps & Architecture Teams  
**Next Review:** August 2024

