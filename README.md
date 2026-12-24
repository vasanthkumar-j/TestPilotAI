# TestPilot AI

[![CI](https://github.com/vasanthkumar-j/TestPilotAI/actions/workflows/ci.yml/badge.svg)](https://github.com/vasanthkumar-j/TestPilotAI/actions/workflows/ci.yml)

**AI-Powered Test Case Generation & QA Analytics Framework** built with Java 17, Spring Boot, Thymeleaf, and MySQL — containerized with Docker, tested with GitHub Actions CI, and deployed live on Render with Aiven MySQL.

- **Live Demo:** [https://testpilotai-73gh.onrender.com](https://testpilotai-73gh.onrender.com)
- **Health Endpoint:** [https://testpilotai-73gh.onrender.com/actuator/health](https://testpilotai-73gh.onrender.com/actuator/health)

> Hosted on a free tier, so the first load after inactivity may take about 30 seconds.

---

## Architecture

```mermaid
flowchart LR
    User["QA Engineer / Browser"] -->|HTTPS| Render["Render (Docker Web Service)"]
    Render -->|TLS / JDBC| DB[("Aiven MySQL")]
    Render -.->|"GEMINI_API_KEY"| Gemini["Google Gemini API"]
    Render --> Actuator["Actuator (/health, /info)"]

    subgraph CI["GitHub Actions CI"]
        GH["Push / PR to main"] --> Build["Maven Build, Tests & JaCoCo"]
        Build --> Artifacts["Surefire & JaCoCo Artifacts"]
    end

    GH -.->|Auto-deploy from main| Render
```

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language & Runtime | Java 17 (Eclipse Temurin) |
| Framework | Spring Boot 3.5.3 (Web, Thymeleaf, Data JPA, Validation, Actuator) |
| Security | BCrypt password hashing (`spring-security-crypto`), env-driven secrets |
| Database | MySQL 8.0 (Aiven MySQL in prod, H2 in-memory for tests) |
| PDF Reporting | iText PDF 5.5 |
| Build Tool | Maven 3.9 (Maven Wrapper `mvnw` / `mvnw.cmd`) |
| Testing & Coverage | JUnit 5, Mockito, Spring Boot Test, MockMvc, AssertJ, JaCoCo 0.8.12 |
| Monitoring & Logging | Spring Boot Actuator + built-in Logstash JSON structured logging (`prod`) |
| Containerization | Multi-stage Docker (`eclipse-temurin:17-jre-alpine`), Docker Compose |
| CI & Hosting | GitHub Actions CI, Render (Docker), Aiven MySQL (optional AWS EC2 guide in `DEPLOYMENT.md`) |

---

## Features

- **Dashboard & Analytics** (`/` & `GET /dashboard`): Tracks total requirements, generated test cases, high-risk test cases, duplicates, and coverage percentage with Chart.js visualizations.
- **AI Test Case Generation** (`POST /ai/generate`): Calls the Google Gemini API (via `x-goog-api-key` header) to generate structured test cases (Positive, Negative, Validation, Boundary), links them to the saved requirement, checks duplicates against existing records, and falls back gracefully to deterministic sample cases if `GEMINI_API_KEY` is unset or unreachable.
- **Requirement & Test Case CRUD** (`/requirements`, `/testcases`): Create, list, update (including execution status & actual results), and delete requirements and test cases.
- **Risk Scoring & Priority** (`GET /risk/calculate`): Computes and sorts risk scores & priorities (`High`, `Medium`, `Low`) dynamically from stored test cases.
- **Duplicate Detection** (`GET /duplicate/check`): Detects duplicate test cases from the database using normalized title matching.
- **Coverage Tracking** (`GET /coverage`): Calculates live requirement coverage percentage and status (`GOOD`, `AVERAGE`, `POOR`) from linked test cases.
- **PDF Report Export** (`GET /report`): Generates downloadable PDF summaries via iText using live dashboard metrics.
- **User Management** (`/users`): User registration, login, update, and delete endpoints with **BCrypt** password hashing.
- **Production Readiness**: Environment-driven secrets, hardened `/actuator/health` & `/actuator/info` (all other Actuator endpoints disabled), non-root Docker container, graceful shutdown, and structured JSON logs in `prod`.

---

## Screenshots

| Login | Requirement Input |
|---|---|
| `![Login Screenshot](docs/screenshots/login.png)` *(placeholder)* | `![Requirement Input Screenshot](docs/screenshots/requirement-input.png)` *(placeholder)* |

| Generated Test Cases | Dashboard |
|---|---|
| `![Generated Test Cases Screenshot](docs/screenshots/generated-test-cases.png)` *(placeholder)* | `![Dashboard Screenshot](docs/screenshots/dashboard.png)` *(placeholder)* |

---

## Local Setup

### Prerequisites
- **With Docker:** Docker Desktop (or Docker Engine + Compose v2)
- **Without Docker:** JDK 17+ and MySQL 8.0 running locally

### Option 1: Run with Docker (Recommended)

```bash
# 1. Copy the environment template and fill in your local values
cp .env.example .env

# 2. Build and start the app + MySQL containers
docker compose up --build -d

# 3. Check status and health
docker compose ps
curl http://localhost:8080/actuator/health
```

Open `http://localhost:8080` in your browser. To stop:

```bash
docker compose down
```

### Option 2: Run without Docker

1. Ensure MySQL 8.0 is running and create the database:
   ```sql
   CREATE DATABASE testpilotai;
   ```
2. Set environment variables (never hardcode secrets in `application.properties`):
   - **Linux / macOS (Bash):**
     ```bash
     export DB_URL="jdbc:mysql://localhost:3306/testpilotai"
     export DB_USERNAME="root"
     export DB_PASSWORD="your_local_password"
     export GEMINI_API_KEY="your_gemini_api_key"
     ./mvnw spring-boot:run
     ```
   - **Windows (PowerShell):**
     ```powershell
     $env:DB_URL="jdbc:mysql://localhost:3306/testpilotai"
     $env:DB_USERNAME="root"
     $env:DB_PASSWORD="your_local_password"
     $env:GEMINI_API_KEY="your_gemini_api_key"
     .\mvnw.cmd spring-boot:run
     ```
   *(Alternatively, create a gitignored `src/main/resources/application-local.properties` and run with `--spring.profiles.active=local`.)*

3. Open `http://localhost:8080`.

---

## Testing

Tests run against an in-memory **H2** database (MySQL compatibility mode), so no local MySQL or Docker instance is required.

- **Frameworks:** JUnit 5, Mockito, Spring Boot Test (`@SpringBootTest`), MockMvc, AssertJ, H2, JaCoCo `0.8.12`
- **Total Tests:** **36** (**29 unit tests** across 9 service test classes, **7 integration tests** across 3 classes)
- **Measured Coverage (JaCoCo):**
  - **Line coverage:** **81.59%** (`390 / 478` lines)
  - **Branch coverage:** **68.27%** (`71 / 104` branches)

```bash
# Linux / macOS
./mvnw -B clean verify

# Windows (PowerShell)
.\mvnw.cmd -B clean verify
```

Reports are generated at `target/surefire-reports/` and `target/site/jacoco/` (and uploaded as artifacts on every GitHub Actions CI run).

---

## Monitoring Endpoints

| Endpoint | Status | Notes |
|---|---|---|
| `/actuator/health` | Exposed | Returns `{"status":"UP","groups":["liveness","readiness"]}` (details hidden in `prod`) |
| `/actuator/info` | Exposed | Safe app metadata (`name`, `description`, `version`) |
| `/actuator/env`, `/beans`, `/mappings`, etc. | Disabled (`404`) | Blocked via `management.endpoints.access.default=none` |

---

## Deployment

- **Live Hosting:** **Render** (Docker web service, built from `Dockerfile`, auto-deploys from `main`)
- **Database:** **Aiven for MySQL** (TLS/SSL enabled via `sslMode=REQUIRED`)
- **Environment Variables:** Configured directly in Render (see **[.env.example](.env.example)** for the full variable list; never commit `.env` or real secrets).

An optional step-by-step **AWS EC2 (+ optional RDS, Nginx, Let's Encrypt HTTPS)** deployment guide is also available in **[DEPLOYMENT.md](DEPLOYMENT.md)** (not currently used for the live deployment).
