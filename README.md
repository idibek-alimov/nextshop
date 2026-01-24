# NextShop E-Commerce Platform

A production-grade, cloud-native e-commerce platform built with Spring Boot 3 microservices architecture.

## 🏗️ Architecture

- **Microservices Pattern**: Independent, bounded context services
- **Database Per Service**: PostgreSQL for transactional data, MongoDB for flexible schemas
- **Event-Driven**: Apache Kafka for async communication
- **Service Discovery**: Netflix Eureka
- **API Gateway**: Spring Cloud Gateway
- **Distributed Tracing**: Zipkin + Spring Sleuth
- **Caching**: Redis for performance optimization
- **Resilience**: Resilience4j patterns (Circuit Breaker, Retry, Rate Limiter)

## 📋 Prerequisites

- **Java 17** or higher
- **Maven 3.8+**
- **Docker & Docker Compose** (for infrastructure)
- **IDE**: IntelliJ IDEA / Eclipse / VS Code with Java extensions

## 🚀 Getting Started

### Step 1: Clone the Repository

```bash
git clone https://github.com/yourorg/nextshop.git
cd nextshop
```

### Step 2: Build All Modules

```bash
cd nextshop-parent
mvn clean install
```

This will build:
- `nextshop-common`
- `nextshop-config`
- `nextshop-discovery`

### Step 3: Start Infrastructure Services

Start PostgreSQL, MongoDB, Redis, Kafka, and Zipkin:

```bash
docker-compose up -d postgres mongodb redis kafka zipkin
```

Wait for all services to be healthy:

```bash
docker-compose ps
```

### Step 4: Start Discovery Server

#### Option A: Using Docker

```bash
# Build the discovery server
cd nextshop-discovery
mvn clean package
cd ..

# Start discovery server
docker-compose up -d discovery-server
```

#### Option B: Running Locally

```bash
cd nextshop-discovery
mvn spring-boot:run
```

### Step 5: Verify Discovery Server

Open your browser and navigate to:
```
http://localhost:8761
```

You should see the Eureka Dashboard with no services registered yet (this is expected).

## 📊 Infrastructure URLs

| Service | URL | Purpose |
|---------|-----|---------|
| Eureka Dashboard | http://localhost:8761 | Service Discovery UI |
| Zipkin | http://localhost:9411 | Distributed Tracing |
| PostgreSQL | localhost:5432 | Relational Database |
| MongoDB | localhost:27017 | Document Database |
| Redis | localhost:6379 | Cache & Session Store |
| Kafka | localhost:9092 | Message Broker |

## 🗂️ Project Structure

```
nextshop/
├── nextshop-parent/          # Parent POM with dependency management
├── nextshop-common/          # Shared exceptions, DTOs, utilities
├── nextshop-config/          # Spring Cloud Config templates
├── nextshop-discovery/       # Eureka Server
└── docker-compose.yml        # Infrastructure services
```

## 🛠️ Technology Stack

| Category | Technology |
|----------|------------|
| Language | Java 17 |
| Framework | Spring Boot 3.2.0 |
| Build Tool | Maven |
| Service Discovery | Netflix Eureka |
| API Gateway | Spring Cloud Gateway |
| Databases | PostgreSQL 16, MongoDB 7 |
| Cache | Redis 7 |
| Message Broker | Apache Kafka 3.6 |
| Tracing | Zipkin, Spring Sleuth |
| Resilience | Resilience4j |
| Authentication | JWT |
| Documentation | SpringDoc OpenAPI |
| Utilities | Lombok, MapStruct |

## 📝 Development Guidelines

1. **Always start Discovery Server first** before any microservice
2. Each microservice should register with Eureka on startup
3. Use `nextshop-common` for shared code to avoid duplication
4. Follow hexagonal/clean architecture principles
5. Write integration tests using Testcontainers
6. Document APIs using SpringDoc annotations

## 🔄 Next Steps

Now that the foundation is ready, you can start developing business microservices:

1. User Service (Authentication & User Management)
2. Product Service (Product Catalog)
3. Order Service (Order Management)
4. Payment Service (Payment Processing)
5. Inventory Service (Stock Management)
6. Notification Service (Email/SMS)
7. Recommendation Service (ML-based recommendations)
8. API Gateway (Single entry point)

## 📚 Common Commands

```bash
# Build all modules
mvn clean install

# Build specific module
cd nextshop-discovery && mvn clean package

# Run tests
mvn test

# Start infrastructure
docker-compose up -d

# Stop infrastructure
docker-compose down

# View logs
docker-compose logs -f [service-name]

# Clean volumes (WARNING: deletes all data)
docker-compose down -v
```

## 🐛 Troubleshooting

### Discovery Server not starting
- Check if port 8761 is available
- Verify Java 17 is being used: `java -version`
- Check logs: `docker-compose logs discovery-server`

### Database connection issues
- Ensure PostgreSQL/MongoDB containers are healthy: `docker-compose ps`
- Check credentials in application.yml

### Kafka not ready
- Kafka takes ~30 seconds to start
- Verify: `docker-compose logs kafka`

## 📄 License

This project is licensed under the MIT License.

## 👥 Contributors

- Your Team Name

---

**Ready to build microservices!** 🚀
```

---

## ✅ Summary

You now have:

1. ✅ **nextshop-parent** - Complete parent POM with all dependencies
2. ✅ **nextshop-common** - Shared exceptions, DTOs, global error handling
3. ✅ **nextshop-config** - Spring Cloud Config client templates
4. ✅ **nextshop-discovery** - Eureka Server (ready to run)
5. ✅ **docker-compose.yml** - PostgreSQL, MongoDB, Redis, Kafka, Zipkin, Eureka
6. ✅ **Complete README** with step-by-step instructions

## 🎯 To Start:

```bash
# 1. Build all modules
cd nextshop-parent
mvn clean install

# 2. Start infrastructure
docker-compose up -d

# 3. Start Discovery Server
docker-compose up -d discovery-server

# 4. Verify at http://localhost:8761
```

Ready for business microservices!