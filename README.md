# 🎓 SETU - Campus Opportunity & Referral Hub

> **Enterprise-Ready Java Full Stack Platform (Target: EY GDS / Senior SDE Level)**
> A high-performance, portfolio-grade system bridging Students, Alumni Referrers, Corporate Recruiters, and Administrators for campus placements, referral marketplaces, and recruitment analytics.

[![Java](https://img.shields.io/badge/Java-17%2B-orange.svg?style=for-the-badge&logo=openjdk)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.3-green.svg?style=for-the-badge&logo=springboot)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-JWT-blue.svg?style=for-the-badge&logo=springsecurity)](https://spring.io/projects/spring-security)
[![React](https://img.shields.io/badge/React-18.2-61dafb.svg?style=for-the-badge&logo=react)](https://reactjs.org/)
[![Vite](https://img.shields.io/badge/Vite-8.4-646cff.svg?style=for-the-badge&logo=vite)](https://vitejs.dev/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Default%20Database-blue.svg?style=for-the-badge&logo=postgresql)](https://www.postgresql.org/)
[![License](https://img.shields.io/badge/License-MIT-purple.svg?style=for-the-badge)](LICENSE)

---

## 🏛️ System Architecture & Engineering Blueprint

### 1. Multi-Tier Layered Architecture

```mermaid
graph TB
    subgraph PresentationTier ["Client Tier (React 18 + Vite)"]
        UI["UI Layer: Public Landing, Student Portal, Alumni Hub, Admin Console"]
        State["State & Context: AuthContext, Role Guards, React Router v7"]
        APIClient["API Client: Axios Interceptors (JWT Bearer Token Injection)"]
    end

    subgraph SecurityTier ["Security & Gateway Layer (Spring Security)"]
        Cors["CorsFilter & HeaderWriterFilter"]
        JwtFilter["JwtAuthFilter (Header Extraction & Claims Validation)"]
        AuthProvider["UserDetailsService (UserDetails Extraction)"]
        SecurityConfig["SecurityConfig (RBAC & Method-Level PreAuthorize)"]
    end

    subgraph ApplicationTier ["Business Logic Tier (Spring Boot Services)"]
        Controller["REST Controllers (AuthController, Student, Alumni, Opportunity, Application, Admin)"]
        Services["Services (AuthService, StudentService, ApplicationService, ReferralService, AdminService)"]
        DTOs["DTO Mappings (RegisterRequest, OpportunityDto, ApplicationDto, AnalyticsDto)"]
        Events["Notification & Audit Logging Engine"]
    end

    subgraph PersistenceTier ["Database & ORM Tier (Spring Data JPA)"]
        Repositories["14 Spring Data JPA Repositories (Custom JPQL & Derived Queries)"]
        Entities["14 JPA Entities (User, StudentProfile, Application, Opportunity, etc.)"]
        RDBMS[("PostgreSQL default / optional H2 demo profile")]
    end

    UI --> State
    State --> APIClient
    APIClient -->|HTTPS REST APIs| Cors
    Cors --> JwtFilter
    JwtFilter --> AuthProvider
    AuthProvider --> SecurityConfig
    SecurityConfig --> Controller
    Controller --> Services
    Services --> DTOs
    Services --> Events
    Services --> Repositories
    Repositories --> Entities
    Entities --> RDBMS
```

---

### 2. Application Lifecycle State Machine (Kanban Progression)

The application lifecycle follows a strict state machine pattern with automatic historical audit logging on every stage transition:

```mermaid
stateDiagram-v2
    [*] --> APPLIED : Student submits application + attaches resume
    APPLIED --> SCREENING : Recruiter / Admin initiates resume screening
    SCREENING --> OA : Shortlisted for Online Technical Assessment
    OA --> TECH_INTERVIEW : Clears OA, invited for Tech Interview round
    TECH_INTERVIEW --> HR_INTERVIEW : Clears Tech Interview, invited for HR round
    HR_INTERVIEW --> SELECTED : Offered role (Placement Successful)

    APPLIED --> REJECTED : Application declined
    SCREENING --> REJECTED : Screened out
    OA --> REJECTED : Assessment failed
    TECH_INTERVIEW --> REJECTED : Tech round unsuccessful
    HR_INTERVIEW --> REJECTED : HR round unsuccessful

    SELECTED --> [*]
    REJECTED --> [*]
```

---

### 3. Alumni Referral Matching Flow

```mermaid
sequenceDiagram
    autonumber
    actor Student as Student
    participant Portal as React Frontend
    participant Gateway as Spring Security Gateway
    participant RefService as ReferralService
    participant NotifService as NotificationService
    actor Alumni as Alumni Referrer

    Student->>Portal: Search alumni by Target Company & Skills
    Portal->>Gateway: GET /api/alumni/directory?company=Google
    Gateway-->>Portal: List of verified alumni
    Student->>Portal: Submit referral request with target job ID & message
    Portal->>Gateway: POST /api/referrals (Student ID, Alumni ID, Opp ID, Note)
    Gateway->>RefService: Process request & persist entity
    RefService->>NotifService: Trigger real-time notification to Alumni
    NotifService-->>Alumni: In-App Alert: "New Referral Request Received"
    Alumni->>Portal: Review request & student resume
    Alumni->>Gateway: PATCH /api/referrals/{id}/status (Status = REFERRED, Feedback)
    Gateway->>RefService: Update referral status & record feedback
    RefService->>NotifService: Trigger status update notification
    NotifService-->>Student: Alert: "Your Referral Request was ACCEPTED!"
```

---

### 4. Database Entity-Relationship Diagram (ERD)

```mermaid
erDiagram
    users ||--o| student_profiles : "1:1"
    users ||--o| alumni_profiles : "1:1"
    companies ||--o{ alumni_profiles : "1:N"
    companies ||--o{ opportunities : "1:N"
    users ||--o{ opportunities : "creates (Recruiter/Admin)"
    users ||--o{ resumes : "1:N"
    users ||--o{ applications : "student applies"
    opportunities ||--o{ applications : "has applications"
    applications ||--o{ application_status_history : "tracks transitions"
    users ||--o{ referral_requests : "student requests"
    users ||--o{ referral_requests : "alumni receives"
    opportunities ||--o{ referral_requests : "optional target"
    users ||--o{ bookmarks : "saves"
    opportunities ||--o{ bookmarks : "bookmarked in"
    users ||--o{ user_skills : "has"
    skills ||--o{ user_skills : "assigned to"
    users ||--o{ notifications : "receives"
    users ||--o{ audit_logs : "actor"
```

---

## 🔥 Comprehensive Feature Matrix

| Feature Module | Capabilities & Technical Highlights |
| :--- | :--- |
| **Authentication & RBAC** | Stateless JWT authentication, BCrypt password hashing, pre-configured roles (`ROLE_STUDENT`, `ROLE_ALUMNI`, `ROLE_ADMIN`), auto token persistence in `localStorage`. |
| **Student Portal** | Profile completeness meter, skill proficiency tagging, multi-resume link management, job explorer with multi-param search/filtering, interactive Kanban tracker with stage timeline. |
| **Alumni Referral Hub** | Directory of verified alumni searchable by target company, status update workflow (`ACCEPTED`, `REFERRED`, `INFO_NEEDED`, `DECLINED`), advice notes. |
| **Admin Console** | System-wide analytics (total placements, application conversion rates), user account activation/suspension, job verification queue, system audit trail. |
| **Notification Engine** | Real-time notifications for application status shifts, referral acceptances, and verification approvals with unread count tracking. |
| **SaaS UI/UX Design System** | Modern dark glassmorphism theme, curated HSL color palette, typography hierarchy (Inter & JetBrains Mono), smooth CSS micro-animations, mobile responsive layouts. |

---

## 🛠️ Technology Stack Breakdown

| Tier | Component | Technology Selection | Rationale / Benefits |
| :--- | :--- | :--- | :--- |
| **Frontend** | Framework | **React 18.2** | Component reusability, virtual DOM performance, hook-based state management. |
| | Build Tool | **Vite 8.4** | Fast HMR and optimized production bundles. |
| | Routing | **React Router v7** | Declarative routes with `ProtectedRoute` role guards. |
| | HTTP Client | **Axios 1.x** | Centralized instance with Bearer JWT injection and session handling. |
| | Design | **Vanilla CSS3** | Maximum CSS custom property control, zero framework bloat, glassmorphism. |
| **Backend** | Language | **Java 17 LTS** | Sealed classes, records, text blocks, strong typing, and enterprise runtime. |
| | Framework | **Spring Boot 3.2.3** | Automated dependency injection, embedded Tomcat 10, starter modules. |
| | Security | **Spring Security 6** | Method-level authorization (`@PreAuthorize`), stateless session policy. |
| | ORM | **Spring Data JPA** | Hibernate ORM, repository abstraction, auto dialect resolution. |
| **Database** | RDBMS | **PostgreSQL** | Flyway-managed schema for default local development and production; H2 is available only through the optional `demo` profile. |

---

## ⚡ Quick Start & Setup Guide

### 1. Prerequisites
- **JDK 17** or higher installed (`java -version`)
- **Node.js 20.19+** (or 22.12+) and **npm** installed (`npm -v`)

---

### 2. Environment Configuration

The platform uses **Spring Profiles** for clean environment separation:

- **`dev` profile** (default): Connects to PostgreSQL at `jdbc:postgresql://localhost:5432/setu` (override with `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`) and uses a development-only JWT signing key. Create the database before starting the API; Flyway creates its schema.
- **`prod` profile**: Connects to PostgreSQL using environment variables and requires production security credentials. The application will fail to start if required values such as `APP_JWT_SECRET`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `ADMIN_EMAIL`, or `ADMIN_PASSWORD` are missing.
- **`demo` profile** (optional): Uses an in-memory H2 database and development seed data. Activate with `SPRING_PROFILES_ACTIVE=demo`.

#### Production Environment Variables (refer to `.env.example`):

| Variable | Description | Required |
| :--- | :--- | :---: |
| `SPRING_PROFILES_ACTIVE` | Set to `prod` for production | **Yes** |
| `APP_JWT_SECRET` | HMAC-SHA256 JWT signing key (minimum 256 bits / 32 characters) | **Yes** |
| `DB_URL` | PostgreSQL JDBC URL; local default is `jdbc:postgresql://localhost:5432/setu` | Production: **Yes** |
| `DB_USERNAME` | PostgreSQL username; local default is `postgres` | Production: **Yes** |
| `DB_PASSWORD` | PostgreSQL password | Production: **Yes** |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | Initial production administrator; password must be at least 12 characters | **Yes** |
| `CORS_ALLOWED_ORIGINS` | Comma-separated frontend origin allowlist | **Yes** |

#### Setting Environment Variables:
- **PowerShell (Windows)**:
  ```powershell
  $env:SPRING_PROFILES_ACTIVE="prod"
  $env:APP_JWT_SECRET="your_production_256_bit_jwt_secret_here"
  $env:DB_URL="jdbc:postgresql://localhost:5432/campus_hub_db"
  $env:DB_USERNAME="campus_hub"
  $env:DB_PASSWORD="your_database_password_here"
  $env:ADMIN_EMAIL="admin@example.com"
  $env:ADMIN_PASSWORD="your_unique_12_character_password"
  ```
- **Bash / Linux / macOS**:
  ```bash
  export SPRING_PROFILES_ACTIVE=prod
  export APP_JWT_SECRET="your_production_256_bit_jwt_secret_here"
  export DB_URL="jdbc:postgresql://localhost:5432/campus_hub_db"
  export DB_USERNAME=campus_hub
  export DB_PASSWORD="your_database_password_here"
  export ADMIN_EMAIL=admin@example.com
  export ADMIN_PASSWORD="your_unique_12_character_password"
  ```

---

### 3. Launch Backend Application

The default backend profile uses PostgreSQL and Flyway. Create an empty database named `setu`, then start it with your local PostgreSQL credentials. Or use Docker Compose to start PostgreSQL and the API together:

```powershell
docker compose up --build
```

For the frontend, run `npm install` and `npm run dev` in `frontend`; the Vite proxy forwards `/api` to `http://localhost:8080`.

```bash
# Navigate to the backend directory
cd backend

# Execute the local Maven wrapper to compile and run Spring Boot
./mvnw spring-boot:run
```
> Backend starts at **`http://localhost:8080`**
> Flyway applies the PostgreSQL schema on startup. The H2 console is available only when using the optional `demo` profile.

For a deployed frontend, set `VITE_API_BASE_URL` to the backend URL ending in `/api`, and configure `CORS_ALLOWED_ORIGINS` on the API to include the frontend origin. See [frontend/.env.example](frontend/.env.example).

---

### 4. Launch Frontend Application

```bash
# Navigate to the frontend directory
cd frontend

# Install node packages
npm install

# Start Vite dev server
npm run dev
```
> Frontend application starts at **`http://localhost:5173`**

### Render and Vercel Deployment

- Create a Render PostgreSQL database first, then connect the repository to Render using the root `render.yaml`; it builds the Java 17 backend image. Use the database's internal host and database name to set `DB_URL` to `jdbc:postgresql://<internal-host>:5432/<database-name>`, and set `DB_USERNAME` and `DB_PASSWORD` from the database's Info page. Keep the API service and database in the same region. Set `CORS_ALLOWED_ORIGINS`, `ADMIN_EMAIL`, and a unique `ADMIN_PASSWORD` in the Render service. Flyway applies `backend/src/main/resources/db/migration` on startup.
- Create a Vercel project with `frontend` as its root directory, build command `npm run build`, and output directory `dist`. Set `VITE_API_BASE_URL` to the Render backend URL ending in `/api`.
- Keep the Vercel site origin in Render’s comma-separated `CORS_ALLOWED_ORIGINS` value. The Render health check uses `/actuator/health`.
- Run backend verification with `backend/mvnw test` (Windows: `backend/mvnw.cmd test`) and frontend compilation with `cd frontend && npm run build`.

---

## 🔑 Pre-Seeded Demo Credentials

Use the one-click demo credentials on the login screen to test each role:

```tsv
Role       Email                     Password     Key Testing Highlights
--------------------------------------------------------------------------------------------------
Student    student@campus.edu        password     Explore Jobs, Applications, Request Referrals
Alumni     alumni@company.com        password     Manage Incoming Referrals, Profile & History
Admin      admin@campus.edu          password     Platform Analytics, User Moderation, Audit Logs
```

The demo autofill accounts are available only when the backend is started with the optional `demo` profile. Production uses Flyway migrations and the `ADMIN_EMAIL` / `ADMIN_PASSWORD` bootstrap variables instead.

---

## 🔌 REST API Endpoints Specification

### 🔐 Authentication Controller (`/api/auth`)
- `POST /api/auth/register` — Register a new Student or Alumni user
- `POST /api/auth/login` — Authenticate credentials and receive JWT token

### 🎓 Student Controller (`/api/student`)
- `GET /api/student/profile/{userId}` — Fetch student profile, skills, resumes & completion %
- `PUT /api/student/profile/{userId}` — Update academic details, skills, and resume links

### 💼 Alumni Controller (`/api/alumni`)
- `GET /api/alumni/directory` — List verified alumni (filterable by target company)
- `GET /api/alumni/profile/{userId}` — Fetch alumni profile details
- `PUT /api/alumni/profile/{userId}` — Update alumni designation, experience, and referral slots

### 💼 Opportunity Controller (`/api/opportunities`)
- `GET /api/opportunities` — Search and filter job listings by title, company, type, and work mode
- `GET /api/opportunities/{id}` — Fetch detailed opportunity specifications
- `POST /api/opportunities` — Create new job listing (Recruiter / Admin)
- `POST /api/opportunities/{id}/bookmark` — Toggle opportunity bookmark

### 📑 Application Controller (`/api/applications`)
- `POST /api/applications` — Submit job application with attached resume ID & cover letter
- `GET /api/applications/student/{studentId}` — Fetch all student applications
- `PATCH /api/applications/{id}/status` — Advance application status in recruitment pipeline

### 🤝 Referral Controller (`/api/referrals`)
- `POST /api/referrals` — Send referral request to alumni
- `GET /api/referrals/student/{studentId}` — Fetch student's outbound referral requests
- `GET /api/referrals/alumni/{alumniId}` — Fetch alumni's inbound referral requests
- `PATCH /api/referrals/{id}/status` — Update referral request status & add feedback notes

### 📊 Admin Controller (`/api/admin`)
- `GET /api/admin/users` — List all registered users
- `PATCH /api/admin/users/{userId}/status` — Toggle user account status (`ACTIVE` / `SUSPENDED`)
- `GET /api/admin/companies/pending` — List companies awaiting verification
- `PATCH /api/admin/companies/{companyId}/verify?verified=true` — Verify or unverify a company
- `GET /api/admin/opportunities/pending` — Fetch job listings awaiting verification
- `PATCH /api/admin/opportunities/{id}/verify` — Approve or reject pending job listings
- `GET /api/admin/audit-logs` — Access immutable system security audit logs

---

## 📜 Project Structure

```
SETU/
├── backend/
│   ├── pom.xml
│   ├── mvnw & mvnw.cmd
│   └── src/main/
│       ├── java/com/campus/hub/
│       │   ├── entity/            # 14 Core JPA Entities
│       │   ├── repository/        # 14 JPA Repositories
│       │   ├── dto/               # Request/Response Data Transfer Objects
│       │   ├── service/           # 9 Business Logic Services
│       │   ├── controller/        # 9 REST Controllers
│       │   ├── security/          # JwtUtils, JwtAuthFilter, SecurityConfig
│       │   └── exception/         # GlobalExceptionHandler & Custom Exceptions
│       └── resources/
│           ├── application.properties
│           ├── db/migration/      # PostgreSQL Flyway migrations
│           ├── schema-h2.sql      # Optional H2 demo schema
│           └── data-h2.sql        # Optional H2 demo seed data
└── frontend/
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── index.css              # Premium SaaS Dark Design System
        ├── App.jsx                # React Router v7 Configuration
        ├── services/api.js        # Centralized Axios Client & JWT Interceptors
        ├── context/AuthContext.jsx # Authentication State Provider
        ├── components/            # Sidebar, ProtectedRoute, UI Components
        └── pages/                 # 15 React Pages (Student, Alumni, Admin)
```

---

## 📄 License

Distributed under the **MIT License**. See `LICENSE` for details.
