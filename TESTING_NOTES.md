# Step 8 — Full Test Suite Across All Services

## Before this pass
user-service, movies-service, screens-service, shows-service, seats-service,
and booking-service already each had a `*ServiceImplTest` (Mockito, unit)
and a `*ControllerIntegrationTest` (`@SpringBootTest` + MockMvc, backed by
an H2 in-memory DB via each service's `application-test.yml`). Those were
reviewed and left as-is — they're solid: proper `@ActiveProfiles("test")`
wiring, H2 in `MODE=MySQL` with `ddl-auto: create-drop` and Flyway disabled
(so tests don't depend on the MySQL-specific migration SQL), and they cover
both the happy path and the main failure modes (duplicate email, 404s,
validation errors, optimistic-locking conflicts, idempotent booking
retries).

`eureka-server` and `api-gateway` had **zero** test coverage. That's what
this pass adds, plus regression tests for the three bugs fixed in step 7.

## eureka-server (new)
- Added `spring-boot-starter-test` to the pom (it had no test scope at all).
- `EurekaServerApplicationTests`: context-loads check, dashboard reachable,
  `/actuator/health` reports `UP`, `/eureka/apps` reachable and starts empty.

## api-gateway (new)
- Added `spring-boot-starter-test` and `reactor-test` to the pom.
- Added `application-test.yml` (didn't exist — gateway had no profile
  split) disabling Eureka registration so gateway-only tests don't need a
  live registry.
- `ApiGatewayApplicationTests`: full-context boot + asserts all 6 routes
  resolved from `application.yml` — this is what would have caught a bad
  YAML indent in the `resilience4j`/route blocks touched during step 7.
- `LoggingGlobalFilterTest` — **regression test for bug #2** (mutated
  request discarded instead of forwarded): asserts the correlation-id
  header is present on the exchange actually passed to `chain.filter()`,
  not just logged and thrown away. Also covers "existing id is preserved"
  and filter ordering.
- `FallbackControllerTest` — **regression test for bug #3** (GET-only
  mapping): parametrized over GET/POST/PUT/PATCH/DELETE, asserting a clean
  503 body for every verb the platform's routes actually use.
- `CorsConfigTest` — asserts a preflight `OPTIONS` request from the
  frontend's origin gets `Access-Control-Allow-Origin` echoed back.

## Feign correlation-id interceptor (new, one per service)
`shows-service`, `seats-service`, and `booking-service` each got a
`FeignClientConfigTest` covering the `RequestInterceptor` added in step 7:
header forwarded when present on the inbound request, no-op when absent,
and no-op (not a crash) when called outside an HTTP request context (e.g.
a future scheduled job invoking a Feign client directly).

## Running everything
```
mvn test                 # all 8 modules, from the repo root
mvn -pl api-gateway test  # a single module
```

## Still open (deferred, see INTEGRATION_NOTES.md)
- No test currently boots the actual `docker-compose` stack and exercises
  real HTTP calls across the network — everything above runs in-process
  against mocks or an H2 database. A Testcontainers- or docker-compose-based
  smoke test would be the natural step 8.5 if this needs CI coverage
  beyond unit/slice level.
