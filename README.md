# Candidate Management

A Java 17 and Spring Boot application for recruiters and hiring managers to manage and search candidate records.
The project serves a lightweight web UI and a REST API from one application.

## Project structure

```text
src/main/java/com/candidate/management/
├── CandidateManagementApplication.java
├── constants/       # Shared API path constants
├── config/          # OpenAPI documentation metadata
├── controller/      # HTTP endpoints and request validation
├── dto/
│   ├── request/     # Create, update, and search inputs
│   └── response/    # Candidate and paginated responses
├── entity/          # JPA persistence model
├── enums/           # Candidate status values
├── exception/       # Domain exceptions and global error handling
├── mapper/          # Entity/DTO mapping
├── repository/     # Spring Data persistence
├── service/         # Use-case contract
│   └── impl/        # Transactional service implementation
└── specification/  # Composable candidate search filters

src/main/resources/
├── db/migration/           # Versioned Flyway schema migrations
└── static/                 # HTML, CSS, and JavaScript client
src/test/java/com/candidate/management/
├── controller/
└── service/
docs/
├── technical-design.md
├── ai-usage.md
└── scalability.md
```

The design follows the requested layers without adding unused placeholders. For example, successful responses use
resource DTOs and errors use Spring `ProblemDetail`, so there is no generic `ApiResponse` or custom `ErrorResponse`.
OpenAPI metadata is configured for the interactive Swagger UI. Flyway manages versioned schema migrations and
Hibernate validates the schema. Custom JPA configuration and Docker files are not included because they are not part
of the agreed implementation choices; the trade-offs are documented in the design doc.

## Features

- Create, view, update, and delete candidates
- Case-insensitive partial search across candidate name, email, current role, and skills
- Combine role, location, skill, status, and minimum-experience filters
- Paginated search results (maximum 100 candidates per page)
- Request validation and problem-detail error responses
- PostgreSQL persistence
- Versioned schema migrations with Flyway and Hibernate schema validation
- Interactive Swagger UI and generated OpenAPI specification
- Unit and web/API tests (no database connection required)

## Requirements

- Java 17 or newer
- PostgreSQL running locally
- Maven (the included Maven wrapper is recommended)

## Database setup

Create the application database. With PostgreSQL command-line tools:

```powershell
createdb -U postgres candidate_management
```

You can also create the database with pgAdmin. Flyway applies the schema migrations in `src/main/resources/db/migration`
on startup; Hibernate validates the resulting schema.

For local development, create `application-local.properties` in the project root (next to `pom.xml`). It is ignored
by Git and is not packaged with the application:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/candidate_management
spring.datasource.username=postgres
spring.datasource.password=<your-local-postgres-password>
```

The application imports this file when present. Environment variables `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`
remain supported for other environments. Do not commit local credentials.

If you already have a non-empty database created before Flyway was introduced, verify that its schema matches V1,
then baseline it once before normal startup:

```powershell
$env:SPRING_FLYWAY_BASELINE_ON_MIGRATE = "true"
$env:SPRING_FLYWAY_BASELINE_VERSION = "1"
.\mvnw.cmd spring-boot:run
```

Stop the application after it starts with `Ctrl+C`, then clear the one-time baseline settings:

```powershell
Remove-Item Env:\SPRING_FLYWAY_BASELINE_ON_MIGRATE
Remove-Item Env:\SPRING_FLYWAY_BASELINE_VERSION
```

The baseline records the existing schema as version 1 without recreating tables. See
[technical-design.md](./docs/technical-design.md) for the migration and validation decisions.

## Instructions to run the application

1. Start PostgreSQL and make sure the `candidate_management` database exists. See [Database setup](#database-setup)
   if it has not been created yet.
2. Create `application-local.properties` next to `pom.xml` and configure the database URL, username, and password.
   This file is ignored by Git. Alternatively, configure `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in the
   environment.
3. From the project directory, start the application:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   The application uses Spring Boot's default port, 8080. Flyway applies pending migrations at startup, and Hibernate
   validates the schema.

4. Open the application:

   - Web UI: `http://localhost:8080`
   - REST API: `http://localhost:8080/api/candidates`
   - Swagger UI: `http://localhost:8080/swagger-ui.html`
   - OpenAPI JSON: `http://localhost:8080/v3/api-docs`

To stop the application, focus the terminal running it and press `Ctrl+C`.

On macOS/Linux, run the application with `./mvnw spring-boot:run`.

## Test

Run the unit and web/API test suite without a database connection:

```powershell
.\mvnw.cmd test
```

PostgreSQL persistence and query behavior are not covered by automated integration tests.

## API

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/candidates` | Create candidate |
| `GET` | `/api/candidates/{id}` | Get candidate |
| `GET` | `/api/candidates` | Search and filter candidates |
| `PUT` | `/api/candidates/{id}` | Replace editable candidate fields |
| `DELETE` | `/api/candidates/{id}` | Delete candidate |

Example search:

```text
GET /api/candidates?search=java&role=engineer&location=Bangalore&status=INTERVIEW&minimumExperience=3&page=0&size=20&sort=lastName,asc
```

Supported sort fields are `id`, `firstName`, `lastName`, `email`, `currentRole`, `location`,
`yearsOfExperience`, `status`, `createdAt`, and `updatedAt`.

Example create body:

```json
{
  "firstName": "Ada",
  "lastName": "Lovelace",
  "email": "ada@example.com",
  "phone": "555-0100",
  "currentRole": "Software Engineer",
  "location": "Bangalore",
  "skills": "Java, Spring, PostgreSQL",
  "yearsOfExperience": 5,
  "status": "SCREENING"
}
```
