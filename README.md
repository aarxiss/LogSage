# LogSage

**LogSage** is a small Java web service for reviewing Java application logs. It parses `.log` and `.txt` files, groups repeated errors by normalized message and first stack frame, classifies likely causes, stores reports, and provides actionable checks with a copyable Markdown export.

The application is inspired by the architecture and scope of the public [ServerSage example](https://github.com/emil720a1/ServerSage). LogSage implements its own Java application log domain, parser, rules, interface, and data model.

## Stack

- Java 21, Spring Boot 3.4, Spring MVC, Spring Data JPA, Bean Validation
- H2 file database by default; PostgreSQL 16 via Docker Compose
- JUnit 5, Spring MockMvc; parser and API tests
- Maven, Docker, Docker Compose
- HTML, CSS, JavaScript web interface

## Run locally

Requires JDK 21 and Maven 3.9 or later.

```powershell
.\mvnw.cmd spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080). The default H2 database is stored under `data/` and survives restarts. Create a project, then select `samples/startup-error.log` from the upload control to view an example report.

## Run with PostgreSQL

```powershell
.\mvnw.cmd package
docker compose up --build
```

The database waits for its health check before the web service starts. Open [http://localhost:8080](http://localhost:8080). The Compose configuration uses a named volume for PostgreSQL data.

## Run tests

```powershell
.\mvnw.cmd test
```

The suite covers repeated-signature grouping, category and severity rules, informational-line filtering, project creation, input validation, log upload, persistence, and history retrieval.

## Capabilities

- Create and rename projects for development, test, production, and custom environments.
- Upload UTF-8 `.log` and `.txt` files up to 10 MB.
- Detect common memory, dependency, timeout, database/connection, permission, and null-reference failures.
- Keep the first source line and up to five example line numbers for each group.
- Inspect saved analysis history and filter it by project.
- Export a concise Markdown report for an issue or incident note.
- Validate project names and log files with readable error responses.

## API

| Method | Route | Purpose |
|---|---|---|
| `GET` | `/api/v1/projects` | List projects |
| `POST` | `/api/v1/projects` | Create a project |
| `PUT` | `/api/v1/projects/{id}` | Rename or change environment |
| `POST` | `/api/v1/projects/{id}/analyses` | Analyze multipart field `file` |
| `GET` | `/api/v1/projects/{id}/analyses` | List saved reports |
| `GET` | `/api/v1/analyses/{id}` | View report and findings |
| `GET` | `/api/v1/analyses/{id}/export` | Download Markdown |

## Architecture

`ProjectController` and `AnalysisController` expose DTO-based HTTP endpoints. Services validate the use-case rules and coordinate persistence. JPA repositories own database access. `LogParser` groups incoming messages in insertion order using SHA-256 signatures, keeping the work bounded by the number of distinct findings rather than retaining duplicate report rows. `ApiExceptionHandler` maps validation and not-found failures into consistent JSON responses.

## Database configuration

H2 is used for a quick local start. For a PostgreSQL server, activate the `postgres` profile and set `DB_URL`, `DB_USER`, and `DB_PASSWORD`. Compose supplies these settings for local container runs. No production secrets are committed.

## Sample data

`samples/startup-error.log` contains synthetic messages. It has no real user data and can be used for a first run or demo.
