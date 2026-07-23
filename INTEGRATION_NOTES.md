# Step 7 — End-to-End Integration Pass

Reviewed the full call chain (frontend → api-gateway → 6 backend services →
6 MySQL instances) for wiring mismatches: Eureka app names vs `@FeignClient`
names, gateway routes vs controller `@RequestMapping` base paths, env vars
in `docker-compose.yml` vs what each `application*.yml` actually reads,
the `ApiResponse` envelope shared across services, and the checkout flow's
request/response shapes end to end. Confirmed correct (no changes needed):

- Feign client names, gateway route predicates, and controller base paths
  all line up 1:1 across all 6 services.
- `ApiResponse<T>` envelope is byte-for-byte identical across all 6
  services, so the frontend's single `api.js` parser works everywhere.
- `FeignException.NotFound` / `.Conflict` are already caught and translated
  in shows-service, seats-service, and booking-service — cross-service 404s
  don't leak as raw Feign exceptions.
- `--spring.profiles.active=prod` in each Dockerfile's `ENTRYPOINT`
  correctly overrides the `dev` default in the base `application.yml`
  (command-line args win), so containers do pick up `application-prod.yml`.
- Frontend's `checkout.js` payload matches `CreateBookingRequest` exactly,
  and seat locking correctly happens server-side inside booking-service
  rather than being driven from the client.

## Bugs found and fixed

1. **api-gateway ignored the `EUREKA_URL` env var.** Unlike every other
   service, api-gateway has a single `application.yml` (no prod profile
   split) and it hardcoded `http://localhost:8761/eureka/` with no
   placeholder — so the `EUREKA_URL` docker-compose sets was silently
   dropped, and the gateway would never find Eureka inside the Docker
   network. Fixed with `${EUREKA_URL:http://localhost:8761/eureka/}`.

2. **Correlation ID never left the gateway.** `LoggingGlobalFilter` built a
   mutated request with the `X-Correlation-Id` header via
   `.mutate().header(...).build()` but discarded the result — it called
   `chain.filter(exchange)` on the *original* exchange, not the mutated
   one. Downstream services never received a correlation id unless the
   client happened to send one itself. Fixed by mutating the exchange
   itself and passing that down the chain.

3. **Circuit-breaker fallback only accepted GET.** `FallbackController`
   was `@GetMapping("/fallback/{service}")`, but Spring Cloud Gateway's
   `forward:` fallback preserves the original HTTP method. Any broken
   POST/PUT/DELETE call (user registration, movie/screen/show CRUD) would
   hit a 405 instead of the intended clean 503 body. Widened to accept
   GET/POST/PUT/PATCH/DELETE.

4. **seats-service and booking-service routes had no circuit breaker.**
   The other four gateway routes had a `CircuitBreaker` filter; these two
   didn't, so an outage there would surface as a raw connection failure
   instead of the standard fallback response. Added matching filters.

5. **No `resilience4j` config — relying on the 1s default timeout.**
   booking-service's create-booking flow chains 3+ sequential Feign calls
   (validate user → lock seat(s) → simulate payment → confirm/release).
   That can plausibly exceed a 1s TimeLimiter budget under load, tripping
   false-positive fallbacks. Added an explicit `resilience4j` block with a
   4s timeout and a documented circuit-breaker sliding window.

6. **Correlation id wasn't propagated across service boundaries.** Even
   after fix #2, shows-service, seats-service, and booking-service made
   their Feign calls (to movies/screens/shows/user/seats) without forwarding
   the header, so tracing broke at the first hop past the gateway. Added a
   `FeignClientConfig` with a `RequestInterceptor` to each of those three
   services that reads `X-Correlation-Id` off the inbound request (via
   `RequestContextHolder`) and forwards it on every outbound Feign call.

## Files touched

- `api-gateway/src/main/resources/application.yml`
- `api-gateway/src/main/java/.../config/LoggingGlobalFilter.java`
- `api-gateway/src/main/java/.../config/FallbackController.java`
- `shows-service/src/main/java/.../config/FeignClientConfig.java` (new)
- `seats-service/src/main/java/.../config/FeignClientConfig.java` (new)
- `booking-service/src/main/java/.../config/FeignClientConfig.java` (new)

## Not yet covered (deferred to step 8 / step 9)

- No automated end-to-end test that boots the full `docker-compose` stack
  and exercises the real HTTP chain (existing tests are per-service, with
  Feign clients mocked). Worth a `docker-compose up` + curl/Postman smoke
  script before calling step 8 complete.
- No distributed tracing beyond the correlation-id header + logs (no
  Zipkin/Tempo/OTel wiring) — logs only carry the id where each service's
  logger explicitly puts it in the message, not via MDC, so it isn't
  automatically attached to every log line yet.
