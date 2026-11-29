# Candidate Management — Technical Design

## System Overview

Candidate Management is a web application for maintaining and searching candidate records. It consists of a static
browser UI and a REST API served by the same Spring Boot application. Candidate data is persisted in PostgreSQL.

```text
Browser
  ├── static UI ─────────────── served by Spring Boot
  └── REST requests ──────────> Controller
                                  ↓
                               Service
                                  ↓
                               Repository
                                  ↓
                              PostgreSQL

Spring Boot startup ──────────> Flyway database migrations
```

The backend is a layered modular monolith: it is built and deployed as one application, with responsibilities
separated between API, business logic, and persistence layers.

## Application Architecture

| Layer / package | Responsibility |
|---|---|
| `controller` | REST endpoints, HTTP status codes, and request validation |
| `service` / `service.impl` | Use-case behavior, business rules, and transaction boundaries |
| `repository` | Spring Data JPA persistence operations |
| `entity` | Internal JPA persistence model |
| `dto.request` / `dto.response` | API input and output contracts |
| `mapper` | Conversion between DTOs and entities |
| `specification` | Dynamic composition of candidate search predicates |
| `exception` | Domain exceptions and consistent problem-detail responses |
| `enums` | Controlled candidate status values |
| `config` | OpenAPI metadata |

The request flow is:

1. A controller binds and validates the incoming request.
2. The service applies business rules and coordinates the use case.
3. The repository reads or writes candidate data.
4. The mapper converts internal entities to response DTOs.
5. The controller returns the HTTP response.

The JPA entity is not exposed as the API contract.

## Data Model

The current model contains one `Candidate` entity. Candidate status represents the candidate's overall state in the
candidate pool.

| Attribute | Representation | Constraints |
|---|---|---|
| ID | Generated numeric identifier | Primary key |
| First name, last name | Text | Required |
| Email | Text | Required, normalized to lowercase, unique |
| Phone | Text | Optional |
| Current role | Text | Required |
| Location | Text | Optional |
| Skills | Text | Optional; stored as free-form text |
| Years of experience | Whole number | Required, non-negative |
| Status | Controlled enum | `APPLIED`, `SCREENING`, `INTERVIEW`, `OFFER`, `HIRED`, `REJECTED` |
| Created / updated timestamps | UTC instants | Managed by the application |

The model does not include jobs or applications. If status needs to represent progress for a particular job, introduce
`Job` and `Application` entities and associate that status with an application. Skills are currently free-form text;
normalizing them would support structured skill matching and analytics.

## Persistence

PostgreSQL stores candidate records. Flyway applies versioned SQL migrations from
`src/main/resources/db/migration`; Hibernate is configured with `ddl-auto=validate` and checks entity mappings against
the migrated schema without changing it.

Database connection settings are supplied through environment variables or the ignored local
`application-local.properties` file. Credentials should not be committed to source control.

## REST API

The REST API is the interface used by the browser UI and other clients.

| Method | Path | Behavior |
|---|---|---|
| `POST` | `/api/candidates` | Validate and create a candidate; return `201 Created` |
| `GET` | `/api/candidates/{id}` | Return one candidate or `404 Not Found` |
| `GET` | `/api/candidates` | Search and filter candidates; return a paginated response |
| `PUT` | `/api/candidates/{id}` | Fully replace editable candidate fields |
| `DELETE` | `/api/candidates/{id}` | Delete a candidate; return `204 No Content` |

The collection endpoint accepts:

| Parameter | Matching behavior |
|---|---|
| `search` | Case-insensitive partial match across first name, last name, email, current role, and skills |
| `role` | Case-insensitive partial match on current role |
| `location` | Case-insensitive partial match on location |
| `skill` | Case-insensitive partial match on skills |
| `status` | Exact match on candidate status |
| `minimumExperience` | Minimum years of experience |
| `page`, `size`, `sort` | Zero-based pagination and sorting; maximum page size is 100 |

Supplied filters combine with AND; fields searched by `search` combine with OR. Text matching is case-insensitive.
Sort fields are restricted to `id`, `firstName`, `lastName`, `email`, `currentRole`, `location`,
`yearsOfExperience`, `status`, `createdAt`, and `updatedAt`.

The API returns an application-owned page DTO rather than exposing Spring Data's `Page` serialization. Invalid input
returns `400 Bad Request`, duplicate email returns `409 Conflict`, and unknown IDs return `404 Not Found`. Errors use
Spring `ProblemDetail` responses.

OpenAPI documentation is available at `/v3/api-docs`, with the interactive Swagger UI at `/swagger-ui.html`.

## Validation and Transactions

Request DTOs enforce input constraints. The service normalizes email and text fields and checks business rules;
database constraints provide a final guarantee for uniqueness and data integrity. Create, update, and delete
operations are transactional.

## Testing

The automated suite uses JUnit 5 and Mockito for service-level unit tests, and Spring MVC tests for the HTTP contract.
These tests do not require a database connection. PostgreSQL persistence, database constraints, transactions, and
database-backed filtering are not covered by automated integration tests.

## Security and Evolution

Authentication and role-based authorization are not currently implemented. They are required before exposing the
application to multiple users in a production environment.

For growth, keep the current service boundaries clear. Add separate job and application concepts when per-vacancy
workflows are needed. Consider normalized skills or indexed full-text search when structured matching or measured
query performance requires them. See [scalability.md](./scalability.md) for staged growth considerations.
