# HR Platform

Enterprise Employee Management System built as a Java 21 Spring Boot backend and React 19 TypeScript frontend.

## Stack

- Backend: Java 21, Spring Boot 3.3, Spring Security, JWT, OAuth2 client, JPA, Flyway, MapStruct, Lombok, Springdoc OpenAPI
- Frontend: React 19, TypeScript, Vite, TanStack Query, Zustand, TailwindCSS, shadcn-style primitives, Recharts
- Infrastructure: PostgreSQL 16, Redis, Docker Compose

## Architecture

```mermaid
flowchart LR
  UI[React Frontend] --> API[Spring Boot REST API]
  API --> APP[Application Services]
  APP --> DOMAIN[Domain Model]
  APP --> DB[(PostgreSQL)]
  APP --> REDIS[(Redis)]
  API --> OAUTH[Google OAuth2]
  APP --> STORAGE[Local S3-like Storage]
  APP --> NOTIFY[Email + In-app Notifications]
```

The backend is organized around Clean Architecture package boundaries:

- `domain`: entities, enums, repository ports
- `application`: use cases, DTOs, mappers
- `infrastructure`: persistence, security, storage, external integrations
- `presentation`: controllers and API exception handling

## Run Locally

```bash
cd hr-platform
docker compose up --build
```

Frontend: http://localhost:3000
Backend: http://localhost:8080
Swagger UI: http://localhost:8080/swagger-ui.html

## Local Development

Backend:

```bash
cd hr-platform/backend
mvn spring-boot:run
```

Frontend:

```bash
cd hr-platform/frontend
npm install
npm run dev
```

## Current Step

This scaffold includes the monorepo structure, backend foundation, core HR domain entities, REST APIs for authentication, employees, leave workflow, attendance, payroll, document upload, notifications, audit logging, Flyway schema, frontend shell, protected routes, dashboard, employee table, and Docker Compose.

Next recommended steps:

1. Add password reset and email verification token flows.
2. Add admin role management and stricter own-record authorization checks.
3. Add Testcontainers integration tests and frontend component tests.

## API Slices

- `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/refresh`, `POST /api/auth/logout`
- `GET/POST/PUT/DELETE /api/employees`
- `POST /api/leaves`, `POST /api/leaves/{id}/approve`, `POST /api/leaves/{id}/reject`
- `POST /api/attendance/clock-in`, `POST /api/attendance/clock-out`
- `POST /api/payroll`, `GET /api/payroll/employee/{employeeId}`
- `POST /api/employees/{employeeId}/documents`
- `GET /api/notifications`

## Verification Notes

- Frontend production build passes with `npm run build`.
- Backend compilation requires Maven or Docker daemon access. The host has Java 21 installed, but Maven is not installed and Docker daemon access is denied for the current user.
