# Crop Deal Microservices - Technical Design Document (TDD)

## Version 1.0
**Date:** May 2026  
**Status:** Active  
**Project:** Crop Deal Microservices Platform

---

## Executive Summary

Crop Deal Microservices is a **distributed microservices platform** designed to connect Farmers and Dealers for direct crop trading. The system employs modern cloud-native architecture patterns including service discovery, API gatewaying, asynchronous processing, event sourcing, and CQRS to ensure scalability, resilience, and maintainability.

### Key Objectives
- Enable direct trading between farmers and dealers
- Provide independent, scalable services
- Ensure secure authentication and authorization
- Support asynchronous payment processing
- Maintain comprehensive audit trails through event sourcing
- Enable real-time analytics via CQRS

---

## Table of Contents
1. [Architecture Overview](#architecture-overview)
2. [Technology Stack](#technology-stack)
3. [Design Patterns](#design-patterns)
4. [Service Descriptions](#service-descriptions)
5. [Data Models](#data-models)
6. [API Specifications](#api-specifications)
7. [Security Architecture](#security-architecture)
8. [Deployment Strategy](#deployment-strategy)
9. [Performance & Scalability](#performance--scalability)
10. [Monitoring & Observability](#monitoring--observability)
11. [Development & Testing](#development--testing)
12. [Future Roadmap](#future-roadmap)

---

## Architecture Overview

### Microservices Architecture

```
┌─────────────────────────────────────────────────────────┐
│                     Client Layer                         │
│           (Web Browser, Mobile App, Desktop)             │
└──────────────────────┬──────────────────────────────────┘
                       │
┌──────────────────────┴──────────────────────────────────┐
│           Application Load Balancer (ALB)                │
└──────────────────────┬──────────────────────────────────┘
                       │
┌──────────────────────┴──────────────────────────────────┐
│     API Gateway (Spring Cloud Gateway)                   │
│     Port: 8080 | JWT Filter | Service Routing            │
└──┬─────────────┬────────────┬──────────┬────────────┬───┘
   │             │            │          │            │
┌──▼─┐ ┌────────▼──┐ ┌──────▼───┐ ┌──▼──────┐ ┌────▼────┐
│Auth│ │Farmer     │ │Dealer    │ │Trans    │ │Admin    │
│Svc │ │Service    │ │Service   │ │Service  │ │Service  │
│8085│ │8081       │ │8082      │ │8083     │ │8084     │
└──┬─┘ └────┬──────┘ └──┬───────┘ └──┬──────┘ └────┬────┘
   │        │           │           │             │
   └────────┼───────────┼───────────┼─────────────┘
            │           │           │
        ┌───▼───────────▼───────────▼───┐
        │    Eureka Service Registry     │
        │    Port: 8761                  │
        └───────────────────────────────┘
            │           │           │
        ┌───▼──┐    ┌────▼────┐ ┌──▼────┐
        │MySQL │    │RabbitMQ │ │Redis  │
        │ 3306 │    │ 5672    │ │ 6379  │
        └──────┘    └─────────┘ └───────┘
```

### Core Principles
- **Domain-Driven Design (DDD):** Each service owns its domain and data
- **API-First Design:** Services communicate via well-defined REST APIs
- **Database Per Service:** Each microservice has its own MySQL database
- **Event-Driven Architecture:** Async communication via RabbitMQ
- **Single Responsibility:** Each service handles one business capability

---

## Technology Stack

### Runtime & Language
| Component | Version | Purpose |
|-----------|---------|---------|
| Java | 17 | Programming language |
| Spring Boot | 3.2.1 | Application framework |
| Spring Cloud | 2023.0.1 | Microservices infrastructure |
| Maven | 3.9.9 | Build & dependency management |

### Framework & Libraries
| Component | Purpose |
|-----------|---------|
| Spring Framework | Core DI, web, data access |
| Spring Data JPA | ORM & database abstraction |
| Spring Security | Authentication & authorization |
| Spring Cloud Config | Externalized configuration |
| Spring Cloud Eureka | Service registry & discovery |
| Spring Cloud Gateway | API gateway & routing |
| Spring Cloud LoadBalancer | Client-side load balancing |
| OpenFeign | Declarative HTTP clients |
| JJWT (io.jsonwebtoken) | JWT token handling |
| Lombok | Boilerplate reduction |
| Validation API | Bean validation |

### Data & Persistence
| Component | Purpose |
|-----------|---------|
| MySQL 8.0+ | Relational database |
| Hibernate ORM | Object-relational mapping |
| Liquibase | Schema versioning (optional) |
| H2 | In-memory testing database |

### Message Queue & Async
| Component | Purpose |
|-----------|---------|
| RabbitMQ | Event-driven messaging |
| Spring AMQP | RabbitMQ integration |

### API Documentation & Monitoring
| Component | Purpose |
|-----------|---------|
| SpringDoc OpenAPI | Swagger UI generation |
| Spring Boot Actuator | Health, metrics, diagnostics |
| Micrometer | Metrics collection |

### Testing & Quality
| Component | Purpose |
|-----------|---------|
| JUnit 5 | Unit testing |
| Mockito | Mocking framework |
| Spring Test | Spring integration testing |
| JaCoCo | Code coverage reporting |
| SonarQube | Static code analysis |

### DevOps & Deployment
| Component | Purpose |
|-----------|---------|
| Docker | Containerization |
| Docker Compose | Local orchestration |
| Kubernetes | Production orchestration |

---

## Design Patterns

### 1. Microservices Pattern
**Purpose:** Break monolithic application into independently deployable services  
**Implementation:** 7 microservices with clear boundaries  
**Benefits:**
- Independent scaling per service
- Technology heterogeneity (each service can use different db/tech if needed)
- Fault isolation (failure in one service doesn't crash entire system)
- Parallel development teams

### 2. API Gateway Pattern
**Component:** Spring Cloud Gateway (Port 8080)  
**Responsibilities:**
- Single entry point for all client requests
- JWT token validation and propagation
- Request routing to backend services
- Rate limiting, logging, and monitoring
- Cross-cutting concerns centralization

**Routes:**
```
/api/auth/**          → auth-service:8085
/api/farmers/**       → farmer-service:8081 (+ JwtAuthFilter)
/api/crops/**         → farmer-service:8081 (+ JwtAuthFilter)
/api/dealers/**       → dealer-service:8082 (+ JwtAuthFilter)
/api/payments/**      → transaction-service:8083 (+ JwtAuthFilter)
/api/admin/**         → admin-service:8084 (+ JwtAuthFilter)
```

### 3. Service Registry & Discovery Pattern
**Component:** Spring Cloud Netflix Eureka (Port 8761)  
**How it Works:**
1. Each microservice registers with Eureka on startup
2. Services query Eureka to find dependencies
3. API Gateway discovers service instances dynamically
4. Client-side load balancing via Spring Cloud LoadBalancer

**Benefits:**
- No hardcoded service URLs
- Automatic failover when instances go down
- Dynamic scaling without configuration changes

### 4. JWT (JSON Web Token) Authentication
**Flow:**
```
1. User submits credentials → Auth Service
2. Auth Service validates → generates JWT
3. Client stores JWT locally
4. For each request: adds "Authorization: Bearer <token>"
5. API Gateway validates JWT signature
6. Gateway extracts user info and propagates via headers:
   - X-Auth-User: user email
   - X-Auth-Role: FARMER/DEALER/ADMIN
7. Backend services trust the headers
```

**Token Claims:**
```json
{
  "sub": "user@example.com",
  "role": "FARMER",
  "iat": 1620000000,
  "exp": 1620086400
}
```

### 5. Event Sourcing Pattern
**Applied To:** Transaction Service (Payment Processing)  
**Principle:** Store all state changes as immutable events  

**Implementation:**
```
1. Payment request arrives
2. PaymentEvent created and appended to event store
3. PaymentCommand processed (idempotent)
4. System state snapshots created
5. Receipt and Invoice events generated
6. Events published to RabbitMQ
7. Other services consume events
```

**Advantages:**
- Complete audit trail of all transactions
- Replay history to rebuild state
- Temporal queries (state at point in time)
- Easy debugging and compliance

### 6. CQRS (Command Query Responsibility Segregation)
**Applied To:** Farmer Service, Dealer Service  

**Command Side (Writes):**
```
POST /api/farmers         → Create farmer (write to database)
PUT /api/farmers/{id}     → Update profile (write to database)
POST /api/crops           → Publish crop (write to database)
```

**Query Side (Reads):**
```
GET /api/farmers          → Search farmers (read from cache/optimized store)
GET /api/crops            → List crops (aggregated view)
GET /api/farmers/{id}     → Get farmer details (denormalized)
```

**Benefits:**
- Optimize read and write models independently
- Scale reads separately from writes
- Different databases for read/write if needed
- Faster queries via denormalization

### 7. Asynchronous Processing Pattern
**Implementation:** `@Async` + `@EnableAsync` in all services  
**Use Cases:**
- Email notifications after payment
- Generating invoices asynchronously
- Report generation in background
- Event publishing to RabbitMQ

```java
@Async
public CompletableFuture<Receipt> generateReceipt(Payment payment) {
    // Non-blocking operation
    return CompletableFuture.completedFuture(receipt);
}
```

### 8. Service-to-Service Communication
**Synchronous:** OpenFeign (HTTP clients)  
**Example:** Transaction Service calls Farmer Service and Dealer Service
```java
@FeignClient("farmer-service")
public interface FarmerServiceClient {
    @GetMapping("/api/farmers/{id}")
    Farmer getFarmer(@PathVariable UUID id);
}
```

**Asynchronous:** RabbitMQ Events  
- Transaction Service publishes PaymentEvent
- Farmer Service subscribes and updates receipts
- Dealer Service subscribes and updates invoices

### 9. Retry & Circuit Breaker Pattern
**Library:** Spring Cloud Resilience4j (optional, can be added)  
**Feature:** Graceful degradation when services are down
- Retry failed calls with exponential backoff
- Open circuit when threshold exceeded
- Fallback responses when circuit open

### 10. Repository Pattern
**Implementation:** Spring Data JPA  
**Repositories:** Decouple business logic from data access
```java
public interface FarmerRepository extends JpaRepository<Farmer, UUID> {
    List<Farmer> findByLocation(String location);
    Optional<Farmer> findByEmail(String email);
}
```

---

## Service Descriptions

### 1. Eureka Server (Port 8761)
**Role:** Service Registry & Discovery  
**Technologies:** Spring Cloud Eureka Server  

**Responsibilities:**
- Register microservices
- Provide service discovery
- Health checking
- Manage service metadata

**Configuration:**
- High availability mode (can be clustered)
- 90-second heartbeat interval
- 3 missed heartbeats = eviction

---

### 2. Auth Service (Port 8085)
**Role:** Authentication & Authorization  
**Technologies:** Spring Security, JJWT, MySQL  

**Entities:**
- User (email, password_hash, role, created_at)

**Endpoints:**
```
POST /api/auth/register
  Request: { email, password, role }
  Response: { userId, email, role }

POST /api/auth/login
  Request: { email, password }
  Response: { token, expiresIn, type: "Bearer" }

POST /api/auth/validate
  Request: { token }
  Response: { valid, userId, email, role }
```

**Key Logic:**
- Password hashing with bcrypt
- JWT generation (HS256 algorithm, 24-hour expiration)
- Token validation and refresh

**Database:** `authdb`

---

### 3. API Gateway (Port 8080)
**Role:** Single entry point, request routing, JWT validation  
**Technologies:** Spring Cloud Gateway, Custom JWT Filter  

**Features:**
1. **Request Routing:** Routes based on path predicates
2. **JWT Filter:** Validates token, extracts claims, propagates headers
3. **Load Balancing:** Eureka-based service discovery
4. **Circuit Breaker:** Fallback responses for down services
5. **Rate Limiting:** (optional, can be added)

**Gateway Routes:**
```yaml
routes:
  - id: auth-service
    uri: lb://auth-service
    predicates: [Path=/api/auth/**]
    
  - id: farmer-service
    uri: lb://farmer-service
    predicates: [Path=/api/farmers/**, /api/crops/**]
    filters: [JwtAuthFilter]
    
  - id: transaction-service
    uri: lb://transaction-service
    predicates: [Path=/api/payments/**]
    filters: [JwtAuthFilter]
```

**JWT Filter Logic:**
```
1. Extract token from "Authorization: Bearer <token>"
2. Validate signature using JWT secret
3. Check expiration
4. Extract claims (sub, role)
5. Add to request headers: X-Auth-User, X-Auth-Role
6. Forward to backend service
```

---

### 4. Farmer Service (Port 8081)
**Role:** Farmer profiles, crop listings, CQRS pattern  
**Technologies:** Spring Data JPA, MySQL, CQRS, OpenFeign  

**Entities:**
- Farmer (userId, name, location, rating, created_at)
- Crop (farmerId, cropName, type, pricePerUnit, quantity, unit, listingDate)

**Endpoints - Command Side (Write):**
```
POST /api/farmers
  Request: { userId, name, location, contactNumber }
  Response: { farmerId, ... }

PUT /api/farmers/{id}
  Request: { name, location, contactNumber }
  Response: updated farmer

POST /api/crops
  Request: { farmerId, cropName, type, pricePerUnit, quantity, unit }
  Response: { cropId, ... }

PUT /api/crops/{id}
  Request: { pricePerUnit, quantity }
  Response: updated crop
```

**Endpoints - Query Side (Read):**
```
GET /api/farmers
  Query params: [location, rating, search]
  Response: [Farmer]

GET /api/farmers/{id}
  Response: Farmer with all crops

GET /api/crops
  Query params: [type, minPrice, maxPrice]
  Response: [Crop]

GET /api/crops/{id}
  Response: Crop details
```

**Database:** `farmerdb`

**Event Consumption:**
- Listens to payment completion events
- Updates views/caches for CQRS

---

### 5. Dealer Service (Port 8082)
**Role:** Dealer profiles, subscriptions, CQRS pattern  
**Technologies:** Spring Data JPA, MySQL, CQRS, OpenFeign  

**Entities:**
- Dealer (userId, companyName, location, rating, created_at)
- Subscription (dealerId, cropType, minPrice, maxPrice, subscribedDate)

**Endpoints - Command Side:**
```
POST /api/dealers
  Request: { userId, companyName, location, contactNumber }
  Response: { dealerId, ... }

PUT /api/dealers/{id}
  Request: { companyName, location }
  Response: updated dealer

POST /api/dealers/{id}/subscribe
  Request: { cropType, minPrice, maxPrice }
  Response: { subscriptionId, ... }

DELETE /api/dealers/{dealerId}/subscriptions/{cropType}
  Response: 204 No Content
```

**Endpoints - Query Side:**
```
GET /api/dealers
  Query params: [location, rating]
  Response: [Dealer]

GET /api/dealers/{id}
  Response: Dealer + subscriptions

GET /api/dealers/{id}/subscriptions
  Response: [Subscription]
```

**Database:** `dealerdb`

---

### 6. Transaction Service (Port 8083)
**Role:** Payment processing, receipts, invoices, event sourcing  
**Technologies:** Spring Data JPA, MySQL, RabbitMQ, Event Sourcing  

**Entities:**
- Payment (farmerId, dealerId, amount, status, paymentDate)
- Receipt (paymentId, farmerId, amount, receiptNumber, receiptDate)
- Invoice (paymentId, dealerId, amount, invoiceNumber, invoiceDate)
- PaymentEvent (immutable event log)

**Endpoints:**
```
POST /api/payments
  Request: { farmerId, dealerId, amount, description }
  Response: { paymentId, status: "PENDING", ... }
  
  Side effects:
  - Create Payment record
  - Append PaymentEvent
  - Generate Receipt
  - Generate Invoice
  - Publish PaymentCompletedEvent to RabbitMQ

GET /api/payments
  Query params: [status, fromDate, toDate]
  Response: [Payment]

GET /api/payments/{id}
  Response: Payment + Receipt + Invoice

GET /api/payments/receipts/farmer/{farmerId}
  Response: [Receipt]

GET /api/payments/invoices/dealer/{dealerId}
  Response: [Invoice]

GET /api/payments/events/{paymentId}
  Response: [PaymentEvent] - audit trail
```

**Database:** `transactiondb`

**Event Sourcing:** All payments stored as immutable events, allowing:
- Complete history replay
- Temporal queries
- Full audit trail
- State reconstruction

**Message Publishing (RabbitMQ):**
```
exchange: payment-events
routing_key: payment.completed
payload: {
  paymentId, farmerId, dealerId, amount,
  receiptNumber, invoiceNumber, timestamp
}
```

---

### 7. Admin Service (Port 8084)
**Role:** Ratings, analytics, reports, CQRS pattern  
**Technologies:** Spring Data JPA, MySQL, CQRS  

**Entities:**
- Rating (dealerId, farmerId, stars, review, createdAt)
- Report (type, generatedBy, generatedAt, data)

**Endpoints:**
```
POST /api/admin/ratings
  Request: { dealerId, farmerId, stars: 1-5, review }
  Response: { ratingId, ... }

GET /api/admin/ratings/dealer/{dealerId}
  Response: [Rating], avgRating

GET /api/admin/ratings
  Query params: [dealerId, minStars, maxStars]
  Response: [Rating]

POST /api/admin/reports
  Request: { reportType: "SALES|DEALERS|FARMERS", fromDate, toDate }
  Response: { reportId, status: "GENERATING", ... }

GET /api/admin/reports
  Query params: [status, dateRange]
  Response: [Report]

GET /api/admin/reports/{id}
  Response: Report data
```

**Database:** `admindb`

---

## Data Models

### Core Entities & Relationships

```
User (1) ──→ (1+) Farmer
User (1) ──→ (1+) Dealer

Farmer (1) ──→ (0+) Crop
Farmer (1) ──→ (0+) Payment (as receiver)
Farmer (1) ──→ (0+) Rating (as rater)

Dealer (1) ──→ (0+) Subscription
Dealer (1) ──→ (0+) Payment (as payer)
Dealer (1) ──→ (0+) Rating (as receiver)

Crop (1) ──→ (1+) Subscription (implicit via cropType)

Payment (1) ──→ (1) Receipt (generated)
Payment (1) ──→ (1) Invoice (generated)
Payment (1) ──→ (1+) PaymentEvent (event sourced)

Rating (1) ──→ (1) Dealer (rated entity)
Rating (1) ──→ (1) Farmer (rater)
```

### Schema Design Principles
- **UUID Primary Keys:** Globally unique, distributed-friendly
- **Timestamp Tracking:** created_at, updated_at on all entities
- **Denormalization:** Cached views for CQRS queries
- **Immutable Events:** PaymentEvent never updated, only appended

---

## API Specifications

### Authentication & Authorization

**JWT Token Structure:**
```
Header: {
  "alg": "HS256",
  "typ": "JWT"
}

Payload: {
  "sub": "user@example.com",
  "role": "FARMER|DEALER|ADMIN",
  "userId": "uuid",
  "iat": 1620000000,
  "exp": 1620086400
}

Signature: HMACSHA256(
  base64UrlEncode(header) + "." +
  base64UrlEncode(payload),
  secret
)
```

**Request Headers (All Protected Endpoints):**
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
X-Auth-User: user@example.com (added by gateway)
X-Auth-Role: FARMER (added by gateway)
Content-Type: application/json
```

**Response Codes:**
```
200 OK - Successful request
201 Created - Resource created
204 No Content - Delete successful
400 Bad Request - Invalid input
401 Unauthorized - Missing/invalid token
403 Forbidden - Insufficient permissions
404 Not Found - Resource not found
409 Conflict - Duplicate resource
500 Internal Server Error - Server error
```

### Standard Error Response
```json
{
  "timestamp": "2024-05-07T10:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid crop type provided",
  "path": "/api/crops"
}
```

---

## Security Architecture

### 1. Authentication
- **Mechanism:** JWT tokens (JJWT library)
- **Token Expiry:** 24 hours
- **Refresh:** Optional, can implement refresh tokens
- **Storage:** LocalStorage (browser), AsyncStorage (mobile)

### 2. Authorization
- **Role-Based Access Control (RBAC):**
  - FARMER: Can create/manage crops, view payments
  - DEALER: Can subscribe, make payments, view invoices
  - ADMIN: Can view all data, rate dealers, generate reports

- **Endpoint Protection:**
  - Gateway validates JWT for all protected endpoints
  - Backend services trust X-Auth-* headers from gateway
  - Business logic enforces resource ownership (userId match)

### 3. Data Protection
- **Password Hashing:** Bcrypt (auth-service)
- **In-Transit:** HTTPS/TLS (production)
- **At-Rest:** MySQL instance encryption (production)

### 4. Rate Limiting (Future)
- Per-user rate limits via gateway
- Prevents brute force attacks

### 5. CORS Policy
- API Gateway sets CORS headers
- Frontend domain whitelist

---

## Deployment Strategy

### Local Development
```bash
# 1. Start Eureka
mvn -pl eureka-server spring-boot:run

# 2. Start services (parallel)
mvn -pl auth-service spring-boot:run &
mvn -pl api-gateway spring-boot:run &
mvn -pl farmer-service spring-boot:run &
mvn -pl dealer-service spring-boot:run &
mvn -pl transaction-service spring-boot:run &
mvn -pl admin-service spring-boot:run &
```

### Docker Containerization
```dockerfile
# Example Dockerfile (same for all services)
FROM eclipse-temurin:17-jre
COPY target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Docker Compose
```yaml
version: '3.8'
services:
  eureka:
    image: cropdeal/eureka-server:latest
    ports:
      - "8761:8761"
  
  auth-service:
    image: cropdeal/auth-service:latest
    ports:
      - "8085:8085"
    depends_on:
      - eureka
    environment:
      EUREKA_URL: http://eureka:8761/eureka
  
  # ... more services
  
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: Praneeth@123
    ports:
      - "3306:3306"
    volumes:
      - mysql-data:/var/lib/mysql
  
  rabbitmq:
    image: rabbitmq:3-management
    ports:
      - "5672:5672"
      - "15672:15672"
    environment:
      RABBITMQ_DEFAULT_USER: guest
      RABBITMQ_DEFAULT_PASS: guest
```

### Kubernetes Deployment (Production)
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: auth-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: auth-service
  template:
    metadata:
      labels:
        app: auth-service
    spec:
      containers:
      - name: auth-service
        image: cropdeal/auth-service:v1.0.0
        ports:
        - containerPort: 8085
        env:
        - name: EUREKA_URL
          valueFrom:
            configMapKeyRef:
              name: cropdeal-config
              key: eureka-url
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /actuator/health
            port: 8085
          initialDelaySeconds: 30
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /actuator/health/readiness
            port: 8085
          initialDelaySeconds: 10
          periodSeconds: 5
---
apiVersion: v1
kind: Service
metadata:
  name: auth-service
spec:
  selector:
    app: auth-service
  type: ClusterIP
  ports:
  - port: 8085
    targetPort: 8085
```

---

## Performance & Scalability

### Horizontal Scaling
- **Stateless Design:** Services store no session data locally
- **Load Balancing:** Spring Cloud LoadBalancer or Eureka-based
- **Database Scaling:** 
  - Read replicas for query services
  - Master-slave replication
  - Future: Sharding by region

### Caching Strategy
```
Layer 1: HTTP Client Cache (headers: Cache-Control)
Layer 2: Gateway Cache (optional Caffeine)
Layer 3: Service-level Cache (Redis, future)
Layer 4: Database Query Cache (Hibernate 2nd level cache)
```

### Async Processing
- All I/O operations use `@Async`
- Non-blocking `CompletableFuture` chains
- RabbitMQ for inter-service events

### Connection Pooling
- HikariCP (Spring Boot default)
- Pool size: 10-20 connections per service
- Max lifetime: 30 minutes

### Query Optimization
```
- Index on frequently queried columns (email, userId, farmerId)
- Pagination for list endpoints (default: 20 items)
- Lazy loading relationships in JPA
- Denormalization for CQRS read models
```

---

## Monitoring & Observability

### Health Checks
```
GET /actuator/health
GET /actuator/health/liveness
GET /actuator/health/readiness
```

### Metrics Collection
```
- Request count/latency per endpoint
- JVM memory, CPU, garbage collection
- Database connection pool stats
- RabbitMQ queue depth
- Custom business metrics (payments/hour, signup rate)
```

### Logging
```
- Centralized logs: logs/<service>.log
- Format: JSON (for parsing)
- Log levels: INFO (default), DEBUG (development)
- Structured logging with correlation IDs
```

### Distributed Tracing (Future)
- Jaeger integration for trace visualization
- Correlation ID propagation across services

### Alerting
- Prometheus + AlertManager
- Thresholds:
  - Error rate > 5%
  - Response time > 1000ms (p95)
  - Service unavailable > 30s

---

## Development & Testing

### Local Development Setup
```bash
# Prerequisites
- Java 17
- Maven 3.9.9
- MySQL 8.0
- RabbitMQ 3.8+

# Setup databases
mysql -u root -p
> CREATE DATABASE authdb;
> CREATE DATABASE farmerdb;
> CREATE DATABASE dealerdb;
> CREATE DATABASE transactiondb;
> CREATE DATABASE admindb;

# Build
mvn clean install

# Run all tests with coverage
mvn test jacoco:report
```

### Testing Strategy
```
Unit Tests (70% coverage target):
- Service layer tests (business logic)
- Repository tests (JPA queries)
- Controller tests (endpoint validation)

Integration Tests (20% coverage):
- Service-to-service communication (Feign)
- Database persistence
- RabbitMQ event publishing

E2E Tests (10% coverage):
- Full flow scenarios
- Cross-service workflows
- API gateway routing
```

### Test Data Management
```
- Flyway or Liquibase scripts for test data
- Per-test isolation (transactions rolled back)
- Test containers for database/rabbitmq
```

### CI/CD Pipeline
```
GitHub Actions → Maven Build → SonarQube → Docker Build → Registry → Kubernetes Deploy
```

---

## Future Roadmap

### Phase 2 (Q3 2026)
- [ ] API Rate limiting
- [ ] Redis caching layer
- [ ] Refresh token implementation
- [ ] Notification service (email/SMS)
- [ ] Payment gateway integration (Stripe/PayPal)
- [ ] Analytics dashboards

### Phase 3 (Q4 2026)
- [ ] Distributed tracing (Jaeger)
- [ ] Advanced search (Elasticsearch)
- [ ] Machine learning recommendations
- [ ] Real-time chat between farmers/dealers
- [ ] Mobile app (Flutter/React Native)

### Phase 4 (2027)
- [ ] Database sharding by region
- [ ] Multi-cloud deployment
- [ ] Advanced security (OAuth2, SAML)
- [ ] Blockchain for smart contracts
- [ ] IoT integration for on-field monitoring

---

## Appendix

### A. Configuration Reference
```yaml
# application.yml entries
server.port: Service port
spring.application.name: Service name for Eureka
spring.datasource.url: Database connection URL
spring.datasource.username: Database user
spring.datasource.password: Database password
spring.jpa.hibernate.ddl-auto: auto (create-drop), update (migration)
eureka.client.register-with-eureka: true/false
jwt.secret: Token signing secret
jwt.expiration-ms: Token lifetime (milliseconds)
```

### B. Common Issues & Troubleshooting
1. **Service not registering with Eureka**
   - Check Eureka server is running on port 8761
   - Verify spring.application.name is set

2. **JWT validation fails**
   - Ensure secret matches between auth-service and gateway
   - Check token expiration
   - Verify X-Auth-* headers are present

3. **Database connection refused**
   - MySQL running on localhost:3306
   - Credentials match application.yml
   - Tables created (Hibernate DDL or Flyway scripts)

4. **RabbitMQ events not processing**
   - RabbitMQ running on localhost:5672
   - Check @RabbitListener annotations on service
   - Verify exchange/queue/routing-key configuration

### C. References
- [Spring Cloud Documentation](https://spring.io/projects/spring-cloud)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [JWT.io](https://jwt.io)
- [RabbitMQ Best Practices](https://www.rabbitmq.com/best-practices.html)
- [Microservices Patterns](https://microservices.io/patterns/)

---

**Document Version:** 1.0  
**Last Updated:** May 2026  
**Status:** Active  
**Approver:** Architecture Team

