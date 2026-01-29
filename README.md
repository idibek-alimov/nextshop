---
# NextShop Infrastructure Setup

Complete infrastructure setup with monitoring for NextShop microservices.

## Services Included

### Databases
- **PostgreSQL 16**: User, Order, Inventory, Payment, Notification services
- **MongoDB 7**: Catalog, Review services  
- **Redis 7**: Cart, Caching, Rate Limiting

### Messaging
- **Apache Kafka 7.5**: Event streaming
- **Zookeeper**: Kafka coordination

### Observability
- **Zipkin**: Distributed tracing
- **Prometheus**: Metrics collection
- **Grafana**: Metrics visualization

### Service Discovery
- **Eureka Server**: Service registry

## Quick Start

### 1. Start Infrastructure

```bash
# Start all infrastructure services
docker-compose up -d

# Check status
docker-compose ps

# View logs
docker-compose logs -f [service-name]
```

### 2. Access Services

| Service | URL | Credentials |
|---------|-----|-------------|
| Eureka Dashboard | http://localhost:8761 | - |
| Grafana | http://localhost:3000 | admin / admin123 |
| Prometheus | http://localhost:9090 | - |
| Zipkin | http://localhost:9411 | - |
| API Gateway | http://localhost:8080 | - |

### 3. Verify Health

```bash
# Check all services
curl http://localhost:8761  # Eureka
curl http://localhost:9090/-/healthy  # Prometheus
curl http://localhost:3000/api/health  # Grafana
curl http://localhost:9411/health  # Zipkin
```

## Monitoring Setup

### Prometheus Configuration

Prometheus scrapes metrics from all microservices at `/actuator/prometheus`.

Config location: `monitoring/prometheus.yml`

### Grafana Dashboards

1. Open Grafana: http://localhost:3000
2. Login: admin / admin123
3. Dashboard auto-loaded: "NextShop Services Overview"

Or import manually:
1. Go to Dashboards → Import
2. Upload `monitoring/grafana/dashboards/nextshop-overview.json`

### Metrics Available

- Request rate (req/s)
- Response time (p50, p95, p99)
- Success rate (%)
- JVM memory usage
- CPU usage
- Database connection pool
- Kafka consumer lag

## Database Initialization

### PostgreSQL Databases Created

- `nextshop_users`
- `nextshop_orders`
- `nextshop_inventory`
- `nextshop_payments`
- `nextshop_notifications`

### MongoDB Databases Created

- `nextshop_catalog`
- `nextshop_reviews`

## Troubleshooting

### Service Won't Start

```bash
# Check logs
docker-compose logs [service-name]

# Restart service
docker-compose restart [service-name]

# Rebuild and restart
docker-compose up -d --build [service-name]
```

### Reset Everything

```bash
# Stop all services
docker-compose down

# Remove volumes (WARNING: deletes all data)
docker-compose down -v

# Restart fresh
docker-compose up -d
```

### Port Conflicts

If ports are already in use, modify in `docker-compose.yml`:

```yaml
ports:
  - "NEW_PORT:CONTAINER_PORT"
```

## Production Recommendations

- [ ] Use external databases (AWS RDS, MongoDB Atlas)
- [ ] Configure Kafka replication factor > 1
- [ ] Enable Redis persistence (AOF)
- [ ] Set up Prometheus alerting rules
- [ ] Configure Grafana SMTP for alerts
- [ ] Use secrets management (Vault)
- [ ] Enable SSL/TLS
- [ ] Configure backup strategies
- [ ] Set resource limits
- [ ] Use managed services for Kafka

## Stopping Services

```bash
# Stop all
docker-compose down

# Stop specific service
docker-compose stop [service-name]

# Remove everything including volumes
docker-compose down -v
```

## Scaling Services

```bash
# Scale a service to 3 instances
docker-compose up -d --scale user-service=3
```

## Health Checks

All services have health checks configured:

```bash
# View service health
docker ps --format "table {{.Names}}\t{{.Status}}"
```

## Backup & Restore

### PostgreSQL

```bash
# Backup
docker exec nextshop-postgres pg_dumpall -U nextshop > backup.sql

# Restore
docker exec -i nextshop-postgres psql -U nextshop < backup.sql
```

### MongoDB

```bash
# Backup
docker exec nextshop-mongodb mongodump --out /backup

# Restore
docker exec nextshop-mongodb mongorestore /backup
```

## Environment Variables

Create `.env` file:

```env
POSTGRES_PASSWORD=secure_password
MONGO_PASSWORD=secure_password
GRAFANA_ADMIN_PASSWORD=secure_password
```

## License

MIT License
