
## 📄 README.md

```markdown
# NextShop API Gateway

Spring Cloud Gateway service providing:
- **Centralized routing** to all microservices
- **JWT authentication** and validation
- **Rate limiting** using Redis (10 req/sec per IP)
- **Circuit breaker** protection with Resilience4j
- **Distributed tracing** with Zipkin
- **OpenAPI aggregation** from all services
- **CORS configuration** for frontend apps

## 🏗️ Architecture

```
Client Request
↓
API Gateway (Port 8080)
↓
├─ JWT Validation Filter
├─ Rate Limiting (Redis)
├─ Circuit Breaker (Resilience4j)
├─ Load Balancing (Eureka)
↓
Microservices
```

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- Running Discovery Server (port 8761)
- Running Redis (port 6379)

### Build

```bash
cd nextshop-gateway
mvn clean package
```

### Run Locally

```bash
mvn spring-boot:run
```

### Run with Docker

```bash
# Build image
docker build -t nextshop-gateway:latest .

# Run container
docker run -p 8080:8080 \
  -e EUREKA_SERVER_URL=http://discovery-server:8761/eureka/ \
  -e REDIS_HOST=redis \
  nextshop-gateway:latest
```

### Run with Docker Compose

```bash
docker-compose up -d api-gateway
```

## 📡 API Routes

| Path | Target Service | Rate Limit | Auth Required |
|------|---------------|------------|---------------|
| `/api/auth/**` | User Service | 5 req/sec | ❌ No |
| `/api/users/**` | User Service | 10 req/sec | ✅ Yes |
| `/api/products/**` | Product Service | 20 req/sec | ❌ No (GET only) |
| `/api/orders/**` | Order Service | 10 req/sec | ✅ Yes |
| `/api/payments/**` | Payment Service | 5 req/sec | ✅ Yes |
| `/api/inventory/**` | Inventory Service | 15 req/sec | ✅ Yes |
| `/api/notifications/**` | Notification Service | 10 req/sec | ✅ Yes |
| `/api/recommendations/**` | Recommendation Service | 20 req/sec | ❌ No |

## 🔐 JWT Authentication

### Public Endpoints (No Auth)
- `POST /api/auth/login`
- `POST /api/auth/register`
- `POST /api/auth/refresh`
- `GET /api/products/**`

### Protected Endpoints
All other endpoints require valid JWT token in `Authorization` header:

```
Authorization: Bearer <your-jwt-token>
```

### JWT Claims Forwarded to Services
Gateway extracts JWT claims and forwards them as headers:
- `X-User-Id`: User ID from JWT subject
- `X-User-Email`: User email
- `X-User-Role`: User role (ADMIN, USER, etc.)
- `X-User-Username`: Username

## 🛡️ Resilience Patterns

### Circuit Breaker
- **Sliding Window**: 10 requests
- **Failure Threshold**: 50%
- **Wait Duration**: 10 seconds
- **Half-Open Calls**: 3

### Time Limiter
- **Timeout**: 5 seconds per request

### Retry
- **Max Retries**: 3
- **Retry On**: GET requests only
- **Backoff**: Exponential (50ms to 500ms)

### Rate Limiting
- **Strategy**: Token bucket algorithm
- **Storage**: Redis
- **Default**: 10 requests/second per IP
- **Burst Capacity**: 2x replenish rate

## 📊 Monitoring & Observability

### Actuator Endpoints
- **Health**: `GET /actuator/health`
- **Metrics**: `GET /actuator/metrics`
- **Gateway Routes**: `GET /actuator/gateway/routes`
- **Circuit Breakers**: `GET /actuator/circuitbreakers`

### Distributed Tracing
All requests are traced with Zipkin. View traces at:
```
http://localhost:9411
```

### OpenAPI Documentation
- **Aggregated Docs**: `GET /v3/api-docs`
- **Swagger UI**: `GET /swagger-ui.html`

## ⚙️ Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SERVER_PORT` | Gateway port | 8080 |
| `EUREKA_SERVER_URL` | Eureka server URL | http://localhost:8761/eureka/ |
| `REDIS_HOST` | Redis host | localhost |
| `REDIS_PORT` | Redis port | 6379 |
| `ZIPKIN_URL` | Zipkin endpoint | http://localhost:9411/api/v2/spans |
| `JWT_SECRET` | JWT signing secret | (must be 256+ bits) |

### CORS Configuration
Allowed origins:
- `http://localhost:3000` (React)
- `http://localhost:4200` (Angular)

Modify in `SecurityConfig.java` for production.

## 🧪 Testing

```bash
# Run tests
mvn test

# Test with cURL
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"pass"}'

# Test authenticated endpoint
curl -X GET http://localhost:8080/api/users/me \
  -H "Authorization: Bearer <your-token>"
```

## 🔍 Troubleshooting

### Gateway not starting
- Check if port 8080 is available
- Verify Eureka server is running
- Check Redis connection

### JWT validation failing
- Verify JWT secret matches across services
- Check token expiration
- Ensure token format: `Bearer <token>`

### Circuit breaker opened
- Check downstream service health
- Review service logs
- Verify timeout configuration

### Rate limit exceeded
```json
{
  "error": "Too Many Requests",
  "status": 429
}
```
- Wait for rate limit window to reset
- Check Redis connection
- Adjust rate limits in `application.yml`

## 📈 Performance Tips

1. **Connection Pooling**: Already configured for Redis
2. **Circuit Breaker**: Prevents cascading failures
3. **Load Balancing**: Automatic via Eureka
4. **Caching**: Implement response caching if needed
5. **Compression**: Enable gzip compression

## 🔒 Security Best Practices

1. **Change JWT Secret**: Use strong, random secret in production
2. **HTTPS Only**: Enable TLS in production
3. **Rate Limiting**: Adjust based on your needs
4. **CORS**: Restrict to your frontend domains
5. **Helmet Headers**: Add security headers

## 📚 Next Steps

1. Start microservices (User, Product, Order, etc.)
2. Register them with Eureka
3. Test routing through gateway
4. Monitor with Zipkin and Actuator
5. Implement custom filters if needed

---

**Gateway is ready!** 🚀 All requests should now go through `http://localhost:8080`
```

---

## ✅ Summary

Your **NextShop API Gateway** is complete with:

### ✅ Core Features
1. **Routing** - All microservices routed with proper path prefixes
2. **JWT Authentication** - Global filter validating JWT and forwarding user context
3. **Rate Limiting** - Redis-based, 10 req/sec per IP (configurable per route)
4. **Circuit Breaker** - Resilience4j with fallback controllers
5. **Time Limiter** - 5-second timeout per request
6. **Retry Logic** - 3 retries for GET requests with exponential backoff
7. **Distributed Tracing** - Zipkin integration
8. **Load Balancing** - Via Eureka service discovery
9. **CORS** - Configured for frontend apps
10. **OpenAPI Aggregation** - Collects Swagger docs from all services

### 🎯 To Start:

```bash
# 1. Build
cd nextshop-gateway
mvn clean package

# 2. Run with Docker Compose
docker-compose up -d api-gateway

# 3. Verify
curl http://localhost:8080/actuator/health
```