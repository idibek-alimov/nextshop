# NextShop User Service

Microservice responsible for user management, authentication, and authorization.

## 🎯 Features

- ✅ User registration with email verification
- ✅ JWT-based authentication (access + refresh tokens)
- ✅ Role-based access control (ADMIN, CUSTOMER, MERCHANT, SUPPORT)
- ✅ Password reset flow with Redis-stored tokens
- ✅ Account locking after failed login attempts
- ✅ User profile management
- ✅ Kafka event publishing (user.registered, user.updated)
- ✅ Hexagonal architecture
- ✅ Complete integration tests with Testcontainers

## 🏗️ Architecture

```
Controller Layer (REST API)
      ↓
Use Case Layer (Business Logic)
      ↓
Port Layer (Interfaces)
      ↓
Adapter Layer (Implementations)
      ↓
External Systems (PostgreSQL, Redis, Kafka)
```

## 🗄️ Database Schema

**Users Table:**
- id, username (unique), email (unique)
- password_hash (BCrypt)
- first_name, last_name, phone_number
- role (ADMIN, CUSTOMER, etc.)
- status (PENDING_VERIFICATION, ACTIVE, SUSPENDED, LOCKED)
- email_verified, failed_login_attempts
- account_locked_until, last_login_at
- created_at, updated_at

## 🚀 Quick Start

### Build

```bash
cd nextshop-user-service
mvn clean package
```

### Run Locally

```bash
# Start infrastructure first
docker-compose up -d postgres-users redis kafka discovery-server

# Run service
mvn spring-boot:run
```

### Run with Docker

```bash
docker-compose up -d user-service
```

## 📡 API Endpoints

### Authentication

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/auth/register` | Register new user | ❌ |
| POST | `/auth/login` | Login and get JWT | ❌ |
| POST | `/auth/refresh` | Refresh access token | ❌ |
| POST | `/auth/verify-email?token=` | Verify email | ❌ |

### User Management

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/users/me` | Get current user | ✅ |
| GET | `/users/{id}` | Get user by ID | ✅ |
| GET | `/users` | Get all users (Admin) | ✅ Admin |
| PUT | `/users/me` | Update profile | ✅ |
| PUT | `/users/me/password` | Change password | ✅ |
| DELETE | `/users/{id}` | Delete user (Admin) | ✅ Admin |

### Password Reset

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/password/reset-request` | Request password reset | ❌ |
| POST | `/password/reset` | Reset password with token | ❌ |
| GET | `/password/validate-token?token=` | Validate reset token | ❌ |

## 🔐 Authentication Flow

### 1. Register
```bash
curl -X POST http://localhost:8081/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "email": "john@example.com",
    "password": "SecurePass123",
    "firstName": "John",
    "lastName": "Doe",
    "phoneNumber": "+1234567890"
  }'
```

**Response:**
```json
{
  "id": 1,
  "username": "johndoe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "phoneNumber": "+1234567890",
  "role": "CUSTOMER",
  "status": "PENDING_VERIFICATION",
  "emailVerified": false
}
```

### 2. Verify Email (Optional for testing)
```bash
curl -X POST http://localhost:8081/auth/verify-email?token=<verification-token>
```

### 3. Login
```bash
curl -X POST http://localhost:8081/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "usernameOrEmail": "johndoe",
    "password": "SecurePass123"
  }'
```

**Response:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "expiresIn": 86400000,
  "tokenType": "Bearer"
}
```

### 4. Access Protected Endpoints
```bash
curl -X GET http://localhost:8081/users/me \
  -H "Authorization: Bearer <access-token>"
```

## 🧪 Testing

### Run Unit Tests
```bash
mvn test
```

### Run Integration Tests
```bash
mvn verify
```

Tests use **Testcontainers** for:
- PostgreSQL database
- Kafka broker
- Redis cache

## 📊 Kafka Events

### User Registered Event
**Topic:** `user.registered`
```json
{
  "userId": 1,
  "username": "johndoe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "CUSTOMER",
  "registeredAt": "2024-01-15T10:30:00",
  "eventType": "USER_REGISTERED"
}
```

### User Updated Event
**Topic:** `user.updated`
```json
{
  "userId": 1,
  "username": "johndoe",
  "email": "john@example.com",
  "updatedAt": "2024-01-15T11:00:00",
  "eventType": "USER_UPDATED"
}
```

## 🔒 Security Features

### Password Requirements
- Minimum 8 characters
- At least one uppercase letter
- At least one lowercase letter
- At least one number

### Account Locking
- Account locked for 30 minutes after 5 failed login attempts
- Failed attempts reset on successful login

### Token Expiration
- **Access Token:** 24 hours
- **Refresh Token:** 7 days
- **Email Verification Token:** 24 hours (stored in Redis)
- **Password Reset Token:** 1 hour (stored in Redis)

## 📈 Monitoring

### Actuator Endpoints
- **Health:** `GET /actuator/health`
- **Metrics:** `GET /actuator/metrics`
- **Info:** `GET /actuator/info`

### Distributed Tracing
All requests are traced with Zipkin. View traces at:
```
http://localhost:9411
```

## 🔧 Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SERVER_PORT` | Service port | 8081 |
| `DB_HOST` | PostgreSQL host | localhost |
| `DB_PORT` | PostgreSQL port | 5432 |
| `DB_NAME` | Database name | nextshop_users |
| `DB_USERNAME` | Database username | nextshop |
| `DB_PASSWORD` | Database password | nextshop123 |
| `REDIS_HOST` | Redis host | localhost |
| `REDIS_PORT` | Redis port | 6379 |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka servers | localhost:9092 |
| `EUREKA_SERVER_URL` | Eureka server | http://localhost:8761/eureka/ |
| `JWT_SECRET` | JWT signing secret | (256+ bits required) |
| `JWT_EXPIRATION` | Access token expiration (ms) | 86400000 (24h) |
| `JWT_REFRESH_EXPIRATION` | Refresh token expiration (ms) | 604800000 (7d) |

## 📚 OpenAPI Documentation

Access Swagger UI at:
```
http://localhost:8081/swagger-ui.html
```

API Docs JSON:
```
http://localhost:8081/v3/api-docs
```

## 🐛 Troubleshooting

### Service not starting
- Check if port 8081 is available
- Verify PostgreSQL is running and accessible
- Ensure Redis is running
- Check database migrations with Flyway

### JWT validation failing
- Verify JWT_SECRET matches across all services
- Check token expiration
- Ensure token format: `Bearer <token>`

### Database connection issues
- Check PostgreSQL container health
- Verify database credentials
- Check if database `nextshop_users` exists
- Review Flyway migration logs

### Redis connection issues
- Ensure Redis container is running
- Check Redis host and port configuration
- Verify network connectivity

### Kafka events not publishing
- Check Kafka broker is running
- Verify bootstrap servers configuration
- Review Kafka topic creation
- Check Kafka logs for errors

## 🔍 Default Credentials

An admin user is created by default:
- **Username:** `admin`
- **Email:** `admin@nextshop.com`
- **Password:** `admin123`
- **Role:** `ADMIN`

**⚠️ Change this password in production!**

## 📦 Dependencies

- Spring Boot 3.2.0
- Spring Security
- Spring Data JPA
- PostgreSQL Driver
- Flyway Migration
- Spring Data Redis
- Spring Kafka
- JWT (jjwt)
- Lombok
- MapStruct
- SpringDoc OpenAPI
- Testcontainers

## 🎯 Next Steps

1. ✅ Service is ready to accept registrations and authenticate users
2. Integrate with API Gateway for centralized authentication
3. Build other microservices (Product, Order, Payment, etc.)
4. Implement email service for verification and password reset
5. Add rate limiting for authentication endpoints
6. Implement OAuth2/SSO if needed
7. Add user activity logging

## 📝 Example Use Cases

### Use Case 1: Customer Registration
```bash
# 1. Register
POST /auth/register
{
  "username": "customer1",
  "email": "customer1@example.com",
  "password": "SecurePass123",
  "firstName": "Customer",
  "lastName": "One"
}

# 2. Verify email (token sent via Kafka event)
POST /auth/verify-email?token=abc123

# 3. Login
POST /auth/login
{
  "usernameOrEmail": "customer1",
  "password": "SecurePass123"
}

# 4. Use access token to access protected endpoints
```

### Use Case 2: Admin Managing Users
```bash
# 1. Login as admin
POST /auth/login
{
  "usernameOrEmail": "admin",
  "password": "admin123"
}

# 2. Get all users
GET /users?page=0&size=20
Headers: Authorization: Bearer <admin-token>

# 3. Delete a user
DELETE /users/{id}
Headers: Authorization: Bearer <admin-token>
```

### Use Case 3: Password Reset
```bash
# 1. Request password reset
POST /password/reset-request
{
  "email": "customer1@example.com"
}

# 2. Validate token (optional)
GET /password/validate-token?token=xyz789

# 3. Reset password
POST /password/reset
{
  "token": "xyz789",
  "newPassword": "NewSecurePass456"
}

# 4. Login with new password
POST /auth/login
{
  "usernameOrEmail": "customer1",
  "password": "NewSecurePass456"
}
```

---

## ✅ Summary

The **NextShop User Service** is production-ready with:

✅ **Complete hexagonal architecture** (ports & adapters)
✅ **JWT authentication** with access & refresh tokens
✅ **Role-based authorization** (ADMIN, CUSTOMER, etc.)
✅ **Password reset flow** with Redis token storage
✅ **Email verification** workflow
✅ **Account security** (locking after failed attempts)
✅ **Kafka event publishing** for user lifecycle events
✅ **PostgreSQL** for persistent storage with Flyway migrations
✅ **Redis** for temporary tokens and caching
✅ **Integration tests** with Testcontainers
✅ **OpenAPI documentation** with Swagger UI
✅ **Docker support** with health checks
✅ **Distributed tracing** with Zipkin
✅ **Service discovery** with Eureka