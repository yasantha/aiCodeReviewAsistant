# AI-Powered Code Review Platform (Spring Boot)

Mini backend platform inspired by SonarQube/GitHub Review/DeepCode with AI enhancement.

## Stack
- Java 17
- Spring Boot 3
- Spring Security + JWT
- PostgreSQL
- Docker + Docker Compose
- OpenAI-compatible API integration

## Implemented Features
- Authentication: register/login, JWT, roles (`USER`, `ADMIN`)
- Project module: create/list projects
- Code submission module: versioned code submissions per project
- Two-layer analysis engine:
  - Static rule checks (Java + Spring risks)
  - AI analysis with structured JSON prompt
- Async review processing:
  - Submission saved as `PENDING`
  - Async AI + static review
  - Result persisted and status updated
- Review history and score comparison:
  - Maintainability/performance/security/overall scores
  - Compare two submission versions
- AI request logging endpoint for admins

## Data Model
- `users`
- `projects`
- `code_submission`
- `review_result`
- `issue`
- `ai_request_log`

## Run Locally
1. Start Postgres:
```bash
docker compose up -d postgres
```
2. Set environment variables as needed:
```bash
set DB_URL=jdbc:postgresql://localhost:5432/code_review
set DB_USERNAME=postgres
set DB_PASSWORD=postgres
set JWT_SECRET=your-32-plus-char-secret
set OPENAI_API_KEY=your-key
```
3. Run app with Maven:
```bash
mvn spring-boot:run
```

Open web UI: `http://localhost:8080/`

Or run app with Gradle:
```bash
gradle bootRun
```

## Run With Docker
```bash
docker compose up --build
```

## Build Commands
Maven:
```bash
mvn clean package
```

Gradle:
```bash
gradle clean build
```

## API Overview
- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/projects`
- `GET /api/projects`
- `POST /api/projects/{projectId}/submissions`
- `POST /api/projects/{projectId}/submissions/bitbucket`
- `GET /api/projects/{projectId}/submissions`
- `GET /api/submissions/{submissionId}/review`
- `GET /api/reviews/compare?fromSubmissionId={id}&toSubmissionId={id}`
- `GET /api/admin/ai-requests` (ADMIN only)

### Bitbucket Submission Payload
`POST /api/projects/{projectId}/submissions/bitbucket`

```json
{
  "repoUrl": "https://bitbucket.org/workspace/repository.git",
  "branch": "main",
  "subPath": "src/main/java",
  "username": "bitbucket-username",
  "appPassword": "bitbucket-app-password"
}
```

## Notes
- If `OPENAI_API_KEY` is missing, AI analysis returns fallback values so the pipeline still works.
- `spring.jpa.hibernate.ddl-auto=update` is used for fast iteration. Switch to migrations (Flyway/Liquibase) for production.
- Minimal web UI is available at `/` for login, project creation, paste submission, Bitbucket submission, and review dashboard.

## Architecture
- See diagrams: [docs/architecture-diagrams.md](docs/architecture-diagrams.md)
- Editable draw.io file: [docs/architecture.drawio](docs/architecture.drawio)
