# SETU — Campus Opportunity & Referral Hub

SETU helps students discover campus and early-career opportunities, track applications, and request referrals from alumni. Alumni can manage referral requests and create opportunities for review, while administrators oversee users, companies, listings, and platform activity.

<p align="center">
  <img alt="Java 17" src="https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white">
  <img alt="Spring Boot 3.2" src="https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F?logo=springboot&logoColor=white">
  <img alt="React 18" src="https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=222">
  <img alt="Vite 8" src="https://img.shields.io/badge/Vite-8-646CFF?logo=vite&logoColor=white">
  <img alt="PostgreSQL" src="https://img.shields.io/badge/Database-PostgreSQL-4169E1?logo=postgresql&logoColor=white">
</p>

## Features

### Students

- Create and update an academic profile, manage skills and resume links.
- Browse, search, and filter published opportunities; save bookmarks.
- Apply to an opportunity and follow application status history.
- Find alumni and send referral requests.
- Review notifications and student analytics.

### Alumni

- Maintain a professional profile, experience, skills, and referral availability.
- Browse the alumni directory and manage incoming referral requests.
- Create opportunities for administrator review.
- Review referral history and notifications.

### Administrators

- Review companies and opportunities before publication.
- View registered users and suspend or reactivate accounts.
- View platform analytics and audit logs.

## Architecture

```mermaid
flowchart LR
    Browser[React + Vite frontend] -->|REST + JWT| API[Spring Boot API]
    API --> Security[Spring Security]
    Security --> Services[Application services]
    Services --> JPA[Spring Data JPA]
    JPA --> PG[(PostgreSQL)]
    PG <-->|Schema migrations| Flyway[Flyway]
    API --> H2[H2 demo profile only]
```

### Application lifecycle

```mermaid
stateDiagram-v2
    [*] --> APPLIED
    APPLIED --> SCREENING
    APPLIED --> REJECTED
    SCREENING --> OA
    SCREENING --> REJECTED
    OA --> TECH_INTERVIEW
    OA --> REJECTED
    TECH_INTERVIEW --> HR_INTERVIEW
    TECH_INTERVIEW --> REJECTED
    HR_INTERVIEW --> SELECTED
    HR_INTERVIEW --> REJECTED
    SELECTED --> [*]
    REJECTED --> [*]
```

### Data model

```mermaid
erDiagram
    users ||--o| student_profiles : profile
    users ||--o| alumni_profiles : profile
    companies o|--o{ alumni_profiles : employs
    users ||--o{ resumes : owns
    users ||--o{ user_skills : has
    skills ||--o{ user_skills : assigned
    companies ||--o{ opportunities : lists
    users ||--o{ opportunities : creates
    users ||--o{ applications : submits
    opportunities ||--o{ applications : receives
    applications ||--o{ application_status_history : tracks
    users ||--o{ referral_requests : requests_or_receives
    opportunities o|--o{ referral_requests : targets
    users ||--o{ bookmarks : saves
    opportunities ||--o{ bookmarks : saved_as
    users ||--o{ notifications : receives
    users o|--o{ audit_logs : performs
```

## Technology

| Area | Technologies |
| --- | --- |
| Frontend | React 18, React Router 7, Vite 8, Axios, CSS |
| Backend | Java 17, Spring Boot 3.2, Spring Web, Spring Security, Spring Data JPA, Bean Validation |
| Authentication | JWT and BCrypt password hashing |
| Database | PostgreSQL for local development and production; optional in-memory H2 demo profile |
| Schema management | Flyway migrations for PostgreSQL |
| Deployment | Docker image for the API; Render Blueprint configuration is included |

## Repository layout

```text
.
├── backend/
│   ├── src/main/java/com/campus/hub/  # API, security, persistence, and services
│   ├── src/main/resources/db/migration/ # PostgreSQL schema migrations
│   ├── src/main/resources/*h2.sql     # Isolated demo schema and seed data
│   └── pom.xml
├── frontend/
│   ├── src/                           # React pages, components, context, and API client
│   ├── .env.example
│   └── package.json
├── compose.yaml                       # Local PostgreSQL and API
├── Dockerfile                         # Backend container build
├── render.yaml                        # Render API service blueprint
├── schema.sql                         # PostgreSQL schema reference
└── README.md
```

## Run locally with PostgreSQL

### Prerequisites

- Docker with the Compose plugin
- Node.js 20.19+ or 22.12+

From the repository root, start PostgreSQL and the Spring Boot API:

```bash
docker compose up --build
```

The database is available on port `5432`; the API is available at `http://localhost:8080`. Flyway applies the PostgreSQL migrations when the API starts.

In a second terminal, start the frontend:

```bash
cd frontend
npm ci
npm run dev
```

Open `http://localhost:5173`. The local Vite server proxies `/api` requests to `http://localhost:8080` by default. To change the proxy target, set `VITE_API_PROXY_TARGET`. Production builds require `VITE_API_BASE_URL` pointing to the deployed API and ending in `/api`.

To run only the backend with local PostgreSQL already available, from `backend`:

```powershell
./mvnw.cmd spring-boot:run
```

### Demo mode

The optional `demo` Spring profile uses an in-memory H2 database with development seed data. PostgreSQL is the default profile; demo data is not part of production.

```powershell
cd backend
./mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

On the login page, choose a demo role to fill its account. The demo credentials are only valid with the `demo` profile and are not production accounts. H2 data is discarded when the process stops.

## API overview

All routes are under `/api`. Protected routes require `Authorization: Bearer <token>`.

| Area | Routes |
| --- | --- |
| Authentication | `POST /auth/register`, `POST /auth/login` |
| Opportunities | `GET /opportunities`, `GET /opportunities/{id}`, `POST /opportunities`, `PATCH /opportunities/{id}/status`, `POST /opportunities/{id}/bookmark`, `GET /opportunities/bookmarks/{userId}` |
| Applications | `POST /applications`, `GET /applications/student/{studentId}`, `GET /applications/opportunity/{opportunityId}`, `GET /applications/{id}`, `PATCH /applications/{id}/status` |
| Alumni | `GET /alumni/directory`, `GET /alumni/profile/{userId}`, `PUT /alumni/profile/{userId}` |
| Referrals | `POST /referrals`, `GET /referrals/student/{studentId}`, `GET /referrals/alumni/{alumniId}`, `PATCH /referrals/{id}/status` |
| Student profile | `GET /student/profile/{userId}`, `PUT /student/profile/{userId}` |
| Notifications | `GET /notifications/{userId}`, `GET /notifications/{userId}/unread-count`, `PATCH /notifications/{id}/read` |
| Analytics | `GET /analytics/student/{studentId}`, `GET /analytics/admin` |
| Administration | `GET /admin/users`, `GET /admin/companies/pending`, `PATCH /admin/users/{userId}/status`, `PATCH /admin/companies/{companyId}/verify`, `GET /admin/opportunities/pending`, `PATCH /admin/opportunities/{id}/verify`, `GET /admin/audit-logs` |

The API health endpoint is `GET /actuator/health`.

## Environment configuration

| Variable | Used by | Purpose |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | Backend | `dev` for PostgreSQL defaults, `demo` for H2 seed data, or `prod` for production settings |
| `DB_URL` | Backend | PostgreSQL JDBC URL, such as `jdbc:postgresql://localhost:5432/setu` |
| `DB_USERNAME` | Backend | PostgreSQL username |
| `DB_PASSWORD` | Backend | PostgreSQL password |
| `APP_JWT_SECRET` | Backend | JWT signing secret; required in production |
| `CORS_ALLOWED_ORIGINS` | Backend | Comma-separated allowed frontend origins in production |
| `ADMIN_EMAIL` | Backend | Initial production administrator email |
| `ADMIN_PASSWORD` | Backend | Initial administrator password (12 characters minimum) |
| `PORT` | Backend | HTTP port provided by the hosting platform; defaults to `8080` |
| `VITE_API_BASE_URL` | Frontend build | Public API base URL including `/api` |
| `VITE_API_PROXY_TARGET` | Vite dev server | Optional backend proxy target; defaults to `http://localhost:8080` |

Use the checked-in `.env.example` and `frontend/.env.example` as templates. Supply real credentials through your environment or hosting provider; never commit secrets.

## Deployment

The repository includes a Dockerfile and `render.yaml` for the Spring Boot API. To deploy the API on Render:

1. Create a PostgreSQL database in Render and note its internal hostname, database name, username, and password.
2. Create a Blueprint from this repository and select the branch containing the deployment changes.
3. Set `DB_URL` to `jdbc:postgresql://<internal-host>:5432/<database-name>`, and set `DB_USERNAME` and `DB_PASSWORD` from the database details.
4. Set `APP_JWT_SECRET` to a unique random secret, `ADMIN_EMAIL` and a unique `ADMIN_PASSWORD`, and `CORS_ALLOWED_ORIGINS` to the exact deployed frontend origin.
5. Wait for `/actuator/health` to report `UP`.

Build the frontend with `npm run build` from `frontend`, set `VITE_API_BASE_URL` to the deployed API URL ending in `/api`, and publish the generated `frontend/dist` directory on a static hosting provider. The static host’s origin must be listed in `CORS_ALLOWED_ORIGINS`.

## Screenshots and demo

The repository does not currently include checked-in product screenshots or a hosted demo. Run the `demo` profile locally to explore the seeded Student, Alumni, and Administrator views. Add screenshots to this section when final product captures are available.

## Possible next improvements

- Add broader automated service and API integration coverage.
- Add pagination for large opportunity, user, and referral lists.
- Add secure resume file upload and storage in place of URL-only resume records.
- Add email delivery for important in-app notifications.
- Add automated accessibility checks to the frontend workflow.
