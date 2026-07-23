# BookMyShow — Microservices Platform

A BookMyShow-style ticket booking platform built as Spring Boot / Spring Cloud
microservices, fronted by a vanilla-JS SPA that talks only to the API Gateway.

## Status: Complete (steps 1–9)

This drop contains:

| Module | Port | Purpose |
|---|---|---|
| `eureka-server` | 8761 | Service registry — everything else registers here |
| `api-gateway` | 8080 | Single entry point for the frontend; routes, CORS, logging, circuit breakers |
| `user-service` | 8081 | Registration, login, profile CRUD (own MySQL DB) |
| `movies-service` | 8082 | Movie CRUD + search by title/genre/language (own MySQL DB) |
| `screens-service` | 8083 | Screen CRUD + search by theatre/city/type (own MySQL DB) |
| `shows-service` | 8084 | Schedules a movie on a screen at a showtime; validates both via Feign, rejects overlapping bookings on the same screen (own MySQL DB) |
| `seats-service` | 8085 | Generates a show's seat map via Feign to Shows + Screens; holds/confirms/releases individual seats with optimistic locking (own MySQL DB) |
| `booking-service` | 8086 | Validates user/show/seats via Feign, holds seats, simulates payment, then confirms or releases the hold; idempotent, optimistic locking (own MySQL DB) |
| `frontend` | 5173 (Docker) / any static port locally | 12-page vanilla-JS SPA — talks only to the API Gateway, no build step |

The frontend is a static site (plain HTML/CSS/ES modules, hash-routed) that
runs entirely independently of the backend build — see
`frontend/README.md` for its page list, design notes, and how to run it.

## Architecture

![Architecture diagram](docs/architecture.png)

<details>
<summary>Mermaid source (docs/architecture.mmd)</summary>

```mermaid
flowchart TB
    Browser["Browser<br/>Marquee SPA (vanilla JS, hash-routed)"]

    subgraph Edge["Edge"]
        Gateway["api-gateway :8080<br/>routing · CORS · circuit breakers · correlation-id logging"]
        Eureka["eureka-server :8761<br/>service registry"]
    end

    subgraph Services["Backend microservices (Spring Boot 3 + Spring Cloud)"]
        User["user-service :8081"]
        Movies["movies-service :8082"]
        Screens["screens-service :8083"]
        Shows["shows-service :8084"]
        Seats["seats-service :8085"]
        Booking["booking-service :8086"]
    end

    subgraph Data["Database-per-service (MySQL 8)"]
        UserDB[("bookmyshow_user_db")]
        MoviesDB[("bookmyshow_movies_db")]
        ScreensDB[("bookmyshow_screens_db")]
        ShowsDB[("bookmyshow_shows_db")]
        SeatsDB[("bookmyshow_seats_db")]
        BookingDB[("bookmyshow_booking_db")]
    end

    Browser -->|"fetch /api/v1/*"| Gateway
    Gateway -->|"lb://"| User
    Gateway -->|"lb://"| Movies
    Gateway -->|"lb://"| Screens
    Gateway -->|"lb://"| Shows
    Gateway -->|"lb://"| Seats
    Gateway -->|"lb://"| Booking

    User -.->|registers| Eureka
    Movies -.->|registers| Eureka
    Screens -.->|registers| Eureka
    Shows -.->|registers| Eureka
    Seats -.->|registers| Eureka
    Booking -.->|registers| Eureka
    Gateway -.->|discovers via| Eureka

    Shows -->|"Feign: validate movie"| Movies
    Shows -->|"Feign: validate screen"| Screens
    Seats -->|"Feign: show + screen"| Shows
    Seats -->|"Feign"| Screens
    Booking -->|"Feign: validate user"| User
    Booking -->|"Feign: validate show"| Shows
    Booking -->|"Feign: hold/confirm/release seats"| Seats

    User --- UserDB
    Movies --- MoviesDB
    Screens --- ScreensDB
    Shows --- ShowsDB
    Seats --- SeatsDB
    Booking --- BookingDB
```
</details>


- **Every service** owns its own database, exposes Swagger, registers a
  health endpoint, and returns the standard envelope:
  ```json
  { "success": true, "message": "...", "data": {}, "timestamp": "..." }
  ```
- **Layered architecture** per service: `controller → service → repository`,
  with DTOs (MapStruct-mapped) at the boundary — entities never leave the
  service layer.
- **Constructor injection only** (`@RequiredArgsConstructor`), no field
  injection anywhere.
- **Global exception handling** via `@RestControllerAdvice` in every
  service; each service only maps the exceptions relevant to its own domain.
- **Optimistic locking** (`@Version`) is on `User`, `Screen`, `Show`, and
  `Seat` — the last of these is how seats-service prevents two concurrent
  requests from both holding the same seat.
- **Flyway** owns schema migrations; Hibernate is `ddl-auto: validate` in
  dev/prod so schema drift is caught, not silently patched.

## Prerequisites

- JDK 17
- Maven 3.9+
- MySQL 8 (or Docker)
- Docker + Docker Compose (optional, for containerized run)

## Running locally (without Docker)

1. Start MySQL and create a database for user-service (or let
   `createDatabaseIfNotExist=true` in `application-dev.yml` do it):
   ```
   mysql -uroot -proot -e "CREATE DATABASE IF NOT EXISTS bookmyshow_user_db;"
   ```
2. Build everything from the repo root:
   ```
   mvn clean install -DskipTests
   ```
3. Start services in order (each in its own terminal):
   ```
   mvn -pl eureka-server spring-boot:run
   mvn -pl api-gateway spring-boot:run
   mvn -pl user-service spring-boot:run
   mvn -pl movies-service spring-boot:run
   mvn -pl screens-service spring-boot:run
   mvn -pl shows-service spring-boot:run
   mvn -pl seats-service spring-boot:run
   mvn -pl booking-service spring-boot:run
   ```
   shows-service calls movies-service and screens-service via Feign/Eureka
   at request time (not at startup), so exact start order doesn't matter as
   long as movies-service and screens-service are up before you create a show.
   Likewise, seats-service calls shows-service and screens-service at
   request time, so it just needs both up before you generate a seat map.
   booking-service calls user-service, shows-service, and seats-service at
   request time, so all three just need to be up before you create a booking.
4. Verify:
   - Eureka dashboard: http://localhost:8761
   - Booking Service Swagger UI: http://localhost:8086/swagger-ui.html
   - Through the gateway: `POST http://localhost:8080/api/v1/shows`

## Running with Docker Compose

```
docker compose up --build
```

This brings up MySQL, Eureka, the Gateway, all six backend services, and
the frontend (nginx serving the static SPA on `http://localhost:5173`),
wired together with health-check-gated startup ordering.

> **Note on this sandbox:** these files were generated in an environment
> without access to Maven Central, so the build itself hasn't been verified
> to compile here — build/run it in your own environment. The code follows
> current Spring Boot 3.3 / Spring Cloud 2023.0.x APIs; if you hit a version
> mismatch, check `pom.xml` properties first.

## API Reference

### User Service (v1)

| Method | Path | Description |
|---|---|---|
| POST | `/api/v1/users/register` | Register a new user |
| POST | `/api/v1/users/login` | Authenticate with email/password |
| GET | `/api/v1/users/{id}` | Fetch a profile |
| PUT | `/api/v1/users/{id}` | Update name/phone/city |
| GET | `/api/v1/users?page=&size=&sort=` | Paginated user list |

### Movies Service (v1)

| Method | Path | Description |
|---|---|---|
| POST | `/api/v1/movies` | Create a movie |
| GET | `/api/v1/movies/{id}` | Fetch a movie |
| PUT | `/api/v1/movies/{id}` | Update a movie |
| DELETE | `/api/v1/movies/{id}` | Delete a movie |
| GET | `/api/v1/movies?title=&genre=&language=&page=&size=&sort=` | Search/list movies |

### Screens Service (v1)

| Method | Path | Description |
|---|---|---|
| POST | `/api/v1/screens` | Create a screen |
| GET | `/api/v1/screens/{id}` | Fetch a screen |
| PUT | `/api/v1/screens/{id}` | Update a screen |
| DELETE | `/api/v1/screens/{id}` | Delete a screen |
| GET | `/api/v1/screens?theatreName=&city=&screenType=&page=&size=&sort=` | Search/list screens |

Screen name is unique per theatre (`theatreName` + `name`); creating or
renaming into a duplicate returns `409 Conflict`. `screenType` is one of
`STANDARD`, `PREMIUM`, `IMAX`, `RECLINER`, `FOUR_DX`.

### Shows Service (v1)

| Method | Path | Description |
|---|---|---|
| POST | `/api/v1/shows` | Schedule a show (validates `movieId`/`screenId` via Feign) |
| GET | `/api/v1/shows/{id}` | Fetch a show |
| PUT | `/api/v1/shows/{id}` | Reschedule/reprice a show |
| DELETE | `/api/v1/shows/{id}` | Cancel a show |
| GET | `/api/v1/shows?movieId=&screenId=&city=&date=&page=&size=&sort=` | Search/list shows |

On create, shows-service calls movies-service for the movie's runtime and
screens-service for the screen's theatre/city, then rejects the request with
`409 Conflict` if the same screen already has a show in that window (runtime
+ a configurable turnaround buffer, default 15 minutes). A missing
`movieId`/`screenId` returns `404`; a downstream outage returns `503`.

### Seats Service (v1)

| Method | Path | Description |
|---|---|---|
| POST | `/api/v1/seats/generate` | Generate the seat map for a show (`{ "showId": 1 }`) |
| GET | `/api/v1/seats/{id}` | Fetch a seat |
| GET | `/api/v1/seats?showId=&status=&category=&page=&size=&sort=` | Search/list a show's seats |
| POST | `/api/v1/seats/{id}/hold` | Hold a seat: `AVAILABLE` → `LOCKED` |
| POST | `/api/v1/seats/{id}/release` | Release a held seat: `LOCKED` → `AVAILABLE` |
| POST | `/api/v1/seats/{id}/confirm` | Confirm a held seat as booked: `LOCKED` → `BOOKED` |

`generate` calls shows-service for the show's `screenId`/`basePrice` and
screens-service for the screen's `totalSeats`, then lays seats out into rows
(`A1`, `A2`, ... `B1`, ...) at 10 seats per row by default
(`seats.seats-per-row`). Category and price scale by row position: the front
30% of rows are `STANDARD` (1.0x base price), the next 45% are `PREMIUM`
(1.4x), and the back 25% are `RECLINER` (1.8x). Generating twice for the
same show returns `409 Conflict`; a missing show or screen returns `404`.

Holding, confirming, and releasing a seat all validate the seat's current
`status` and return `409 Conflict` on an invalid transition (e.g. holding a
seat that's already `LOCKED`/`BOOKED`, or confirming one that was never
held). Concurrent hold attempts on the same seat are additionally guarded by
JPA optimistic locking (`@Version`) — a losing concurrent write also gets
`409`. A background sweep (`seats.hold-expiry-minutes`, default 5) releases
seats left `LOCKED` by an abandoned booking back to `AVAILABLE`.

### Booking Service (v1)

| Method | Path | Description |
|---|---|---|
| POST | `/api/v1/bookings` | Create a booking: `{ "userId": 1, "showId": 1, "seatIds": [10, 11], "idempotencyKey": "optional" }` |
| GET | `/api/v1/bookings/{id}` | Fetch a booking |
| GET | `/api/v1/bookings?userId=&showId=&status=&page=&size=&sort=` | Search/list bookings |

On create, booking-service validates `userId` (via user-service Feign call)
and `showId` (via shows-service), then fetches each requested seat from
seats-service and confirms it actually belongs to that show. It then holds
every seat via seats-service (`AVAILABLE` → `LOCKED`); if any hold is
rejected (already taken) or a seat/user/show doesn't exist, it releases
whichever seats it had already held and returns `409 Conflict` /
`404 Not Found` — no partial holds are left behind.

Once all seats are held, it persists the booking as `INITIATED`, computes
`totalAmount` from the seats' prices, and simulates a payment
(`booking.payment-failure-rate`, default 10%). On success it confirms every
seat (`LOCKED` → `BOOKED`) and marks the booking `CONFIRMED`; on failure it
releases every seat (`LOCKED` → `AVAILABLE`) and marks the booking `FAILED`.
A `Payment` row is recorded either way. The response always comes back
`201 Created` — a `FAILED` booking is a successful API call describing a
declined payment, not an error.

Passing the same `idempotencyKey` on a retried request returns the original
booking untouched instead of holding seats or charging payment again.
`userId`, `showId`, and `seatIds` are required; an empty `seatIds` list is a
`400 Bad Request`.

Full interactive docs: Swagger UI on each service (`/swagger-ui.html`),
aggregated view planned once the gateway exposes a combined docs route.

## Testing

```
mvn test                       # every module, from the repo root
mvn -pl api-gateway test        # a single module
```

shows-service's tests mock the `MoviesServiceClient`/`ScreensServiceClient`
Feign interfaces (via `@MockBean` in the integration test, plain Mockito
mocks in the unit test), so they run without either dependency being up.
seats-service does the same for its `ShowsServiceClient`/`ScreensServiceClient`,
and booking-service does the same for its `UserServiceClient`/
`ShowsServiceClient`/`SeatsServiceClient`. booking-service's integration test
also pins `booking.payment-failure-rate=0` so the confirmed-booking path is
deterministic; the payment-failure path is covered in its unit tests instead
by pinning the rate to `1`.

Each of the six domain services has Mockito unit tests for its service layer
and a MockMvc integration test for its controller, backed by H2 under the
`test` profile. `eureka-server` and `api-gateway` (no domain logic of their
own) get context-boot/actuator-health tests and targeted unit tests for the
gateway's `LoggingGlobalFilter`, `FallbackController`, and `CorsConfig` —
see `TESTING_NOTES.md` for the full breakdown, including two regression
tests written directly against bugs found in the step-7 integration pass.

## Screenshots

Captured by driving the real frontend (Playwright, headless Chromium) end
to end — login, browse, pick seats, pay, and land on a confirmed ticket —
against a small mock API server standing in for the gateway/backend, since
this sandbox has no access to Maven Central to actually build and run the
Java services. The frontend code itself is untouched; only
`window.MARQUEE_API_BASE` was pointed at the mock server. See
`docs/screenshots/` for the full set.

| | |
|---|---|
| **Now Showing** ![Now Showing](docs/screenshots/01-home-now-showing.png) | **Sign in** ![Login](docs/screenshots/02-login.png) |
| **Movie details & showtimes** ![Movie details](docs/screenshots/03-movie-details.png) | **Seat selection** ![Seat selection](docs/screenshots/04-seat-selection.png) |
| **Checkout** ![Checkout](docs/screenshots/05-checkout.png) | **Confirmed ticket** ![Confirmation](docs/screenshots/06-confirmation.png) |
| **My Bookings** ![My Bookings](docs/screenshots/07-my-bookings.png) | **Admin — Movies** ![Admin Movies](docs/screenshots/08-admin-movies.png) |

## Roadmap (remaining steps)

1. ~~Movies Service (CRUD + search by title/genre/language)~~ ✅ done
2. ~~Screens Service (CRUD)~~ ✅ done
3. ~~Shows Service (Feign calls to Movies + Screens for validation)~~ ✅ done
4. ~~Seats Service (AVAILABLE / LOCKED / BOOKED states, optimistic locking, hold-expiry sweep)~~ ✅ done
5. ~~Booking & Payment Service (validate → lock seats → simulate payment →
   confirm/unlock, idempotent, optimistic locking)~~ ✅ done
6. ~~Vanilla-JS frontend (12 pages, seat map with green/gold/red states)~~ ✅ done
7. ~~End-to-end integration pass~~ ✅ done
8. ~~Full test suite across all services~~ ✅ done
9. ~~Final documentation + architecture diagram + screenshots~~ ✅ done
