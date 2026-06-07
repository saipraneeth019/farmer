# Crop Deal Microservices

A Spring Boot microservices platform connecting Farmers and Dealers for direct crop trading.

## Services
| Service | Port | Description |
|---|---|---|
| `eureka-server` | 8761 | Spring Cloud Eureka (Service Registry & Discovery) |
| `auth-service` | 8085 | JWT Authentication & Authorization |
| `api-gateway` | 8080 | Spring Cloud Gateway (single entry point, JWT filter, ALB routing) |
| `farmer-service` | 8081 | Farmer profiles, crop listings |
| `dealer-service` | 8082 | Dealer profiles, subscriptions |
| `transaction-service` | 8083 | Payments, receipts, invoices (Event Sourcing) |
| `admin-service` | 8084 | Admin panel, reports, ratings (CQRS) |

## Design Patterns Implemented
- **Service Registry & Discovery** — Eureka (all services register and discover via Eureka)
- **API Gateway** — Spring Cloud Gateway on port 8080; all client requests go through gateway
- **ALB (Application Load Balancer)** — `lb://service-name` routing via Spring Cloud LoadBalancer
- **JWT Authentication** — auth-service issues tokens; gateway validates via JwtAuthFilter; services receive X-Auth-User/X-Auth-Role headers
- **CQRS** — Separate Command/Query controllers in farmer-service and dealer-service
- **Event Sourcing** — PaymentEvent is an append-only event store; each payment auto-generates a Receipt and Invoice
- **Async/Parallel Design** — `@Async` + `@EnableAsync` in all services; `CompletableFuture` for non-blocking operations
- **Service-to-Service Communication** — OpenFeign clients with Eureka discovery (transaction-service calls farmer-service and dealer-service)
- **Federated Identity** — Login endpoints accept email or Facebook token

## Prerequisites
- Java 17
- Maven
- MySQL running on localhost:3306
- RabbitMQ running on localhost:5672 (optional — transaction-service degrades gracefully)

## Databases (independent per service)
| Service | Database |
|---|---|
| auth-service | authdb |
| farmer-service | farmerdb |
| dealer-service | dealerdb |
| transaction-service | transactiondb |
| admin-service | admindb |

## Run Services (in order)
```bash
# 1. Eureka Server
mvn -pl eureka-server spring-boot:run

# 2. Auth Service
mvn -pl auth-service spring-boot:run

# 4. API Gateway
mvn -pl api-gateway spring-boot:run

# 5. Farmer Service
mvn -pl farmer-service spring-boot:run

# 6. Dealer Service
mvn -pl dealer-service spring-boot:run

# 7. Transaction Service
mvn -pl transaction-service spring-boot:run

# 8. Admin Service
mvn -pl admin-service spring-boot:run
```

## Authentication Flow
1. Register: `POST http://localhost:8080/api/auth/register`
2. Login: `POST http://localhost:8080/api/auth/login` → returns JWT token
3. Use token: `Authorization: Bearer <token>` on all other requests through gateway

## Key REST Endpoints (all via Gateway port 8080)

### Auth Service
| Method | URL | Description |
|---|---|---|
| POST | /api/auth/register | Register user (email, password, role) |
| POST | /api/auth/login | Login → JWT token |
| POST | /api/auth/validate | Validate token |

### Farmer Service
| Method | URL | Description |
|---|---|---|
| POST | /api/farmers | Register farmer |
| PUT | /api/farmers/{id} | Update profile |
| GET | /api/farmers | List / search farmers |
| POST | /api/crops | Publish crop listing |
| GET | /api/crops | List / search crops |
| PUT | /api/crops/{id} | Update crop listing |

### Dealer Service
| Method | URL | Description |
|---|---|---|
| POST | /api/dealers | Register dealer |
| PUT | /api/dealers/{id} | Update profile |
| GET | /api/dealers | List dealers |
| POST | /api/dealers/{id}/subscribe | Subscribe to crop type |

### Transaction Service
| Method | URL | Description |
|---|---|---|
| POST | /api/payments | Record payment (generates Receipt + Invoice) |
| GET | /api/payments | List all payments |
| GET | /api/payments/receipts/farmer/{id} | Farmer receipts |
| GET | /api/payments/invoices/dealer/{id} | Dealer invoices |

### Admin Service
| Method | URL | Description |
|---|---|---|
| POST | /api/admin/ratings | Add dealer rating/review |
| GET | /api/admin/ratings/dealer/{id} | View dealer ratings |
| POST | /api/admin/reports | Create report |
| GET | /api/admin/reports | Filter reports |

## Swagger UI
| Service | URL |
|---|---|
| auth-service | http://localhost:8085/swagger-ui.html |
| farmer-service | http://localhost:8081/swagger-ui.html |
| dealer-service | http://localhost:8082/swagger-ui.html |
| transaction-service | http://localhost:8083/swagger-ui.html |
| admin-service | http://localhost:8084/swagger-ui.html |

## Run Tests with Coverage
```bash
mvn test jacoco:report
```
Coverage reports: `target/site/jacoco/index.html` in each service.

## SonarQube Analysis
```bash
mvn sonar:sonar -Dsonar.host.url=http://localhost:9000 -Dsonar.login=<token>
```

## Logging
All services write to `logs/<service-name>.log` with daily rolling (7-day retention).
