# Flare Shop SME Portal Backend

Spring Boot backend for the Flare Shop SME Business Portal.

## What is included

- Spring Boot 3 backend
- JWT-based authentication foundation
- Role and permission seed data
- SME business, user, transaction, report, and customer-service modules
- Docker setup for local containers
- GitHub Actions workflow for CI

## Requirements

- Java 21 or newer
- Maven 3.9+ or Docker Desktop

## Quick start

### Option 1: Run locally with in-memory H2

This is the easiest way to start.

```bash
mvn spring-boot:run
```

The API starts at:

```text
http://localhost:8080
```

H2 console:

```text
http://localhost:8080/h2-console
```

Use these values:

- JDBC URL: `jdbc:h2:mem:smeportal`
- Username: `sa`
- Password: leave blank

### Option 2: Run with Docker and PostgreSQL

```bash
docker compose up --build
```

This starts:

- App on `http://localhost:8080`
- PostgreSQL on `localhost:5432`

PostgreSQL credentials:

- Database: `smeportal`
- Username: `postgres`
- Password: `postgres`

## Useful commands

Run tests:

```bash
mvn test
```

Build jar:

```bash
mvn clean package
```

## Main API groups

- `/api/auth`
- `/api/businesses`
- `/api/users`
- `/api/dashboard`
- `/api/transactions`
- `/api/reports`
- `/api/customer-service`
- `/api/support-ops`

## CI/CD readiness

This repo includes:

- `Dockerfile`
- `docker-compose.yml`
- `.github/workflows/backend-ci.yml`

That gives us a clean base for GitHub Actions now and Railway deployment later.

## Notes for Railway later

Railway works well with this setup because:

- the app is container-ready
- datasource values are read from environment variables
- PostgreSQL can be attached as a Railway service

When you ask, I can help you deploy this step by step to Railway.
