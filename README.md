# TestPilot AI

[![CI](https://github.com/vasanthkumar-j/TestPilotAI/actions/workflows/ci.yml/badge.svg)](https://github.com/vasanthkumar-j/TestPilotAI/actions/workflows/ci.yml)
[![CD](https://github.com/vasanthkumar-j/TestPilotAI/actions/workflows/cd.yml/badge.svg)](https://github.com/vasanthkumar-j/TestPilotAI/actions/workflows/cd.yml)

**AI-Powered Test Case Generation & QA Analytics Framework** built with Java 17, Spring Boot, Thymeleaf, and MySQL — containerized with Docker, tested and deployed with GitHub Actions to AWS EC2.

- **Live Demo:** [https://testpilotai-73gh.onrender.com](https://testpilotai-73gh.onrender.com)
- **Health Endpoint:** [https://testpilotai-73gh.onrender.com/actuator/health](https://testpilotai-73gh.onrender.com/actuator/health)

---

## Architecture

```mermaid
flowchart LR
    User["QA Engineer / Browser"] -->|HTTP / HTTPS| Nginx["Nginx Reverse Proxy (Optional)"]
    Nginx --> App["TestPilot AI (Spring Boot 3.5 / Java 17)"]
    App -->|JPA / Hibernate| DB[("MySQL 8.0 (Docker or AWS RDS)")]
    App -.->|"GEMINI_API_KEY"| Gemini["Google Gemini API"]
    App --> Actuator["Actuator (/health, /info)"]

    subgraph CICD["GitHub Actions CI/CD"]
        GH["Push / PR to main"] --> CI["CI: Maven Build & Tests"]
        CI -->|On main success| CD["CD: Docker Build & Push"]
        CD --> Hub["Docker Hub"]
        CD -->|SSH Deploy| EC2["AWS EC2 (Docker Compose)"]
    end

    Hub -.->|docker compose pull| App
```

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language & Runtime | Java 17 (Eclipse Temurin) |
| Framework | Spring Boot 3.5.3 (Web, Thymeleaf, Data JPA, Validation, Actuator) |
| Database | MySQL 8.0 (H2 in-memory for automated tests) |
| PDF Reporting | iText PDF 5.5 |
| Build Tool | Maven 3.9 (Maven Wrapper `mvnw` / `mvnw.cmd`) |
| Testing | JUnit 5, Mockito, Spring Boot Test, MockMvc |
| Monitoring & Logging | Spring Boot Actuator + built-in Logstash JSON structured logging (`prod`) |
| Containerization | Multi-stage Docker (`eclipse-temurin:17-jre-alpine`), Docker Compose |
| CI/CD & Cloud | GitHub Actions, Docker Hub, AWS EC2 (Ubuntu), optional RDS & Nginx/Certbot |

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

| Dashboard | Generated Test Cases |
|---|---|
| `![Dashboard Screenshot](docs/screenshots/dashboard.png)` *(placeholder)* | `![Test Cases Screenshot](docs/screenshots/test-cases.png)` *(placeholder)* |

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

## Running Tests

Tests use an in-memory **H2** database (MySQL compatibility mode), so no local MySQL or Docker instance is required:

```bash
# Linux / macOS
./mvnw clean test

# Windows (PowerShell)
.\mvnw.cmd clean test
```

Surefire reports are generated under `target/surefire-reports/`.

---

## Monitoring Endpoints

| Endpoint | Status | Notes |
|---|---|---|
| `/actuator/health` | Exposed | Returns `{"status":"UP"}` (details hidden in `prod`) |
| `/actuator/info` | Exposed | Safe app metadata (`name`, `description`, `version`) |
| `/actuator/env`, `/beans`, `/mappings`, etc. | Disabled (`404`) | Blocked via `management.endpoints.access.default=none` |

---

## Deployment

For step-by-step AWS EC2, Docker Compose, optional RDS MySQL, GitHub Secrets, Nginx, and Let's Encrypt HTTPS instructions, see **[DEPLOYMENT.md](DEPLOYMENT.md)**.

### Environment Variables

See **[.env.example](.env.example)** for the complete list of configuration variables. Never commit `.env` or any real credentials to version control.
