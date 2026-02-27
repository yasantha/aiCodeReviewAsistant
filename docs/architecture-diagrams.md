# Architecture Diagrams

This document provides architecture visuals for the AI-powered code review platform.

## 1. System Context

```mermaid
flowchart LR
    U[End User<br/>Browser UI] -->|HTTPS REST| APP[Spring Boot App]
    APP -->|SQL| DB[(PostgreSQL)]
    APP -->|LLM API| AI[OpenAI / Compatible Provider]
    APP -->|Git Clone over HTTPS| BB[Bitbucket Repository]
```

## 2. Container / Component View

```mermaid
flowchart TB
    subgraph Frontend
        UI[Static Web UI<br/>index.html + app.js]
    end

    subgraph Backend["Spring Boot Backend"]
        AC[AuthController]
        PC[ProjectController]
        RC[ReviewController]
        ADC[AdminController]

        AUTH[AuthService + JWT]
        PROJ[ProjectService]
        SUB[SubmissionService]
        PROC[ReviewProcessingService @Async]
        STAT[StaticAnalysisService]
        AIA[AiAnalysisService]
        BIT[BitbucketImportService]
        SCORE[ScoringService]
        QUERY[ReviewQueryService]
        COMP[ReviewComparisonService]
    end

    subgraph Data
        PG[(PostgreSQL)]
    end

    subgraph External
        OAI[OpenAI API]
        BBR[Bitbucket]
    end

    UI --> AC
    UI --> PC
    UI --> RC

    AC --> AUTH
    PC --> PROJ
    RC --> SUB
    RC --> QUERY
    RC --> COMP
    RC --> BIT
    ADC --> PG

    SUB --> PROC
    PROC --> STAT
    PROC --> AIA
    PROC --> SCORE
    PROC --> PG
    AUTH --> PG
    PROJ --> PG
    QUERY --> PG
    COMP --> PG
    BIT --> BBR
    AIA --> OAI
```

## 3. Submission + Async Review Sequence

```mermaid
sequenceDiagram
    participant User as User/UI
    participant API as ReviewController
    participant Sub as SubmissionService
    participant DB as PostgreSQL
    participant Async as ReviewProcessingService
    participant Static as StaticAnalysisService
    participant AI as AiAnalysisService
    participant OpenAI as OpenAI API

    User->>API: POST /api/projects/{id}/submissions (or /bitbucket)
    API->>Sub: submit(project, user, code)
    Sub->>DB: INSERT code_submission (status=PENDING)
    Sub-->>API: submissionId/version/status
    API-->>User: 200 Accepted-style response

    Sub->>Async: processSubmission(submissionId) [@Async]
    Async->>DB: INSERT ai_request_log (PENDING)
    Async->>Static: analyzeJava(code)
    Static-->>Async: static issues
    Async->>AI: analyze(language, code)
    AI->>OpenAI: /chat/completions
    OpenAI-->>AI: JSON review
    AI-->>Async: ai issues + scores
    Async->>DB: INSERT review_result
    Async->>DB: INSERT issue[*]
    Async->>DB: UPDATE code_submission status=COMPLETED
    Async->>DB: UPDATE ai_request_log status=COMPLETED

    User->>API: GET /api/submissions/{id}/review
    API->>DB: SELECT review + issues
    API-->>User: scores + issues
```

## 4. Database ER Diagram

```mermaid
erDiagram
    USERS {
        bigint id PK
        varchar email UK
        varchar password_hash
        varchar role
        timestamp created_at
    }

    PROJECTS {
        bigint id PK
        varchar name
        varchar description
        bigint owner_id FK
        timestamp created_at
    }

    CODE_SUBMISSION {
        bigint id PK
        bigint project_id FK
        bigint submitted_by_id FK
        int version_number
        varchar language
        text code_content
        varchar status
        timestamp created_at
    }

    REVIEW_RESULT {
        bigint id PK
        bigint submission_id FK_UK
        int maintainability_score
        int performance_score
        int security_score
        int overall_rating
        varchar ai_severity
        timestamp created_at
    }

    ISSUE {
        bigint id PK
        bigint review_result_id FK
        varchar source
        varchar severity
        varchar category
        varchar description
        varchar suggestion
        text suggested_code
    }

    AI_REQUEST_LOG {
        bigint id PK
        bigint submission_id FK
        timestamp requested_at
        timestamp completed_at
        varchar status
        text prompt_excerpt
        text response_excerpt
        varchar error_message
    }

    USERS ||--o{ PROJECTS : owns
    USERS ||--o{ CODE_SUBMISSION : submits
    PROJECTS ||--o{ CODE_SUBMISSION : has
    CODE_SUBMISSION ||--|| REVIEW_RESULT : produces
    REVIEW_RESULT ||--o{ ISSUE : contains
    CODE_SUBMISSION ||--o{ AI_REQUEST_LOG : logs
```

## 5. Security View

```mermaid
flowchart LR
    C[Client] -->|POST /api/auth/register| A1[AuthController]
    C -->|POST /api/auth/login| A2[AuthController]
    A2 --> J[JWT token issued]
    C -->|Authorization: Bearer JWT| F[JwtAuthenticationFilter]
    F --> R[Role-based Authorization]
    R --> API[Protected API Endpoints]
```
