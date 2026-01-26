# NextShop Cart Service

High-performance Redis-backed shopping cart service with automatic TTL management.

## Features

- ✅ Fully Redis-backed (no database)
- ✅ Automatic cart expiration (7 days)
- ✅ TTL refresh on every access
- ✅ Add/Update/Remove/Clear operations
- ✅ Real-time cart totals calculation
- ✅ Kafka event publishing
- ✅ JWT authentication required
- ✅ Connection pooling for high performance
- ✅ Maximum 100 items per cart

## Performance Optimizations

1. **Redis Connection Pooling**:
    - Max 20 active connections
    - Min 5 idle connections
    - 2s connection timeout

2. **Lettuce Driver**:
    - Non-blocking I/O
    - Auto-reconnect enabled
    - Socket keep-alive

3. **TTL Management**:
    - Auto-refresh on cart access
    - 7-day expiration (configurable)
    - Automatic cleanup by Redis

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/cart` | Get user's cart |
| POST | `/api/v1/cart/items` | Add item to cart |
| PUT | `/api/v1/cart/items/{productId}` | Update quantity |
| DELETE | `/api/v1/cart/items/{productId}` | Remove item |
| DELETE | `/api/v1/cart` | Clear entire cart |
| GET | `/api/v1/cart/ttl` | Get TTL in seconds |

## Redis Key Structure

**Key Pattern**: `cart:{userId}`
**Data Type**: JSON (serialized Cart object)
**TTL**: 7 days (604800 seconds)

## Cart Expiration

Carts automatically expire after 7 days of inactivity. TTL is refreshed on:
- Cart access (GET)
- Adding items
- Updating items
- Removing items

## Configuration

Key properties:
- `cart.expiration.days`: Cart TTL (default: 7)
- `cart.redis.key-prefix`: Redis key prefix (default: "cart:")
- `cart.redis.max-items`: Max items per cart (default: 100)
- `spring.data