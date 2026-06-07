# Crop Deal Microservices - Design Diagrams

## 1. System Architecture Diagram

```mermaid
graph TB
    subgraph "Client Layer"
        WEB["Web Browser"]
        MOBILE["Mobile App"]
    end
    
    subgraph "API Layer"
        ALB["Application Load Balancer"]
        GATEWAY["API Gateway<br/>Port 8080<br/>JWT Filter"]
    end
    
    subgraph "Service Registry"
        EUREKA["Eureka Server<br/>Port 8761<br/>Service Discovery"]
    end
    
    subgraph "Microservices"
        AUTH["Auth Service<br/>Port 8085<br/>JWT Token Generation"]
        FARMER["Farmer Service<br/>Port 8081<br/>Crop Listings & Profiles"]
        DEALER["Dealer Service<br/>Port 8082<br/>Dealer Profiles & Subs"]
        TRANSACTION["Transaction Service<br/>Port 8083<br/>Payments & Receipts<br/>Event Sourcing"]
        ADMIN["Admin Service<br/>Port 8084<br/>Ratings & Reports<br/>CQRS"]
    end
    
    subgraph "Data Layer"
        AUTHDB["authdb<br/>MySQL"]
        FARMERDB["farmerdb<br/>MySQL"]
        DEALERDB["dealerdb<br/>MySQL"]
        TRANSACTIONDB["transactiondb<br/>MySQL"]
        ADMINDB["admindb<br/>MySQL"]
    end
    
    subgraph "Message Queue"
        RABBITMQ["RabbitMQ<br/>Event Bus"]
    end
    
    WEB --> ALB
    MOBILE --> ALB
    ALB --> GATEWAY
    
    GATEWAY --> AUTH
    GATEWAY --> FARMER
    GATEWAY --> DEALER
    GATEWAY --> TRANSACTION
    GATEWAY --> ADMIN
    
    AUTH --> EUREKA
    FARMER --> EUREKA
    DEALER --> EUREKA
    TRANSACTION --> EUREKA
    ADMIN --> EUREKA
    
    AUTH --> AUTHDB
    FARMER --> FARMERDB
    DEALER --> DEALERDB
    TRANSACTION --> TRANSACTIONDB
    ADMIN --> ADMINDB
    
    TRANSACTION --> RABBITMQ
    FARMER --> RABBITMQ
    DEALER --> RABBITMQ
```

---

## 2. Use Case Diagram

```mermaid
graph TB
    subgraph "Users"
        FARMER_USER["👨‍🌾 Farmer"]
        DEALER_USER["👨‍💼 Dealer"]
        ADMIN_USER["👨‍💻 Admin"]
    end
    
    subgraph "Authentication"
        UC1["Register Account"]
        UC2["Login with Email/Password"]
        UC3["Login with Facebook"]
        UC4["Validate Token"]
    end
    
    subgraph "Farmer Operations"
        UC5["Create Farmer Profile"]
        UC6["Publish Crop Listing"]
        UC7["View Crop Listings"]
        UC8["Search Crops by Type"]
        UC9["View Transaction History"]
    end
    
    subgraph "Dealer Operations"
        UC10["Create Dealer Profile"]
        UC11["Subscribe to Crop Type"]
        UC12["View Subscribed Crops"]
        UC13["Browse Farmers"]
        UC14["Make Payment"]
        UC15["View Invoices"]
    end
    
    subgraph "Admin Operations"
        UC16["View All Dealers"]
        UC17["Rate Dealer"]
        UC18["Generate Reports"]
        UC19["View Analytics"]
    end
    
    FARMER_USER --> UC1
    FARMER_USER --> UC2
    FARMER_USER --> UC3
    FARMER_USER --> UC5
    FARMER_USER --> UC6
    FARMER_USER --> UC7
    FARMER_USER --> UC8
    FARMER_USER --> UC9
    
    DEALER_USER --> UC1
    DEALER_USER --> UC2
    DEALER_USER --> UC3
    DEALER_USER --> UC10
    DEALER_USER --> UC11
    DEALER_USER --> UC12
    DEALER_USER --> UC13
    DEALER_USER --> UC14
    DEALER_USER --> UC15
    
    ADMIN_USER --> UC16
    ADMIN_USER --> UC17
    ADMIN_USER --> UC18
    ADMIN_USER --> UC19
```

---

## 3. Sequence Diagram - Login & Purchase Flow

```mermaid
sequenceDiagram
    participant User as User<br/>Browser
    participant GW as API Gateway<br/>Port 8080
    participant Auth as Auth Service<br/>Port 8085
    participant Farmer as Farmer Service<br/>Port 8081
    participant Dealer as Dealer Service<br/>Port 8082
    participant Trans as Transaction Service<br/>Port 8083
    participant AuthDB as Auth DB
    participant TransDB as Trans DB

    User->>GW: POST /api/auth/login<br/>(email, password)
    GW->>Auth: Route to auth-service
    Auth->>AuthDB: Query user credentials
    AuthDB-->>Auth: User record
    Auth->>Auth: Validate password
    Auth->>Auth: Generate JWT Token
    Auth-->>GW: JWT Token
    GW-->>User: Return token in response

    User->>GW: GET /api/farmers<br/>Bearer token
    GW->>GW: JwtAuthFilter validates token
    GW->>Farmer: Add X-Auth-User, X-Auth-Role headers
    Farmer-->>GW: Farmer list
    GW-->>User: Display farmers

    User->>GW: POST /api/payments<br/>(farmer_id, amount, Bearer token)
    GW->>GW: JwtAuthFilter validates token
    GW->>Trans: Route to transaction-service
    Trans->>Trans: Create PaymentEvent
    Trans->>TransDB: Save Payment record
    TransDB-->>Trans: Payment ID
    Trans->>Trans: Generate Receipt & Invoice
    Trans->>Trans: Publish PaymentEvent to RabbitMQ
    Trans-->>GW: Payment confirmed
    GW-->>User: Transaction successful
```

---

## 4. Class Diagram - Core Entities

```mermaid
classDiagram
    class User {
        +UUID id
        +String email
        +String password (hashed)
        +String role (FARMER/DEALER/ADMIN)
        +LocalDateTime createdAt
        +LocalDateTime updatedAt
    }

    class Farmer {
        +UUID id
        +UUID userId
        +String name
        +String location
        +String contactNumber
        +Double rating
        +LocalDateTime createdAt
    }

    class Crop {
        +UUID id
        +UUID farmerId
        +String cropName
        +String type
        +Double pricePerUnit
        +Integer quantity
        +String unit
        +LocalDateTime listingDate
    }

    class Dealer {
        +UUID id
        +UUID userId
        +String companyName
        +String location
        +String contactNumber
        +Double rating
    }

    class Subscription {
        +UUID id
        +UUID dealerId
        +String cropType
        +Double minPrice
        +Double maxPrice
        +LocalDateTime subscribedDate
    }

    class Payment {
        +UUID id
        +UUID farmerId
        +UUID dealerId
        +Double amount
        +String status (PENDING/COMPLETED/FAILED)
        +LocalDateTime paymentDate
    }

    class Receipt {
        +UUID id
        +UUID paymentId
        +UUID farmerId
        +Double amount
        +LocalDateTime receiptDate
        +String receiptNumber
    }

    class Invoice {
        +UUID id
        +UUID paymentId
        +UUID dealerId
        +Double amount
        +LocalDateTime invoiceDate
        +String invoiceNumber
    }

    class Rating {
        +UUID id
        +UUID dealerId
        +Integer stars (1-5)
        +String review
        +UUID ratedByFarmerId
        +LocalDateTime createdAt
    }

    User "1" --> "1..*" Farmer : registers as
    User "1" --> "1..*" Dealer : registers as
    Farmer "1" --> "0..*" Crop : publishes
    Dealer "1" --> "0..*" Subscription : subscribes to
    Farmer "1" --> "0..*" Payment : receives from
    Dealer "1" --> "0..*" Payment : makes
    Payment "1" --> "1" Receipt : generates
    Payment "1" --> "1" Invoice : generates
    Dealer "1" --> "0..*" Rating : receives
    Farmer "1" --> "0..*" Rating : gives
```

---

## 5. Database ER Diagram

```mermaid
erDiagram
    USERS ||--o{ FARMERS : registers
    USERS ||--o{ DEALERS : registers
    FARMERS ||--o{ CROPS : publishes
    FARMERS ||--o{ PAYMENTS : receives
    FARMERS ||--o{ RATINGS : gives
    DEALERS ||--o{ SUBSCRIPTIONS : creates
    DEALERS ||--o{ PAYMENTS : makes
    DEALERS ||--o{ RATINGS : receives
    PAYMENTS ||--|| RECEIPTS : generates
    PAYMENTS ||--|| INVOICES : generates

    USERS {
        UUID id PK
        string email UK
        string password
        string role
        datetime createdAt
    }

    FARMERS {
        UUID id PK
        UUID userId FK
        string name
        string location
        string contactNumber
        double rating
        datetime createdAt
    }

    DEALERS {
        UUID id PK
        UUID userId FK
        string companyName
        string location
        string contactNumber
        double rating
    }

    CROPS {
        UUID id PK
        UUID farmerId FK
        string cropName
        string type
        double pricePerUnit
        int quantity
        string unit
        datetime listingDate
    }

    SUBSCRIPTIONS {
        UUID id PK
        UUID dealerId FK
        string cropType
        double minPrice
        double maxPrice
        datetime subscribedDate
    }

    PAYMENTS {
        UUID id PK
        UUID farmerId FK
        UUID dealerId FK
        double amount
        string status
        datetime paymentDate
    }

    RECEIPTS {
        UUID id PK
        UUID paymentId FK
        UUID farmerId FK
        double amount
        datetime receiptDate
        string receiptNumber UK
    }

    INVOICES {
        UUID id PK
        UUID paymentId FK
        UUID dealerId FK
        double amount
        datetime invoiceDate
        string invoiceNumber UK
    }

    RATINGS {
        UUID id PK
        UUID dealerId FK
        int stars
        string review
        UUID ratedByFarmerId FK
        datetime createdAt
    }
```

---

## 6. Event Sourcing Flow - Transaction Service

```mermaid
graph LR
    A["API Request<br/>POST /api/payments"] --> B["PaymentCommand<br/>Created"]
    B --> C["PaymentEvent<br/>Appended to Store"]
    C --> D["Snapshot<br/>Payment State"]
    D --> E["Receipt Event<br/>Generated"]
    E --> F["Invoice Event<br/>Generated"]
    F --> G["RabbitMQ<br/>Publish Events"]
    G --> H["Other Services<br/>Consume Events"]
```

---

## 7. CQRS Pattern - Farmer & Dealer Services

```mermaid
graph TB
    subgraph "Write Side (Command)"
        A["POST /api/farmers<br/>(Create Farmer)"]
        B["PUT /api/farmers/{id}<br/>(Update Farmer)"]
        C["POST /api/crops<br/>(Publish Crop)"]
        D["Command Bus"]
        E["Write Model<br/>Database"]
    end
    
    subgraph "Read Side (Query)"
        F["GET /api/farmers<br/>(Search Farmers)"]
        G["GET /api/crops<br/>(List Crops)"]
        H["Query Bus"]
        I["Read Model<br/>Cache/DB"]
    end
    
    A --> D
    B --> D
    C --> D
    D --> E
    E -.->|Event| I
    
    F --> H
    G --> H
    H --> I
```

---

## 8. Service Dependencies Graph

```mermaid
graph TB
    GW["API Gateway<br/>Port 8080"]
    AUTH["Auth Service<br/>Port 8085"]
    EUREKA["Eureka Server<br/>Port 8761"]
    FARMER["Farmer Service<br/>Port 8081"]
    DEALER["Dealer Service<br/>Port 8082"]
    TRANS["Transaction Service<br/>Port 8083"]
    ADMIN["Admin Service<br/>Port 8084"]
    RABBITMQ["RabbitMQ"]
    
    GW -->|routes to| AUTH
    GW -->|routes to| FARMER
    GW -->|routes to| DEALER
    GW -->|routes to| TRANS
    GW -->|routes to| ADMIN
    
    AUTH -->|registers with| EUREKA
    FARMER -->|registers with| EUREKA
    DEALER -->|registers with| EUREKA
    TRANS -->|registers with| EUREKA
    ADMIN -->|registers with| EUREKA
    
    GW -->|discovers services| EUREKA
    
    TRANS -->|calls via Feign| FARMER
    TRANS -->|calls via Feign| DEALER
    
    TRANS -->|publishes events| RABBITMQ
    FARMER -->|consumes events| RABBITMQ
    DEALER -->|consumes events| RABBITMQ
```

---

## 9. Deployment Architecture

```mermaid
graph TB
    subgraph "Development Environment"
        DEV_LOCAL["Local Machine<br/>Maven + Java 17"]
    end
    
    subgraph "Docker Environment"
        DOCKER["Docker Containers"]
        COMPOSE["docker-compose.yml<br/>Orchestration"]
    end
    
    subgraph "Production Deployment"
        K8S["Kubernetes Cluster"]
        SERVICES["Microservices Pods"]
        INGRESS["Ingress Controller<br/>ALB"]
    end
    
    DEV_LOCAL -->|mvn build| DOCKER
    DOCKER -->|orchestrated by| COMPOSE
    COMPOSE -->|deploys to| K8S
    K8S -->|runs| SERVICES
    INGRESS -->|routes to| SERVICES
```

