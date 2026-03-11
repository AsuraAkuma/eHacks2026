# eHacks 2026

eHacks 2026 is a full-stack hackathon platform built for event registration, team formation, challenge tracking, judge workflows, and administrator operations. The project combines a Spring Boot API with an Angular SSR frontend and includes GitHub Actions CI/CD for production deployment.

## Stack

- Backend: Spring Boot 4, Java 17, Spring Security, Spring Data JPA
- Frontend: Angular 21 with SSR, TypeScript, Vitest, Playwright-backed browser testing
- Database: MySQL or MariaDB
- Infrastructure: Docker Compose for backend deployment, GitHub Actions for CI/CD

## What This Project Demonstrates

- End-to-end event platform design for a real hackathon workflow
- Full-stack application development across Java and Angular
- Authenticated user dashboard, admin tooling, and judge tooling
- File upload handling, notifications, and session-backed workflows
- CI/CD design with gated production deployment after successful CI on `main`

## Core Product Areas

### Attendee Experience

- Public event landing page
- Registration and login flows
- Password reset flow
- Team browsing and join-by-invite flow
- User dashboard for team and event participation

### Organizer Experience

- Admin login and admin dashboard
- Sponsor, FAQ, and schedule management
- Registration oversight and resume review
- Team and participant management flows

### Judge Experience

- Judge login flow
- Judge portal
- Judge-specific scoring and submission workflows in the backend API

## Repository Structure

```text
.
├── server/        Spring Boot API, persistence, Docker deployment files, tests
├── website/       Angular SSR frontend application
├── docs/          Curated public-facing project documentation
└── .github/       GitHub Actions CI/CD workflows
```

## Local Development

### Backend

Requirements:

- Java 17
- MySQL or MariaDB

Database setup:

- The repository root includes `eHacks.sql`, which contains the database schema and seed data used by the application.
- Import `eHacks.sql` into your local MySQL or MariaDB instance before starting the backend.

Run locally:

```bash
mysql -u root -p eHacks < eHacks.sql
cd server
chmod +x mvnw
./mvnw spring-boot:run
```

The backend defaults to port `5507`.

Recommended environment variables:

```bash
export SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/eHacks
export SPRING_DATASOURCE_USERNAME=eHacks
export SPRING_DATASOURCE_PASSWORD=change-me
export SPRING_MAIL_USERNAME=change-me@example.com
export SPRING_MAIL_PASSWORD=change-me
export EMAIL_RECIPIENT=change-me@example.com
```

### Frontend

Requirements:

- Node.js 20
- npm 11.11.0

Run locally:

```bash
cd website
npm ci
npm run start
```

The Angular development server defaults to port `4200`.

## Testing

Backend tests:

```bash
cd server
./mvnw -B clean test
./mvnw -B failsafe:integration-test failsafe:verify
```

Frontend tests:

```bash
cd website
npm ci
npx playwright install --with-deps chromium
npm run test -- --watch=false --coverage --browsers=chromium
```

## Deployment

- CI runs only on pushes to `main`
- Production deploy runs only after a successful CI workflow completion on `main`
- Backend deploy uses SSH plus Docker/Compose on the remote host
- Frontend deploy streams the built frontend over SSH and replaces files in the production target directory

## Documentation

- [docs/architecture.md](docs/architecture.md)
- [docs/features.md](docs/features.md)
- [docs/testing.md](docs/testing.md)
- [docs/deployment.md](docs/deployment.md)

**Built with ❤️ for eHacks 2026 - Explore. Innovate. Compete.**
