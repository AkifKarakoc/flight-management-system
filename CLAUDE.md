# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

New-FMS is a microservices-based Flight Management System built with Spring Boot (backend), Vue 3 + TypeScript (frontend), and containerized with Docker. The system manages flights, routes, and reference data (airlines, airports, aircraft) with real-time event processing via Kafka.

## Architecture

### Microservices
- **reference-service** (port 8081): Manages airlines, airports, aircraft, and user authentication (JWT)
- **flight-service** (port 8082): Handles flights, routes, and Excel import/export operations  
- **frontend** (Vue 3 + TypeScript): User interface communicating with backend services

### Infrastructure Components
- **MySQL Database**: Shared database with separate schemas (`fms_reference`, `fms_flight`)
- **Redis**: Caching layer (reference-service uses db 0, flight-service uses db 1)
- **Kafka**: Event streaming for inter-service communication
- **Zookeeper**: Kafka coordination
- **Kafka UI** (port 8080): Monitoring and debugging

### Service Communication
- **Synchronous**: flight-service → reference-service via REST API (`ReferenceServiceClient`)
- **Asynchronous**: Event publishing via Kafka for data consistency
- **Frontend**: Communicates with both services through API gateway patterns

## Development Commands

### Backend (Spring Boot Services)
```bash
# Build and run with Docker Compose (recommended)
docker-compose up --build

# Run individual services locally (requires local MySQL, Redis, Kafka)
cd reference-service && ./mvnw spring-boot:run
cd flight-service && ./mvnw spring-boot:run

# Build JAR files
./mvnw clean package

# Run tests
./mvnw test
```

### Frontend (Vue 3 + TypeScript)
```bash
cd frontend
npm install
npm run dev     # Development server
npm run build   # Production build
npm run preview # Preview production build
```

### Database Management
```bash
# Liquibase migrations are handled automatically on service startup
# Manual migration commands in each service:
./mvnw liquibase:update
./mvnw liquibase:rollback
```

## Key Technical Patterns

### Inter-Service Communication
- **Bulk Validation**: flight-service validates all entities (airline, aircraft, airports) in single API call to reference-service
- **Caching Strategy**: reference-service uses Redis caching with Kafka events for cache invalidation
- **Service Discovery**: Services communicate via Docker network with static hostnames

### Data Flow
1. Frontend authenticates with reference-service (JWT tokens)
2. Flight operations require validation of reference entities (airlines, aircraft, airports)
3. Changes to reference data trigger Kafka events consumed by flight-service
4. Cache invalidation ensures data consistency across services

### Error Handling
- Global exception handlers in both services (`GlobalExceptionHandler`)
- Frontend interceptors handle 401 responses with automatic token refresh
- Service health checks via Spring Actuator

### Security
- JWT-based authentication handled by reference-service
- All services share same JWT secret for token validation
- CORS configuration for frontend communication

## Database Schema

### Reference Service (`fms_reference`)
- `airlines`: Airline master data
- `airports`: Airport master data with IATA codes
- `aircraft`: Aircraft fleet information
- `users`: System users and authentication

### Flight Service (`fms_flight`)
- `routes`: Flight route definitions with via airports (JSON)
- `flights`: Flight instances linked to routes and aircraft

## Environment Configuration

### Docker Environment Variables
- Database credentials and connections
- Kafka bootstrap servers
- Redis configuration
- JWT secrets (shared across services)
- Service URLs for inter-service communication

### Profiles
- `default`: Local development with external dependencies
- `docker`: Container environment with Docker network hosts

## Testing Strategy

- Unit tests with JUnit 5 and Spring Boot Test
- Integration tests using TestContainers for database testing
- Frontend testing setup with Vue Test Utils (configuration in place)

## Excel Integration

flight-service includes Excel import/export functionality:
- Apache POI for Excel processing
- Bulk flight/route import with validation
- Error reporting for failed imports
- Template generation for data entry

## Monitoring and Observability

- Spring Actuator endpoints for health checks
- Kafka UI for message monitoring
- Application logs with structured logging
- Redis monitoring capabilities

## Development Notes

- Java 17 is required for backend services
- Node.js 20+ required for frontend development
- MapStruct for DTO mapping (annotation processors configured)
- Lombok for boilerplate reduction
- Liquibase for database version control