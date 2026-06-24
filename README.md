# Ecommerce Microservices — Spring Boot 3 Portfolio

10 services, 5 databases, Kafka, gRPC, JWT, Docker, K8s. Built to explore different patterns and tech across one domain — each service intentionally uses a different stack to demonstrate breadth: Saga Choreography, Transactional Outbox, CQRS, gRPC, Hexagonal Architecture, Idempotency, Circuit Breaker, and more.

---

## Patterns Demonstrated

| Pattern | Service | What it solves |
|---------|---------|----------------|
| **Saga Choreography** | order → inventory → payment | Distributed transaction across 3 services without a central coordinator. Each service reacts to events and emits its own — failure triggers compensating events. |
| **Transactional Outbox** | order-service | Prevents dual-write: order + outbox row saved in one DB transaction. Poller publishes to Kafka only after commit — no lost events on crash. |
| **CQRS + Event-Driven Read Model** | review-service | Write side publishes `ReviewCreatedEvent` via StreamBridge. Read side consumes it to maintain a separate `ProductRatingSummary` collection — queries never touch the write store. |
| **Idempotency** | payment-service | `X-Idempotency-Key` stored in DB. Duplicate payment request returns cached result — no double charge even if client retries. |
| **Hexagonal Architecture** | order, product, inventory, payment, review | Domain + application layers have zero Spring imports. Ports define contracts; adapters implement them. Swap Kafka for RabbitMQ without touching domain logic. |
| **gRPC (sync)** | order → inventory, order → product | Price fetch + stock check before emitting `order.created`. Chosen over REST for low-latency inter-service calls with strong typing from shared `.proto` definitions. |
| **Circuit Breaker** | order-service | Resilience4j wraps gRPC calls. Open circuit on inventory/product failure prevents cascade — order-service degrades gracefully instead of hanging. |

---

## Architecture Overview

```
Client (React) → API Gateway :8080 (JWT validation, rate limiting)
                      │
        ┌─────────────┼─────────────────────┐
        │             │                     │
   auth-service  product-service      search-service
   :8081         :8082 (gRPC :9090)   :8083
        │             │                     │
   order-service ─── inventory-service   cart-service
   :8086          gRPC:9091 :8084        :8085
        │
   payment-service ─── notification-service
   :8087               :8088 (RabbitMQ)
        │
   review-service :8089 (CQRS + Spring Cloud Stream)
```

| Service | DB | Build | Architecture | Special Pattern |
|---------|-----|-------|-------------|-----------------|
| api-gateway | Redis | Gradle | N/A | JWT filter, rate limiting |
| auth-service | PostgreSQL :5432 | Maven | Layered | Custom JWT + refresh tokens |
| product-service | MongoDB :27017 | Gradle | Hexagonal | gRPC server, Mongock |
| search-service | Elasticsearch :9200 | Maven | Layered | Kafka consumer, CQRS read side |
| order-service | PostgreSQL :5433 | Gradle | Hexagonal | Saga Choreography + Outbox |
| cart-service | Redis | Maven | Layered | Cache-aside |
| payment-service | PostgreSQL :5434 | Maven | Hexagonal | Idempotency key, Saga participant |
| inventory-service | PostgreSQL :5435 | Gradle | Hexagonal | gRPC server, stock reservation |
| notification-service | — | Maven | Layered | RabbitMQ consumer, Bulkhead |
| review-service | MongoDB :27018 | Gradle | Hexagonal | CQRS + Spring Cloud Stream |

---

## Prerequisites

- **Java 21**
- **Docker** + **Docker Compose** v2
- **Node.js 20+** (frontend only)
- **Gradle 8** / **Maven 3.9** (for building services individually — not needed if using Docker)

---

## One-Click Deploy

`deploy.sh` at the repo root handles everything — libs, infra, services, monitoring, and frontend.

```bash
# Full deploy (build all, start all stacks + monitoring + frontend)
./deploy.sh

# Fresh start — tear down volumes first
./deploy.sh --clean

# Rebuild and redeploy specific services only
./deploy.sh --services order-service,payment-service

# Skip jar builds (jars already exist)
./deploy.sh --skip-build

# Skip optional stacks
./deploy.sh --skip-monitoring --skip-frontend
```

| Flag | Effect |
|------|--------|
| `--clean` | Tear down all Docker stacks + volumes before starting |
| `--skip-build` | Skip lib + service jar builds |
| `--skip-monitoring` | Skip Prometheus / Grafana / Zipkin / ELK |
| `--skip-frontend` | Skip `npm install && npm run dev` |
| `--services svc1,svc2,...` | Build and restart only listed services |

> When `--services` is used, infra always starts and shared libs are always published.

---

## Local Setup (manual steps)

### 1. Build shared libraries

Services depend on two local libraries and a BOM. Publish them to Maven local before anything else.

```bash
cd libs/common-events && ./gradlew publishToMavenLocal && cd ../..
cd libs/common-proto  && ./gradlew publishToMavenLocal && cd ../..
cd libs/ecommerce-bom && ./mvnw install && cd ../..
```

### 2. Start infrastructure

Kafka, RabbitMQ, PostgreSQL (×4), MongoDB (×2), Redis, Elasticsearch.

```bash
docker compose -f docker/docker-compose.infra.yml up -d
```

Wait for all services to be healthy (~60s):

```bash
docker compose -f docker/docker-compose.infra.yml ps
```

All containers should show `healthy`. Kafka and Zookeeper take the longest (~40s).

### 3. Build all services

Run from the **monorepo root**:

```bash
# Infrastructure services (Eureka + Config Server)
for svc in discovery-server config-server; do
  (cd infrastructure/$svc && ./mvnw package -DskipTests -q) &
done

# Gradle application services
for svc in api-gateway product-service inventory-service order-service review-service; do
  (cd services/$svc && ./gradlew build -x test -q) &
done

# Maven application services
for svc in auth-service cart-service search-service payment-service notification-service; do
  (cd services/$svc && ./mvnw package -DskipTests -q) &
done

wait && echo "All builds complete"
```

### 4. Start all services

The first run builds Docker images from the pre-compiled jars:

```bash
docker compose -f docker/docker-compose.services.yml up -d --build
```

After the first run, `--build` is only needed when you rebuild jars.

Check Eureka dashboard — all services should register within ~60s:
```
http://localhost:8761
```

### 5. Start observability stack (optional)

Prometheus, Grafana, Zipkin, ELK.

```bash
docker compose -f docker/docker-compose.monitoring.yml up -d
```

### 6. Start frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend runs at `http://localhost:5173`. All `/api` requests proxy to the gateway at `:8080`.

> **Note:** PostgreSQL for order-service is exposed on host port `15433` (not `5433`) to avoid conflicts with local Postgres installations. Internal Docker networking uses `postgres-order:5432` as normal.

---

## Running Individual Services (without Docker)

Useful for development — run infra via Docker, services directly on the JVM.

```bash
# Gradle
cd services/order-service
./gradlew bootRun

# Maven
cd services/auth-service
./mvnw spring-boot:run
```

Discovery server must start first, then config server, then application services.

```bash
cd infrastructure/discovery-server && ./mvnw spring-boot:run &
sleep 15
cd infrastructure/config-server    && ./mvnw spring-boot:run &
```

---

## Service Ports

| Service | HTTP | gRPC |
|---------|------|------|
| api-gateway | 8080 | — |
| auth-service | 8081 | — |
| product-service | 8082 | 9090 |
| search-service | 8083 | — |
| inventory-service | 8084 | 9091 |
| cart-service | 8085 | — |
| order-service | 8086 | — |
| payment-service | 8087 | — |
| notification-service | 8088 | — |
| review-service | 8089 | — |
| discovery-server (Eureka) | 8761 | — |
| config-server | 8888 | — |

### Infrastructure

| Service | Port |
|---------|------|
| PostgreSQL (auth) | 5432 |
| PostgreSQL (order) | 5433 |
| PostgreSQL (payment) | 5434 |
| PostgreSQL (inventory) | 5435 |
| MongoDB (product) | 27017 |
| MongoDB (review) | 27018 |
| Redis | 6379 |
| Elasticsearch | 9200 |
| Kafka | 9092 |
| RabbitMQ | 5672 |
| RabbitMQ Management UI | 15672 |
| Kafka UI | 8090 |

### Observability

| Tool | URL |
|------|-----|
| Grafana | http://localhost:3000 (admin / admin_pass) |
| Prometheus | http://localhost:9090 |
| Zipkin | http://localhost:9411 |
| Kibana | http://localhost:5601 |

---

## Running Tests

```bash
# Single service — Gradle
cd services/order-service
./gradlew test

# Single test class
./gradlew test --tests "com.ecommerce.order.application.service.PlaceOrderServiceTest"

# Single service — Maven
cd services/auth-service
./mvnw test

# Single test class
./mvnw test -Dtest="AuthServiceTest"
```

Integration tests use **Testcontainers** — Docker must be running.

---

## API Access

All requests go through the gateway at `http://localhost:8080`.

```bash
# Register
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"password123","fullName":"Test User"}'

# Login → copy accessToken
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"password123"}'

# List products (public)
curl http://localhost:8080/api/v1/products

# Place order (triggers Saga)
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Authorization: Bearer <accessToken>" \
  -H "Content-Type: application/json" \
  -d '{"shippingAddress":"123 Main St"}'
```

Each service also exposes Swagger UI:
```
http://localhost:{port}/swagger-ui.html
```

---

## Kubernetes Deployment

### Prerequisites

- `kubectl` configured against a cluster
- Container images built and pushed to a registry
- Update image references in `k8s/services/*.yml` to match your registry

### Deploy

```bash
# Create namespace
kubectl apply -f k8s/namespace.yml

# Create secrets (copy template and fill in real values)
cp k8s/secrets-template.yml k8s/secrets.yml
# Edit k8s/secrets.yml with base64-encoded values
kubectl apply -f k8s/secrets.yml

# Infrastructure (deploy your own Kafka, DBs, etc. or use managed services)
kubectl apply -f k8s/infrastructure/

# Services
kubectl apply -f k8s/services/

# Monitoring
kubectl apply -f k8s/monitoring/
```

### Verify

```bash
kubectl get pods -n ecommerce
kubectl get svc  -n ecommerce

# Logs for a service
kubectl logs -n ecommerce deployment/order-service -f

# API gateway external IP
kubectl get svc api-gateway -n ecommerce
```

---

## End-to-End Verification Checklist

- [ ] All services appear in Eureka: `http://localhost:8761`
- [ ] `POST /api/v1/auth/register` returns JWT
- [ ] `POST /api/v1/orders` triggers Saga — order status moves `PENDING → CONFIRMED`
- [ ] Grafana `http://localhost:3000` shows per-service metrics
- [ ] Zipkin `http://localhost:9411` shows distributed traces spanning 3+ services
- [ ] Kibana `http://localhost:5601` shows logs correlated by `traceId`
- [ ] Kill `inventory-service` → circuit breaker opens on `order-service` (check logs)
- [ ] Duplicate payment with same `X-Idempotency-Key` → same response, no double charge
- [ ] Submit review → `GET /api/v1/reviews/products/{id}/summary` updates (CQRS read model)
- [ ] Search: `GET /api/v1/search/products?q=keyword` returns results after product created

---

## Project Structure

```
ecommerce/
├── libs/
│   ├── common-events/       Kafka event records (Java 21), shared via mavenLocal
│   ├── common-proto/        .proto files + gRPC generated stubs
│   └── ecommerce-bom/       Maven parent BOM for all Maven services
├── infrastructure/
│   ├── discovery-server/    Eureka Server (Maven)
│   └── config-server/       Spring Cloud Config (Maven)
├── services/                10 Spring Boot microservices
├── frontend/                React + Vite + TypeScript dev console
├── docker/
│   ├── docker-compose.infra.yml
│   ├── docker-compose.services.yml
│   ├── docker-compose.monitoring.yml
│   └── monitoring/          Prometheus, Grafana, Logstash configs
└── k8s/                     Kubernetes manifests
```

---

## Key Design Decisions

**Why Hexagonal for some, Layered for others?**
Services with rich domain logic (order, payment, inventory, product, review) use Hexagonal — ports & adapters isolate domain from framework code. Simpler services (auth, cart, notification, search) use Layered — the extra abstraction adds no value when there's no complex domain. The deliberate mix shows the ability to choose the right tool, not cargo-cult a single pattern.

**Why Saga Choreography over Orchestration?**
No central coordinator means no single point of failure. Each service owns its slice of the workflow and reacts to events independently. The tradeoff: distributed flow is harder to trace — compensated by Zipkin distributed tracing and correlation IDs flowing through all Kafka headers.

**Why Outbox pattern in order-service?**
`@Transactional` + direct Kafka publish is not atomic. A crash between `save(order)` and `kafkaTemplate.send()` loses the event silently. Outbox makes event delivery a database concern: the event row is committed with the order, and the poller publishes it — at-least-once delivery with retry tracking.

**Why Spring Cloud Stream in review-service, not KafkaTemplate?**
Functional style (`Consumer<T>` bean) decouples business logic from the broker. Topic bindings live in `application.yml` — swapping Kafka for RabbitMQ requires no code change. Contrasts with the explicit `KafkaTemplate` approach in other services to demonstrate both styles.

**Why custom JWT over Keycloak?**
Keycloak offloads auth to a platform; JJWT (0.12) requires implementing token issuance, validation, refresh rotation, and Spring Security filter integration by hand. Shows deep Spring Security knowledge rather than operator skill. Production note: Keycloak would be the right call for a real product.

**Why mixed build tools?**
Gradle for domain-heavy services — better incremental builds, Kotlin DSL expressiveness, and richer task API. Maven for simpler services — convention-over-configuration keeps them fast to onboard. The mix demonstrates proficiency with both ecosystems, which reflects real enterprise environments.
