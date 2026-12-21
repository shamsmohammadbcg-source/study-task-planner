# 📚 Study Task Planner (DLBCSPJWD01)

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-brightgreen)
![Maven](https://img.shields.io/badge/Maven-3.9+-blue)
[![CI](https://github.com/shamsmohammadbcg-source/study-task-planner/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/shamsmohammadbcg-source/study-task-planner/actions/workflows/ci.yml)

A small web application to **create, prioritize, and complete study tasks**.
Originally built as a portfolio project for the IU course **Project Java and Web Development (DLBCSPJWD01)**, this application is being extended as an AWS DevOps and developer experience project.

## Features (MVP)
- View all tasks (loaded from the backend on page load)
- Add a task with:
  - title
  - due date (`YYYY-MM-DD`)
  - priority (`Low | Medium | High`)
- Mark a task as done / undo done
- Delete a task
- Filter tasks in the UI: **All / Open / Done**
- Responsive UI (desktop + mobile viewport)

## Tech stack
- **Backend:** Java 17 + Spring Boot (REST API)
- **Frontend:** HTML + CSS + Vanilla JavaScript (Fetch API)
- **Data exchange format:** JSON
- **Persistence:** PostgreSQL 16, Spring Data JPA and Flyway schema migrations
- **Tests:** Spring Boot integration tests (MockMvc) against PostgreSQL; Python unit tests and container smoke/persistence checks
- **DevOps:** GitHub Actions, Maven dependency caching, Python pipeline diagnostics, Docker and Docker Compose

## Project structure (important folders)
```
study-task-planner/
├─ src/main/java/com/studyplanner/
│  ├─ model/        # Domain model (Task)
│  ├─ web/          # REST controller + request DTOs + exception handler
│  ├─ service/      # Business logic
│  └─ repo/         # Spring Data JPA repository
├─ src/main/resources/
│  ├─ static/       # Frontend: index.html, styles.css, app.js
│  ├─ db/migration/ # Flyway SQL migrations
│  └─ application.properties
├─ src/test/java/   # Integration tests (MockMvc)
├─ tools/           # Pipeline diagnostics and persistence smoke test
├─ compose.yaml     # Local PostgreSQL and optional app/test containers
└─ .github/workflows/ci.yml
```

## Requirements

- Java 17 and Maven 3.9+
- Docker Engine and Docker Compose v2 for the local database

## Run the application locally

Start the local development database:

```bash
docker compose up -d --wait db
```

Configure the connection before starting Spring Boot (Bash example):

```bash
export DB_URL=jdbc:postgresql://127.0.0.1:5432/studyplanner
export DB_USER=studyplanner
export DB_PASSWORD=local_dev_password
mvn spring-boot:run
```

For PowerShell, use `$env:DB_URL = "jdbc:postgresql://127.0.0.1:5432/studyplanner"`,
`$env:DB_USER = "studyplanner"` and `$env:DB_PASSWORD = "local_dev_password"`.

Open http://localhost:8080. The frontend is served by Spring Boot.
Flyway applies the database schema automatically; Hibernate validates it.

These example credentials are for local development only. If you set a different
password in Compose, use the same value in the application. Do not commit or
reuse real cloud credentials.

## Run tests and build a JAR

Start the isolated test database on port 5433:

```bash
docker compose --profile test up -d --wait test-db
export TEST_DB_URL=jdbc:postgresql://127.0.0.1:5433/studyplanner_test
export TEST_DB_USER=studyplanner_test
export TEST_DB_PASSWORD=local_test_password
mvn clean verify
python -m unittest discover -s tools/tests -v
```

In PowerShell, set the three `TEST_DB_*` environment variables with
`$env:NAME = "value"` instead of `export`.

The three Java integration tests clear the task table before each test.
**Never point `TEST_DB_*` at a production or personal database.**

## Run the containerized application

After `mvn clean verify` has produced the executable JAR:

```bash
docker compose --profile app up -d --build app
```

Open http://localhost:8080. Stop any previously started local Java process
first so port 8080 is free. The local database uses a named Docker volume.

## CI and developer tooling

The workflow uses a fresh PostgreSQL service container, runs Python unit tests
and Java integration tests, generates the Maven diagnostic report, builds the
Docker image and checks the application's HTTP endpoint. The persistence check
creates a task through the API, recreates the app container, confirms that
the task still exists in PostgreSQL, and deletes the test task.

See [CI reliability experiment](docs/ci-reliability.md) for the documented
compilation failure and recovery.

## REST API documentation

### Data model: Task
A task contains:
- `id` (number)
- `title` (string, required)
- `dueDate` (string, format `YYYY-MM-DD`)
- `priority` (`Low` | `Medium` | `High`)
- `done` (boolean)

### Endpoints
- `GET /api/tasks`  
  Returns a JSON array of tasks.

- `POST /api/tasks`  
  Creates a new task. Returns the created task (HTTP 201).

- `PUT /api/tasks/{id}`  
  Updates an existing task (including toggling `done`). Returns the updated task (HTTP 200).

- `DELETE /api/tasks/{id}`  
  Deletes a task. Returns HTTP 204 if deleted.

### Example requests (curl)

Create a task:
```bash
curl -X POST http://localhost:8080/api/tasks   -H "Content-Type: application/json"   -d '{"title":"Write Phase 2 slides","dueDate":"2026-02-20","priority":"High"}'
```

List tasks:
```bash
curl http://localhost:8080/api/tasks
```

Update a task (toggle done):
```bash
curl -X PUT http://localhost:8080/api/tasks/1   -H "Content-Type: application/json"   -d '{"title":"Write Phase 2 slides","dueDate":"2026-02-20","priority":"High","done":true}'
```

Delete a task:
```bash
curl -X DELETE http://localhost:8080/api/tasks/1
```

### Validation rules (backend)
- `title` must not be blank
- `dueDate` must match `YYYY-MM-DD`
- `priority` must be `Low`, `Medium`, or `High`

If validation fails, the backend returns HTTP 400 with a JSON body like:
```json
{
  "error": "Validation failed",
  "fields": {
    "title": "Title must not be blank",
    "priority": "priority must be Low, Medium, or High"
  }
}
```

## Server-side persistence

Tasks are stored in the PostgreSQL `tasks` table. PostgreSQL generates task IDs;
Flyway records and applies versioned schema migrations under `db/migration`.

Application container replacement does not delete database records. For local
development, Docker Compose stores the development database in a named volume.
`docker compose down` stops and removes containers but retains that volume.
Do not use `docker compose down -v` unless you intend to delete local data.

The previous JSON file is not imported automatically. Back up `data/tasks.json`
before switching storage if it contains data that you want to retain.

## Responsive UI
The UI layout adapts to smaller screens via CSS (mobile-friendly spacing and stacking).
You can preview mobile view in Chrome DevTools (device toolbar).

## Troubleshooting
**Port 8080 already in use**
- Stop the other program using port 8080, or change `server.port` in `application.properties`.

**Database connection or migration fails**
- Verify PostgreSQL is healthy and `DB_URL`, `DB_USER` and `DB_PASSWORD` match the intended database.
- Review the application logs for connection and Flyway errors.

**App loads but buttons don’t work**
- Check browser DevTools Console for errors.
- Ensure the backend is running and `http://localhost:8080/api/tasks` returns data.

---
If you’re using this repository for the IU portfolio:
- The Phase 2 PPTX should contain screenshots (desktop + responsive) and an embedded screencast.
- The Phase 3 submission requires exporting and zipping this repository folder.

