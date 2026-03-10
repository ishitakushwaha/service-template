# service-template

A production-ready Java Spring Boot microservice starter template.

This is intentionally thin on business logic. The goal is to demonstrate the engineering patterns and operational defaults that every service in a high-traffic production environment should ship with from day one.

---

## How to Run

### Prerequisites

- Java 21+
- Maven 3.9+ (or use the included wrapper)

### Local Development

```bash
# Clone and run
git clone git@github.com:ishitakushwaha/service-template.git
cd service-template

# Run with the 'local' profile for human-readable console logs
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

The service starts on **http://localhost:8080**.

### Verify It's Working

```bash
# Health check
curl http://localhost:8080/health

# Process endpoint
curl -X POST http://localhost:8080/example \
  -H "Content-Type: application/json" \
  -d '{"userId": "123", "value": 42}'

# Validation error (intentional)
curl -X POST http://localhost:8080/example \
  -H "Content-Type: application/json" \
  -d '{"value": 42}'

# Actuator / Prometheus metrics
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/prometheus
```

### Run Tests

```bash
./mvnw test
```

### Docker

```bash
docker build -t service-template .
docker run -p 8080:8080 service-template
```

---

## Project Structure

```
src/main/java/com/example/service/
├── ServiceTemplateApplication.java   # Entry point
├── config/
│   └── JacksonConfig.java            # Explicit JSON serialization config
├── controller/
│   ├── HealthController.java          # GET /health
│   └── ExampleController.java         # POST /example
├── service/
│   ├── ExampleService.java            # Interface (contract)
│   └── ExampleServiceImpl.java        # Implementation
├── model/
│   ├── request/ExampleRequest.java
│   └── response/
│       ├── ExampleResponse.java
│       ├── HealthResponse.java
│       └── ErrorResponse.java
├── exception/
│   └── GlobalExceptionHandler.java    # Centralized error handling
├── filter/
│   └── RequestLoggingFilter.java      # MDC + access logging
└── util/
    └── RequestIdGenerator.java

src/main/resources/
├── application.yml
└── logback-spring.xml
```

---

## Design Decisions

### 1. Thin Controllers, Interface-Backed Services

Controllers are responsible for exactly three things: deserializing input, delegating to a service, and serializing output. Business logic lives in the service layer, behind an interface. This enforces a contract that makes the implementation independently testable and swappable.

Putting logic in controllers is one of the most common causes of untestable, fragile microservices. It's cheap to prevent, expensive to fix later.

### 2. Centralized Exception Handling (`GlobalExceptionHandler`)

Every service needs a consistent error response contract. Without it, validation failures return Spring's default `DefaultHandlerExceptionResolver` format, unexpected exceptions leak stack traces to clients, and every controller ends up with its own ad-hoc try/catch.

The global handler ensures:
- All error responses share the same JSON shape (`ErrorResponse`)
- Stack traces never reach the client
- Unexpected exceptions are logged at `ERROR` with a correlation ID

### 3. Request Correlation via `RequestLoggingFilter` + MDC

The filter runs before Spring MVC and puts a `requestId` into the logging MDC. Every log line emitted during that request thread automatically includes the correlation ID—no manual plumbing in business code.

The filter also honors an incoming `X-Request-ID` header, so distributed traces started by an API gateway or upstream service propagate cleanly through this service.

This is the difference between "we had an error" and "we had an error, here's every log line for that request across all services."

### 4. Structured JSON Logging (`logback-spring.xml`)

In production, logs are consumed by machines (ELK, Datadog, Splunk) before humans. Plain text logs require fragile regex parsers that break on multiline stack traces. JSON logs—via `logstash-logback-encoder`—are natively parseable, include MDC fields automatically, and support log-level filtering in aggregators without regex.

Local development still gets human-readable console output via Spring profiles.

### 5. Immutable Request/Response Models (`@Value` + `@Builder`)

Request and response objects are immutable. They should be—there's no valid reason to mutate a deserialized request. Lombok's `@Value` enforces this with minimal boilerplate. `@Jacksonized` enables Jackson deserialization without breaking the immutable + builder pattern.

### 6. Micrometer Metrics (Counter + Timer)

The service exposes per-operation counters and timers via Micrometer. These metrics are available at `/actuator/prometheus` and are ready to scrape with a standard Prometheus config. Every service that goes to production without metrics is flying blind.

### 7. Actuator with Scoped Exposure

Spring Actuator exposes `health`, `info`, `metrics`, and `prometheus`. Dangerous endpoints (`env`, `heapdump`, `loggers`) are not exposed. In a real deployment, the actuator endpoints would be behind a separate management port inaccessible from the public load balancer.

### 8. Graceful Shutdown

`server.shutdown: graceful` tells Spring to stop accepting new requests immediately on SIGTERM, but let in-flight requests complete before the JVM exits. Without this, a rolling deployment in Kubernetes will 502 any request that was mid-flight when the old pod was terminated.

### 9. Separate `/health` vs `/actuator/health`

`GET /health` is a simple liveness signal for load balancers and uptime monitors. It answers: "Is the process running?" It's fast, has no dependencies, and is always available.

`/actuator/health` is for readiness checks and infrastructure health (DB, cache, downstream services). These require authentication in production and should not be exposed on the public port.

### 10. Test Slices (`@WebMvcTest` + `@SpringBootTest`-free unit tests)

Controller tests use `@WebMvcTest`—loads only the web layer, mocks the service. Fast and focused.

Service tests are plain JUnit 5 with no Spring context. `SimpleMeterRegistry` replaces a real Micrometer registry. A test that loads the full Spring context for a unit test is a slow test, and slow tests don't get run.

---

## Assumptions

- **No persistence layer** was implemented. The assignment's logic is stateless and the focus is on service scaffolding, not data access patterns.
- **No authentication/authorization** is implemented. In a real service, this would be the first thing added—likely Spring Security with JWT validation or mutual TLS, depending on the org's auth model.
- **`requestId` in `ExampleResponse`** is generated fresh on each call. In a real system, this would use the correlation ID propagated from the inbound `X-Request-ID` header (available via MDC). Wiring that through would add a small amount of complexity better suited for a real feature discussion.
- **Java 21** is assumed available. Virtual threads (Project Loom) are available but not enabled by default here—that's a conscious choice to keep the template on well-understood threading semantics until the team is ready to evaluate it.
- The `spring.application.version` property is set in `application.yml`. In a real CI/CD pipeline, this would be injected from the build (e.g., Maven `buildInfo` plugin, or an environment variable).

---

## Future Roadmap

Given more time and production intent, the next additions would be:

**Security**
- Spring Security with JWT bearer token validation or API key middleware
- Rate limiting per client (Resilience4j or a gateway-level policy)
- Secrets management via Vault or AWS Secrets Manager (no credentials in `application.yml`)

**Observability**
- OpenTelemetry distributed tracing with trace/span ID propagation
- MDC enrichment with trace IDs so logs and traces are correlated
- Structured audit logging for data-mutating operations

**Resilience**
- Resilience4j circuit breakers for any downstream HTTP calls
- Retry with exponential backoff for transient failures
- Timeout configuration per downstream dependency

**Persistence (when needed)**
- Spring Data JPA with Flyway for schema migrations
- Separate datasource configs for read replicas
- Connection pool tuning via HikariCP

**API Design**
- OpenAPI 3.0 spec via SpringDoc for auto-generated, always-accurate API documentation
- API versioning strategy (path prefix `/v1/` or `Accept` header)
- Pagination/cursor patterns for list endpoints

**Developer Experience**
- `docker-compose.yml` for local dependency spin-up (DB, cache, localstack)
- Spring profiles: `local`, `dev`, `staging`, `prod` with appropriate defaults per environment
- Makefile with common commands (`make build`, `make test`, `make run`)
- GitHub Actions CI pipeline: build, test, Docker image push, vulnerability scan

**Operational**
- Kubernetes manifests (Deployment, Service, HPA, PodDisruptionBudget)
- Liveness and readiness probe configuration tuned to actual startup time
- JVM heap sizing guidelines based on container memory limits
