# AI-Assisted Development

## How AI Was Used

Copilot/AI assistance was used to discuss the assignment scope and trade-offs, propose the initial project structure,
REST endpoints, entity and DTO design, dynamic JPA filtering, validation approach, tests, and technical documentation.
The first implementation draft used H2; after reviewing the data and presentation goals, the design and code were
changed to use local PostgreSQL and a small static web client.

## Validation

AI-generated code was treated as a draft. I reviewed the design decisions and checked compiler output. The unit and
web/API tests run without a database. PostgreSQL integration tests were removed, so persistence behavior is not
covered by automated tests. Search, pagination, request validation, and the static UI/API boundary were also checked
against the assignment requirements. `mvnw clean install` passed with all 9 tests. Manual smoke checks covered the
UI, Swagger UI, OpenAPI document, and candidate create/read/update/delete endpoints. Flyway V1 was verified on a
fresh temporary PostgreSQL database; the existing local database was baselined without dropping its schema.

## Changes Made

- Replaced the initial H2 proposal with PostgreSQL after considering the relational model and local setup.
- Added a browser-based UI that calls the API, rather than leaving the solution API-only.
- Added normalized email uniqueness and database constraints instead of relying only on service checks.
- Added combined filtering, bounded pagination, and a stable page response DTO.
- Added unit and web/API tests; PostgreSQL integration tests were removed to keep the automated suite independent of
  a local test database.
- Replaced Hibernate schema auto-update with Flyway versioned migrations and Hibernate `ddl-auto=validate`.
- Used Java records for API DTOs and explicit entity methods instead of exposing JPA internals.

## Recommendations Declined

- Microservices were considered for the growth scenario, but a staged modular-monolith evolution was chosen to avoid
  distributed-system complexity until independent scaling, ownership, or reliability needs justify it.
- Authentication is deferred because the assignment does not define identity or permissions; the design document
  calls it out as required before real multi-user production use.
- I did not add a separate frontend build system or search engine before there was a need for either.

Before submission, update this document with any further changes you personally make and be ready to explain the
decisions and validation in your own words.
