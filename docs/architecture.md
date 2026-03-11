# Architecture

## Overview

eHacks 2026 is split into two primary applications:

1. A Spring Boot backend in `server/`
2. An Angular SSR frontend in `website/`

The backend exposes API endpoints under `/api` and manages persistence, authentication-related flows, team workflows, admin actions, judge workflows, notifications, uploads, and event data.

The frontend provides the public event site plus authenticated dashboards and management screens.

## Backend

Primary backend characteristics:

- Spring Boot 4 application
- Java 17 runtime
- Spring Web, Security, Validation, Actuator, Session JDBC, and JPA
- MySQL/MariaDB persistence
- Multipart upload support for resumes and profile assets

Notable backend domains visible in the codebase:

- registrations
- teams and team requests
- challenges and challenge completions
- sponsors
- schedule and event details
- FAQs
- admins and admin roles
- judges, judge questions, and judge submissions
- notifications

## Frontend

Primary frontend characteristics:

- Angular 21 application with SSR support
- Route-driven experience with public and authenticated pages
- Shared component structure under `website/src/app/core/`
- Styles organized under `website/src/app/CSS/`

Main routed experiences include:

- home
- register
- login
- reset password
- sponsors
- teams
- dashboard
- join team by invite code
- admin login and dashboard
- admin resume viewer
- judge login and portal

## Deployment Model

Production deployment uses GitHub Actions:

1. `CI` runs on push to `main`
2. `Deploy` runs only after successful CI on `main`
3. Backend deploy runs first
4. Frontend deploy runs second

Backend production deployment is Docker/Compose based.
Frontend production deployment is file-based over SSH.