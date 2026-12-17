# Flight Management System (FMS)

[![CI](https://github.com/AkifKarakoc/flight-management-system/actions/workflows/ci.yml/badge.svg)](https://github.com/AkifKarakoc/flight-management-system/actions/workflows/ci.yml)

A microservice-based flight management system for flights, routes and reference data (airlines, airports, aircraft).
The backend is Spring Boot 3 (Java 17), the frontend is Vue 3 + TypeScript, and the infrastructure runs on Docker.

I designed and built this project from scratch during an internship. My goal was to solve the problems a real operations system runs into (consistency between services, authorization, caching, resilience) at a small scale but with sound engineering practices.

## Highlights

- **Two independent microservices:** Identity and reference data (`reference-service`) and operations (`flight-service`) each have their own schema, their own Redis database and their own deployment unit.
- **Role-based authorization:** A JWT-based `SUPER_ADMIN > ADMIN > OPERATOR > VIEWER` hierarchy. Only the super admin manages users, and the super admin account cannot be changed through the API.
- **Event-driven consistency:** Reference data changes are published to Kafka, and flight-service clears its cache from those events. Events are sent only after the database transaction commits.
- **Resilient service calls:** Retry and a circuit breaker (Resilience4j) make flight-service return `503` quickly when reference-service is down.
- **Excel import/export:** Row-by-row validation, preview and an error report. Works with IATA codes and registration numbers.
- **End-to-end demo data:** Mostly Turkish airports, airlines, aircraft, routes and flights for the coming days load with one command.
- **Tests and bugs found:** For example, I found and fixed a bug where `toUpperCase()` under the Turkish locale silently broke Kafka-driven cache invalidation, and added a regression test.

## Screenshots

| Dashboard | Flights |
|---|---|
| ![Dashboard with today's flights by status](docs/screenshots/dashboard.png) | ![Flight list with airline, route, aircraft and status](docs/screenshots/flights.png) |
| **Routes** | **User management (super admin only)** |
| ![Route list](docs/screenshots/routes.png) | ![User management](docs/screenshots/users.png) |

Screenshots taken with the demo data from `scripts/seed-demo.mjs`.

To run and try the project yourself, see [Quick start](#quick-start).

## Technical decisions

- **Why two services?** Identity and reference data change at a different pace from flight operations and have different authorization rules. Splitting them allows independent scaling and deployment. The cost is consistency between services, which I solved with Kafka events and cache invalidation.
- **Why Kafka?** flight-service caches reference-service data. To clear that cache without delay when reference data changes, I chose an event-driven notification over a synchronous call, so reference-service does not need to know who is listening.
- **Why a separate `SUPER_ADMIN` role?** In the first version the super admin was recognized only by the `"superadmin"` username. That was both fragile and insecure. Authority now comes from the role, the role cannot be assigned through the API, and the guards live in the service layer.
- **Why two different mechanisms in Redis?** `@Cacheable` for flight and route responses (simple and declarative), and a manually managed `RedisTemplate` for reference data that comes from another service (it must be evictable per entry from Kafka events).
- **Why Liquibase?** To version schema changes and manage the two services' schemas independently. Hibernate `ddl-auto` is off.

## Architecture

```
                    ┌──────────────┐
   Browser ───────▶ │   frontend   │  Vue 3 + nginx (:80) / Vite (:5173)
                    └──────┬───────┘
          /api/v1/auth, users,   │   /api/v1/flights, routes, excel
          airports, airlines,    │
          aircraft               │
             ┌───────────────────┴──────────────────┐
             ▼                                      ▼
   ┌───────────────────┐   REST (Basic Auth)  ┌────────────────┐
   │ reference-service │ ◀─────────────────── │ flight-service │
   │      :8081        │                      │     :8082      │
   └────┬───────┬──────┘     Kafka events     └───┬───────┬────┘
        │       │  ───── reference.events ────▶   │       │
        │       │                                 │       └─▶ flight.events (published)
        ▼       ▼                                 ▼
  MySQL fms_reference   Redis db0        MySQL fms_flight   Redis db1
```

| Component | Responsibility | Port |
|---|---|---|
| [reference-service](reference-service/README.md) | Authentication (JWT), user management, airline/airport/aircraft data | 8081 |
| [flight-service](flight-service/README.md) | Flights, routes, Excel import/export | 8082 |
| [frontend](frontend/README.md) | User interface | 80 (Docker), 5173 (development) |
| MySQL | Separate schemas for the two services (`fms_reference`, `fms_flight`) | 3307 (host) |
| Redis | Cache (reference-service db 0, flight-service db 1) | 6379 |
| Kafka + Zookeeper | Events between services | 9092, 2181 |
| Kafka UI | Topic and message monitoring | 8080 |

### Communication between services
- **Synchronous:** flight-service calls reference-service over REST when validating a flight. Authentication is HTTP Basic with the `flight-service-user` account. Calls are protected by Resilience4j: 3 attempts (with increasing backoff) and a circuit breaker. While the circuit is open, flight-service returns `503`.
- **Asynchronous:** reference-service publishes data changes to the `reference.events` topic. flight-service listens to these events and clears the matching cache entries. flight-service also publishes flight events to the `flight.events` topic (no service in the project consumes it yet).
- **Identity:** The user logs in to reference-service and receives a JWT. Both services validate the token with the same `JWT_SECRET`.

## Roles

| Role | Permissions |
|---|---|
| `SUPER_ADMIN` | Everything ADMIN can do + **user management**. Created once at startup and cannot be assigned through the API; it cannot be changed, deactivated or deleted. |
| `ADMIN` | Reference data (airlines, airports, aircraft) and flight/route operations. Cannot manage users. |
| `OPERATOR` | Flight, route and Excel operations. Read-only access to reference data. |
| `VIEWER` | Read-only. |

There is no registration screen; only `SUPER_ADMIN` creates users. The role hierarchy (`SUPER_ADMIN > ADMIN`) is defined in both services.

Users created at startup (passwords come from `.env`): `superadmin` (SUPER_ADMIN), `operator` (OPERATOR), `viewer` (VIEWER), and `flight-service-user` (VIEWER) for calls between services. The super admin creates ADMIN users from the UI.

## Quick start

### Prerequisites
- **Just to try it:** Docker and Node.js 18+ (for the demo data script).
- **To develop:** additionally Java 17 and Node.js 20.19+ / 22.12+.

### 1. Environment variables
```bash
cp .env.example .env
```
`.env.example` contains working example values meant **only for a local demo**; you don't need to edit anything. For a real environment, generate your own values (`JWT_SECRET` must be the Base64 form of at least 32 random bytes, e.g. `openssl rand -base64 64`). `.env` is not committed.

| Variable | Description |
|---|---|
| `DB_PASSWORD` | MySQL root password |
| `JWT_SECRET` | JWT signing key (both services use the same value) |
| `SERVICE_PASSWORD` | Password of `flight-service-user` (flight-service uses it to call reference-service) |
| `SUPERADMIN_PASSWORD` | Password of `superadmin`. If it is empty and no super admin exists, reference-service **does not start**. |
| `OPERATOR_PASSWORD`, `VIEWER_PASSWORD` | Passwords of the example users |

### 2a. Everything in Docker (easiest)
```bash
docker-compose up --build
```
UI: http://localhost. Kafka UI: http://localhost:8080.

### 2b. Development (recommended): infrastructure in Docker, services locally
Windows PowerShell:
```powershell
./dev.ps1
```
The script loads `.env`, starts MySQL/Redis/Kafka, and opens reference-service, flight-service and Vite in separate windows. UI: http://localhost:5173.
Options: `-SkipInfra` (if the infrastructure is already up), `-NoFrontend`.

To run it by hand:
```bash
docker-compose -f docker-compose-infra.yml up -d       # infrastructure only
cd reference-service && ./mvnw spring-boot:run          # .env variables must be in the environment
cd flight-service && ./mvnw spring-boot:run
cd frontend && npm install && npm run dev
```
Wait for MySQL to be `healthy` before starting the services (`docker ps`). On a fresh database volume the first start can take a minute, and during that time the services fail with `Communications link failure`. `dev.ps1` does this waiting for you.

Only Docker Compose reads the `.env` file. When running with `mvnw` you must put the variables in the environment, otherwise you get `Could not resolve placeholder 'JWT_SECRET'`. `dev.ps1` does this for you.

Don't run `dev.ps1` at the same time as the full Docker stack; the ports collide (stop it first with `docker-compose down`).

### 3. Demo data
While the services are running:
```bash
node scripts/seed-demo.mjs
```
- **Reference data** (21 airports, 9 airlines, 17 aircraft) is loaded automatically by reference-service on first start through Liquibase (`007-seed-demo-reference-data`). It is mostly Turkish: Istanbul, Sabiha Gökçen, Ankara, Izmir, Antalya and other major airports, plus Frankfurt, London, Paris, Amsterdam, Dubai and New York. Aircraft registrations are not real; they are for the demo (such as `TC-D01`).
- **Routes and flights** are loaded by the script: 27 routes (domestic, connecting and international) and flights for today and the next 7 days. Today's flights become `ARRIVED`, `EN_ROUTE` or `SCHEDULED` depending on the time, so the dashboard looks populated on first open. Because the dates are generated relative to today and flights in the past are rejected, this is done by a script rather than a migration. The script can be re-run; it skips existing records. Some scheduled flights are set to `DELAYED` and `CANCELLED` as examples.
- Change the number of days with `DAYS=14 node scripts/seed-demo.mjs`.

### Demo accounts
With the values in `.env.example`:

| User | Password | Role | What they can do |
|---|---|---|---|
| `superadmin` | `Demo-Super-Admin-1` | SUPER_ADMIN | Everything, plus user management (the "Users" menu) |
| `operator` | `Demo-Operator-1` | OPERATOR | Flight, route and Excel operations; can only view reference data |
| `viewer` | `Demo-Viewer-1` | VIEWER | Read-only |

To try the ADMIN role, log in as `superadmin` and create an ADMIN user from the Users screen.

## Database
Schemas are created and updated automatically by Liquibase when a service starts. Each service's changelog is in its own `src/main/resources/db/changelog` folder. `init-db.sql` creates the two databases on MySQL's first start.

## Tests
```bash
cd reference-service && ./mvnw test
cd flight-service && ./mvnw test
cd frontend && npx vue-tsc --noEmit        # type check
```
The `contextLoads` tests need running MySQL, Redis and Kafka (`docker-compose -f docker-compose-infra.yml up -d`).

GitHub Actions runs the same tests on every push and pull request: it starts the infrastructure from `docker-compose-infra.yml` with the demo values in `.env.example`, runs both services' tests, and type-checks and builds the frontend.

## Kafka topics

| Topic | Publisher | Consumer | Content |
|---|---|---|---|
| `reference.events` | reference-service | flight-service | Airline/airport/aircraft create, update, deactivate, delete |
| `flight.events` | flight-service | (none) | Flight create, update, status change, delete; route events |

Events are published after the database transaction commits.

## Security notes
- Secrets live in `.env`, which is not committed. `.env.example` is a template.
- In local development, CORS is open to `localhost` origins.
- The system also works on machines with a Turkish locale (case conversions use `Locale.ROOT`).
