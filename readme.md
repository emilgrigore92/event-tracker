#  Event Tracker Service

A Spring Boot 3.5.x microservice that tracks “live” sports events in real time.  
Every 10 seconds, it polls an external REST API for updated scores, transforms the data into Kafka messages, and publishes them to a topic.

---

##  Overview

The Event Tracker service:

1. Accepts incoming event status updates (live ↔ not live) via REST.
2. Stores event state in-memory.
3. Periodically polls a configurable external API for each live event.
4. Transforms the response into a Kafka message.
5. Publishes the message reliably with retries and structured logging.

---

##  Architecture Summary

| Layer | Responsibility |
|-------|----------------|
| Controller | Exposes REST endpoints for managing event statuses |
| Facade | Bridges controllers ↔ services, maps DTOs ↔ models |
| Service | Manages business logic and in-memory persistence |
| Repository | Thread-safe event store (ConcurrentHashMap) |
| Job Scheduler | Polls live events every 10s using Java 21 Virtual Threads |
| HTTP Client | Calls the external score API with retries |
| Kafka Publisher | Publishes event messages with retry + backoff |
| Exception Handler | Maps exceptions to consistent HTTP responses |

---

##  Prerequisites

| Tool | Minimum Version | Verify Command |
|------|------------------|----------------|
| Java (JDK) | 21 | `java -version` |
| Maven | 3.9+ | `mvn -v` |
| Docker | — | `docker version` |

---

##  Start Dependencies (Kafka & Redpanda Console)


###  Start Kafka + Zookeeper + Redpanda Console

```
docker compose up -d
docker compose ps
```

Stop everything later with:
```
docker compose down
```

**Notes:**
- Kafka runs on localhost:9092
- Redpanda Console (Kafka UI): http://localhost:8085/overview
- Spring is pre-configured with  
  `spring.kafka.bootstrap-servers=localhost:9092`

---

##  Start the Dummy Score Service (Mock API)

The service that returns live scores is a separate small Spring Boot app:  
👉 https://github.com/emilgrigore92/dummy-project

Run it (port 8081):
```
mvn spring-boot:run
```

Expected response shape:
```json
{
  "eventId": "1234",
  "currentScore": "0:0"
}
```

---

##  Run the Event Tracker Service

```
mvn -U clean package
mvn spring-boot:run
```

Once started, it listens on http://localhost:8080

---

##  Try it Out

### Mark an event as LIVE

```
curl -i -X POST http://localhost:8080/events/status \
-H "Content-Type: application/json" \
-d '{"eventId":"E123","status":"LIVE"}'
```

Response:
```json
{
  "eventId": "E123",
  "status": "LIVE"
}
```

---

### What Happens Internally

1. The service stores "E123" as LIVE in an in-memory repository.
2. Every 10 seconds, a scheduled job:
    - Calls GET http://localhost:8081/score/E123
    - Logs the response (e.g. "Polled eventId=E123 → currentScore=2:1")
    - Publishes a Kafka message to topic live-events
3. Kafka messages can be viewed in Redpanda Console:  
   http://localhost:8085/overview

---

## 🧠 Design & Implementation Details

### 1️⃣ Event State Management
- Repository:  
  Uses a ConcurrentHashMap (InMemoryEventRepository) to store event states.
  Defensive copies are used to avoid exposing internal mutable objects.
- DTO vs. Model:  
  EventStatusRequestDto is used for API communication,  
  while LiveEvent represents domain-level state.
- Facade Layer:  
  EventTrackerFacade maps between DTO and domain, isolating controller logic.

---

### 2️⃣ REST API
| Method | Endpoint | Description |
|--------|-----------|-------------|
| POST | /events/status | Create or update an event’s status |

Validation:
- Blank eventId → 400 Bad Request
- Invalid enum ("RUNNING") → 400 Bad Request
Error handling via a global @RestControllerAdvice ensures consistent JSON responses.

---

### 3️⃣ Periodic Job & Concurrency
- The job (LiveEventPollerJob) runs every 10 seconds.
- Each live event is handled asynchronously using Virtual Threads for scalability.
- Virtual threads allow 10k–100k concurrent HTTP calls efficiently.
- The polling interval is configurable via:
  ```
  app.job.fixed-delay-ms=10000
  ```

---

### 4️⃣ External REST Client
- Built on Spring’s RestClient API
- Configurable base URL via:
  ```
  app.external.base-url=http://localhost:8081
  ```
- Includes a RetryTemplate with exponential backoff:
  ```
  app.external.retry.max-attempts=3
  app.external.retry.initial-backoff=200ms
  app.external.retry.max-backoff=2s
  app.external.retry.multiplier=2.0
  ```

---

### 5️⃣ Kafka Publishing
- Messages are published to topic live-events.
- KafkaPublisher wraps KafkaTemplate and retries on transient failures.
- Uses .get(5, SECONDS) to confirm broker acknowledgment.
- Logs partition, offset, and attempt count on success.

---

### 6️⃣ Error Handling & Observability
- 400 Bad Request for invalid payloads.
- 415 Unsupported Media Type when missing Content-Type.
- 500 Internal Server Error for unhandled exceptions.
- Heartbeat logs ([Heartbeat] No LIVE events) show scheduler health.

---

### 7️⃣ Testing
- Unit tests for:
    - Controller (WebMvcTest)
    - Facade & Repository
    - KafkaPublisher & ScoreApiClient
- Integration tests for:
    - Full REST API behavior (@SpringBootTest + MockMvc)
    - Kafka publishing via Testcontainers (optional)
- Negative path tests: invalid JSON, bad enums, exception handling.

Run all tests:
```
mvn -U clean verify
```

---

## 🤖 AI Assistance Disclosure

- Some boilerplate, Kafka logic, documentation and test templates were generated using ChatGPT (GPT-5).
- Specifically:
    - Unit/integration test scaffolding for controller, Kafka, and HTTP layers.
    - The initial structure for KafkaPublisher and the polling scheduler.
    - readme content was generated with ChatGPT
- All generated code was manually reviewed, refactored, and verified with local builds and tests.
- No unreviewed AI output remains in the repository.

---