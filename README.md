# SETU — Campus Opportunity & Referral Hub

SETU is a full-stack application for students and alumni to connect around job opportunities and referrals. Students can maintain career profiles, explore opportunities, track applications, and request referrals. Alumni can manage their profiles and referral requests. Administrators can review platform activity and moderate opportunities, companies, and accounts.

The repository contains a React client and a Spring Boot REST API. The API uses an in-memory H2 database for local development and PostgreSQL with Flyway migrations in production.

[![Java 17](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot 3.2.3](https://img.shields.io/badge/Spring%20Boot-3.2.3-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![React 18](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=222)](https://react.dev/)
[![Vite 5](https://img.shields.io/badge/Vite-5-646CFF?logo=vite&logoColor=white)](https://vite.dev/)
[![PostgreSQL](https://img.shields.io/badge/Production%20DB-PostgreSQL-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![H2](https://img.shields.io/badge/Development%20DB-H2-09476B)](https://www.h2database.com/)

## Contents

- [Capabilities](#capabilities)
- [Architecture](#architecture)
- [Application lifecycle](#application-lifecycle)
- [Data model](#data-model)
- [Technology](#technology)
- [Repository layout](#repository-layout)
- [Run locally](#run-locally)
- [API reference](#api-reference)
- [Configuration](#configuration)
- [Deployment](#deployment)
- [Screenshots and demo](#screenshots-and-demo)
- [Potential next steps](#potential-next-steps)

## Capabilities

### Student

- Maintain a profile with academic details, skills, portfolio links, and resume URLs.
- Browse and filter published opportunities; bookmark opportunities of interest.
- Submit applications and follow their status history.
- Find alumni and send referral requests.
- View in-app notifications and student application analytics.

### Alumni

- Maintain a profile with company, designation, experience, and referral availability.
- Browse the alumni directory and manage incoming referral requests.
- Create opportunities for administrator review.
- View referral history and in-app notifications.

### Administrator

- Review and verify companies and opportunities.
- View users and change account status.
- Review platform analytics and audit logs.
- Access the administrator dashboard and notifications.

Self-registration supports the `STUDENT` and `ALUMNI` roles. The production administrator is created from environment variables at startup; admin credentials are not stored in the repository.

## Architecture

```mermaid
flowchart LR
    Browser[React 18 + Vite browser app]
    Client[React Router + Axios client]
    API[Spring Boot REST API]
    Auth[Spring Security + JWT]
    Services[Application services]
    Data[Spring Data JPA / Hibernate]
    H2[(H2 in development)]
    PG[(PostgreSQL in production)]

    Browser --> Client
    Client -->|JSON / Bearer token| API
    API --> Auth
    Auth --> Services
    Services --> Data
    Data --> H2
    Data --> PG
```

The frontend stores the issued JWT in browser `localStorage` and sends it as a Bearer token on API requests. Successful controller responses use a JSON envelope with `success`, `message`, `data`, and `timestamp` fields. Login, registration, and the health endpoint are public; other API routes require authentication, with role and ownership checks applied by the security configuration and services.

## Application lifecycle

Applications use the statuses defined by the backend enum. The service validates transitions when an application status is changed.

```mermaid
stateDiagram-v2
    [*] --> APPLIED
    APPLIED --> SCREENING
    SCREENING --> OA
    OA --> TECH_INTERVIEW
    TECH_INTERVIEW --> HR_INTERVIEW
    HR_INTERVIEW --> SELECTED
    APPLIED --> REJECTED
    SCREENING --> REJECTED
    OA --> REJECTED
    TECH_INTERVIEW --> REJECTED
    HR_INTERVIEW --> REJECTED
```

The available application statuses are `APPLIED`, `SCREENING`, `OA`, `TECH_INTERVIEW`, `HR_INTERVIEW`, `SELECTED`, and `REJECTED`.

## Data model

The production schema is defined in `backend/src/main/resources/db/migration/V1__create_application_schema.sql`.

```mermaid
erDiagram
    USERS ||--o| STUDENT_PROFILES : has
    USERS ||--o| ALUMNI_PROFILES : has
    COMPANIES ||--o{ ALUMNI_PROFILES : employs
    COMPANIES ||--o{ OPPORTUNITIES : lists
    USERS ||--o{ OPPORTUNITIES : creates
    USERS ||--o{ RESUMES : owns
    USERS ||--o{ APPLICATIONS : submits
    OPPORTUNITIES ||--o{ APPLICATIONS : receives
    APPLICATIONS ||--o{ APPLICATION_STATUS_HISTORY : records
    USERS ||--o{ APPLICATION_STATUS_HISTORY : changes
    USERS ||--o{ REFERRAL_REQUESTS : requests
    USERS ||--o{ REFERRAL_REQUESTS : receives
    OPPORTUNITIES o|--o{ REFERRAL_REQUESTS : relates_to
    USERS ||--o{ USER_SKILLS : has
    SKILLS ||--o{ USER_SKILLS : assigned
    USERS ||--o{ BOOKMARKS : saves
    OPPORTUNITIES ||--o{ BOOKMARKS : bookmarked
    USERS ||--o{ NOTIFICATIONS : receives
    USERS o|--o{ AUDIT_LOGS : acts_in

    USERS {
        bigint id PK
        string email UK
        string role
        string status
    }
    STUDENT_PROFILES {
        bigint id PK
        bigint user_id FK,UK
        string major
        decimal gpa
    }
    ALUMNI_PROFILES {
        bigint id PK
        bigint user_id FK,UK
        bigint company_id FK
        string designation
    }
    COMPANIES {
        bigint id PK
        string name UK
        boolean is_verified
    }
    OPPORTUNITIES {
        bigint id PK
        bigint company_id FK
        bigint created_by_user_id FK
        string status
        date deadline
    }
    RESUMES {
        bigint id PK
        bigint user_id FK
        string file_url
    }
    APPLICATIONS {
        bigint id PK
        bigint student_id FK
        bigint opportunity_id FK
        bigint resume_id FK
        string current_status
    }
    APPLICATION_STATUS_HISTORY {
        bigint id PK
        bigint application_id FK
        bigint changed_by_user_id FK
        string status
    }
    REFERRAL_REQUESTS {
        bigint id PK
        bigint student_id FK
        bigint alumni_id FK
        bigint opportunity_id FK
        string status
    }
    SKILLS {
        bigint id PK
        string name UK
        string category
    }
    USER_SKILLS {
        bigint id PK
        bigint user_id FK
        bigint skill_id FK
        string proficiency_level
    }
    BOOKMARKS {
        bigint id PK
        bigint user_id FK
        bigint opportunity_id FK
    }
    NOTIFICATIONS {
        bigint id PK
        bigint user_id FK
        boolean is_read
    }
    AUDIT_LOGS {
        bigint id PK
        bigint user_id FK
        string action
        string entity_type
    }
```

`student_profiles` and `alumni_profiles` each have a unique user reference. Applications and bookmarks also enforce uniqueness for a user/opportunity pair. Resumes are stored as URL references; this project does not implement file upload or object storage.

## Technology

| Area | Technologies |
| --- | --- |
| Frontend | React 18, Vite 5, React Router 6, Axios, Lucide React, CSS |
| Backend | Java 17, Spring Boot 3.2.3, Spring Web, Spring Security, Spring Data JPA, Hibernate, Bean Validation |
| Authentication | JWT with JJWT; BCrypt password hashing |
| Database | H2 for development; PostgreSQL for production; Flyway migrations |
| Build and deployment | Maven Wrapper, npm, Docker, Render Blueprint, Vercel configuration |

## Repository layout

```text
SETU/
├── backend/
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   └── src/
│       ├── main/java/com/campus/hub/
│       │   ├── config/       # Admin bootstrap and application config
│       │   ├── controller/  # REST endpoints
│       │   ├── dto/         # Request and response objects
│       │   ├── entity/      # JPA entities and enums
│       │   ├── exception/   # Error handling and exceptions
│       │   ├── repository/ # Spring Data repositories
│       │   ├── security/   # JWT and authorization policies
│       │   └── service/    # Business logic
│       ├── main/resources/
│       │   ├── db/migration/ # PostgreSQL Flyway migrations
│       │   ├── application*.properties
│       │   ├── schema-h2.sql
│       │   └── data-h2.sql  # Development seed data
│       └── test/            # Backend unit tests
├── frontend/
│   ├── package.json
│   ├── vercel.json
│   └── src/
│       ├── components/
│       ├── context/
│       ├── pages/
│       └── services/api.js
├── Dockerfile
├── render.yaml
└── README.md
```

## Run locally

### Requirements

- Java 17
- Node.js and npm

No external database is needed for the default local profile. The backend defaults to the `dev` profile, which initializes an in-memory H2 database from the development schema and seed scripts.

### Start the backend

In a terminal from the repository root:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

On macOS or Linux, use `./mvnw spring-boot:run` instead. The API listens on `http://localhost:8080`; its health endpoint is `http://localhost:8080/actuator/health`.

### Start the frontend

In a second terminal:

```powershell
cd frontend
npm ci
npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api` requests to the local backend on port 8080.

The sign-in page has demo-account autofill for the development seed data. The seeded accounts are development-only and are not created in production.

### Build and test

```powershell
# Backend, from backend/
.\mvnw.cmd verify

# Frontend, from frontend/
npm run build
```

## API reference

The API is rooted at `/api`. Send `Authorization: Bearer <token>` for authenticated requests. Login and registration return the token in the response data. Admin endpoints require the `ADMIN` role. Student and alumni operations also enforce role and record ownership rules in the application services.

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/api/auth/register` | Register a student or alumni account |
| `POST` | `/api/auth/login` | Authenticate and receive a JWT |
| `GET` | `/api/student/profile/{userId}` | Read a student profile |
| `PUT` | `/api/student/profile/{userId}` | Update a student profile |
| `GET` | `/api/alumni/directory?company={name}` | List alumni; company filter is optional |
| `GET` | `/api/alumni/profile/{userId}` | Read an alumni profile |
| `PUT` | `/api/alumni/profile/{userId}` | Update an alumni profile |
| `GET` | `/api/opportunities` | List opportunities; accepts optional `status`, `type`, `mode`, `query`, `userId`, and `limit` filters |
| `GET` | `/api/opportunities/{id}` | Read opportunity details; optional `userId` supports bookmark state |
| `POST` | `/api/opportunities?userId={userId}` | Create an opportunity (alumni or admin) |
| `PATCH` | `/api/opportunities/{id}/status?status={status}` | Change opportunity status (admin) |
| `POST` | `/api/opportunities/{id}/bookmark?userId={userId}` | Toggle an opportunity bookmark |
| `GET` | `/api/opportunities/bookmarks/{userId}` | List a user's bookmarked opportunities |
| `GET` | `/api/applications/student/{studentId}` | List a student's applications |
| `GET` | `/api/applications/opportunity/{opportunityId}` | List applications for an opportunity |
| `GET` | `/api/applications/{id}` | Read an application |
| `POST` | `/api/applications?studentId={id}&opportunityId={id}[&resumeId={id}]` | Submit an application; optional request body is the cover-letter text |
| `PATCH` | `/api/applications/{id}/status?status={status}[&notes={text}]&adminOrRecruiterUserId={id}` | Change application status |
| `GET` | `/api/referrals/student/{studentId}` | List a student's referral requests |
| `GET` | `/api/referrals/alumni/{alumniId}` | List referral requests received by alumni |
| `POST` | `/api/referrals?studentId={id}&alumniId={id}[&opportunityId={id}]` | Create a referral request; request body is the message text |
| `PATCH` | `/api/referrals/{id}/status?status={status}[&feedbackNotes={text}]` | Update referral request status and optional feedback |
| `GET` | `/api/notifications/{userId}` | List a user's notifications |
| `GET` | `/api/notifications/{userId}/unread-count` | Get unread notification count |
| `PATCH` | `/api/notifications/{id}/read` | Mark a notification as read |
| `GET` | `/api/analytics/student/{studentId}` | Read student analytics (student or admin) |
| `GET` | `/api/analytics/admin` | Read platform analytics (admin) |
| `GET` | `/api/admin/users` | List users (admin) |
| `PATCH` | `/api/admin/users/{userId}/status?status={status}&adminId={id}` | Change account status (admin) |
| `PATCH` | `/api/admin/companies/{companyId}/verify?verified={true-or-false}&adminId={id}` | Verify or unverify a company (admin) |
| `GET` | `/api/admin/opportunities/pending` | List opportunities awaiting verification (admin) |
| `PATCH` | `/api/admin/opportunities/{id}/verify?status={status}` | Update opportunity verification status (admin) |
| `GET` | `/api/admin/audit-logs` | List audit logs (admin) |

Successful controller responses follow this shape:

```json
{
  "success": true,
  "message": "...",
  "data": {},
  "timestamp": "..."
}
```

## Configuration

The root `.env.example` lists production environment variables. The development profile has defaults and does not require it.

| Variable | Required when | Purpose |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | Production | Set to `prod`; local default is `dev` |
| `DB_URL` | Production | JDBC URL, e.g. `jdbc:postgresql://localhost:5432/setu` |
| `DB_USERNAME` | Production | PostgreSQL username |
| `DB_PASSWORD` | Production | PostgreSQL password |
| `APP_JWT_SECRET` | Production | Secret used to sign JWTs; provide a strong secret and keep it private |
| `CORS_ALLOWED_ORIGINS` | Production | Comma-separated browser origins allowed to call the API |
| `ADMIN_EMAIL` | Production | Email for the initial admin account |
| `ADMIN_PASSWORD` | Production | Initial admin password; must be at least 12 characters |
| `VITE_API_BASE_URL` | Frontend deployment | API base URL including `/api`, e.g. `https://setu-api.onrender.com/api` |
| `PORT` | Host-provided | HTTP port; the backend uses 8080 locally when unset |

Do not commit real credentials or production secrets. The production seed does not contain the local demo accounts.

## Deployment

### Render API

The root `render.yaml` describes the Docker-based Spring Boot API and its health check. Create a PostgreSQL database in Render first, then create a Blueprint from the repository and the branch containing this README revision. When prompted for the `sync: false` values, enter:

- `DB_URL`: `jdbc:postgresql://<internal-host>:5432/<database-name>`
- `DB_USERNAME` and `DB_PASSWORD`: from the database's connection details
- `CORS_ALLOWED_ORIGINS`: use `http://localhost:5173` temporarily, then replace it with the deployed frontend origin after frontend deployment
- `ADMIN_EMAIL` and `ADMIN_PASSWORD`: your initial administrator credentials

Keep the API and database in the same region. `APP_JWT_SECRET` is generated by the Blueprint. The API health check is `/actuator/health`.

### Vercel frontend

Create a Vercel project from the same repository and branch with:

- **Root directory:** `frontend`
- **Build command:** `npm run build`
- **Output directory:** `dist`
- **Environment variable:** `VITE_API_BASE_URL=https://<render-api-host>/api`

The `frontend/vercel.json` rewrite sends client-side routes to `index.html`. Set the exact deployed Vercel origin in the Render API's `CORS_ALLOWED_ORIGINS` value, then redeploy the API.

The frontend can also be hosted as a Render Static Site; that requires a separate static-site service configured with the same frontend root, build output, API URL, and an SPA fallback rewrite. It is not included in the current root Blueprint.

## Screenshots and demo

No public live demo or screenshot assets are currently checked into this repository. For a local preview, follow [Run locally](#run-locally). The sign-in page's demo-account autofill is intended only for the local development seed database.

## Potential next steps

- Add API integration tests and frontend end-to-end tests for the main student, alumni, and admin workflows.
- Add managed file storage for resumes instead of storing resume URLs only.
- Add email or push delivery alongside the existing in-app notification records.
- Publish a hosted demo and add current screenshots after deployment.
- Add a continuous-integration workflow for builds and tests.
