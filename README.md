# delivery-framework

A lightweight, production-ready Java 21 / Spring Boot 3 library for reliable event delivery.

---

## Quick Start

```java
PublishEventRequest request = PublishEventRequest.builder()
        .endpointId("ep-123")
        .eventType("order.created")
        .payload("{\"orderId\": 42}")
        .channel(ChannelType.WEBHOOK)
        .idempotencyKey("order-42-created")
        .build();

DeliveryResponse response = deliveryService.publish(request);
// response.getStatus() == PENDING
// Delivery happens asynchronously — the framework handles everything else
```

---

## Full Delivery Cycle

```
┌─────────────────────────────────────────────────────────────────────┐
│                        BUSINESS SERVICE                             │
│                    deliveryService.publish(event)                   │
└──────────────────────────────┬──────────────────────────────────────┘
                               │ 1. Idempotency check
                               │ 2. Save to DELIVERY_EVENT (PENDING)
                               │ 3. Save to DELIVERY_IDEMPOTENCY
                               │ 4. Commit transaction
                               │ 5. Fire DeliveryEventPublished (Spring event)
                               ▼
┌─────────────────────────────────────────────────────────────────────┐
│                        OUTBOX (PENDING)                             │
│               DELIVERY_EVENT · status = PENDING                     │
└──────────────────────────────┬──────────────────────────────────────┘
                               │ (event-driven: Spring event wakes dispatcher)
                               │ (fallback:     Quartz RetryScannerJob polls)
                               ▼
┌─────────────────────────────────────────────────────────────────────┐
│                        DISPATCHER                                   │
│  • Fetches PENDING events in FIFO order (batch)                     │
│  • claimEvent() → status = IN_PROGRESS  (optimistic lock)           │
│  • QuotaManager.isAllowed() → rate-limits per endpoint              │
│  • PartitionResolver → isolates customers across nodes              │
│  • Submits to DeliveryService → DeliveryWorker (async)              │
└──────────────────────────────┬──────────────────────────────────────┘
                               ▼
┌─────────────────────────────────────────────────────────────────────┐
│                     DELIVERY WORKER (async thread)                  │
│  1. Load endpoint (DeliveryEndpointRepository)                      │
│  2. Compute HMAC signature (SignatureGenerator)                     │
│  3. Execute channel send (WebhookChannel → HTTP POST)               │
│  4. Record attempt in DELIVERY_ATTEMPT (AuditService REQUIRES_NEW)  │
│  5. Update DELIVERY_EVENT status                                     │
│  6. Release QuotaManager slot                                        │
└────────────┬─────────────────────────────────────┬──────────────────┘
             │ SUCCESS                             │ FAILED
             ▼                                     ▼
┌────────────────────┐              ┌──────────────────────────────────┐
│  status = SUCCESS  │              │  status = FAILED                 │
│  retryStatus =     │              │  retryStatus = SCHEDULED         │
│    RECOVERED       │              │  (nextRetryAt left for Retry)    │
└────────────────────┘              └──────────────┬───────────────────┘
                                                   │ Quartz RetryScannerJob
                                                   ▼
                                   ┌──────────────────────────────────┐
                                   │         RETRY ENGINE             │
                                   │  ExponentialBackoffPolicy:       │
                                   │  delay = min(initial × 2^n, max) │
                                   │                                  │
                                   │  shouldRetry() == true:          │
                                   │    → status = PENDING            │
                                   │    → nextRetryAt = now + delay   │
                                   │    → Dispatcher picks up again   │
                                   │                                  │
                                   │  shouldRetry() == false:         │
                                   │    → status = DEAD               │
                                   │    → retryStatus = EXHAUSTED     │
                                   └──────────────┬───────────────────┘
                                                  │ exhausted
                                                  ▼
                                   ┌──────────────────────────────────┐
                                   │     DEAD LETTER QUEUE (DLQ)      │
                                   │  DELIVERY_DLQ row written        │
                                   │  replayedAt = null               │
                                   │  → Operator investigation        │
                                   └──────────────┬───────────────────┘
                                                  │ POST /api/v1/delivery/replay
                                                  ▼
                                   ┌──────────────────────────────────┐
                                   │          REPLAY                  │
                                   │  status  = PENDING               │
                                   │  retryStatus = NONE              │
                                   │  nextRetryAt = null              │
                                   │  DLQ.replayedAt = now            │
                                   │  → Dispatcher picks up again     │
                                   └──────────────────────────────────┘
```

---

## Security — HMAC Signing

Every outgoing webhook carries an `X-Delivery-Signature: sha256=<hmac>` header.

The signed message is: `{eventId}.{eventType}.{timestamp}.{payload}`

Receivers verify using the same algorithm and secret stored on the endpoint.
Signing is conditional — skipped if `delivery.security.enabled=false` or the endpoint has no secret.

---

## Module Map

| Module | Package | Responsibility |
|---|---|---|
| Shared Kernel | `shared/` | Constants, enums, DTOs, exceptions, utilities |
| Domain | `domain/` | JPA entities, domain models, repositories |
| Outbox | `outbox/` | `publish()` — persist event + idempotency record |
| Dispatcher | `dispatcher/` | Claim events, customer isolation, rate limiting |
| Delivery | `delivery/` | Channel strategy, worker, circuit breaker |
| Retry | `retry/` | Exponential backoff policy, Quartz scanner |
| DLQ | `dlq/` | Dead letter storage and admin API |
| Replay | `replay/` | Operator-triggered event replay |
| Security | `security/` | HMAC signing and verification |
| Audit | `audit/` | Immutable delivery attempt history |
| Quartz | `quartz/` | Scheduler jobs and operator control API |
| Infrastructure | `infrastructure/` | DB, Redis, Kafka, Resilience4j config |
| Configuration | `configuration/` | WebClient, Async, JPA Spring config |
| Starter | `starter/` | Auto-configuration and typed properties |

---

## REST API Reference

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/v1/delivery/replay` | Replay dead-lettered events |
| `GET`  | `/api/v1/delivery/dlq` | List all DLQ entries |
| `GET`  | `/api/v1/delivery/dlq/unreplayed` | List unreplayed DLQ entries |
| `GET`  | `/api/v1/delivery/dlq/{eventId}` | DLQ entry for one event |
| `GET`  | `/api/v1/delivery/audit/{eventId}` | Full delivery history for one event |
| `GET`  | `/api/v1/delivery/audit/{eventId}/count` | Attempt count for one event |
| `GET`  | `/api/v1/delivery/jobs` | List all Quartz jobs with status |
| `GET`  | `/api/v1/delivery/jobs/{jobName}` | Status of one job |
| `POST` | `/api/v1/delivery/jobs/{jobName}/pause` | Pause a job |
| `POST` | `/api/v1/delivery/jobs/{jobName}/resume` | Resume a paused job |
| `POST` | `/api/v1/delivery/jobs/{jobName}/trigger` | Fire a job immediately |
| `GET`  | `/api/v1/delivery/metrics` | Latest delivery metrics snapshot |

---

## Configuration Reference

```properties
# Retry
delivery.retry.max-attempts=5
delivery.retry.initial-interval-ms=1000
delivery.retry.multiplier=2.0
delivery.retry.max-interval-ms=60000
delivery.retry.scanner-interval-ms=30000

# Security
delivery.security.enabled=true
delivery.security.algorithm=HMAC_SHA256

# Dispatcher
delivery.dispatcher.batch-size=50
delivery.dispatcher.max-concurrent-per-endpoint=5
delivery.dispatcher.partition-count=1
delivery.dispatcher.this-partition=0

# HTTP timeouts
delivery.http.connect-timeout-ms=5000
delivery.http.read-timeout-ms=10000
delivery.http.write-timeout-ms=10000
delivery.http.response-timeout-ms=15000

# Cleanup
delivery.cleanup.cron=0 0 2 * * ?
delivery.cleanup.event-retention-days=30
delivery.cleanup.idempotency-retention-days=30

# Metrics
delivery.metrics.interval-ms=60000

# Resilience
delivery.resilience.failure-rate-threshold=50
delivery.resilience.wait-duration-open-ms=30000

# Kafka (profile: kafka-events)
delivery.kafka.bootstrap-servers=localhost:9092

# Redis (profile: redis-quota)
spring.data.redis.host=localhost
spring.data.redis.port=6379
```

---

## Optional Profiles

| Profile | Activates | Requires |
|---|---|---|
| `redis-quota` | `RedisQuotaManager` — cluster-wide quota counters | Redis |
| `kafka-events` | `DeliveryEventKafkaPublisher` — event notifications | Kafka |

```properties
# Activate both:
spring.profiles.active=redis-quota,kafka-events
```

---

## Local Development

```bash
# Start full infrastructure stack
docker-compose up -d

# Run the application
./mvnw spring-boot:run

# Run with optional profiles
./mvnw spring-boot:run -Dspring-boot.run.profiles=redis-quota,kafka-events
```

| Service | URL | Credentials |
|---|---|---|
| pgAdmin | http://localhost:5050 | admin@delivery.local / admin |
| Kafka UI | http://localhost:8080 | — |
| PostgreSQL | localhost:5432 | delivery_user / delivery_pass |
| Redis | localhost:6379 | — |

---

## Stack

- Java 21 · Spring Boot 3.3
- PostgreSQL + Flyway
- Quartz Scheduler (JDBC JobStore, cluster-safe)
- Resilience4j (circuit breaker per endpoint)
- WebFlux WebClient (non-blocking HTTP delivery)
- Redis (optional, cluster quota)
- Kafka (optional, event notifications)
