# NextShop Inventory Service

Stock management and reservation service with transactional outbox pattern.

## Features

- ✅ Track stock per product with optimistic locking
- ✅ Reserve stock for orders (saga participant)
- ✅ Release reservations on order cancellation
- ✅ Automatic inventory creation from catalog events
- ✅ Transactional outbox pattern for exactly-once semantics
- ✅ Redis caching for stock levels
- ✅ Scheduled cleanup of expired reservations
- ✅ Low stock alerts

## Database Schema

### Inventory Table
- Optimistic locking with @Version
- Computed available_quantity column
- Constraints for positive quantities

### Reservations Table
- Links orders to inventory
- Automatic expiration (30 minutes)
- Status tracking (RESERVED, CONFIRMED, RELEASED, EXPIRED)

### Outbox Table
- Transactional outbox pattern
- Retry mechanism for failed events
- Automatic cleanup of processed events

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/inventory/product/{id}` | Get inventory |
| POST | `/api/v1/inventory/check-availability` | Bulk check |
| POST | `/api/v1/inventory/reserve` | Reserve stock |
| POST | `/api/v1/inventory/release` | Release reservation |
| POST | `/api/v1/inventory/confirm/{id}` | Confirm reservation |
| GET | `/api/v1/inventory/reservations/order/{id}` | Get by order |
| PUT | `/api/v1/inventory/product/{id}/restock` | Restock (Admin) |
| GET | `/api/v1/inventory/low-stock` | Low stock items (Admin) |

## Kafka Integration

### Consumes:
- `catalog-events`: Auto-create inventory for new products
- `order-events`: Release/confirm reservations

### Produces:
- `inventory-events`: Stock reserved, released, updated

## Outbox Pattern

The service uses transactional outbox pattern:

1. Business logic + outbox write in same transaction
2. Background publisher polls outbox table
3. Events published to Kafka with exactly-once semantics
4. Automatic retry for failed events
5. Processed events marked and cleaned up

## Configuration

Key properties:
- `outbox.publisher.enabled`: Enable/disable outbox publisher
- `outbox.publisher.interval`: Publishing interval (default: 5000ms)
- `outbox.publisher.batch-size`: Batch size (default: 100)
- `cache.stock.ttl`: Stock cache TTL (default: 60s)

## Running

```bash
# Build
mvn clean package

# Run with Docker
docker-compose up -d inventory-service

# Check health
curl http://localhost:8083/actuator/health
```

## Swagger UI
http://localhost:8083/swagger-ui.html