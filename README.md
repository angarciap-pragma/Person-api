# person-api

Reactive microservice that manages person enrollment in bootcamp iterations for On-Class.

## User Story 7

As an admin
I need to enroll a person in a bootcamp iteration
So that participant assignments are centrally controlled with business rules.

## Business Rules Implemented

1. Bootcamp iteration must exist before enrollment.
2. A person cannot enroll twice in the same bootcamp iteration.
3. A person can be enrolled in at most 5 simultaneous bootcamps.
4. A person cannot enroll in overlapping bootcamp schedules.
5. Enrollment identity is the person email (case-insensitive).

## Tech Stack

- Java 21
- Spring Boot 3.4.3
- Spring WebFlux
- Spring Data R2DBC (MySQL)
- Flyway
- OpenAPI / Swagger
- JUnit 5 + Reactor Test + Mockito

## Architecture

Hexagonal architecture (ports and adapters):

- `domain`: models, business exceptions, and use-case contracts.
- `application`: use-case implementation with business orchestration.
- `infrastructure/input/rest`: WebFlux handler/router, DTOs, exception mapping.
- `infrastructure/output/mysql`: reactive persistence adapter.
- `infrastructure/output/webclient`: bootcamp-api integration adapter.

## Endpoint HU7

### Enroll Person

- Method: `POST`
- Path: `/api/v1/persons/enrollments`
- Success HTTP: `200 OK`

#### Request

```json
{
  "email": "student@onclass.com",
  "bootcampId": 10
}
```

#### Response (200)

```json
{
  "id": 1,
  "email": "student@onclass.com",
  "enrolledBootcampIds": [10]
}
```

#### Error Codes

- `400 Bad Request`: invalid payload or validation rule failure.
- `404 Not Found`: bootcamp iteration does not exist.
- `409 Conflict`: duplicate enrollment or schedule overlap.
- `500 Internal Server Error`: unexpected error or external integration failure.

## Database

Initial migration: `V1__create_table_persons.sql`

- table `persons`
- columns:
  - `id` (PK auto-increment)
  - `email` (`VARCHAR(120)`)
  - `normalized_email` (`VARCHAR(120)`, unique)
  - `enrolled_bootcamp_ids` (`VARCHAR(255)`, CSV)

## Environment Variables

Configured in `application.properties`:

- `DB_HOST` (default `localhost`)
- `DB_PORT` (default `3306`)
- `DB_NAME` (default `person_db`)
- `DB_USER` (default `person_user`)
- `DB_PASSWORD` (default `person_pass`)
- `BOOTCAMP_API_BASE_URL` (default `http://localhost:8082`)

## Local Run

1. Start MySQL and create database `person_db`.
2. Start `bootcamp-api` on port `8082`.
3. Run this project:

```powershell
.\gradlew.bat bootRun
```

Service URL: `http://localhost:8083`

## API Docs

- Swagger UI: `http://localhost:8083/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8083/v3/api-docs`

## Tests

Run tests:

```powershell
.\gradlew.bat test
```
