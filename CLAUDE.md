# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

See also the README files: `README.md` (overview, setup, roles), `reference-service/README.md`, `flight-service/README.md`, `frontend/README.md`.

## Project Overview

New-FMS is a microservices-based Flight Management System built with Spring Boot (backend), Vue 3 + TypeScript (frontend), and containerized with Docker. The system manages flights, routes, and reference data (airlines, airports, aircraft) with event processing via Kafka.

There is no root Maven project. Each service (`reference-service`, `flight-service`) has its own `pom.xml` and `mvnw`.

## Architecture

### Microservices
- **reference-service** (port 8081): Manages airlines, airports, aircraft, users, and authentication (JWT)
- **flight-service** (port 8082): Handles flights, routes, and Excel import/export operations
- **frontend** (Vue 3 + TypeScript): User interface. In Docker, nginx serves it and proxies `/api/v1/*` to the two services; in development the Vite proxy (`vite.config.ts`) does the same. A new API path must be added to both `nginx.conf` and `vite.config.ts`.

### Infrastructure Components
- **MySQL Database**: Shared instance with separate schemas (`fms_reference`, `fms_flight`); host port 3307
- **Redis**: Caching layer (reference-service uses db 0, flight-service uses db 1)
- **Kafka**: Event streaming between services (topics: `reference.events`, `flight.events`)
- **Zookeeper**: Kafka coordination
- **Kafka UI** (port 8080): Monitoring and debugging

### Service Communication
- **Synchronous**: flight-service → reference-service via REST (`ReferenceServiceClient`), authenticated with HTTP Basic as the `flight-service-user` account. Calls are wrapped with Resilience4j Retry + CircuitBreaker (`application.yml` → `resilience4j`); an open circuit returns 503.
- **Asynchronous**: reference-service publishes `reference.events`; flight-service consumes them to invalidate caches. flight-service publishes `flight.events` (no consumer in this repo). Events are sent after the DB transaction commits.

## Development Commands

### Everything (Docker)
```bash
# Requires .env (copy .env.example). Docker Compose reads .env automatically.
docker-compose up --build
```

### Local development (recommended)
```powershell
./dev.ps1              # loads .env, starts MySQL/Redis/Kafka, opens both services and Vite
./dev.ps1 -SkipInfra   # infrastructure already running
```
Or manually: `docker-compose -f docker-compose-infra.yml up -d`, then run each service. Only Docker Compose reads `.env`; when running with `mvnw` the variables (`JWT_SECRET`, `DB_PASSWORD`, `SERVICE_PASSWORD`, `SUPERADMIN_PASSWORD`, ...) must be in the environment, otherwise startup fails with `Could not resolve placeholder 'JWT_SECRET'`. Do not run `dev.ps1` while the full Docker stack is up (port clash).

### Demo data
Reference demo data (airports, airlines, aircraft) is loaded by Liquibase changeset `007-seed-demo-reference-data`. Routes and upcoming flights are created by `node scripts/seed-demo.mjs` (needs both services running; idempotent). It lives outside a migration because flights need future dates.

### Backend
```bash
cd reference-service && ./mvnw spring-boot:run
cd flight-service && ./mvnw spring-boot:run
./mvnw test        # per service
```

### Frontend
```bash
cd frontend
npm install
npm run dev              # http://localhost:5173
npm run build            # vue-tsc type check + production build
npx vue-tsc --noEmit     # type check only
```

### Database Management
Liquibase migrations run automatically on service startup (`src/main/resources/db/changelog` in each service). Hibernate `ddl-auto` is `none`, so every schema change needs a changeset. Note the `chk_user_role` check constraint on `users` (changeset `006`); adding a role needs a migration.

## Roles and Security

- Roles: `SUPER_ADMIN` > `ADMIN` > `OPERATOR` > `VIEWER` (hierarchy `SUPER_ADMIN > ADMIN` is defined as a `RoleHierarchy` bean in both services).
- `SUPER_ADMIN`: only role that can manage users (`UserController`). Created at startup by `DataInitializer` if no user has the role (needs `SUPERADMIN_PASSWORD`; startup fails otherwise). Cannot be updated, deactivated or deleted, and the role cannot be assigned through the API. Detection is by role, never by username.
- `ADMIN`: reference data writes and everything OPERATOR can do. Cannot manage users.
- `OPERATOR`: flight, route and Excel writes. `VIEWER`: read only.
- No registration endpoint; users are created by the super admin.
- JWT tokens are issued by reference-service; both services validate them with the same `JWT_SECRET`. The token carries the role; flight-service reads it from the token.
- The frontend mirrors the hierarchy in `utils/permissions.ts`; UI restrictions are convenience only, authorization is enforced by the backend (`@PreAuthorize`).

## Key Technical Patterns

### Caching
- flight-service `CacheConfig` holds both mechanisms: `@Cacheable` caches `flights_v2` / `routes_v2` (JDK serialization, so cached responses must be `Serializable`) and a JSON `RedisTemplate` used by `ReferenceDataCacheService` for airline/airport/aircraft lookups. TTLs come from `cache.redis.ttl.*` in `application.yml`.
- Kafka `reference.events` invalidate the reference entries and also clear `flights_v2` (and `routes_v2` for airport events), because those responses embed reference data.
- reference-service caches its own reads in Redis and evicts on writes.

### Error Handling
- Global exception handlers in both services (`GlobalExceptionHandler`); 401/403 are returned as JSON.
- The frontend axios interceptor logs the user out and redirects to `/login` on 401 (there is no token refresh flow in the UI) and shows a message on 403.
- Service health checks via Spring Actuator (`/actuator/health`).

### Gotchas
- **Never call `toUpperCase()` / `toLowerCase()` without a locale.** On Turkish systems `"Airline".toUpperCase()` becomes `"AİRLİNE"`, which broke Kafka cache invalidation and could corrupt IATA/ICAO codes. Use `Locale.ROOT`.
- `flight-service` `AircraftDto.model` is a plain `String` on purpose; do not reintroduce a copy of reference-service's `AircraftModel` enum there.
- Flight dates in the past are rejected on create/update, which matters when writing test requests.

## Database Schema

### Reference Service (`fms_reference`)
- `airlines`, `airports` (IATA/ICAO codes), `aircraft`, `users` (roles, active flag)

### Flight Service (`fms_flight`)
- `routes`: route definitions with via airports stored as JSON
- `flights`: flight instances linked to routes, airline and aircraft (by ID, no cross-service foreign keys)

## Environment Configuration

- Configuration comes from `.env` (git-ignored; `.env.example` is the template): `DB_PASSWORD`, `JWT_SECRET`, `SERVICE_PASSWORD`, `SUPERADMIN_PASSWORD`, `OPERATOR_PASSWORD`, `VIEWER_PASSWORD`.
- Profiles: `default` for local development with external dependencies, `docker` for the container network (hosts `mysql`, `redis`, `kafka`, `reference-service`).
- Never commit secrets or hard-code them in `docker-compose.yml`.

## Testing

- Unit tests with JUnit 5 and Mockito (e.g. `UserServiceTest`, `ReferenceEventListenerTest`).
- `contextLoads` tests need a running MySQL and fail without it; this is expected offline.
- TestContainers is a dependency of reference-service but no test uses it yet. The frontend has no test setup; use `npx vue-tsc --noEmit` for type checking.

## Excel Integration

flight-service includes Excel import/export (Apache POI, `.xlsx` only): preview/validation, import with per-row error reporting, export and template generation. Import rows use IATA codes and registration numbers instead of internal IDs.

## Development Notes

- Java 17 is required for backend services; Node.js 20.19+ or 22.12+ for the frontend
- MapStruct for DTO mapping (annotation processors configured)
- Lombok for boilerplate reduction
- Liquibase for database version control
