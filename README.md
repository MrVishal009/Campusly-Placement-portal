# Campusly Placement Portal

A responsive student placement dashboard and Spring Boot API for campus recruitment. The Docker setup runs the app and MySQL 8 together.

For GitHub upload and a Railway deployment walkthrough, see [GITHUB_DEPLOY_GUIDE.md](GITHUB_DEPLOY_GUIDE.md). A ready-to-extract source bundle is provided as `campusly-github-bundle.zip`.

## Run locally

Install Docker Desktop, copy `.env.example` to `.env`, and start the stack from this directory:

```sh
docker compose up --build
```

Open [http://localhost:8080](http://localhost:8080). The UI is served by Spring Boot; API requests use the same origin. Stop with `docker compose down`. Add `-v` only if you intend to remove the local database and resume volumes.

For development without Docker, use Java 17 and Maven 3.9+, start MySQL 8, then run `mvn spring-boot:run`. Set `DB_URL`, `DB_USER`, `DB_PASSWORD`, and `JWT_SECRET` as needed.

## Implemented

- Student and recruiter registration, BCrypt password hashing, JWT login, and role checks. Public registration intentionally cannot create admin accounts.
- Student profile create/update, project links, and PDF resume upload/download (PDF signature checked, 5 MB limit, generated server-side filenames).
- Recruiter job posting with CGPA, branch, and backlog eligibility rules.
- Student drive discovery filtered to matching profile criteria and application screening on apply. Applications are stored as `SHORTLISTED` or `DISQUALIFIED` with a screening note.
- Recruiter/admin candidate list and application status changes with ownership checks.
- Interview scheduling for applicants and authenticated WebSocket notifications over STOMP.
- Multi-stage Java 17 container and Docker Compose MySQL/app services with persistent database and upload volumes.

The dashboard now supports student/recruiter registration and sign-in, hydrates active drives and applications from the API, and submits applications. The first-load sample cards remain preview-only. Recruiter/admin workspace screens, drive management and candidate review UI, student profile editing UI, institution-specific verification, database migrations, and deployment hardening remain product work.

## API overview

Send `Authorization: Bearer <token>` to protected endpoints. JSON uses camelCase. Role values are `STUDENT`, `RECRUITER`, and `ADMIN`.

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/api/v1/auth/register` | Public | Register a student or recruiter (`email`, `password`, `fullName`, `role`) |
| POST | `/api/v1/auth/login` | Public | Return a signed access token |
| GET, PUT | `/api/v1/profile` | Student | Read or update academic profile |
| POST, GET | `/api/v1/profile/resume` | Student | Upload or download PDF resume |
| GET | `/api/v1/jobs` | Authenticated | List active jobs; students see jobs matching their profile |
| POST | `/api/v1/jobs` | Recruiter, admin | Create a drive with eligibility criteria |
| POST | `/api/v1/applications/apply/{jobId}` | Student | Apply and run automated eligibility screening |
| GET | `/api/v1/applications/mine` | Student | List own applications |
| GET | `/api/v1/jobs/{jobId}/applications` | Owning recruiter, admin | Review candidates |
| PATCH | `/api/v1/applications/{id}/status` | Owning recruiter, admin | Set `SHORTLISTED`, `REJECTED`, or `SELECTED` |
| POST | `/api/v1/interviews/schedule` | Owning recruiter, admin | Schedule an applicant interview |
| GET | `/api/v1/interviews/mine` | Student | List own interviews |
| WS | `/ws/notifications` | Authenticated STOMP | Connect with `Authorization: Bearer <token>` in STOMP CONNECT; subscribe to `/user/queue/notifications` |

Job creation example:

```json
{
  "company": "NovaTech",
  "title": "Software Engineer",
  "description": "Graduate engineering role",
  "location": "Bengaluru",
  "ctc": "18–24 LPA",
  "minCgpa": 7.5,
  "maxBacklogs": 0,
  "allowedBranches": "Computer Science,Information Technology"
}
```

## Configuration notes

The Compose file defaults are for local development. Use a unique high-entropy `JWT_SECRET` and strong database passwords outside local development. Schema generation currently uses Hibernate `update` for quick setup; use managed migrations and an explicit production database policy before a production launch. Do not commit `.env` files or real student data.
