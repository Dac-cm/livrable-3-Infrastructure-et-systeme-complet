# CAR-HMS — Cairn Hiking Management System

**Course:** SEG3502 — Fall 2026  
**Professor:** Kalonji Kalala  
**Deliverable:** 3 — Infrastructure et système complet  
**Team:** Bwen Kayembe Entus and Derrian Cole McFarlane

CAR-HMS is a hiking-event management system. Hikers can browse hikes, register, sign up, cancel registrations, and update their information. Certified organizers can create and cancel hikes. Administrators can generate trail usage reports and trigger scheduled operations.

## Technologies

- Kotlin, Java 21 and Spring Boot
- Angular
- PostgreSQL 17 and JDBC
- Gradle
- Docker and Docker Compose
- Open-Meteo weather service

## Prerequisites

- Docker Desktop with Docker Compose
- Java 21 for running backend tests locally
- Node.js and npm for building the frontend separately

## Run the application

From the repository root:

    docker compose up --build -d

Open http://localhost:8081

Check containers and logs:

    docker compose ps
    docker compose logs -f app

Stop the application:

    docker compose down

PostgreSQL data is stored in a named Docker volume. It is preserved when containers are stopped. Do not use `docker compose down -v` unless you intend to delete the database.

## Demonstration accounts

| Role | Email | Password |
|---|---|---|
| Administrator | admin@example.com | DemoAdmin2026! |
| Organizer | organizer@example.com | DemoOrganizer2026! |
| Hiker | hiker@example.com | DemoHiker2026! |

The administrator has administrator privileges. The organizer has certification information. The hiker has the standard hiker role.

The invitation codes `DEMO-ADMIN-2026`, `DEMO-ORGANIZER-2026`, and `DEMO-HIKER-2026` have already been consumed when creating the demonstration accounts. They are not reusable registration codes.

## Main features

**Public and hiker features**
- Browse open hikes without signing in.
- Register using an invitation code.
- Sign in and sign out.
- Sign up for a hike and cancel a signup.
- Update personal information.

**Organizer features**
- Create a hike using an available trail.
- Cancel a hike.

**Administrator features**
- Generate trail usage reports for a selected trail and date range.
- Process expired registration deadlines.
- Trigger reminders for hikes scheduled for the following day.

Protected operations require authentication and appropriate authorization.

## Scheduled operations

The application automatically:
- Checks expired registration deadlines every 60 seconds.
- Sends reminders for eligible hikes scheduled for the following day at 08:00.

Administrators can trigger these operations immediately from the administration interface:
- **Process expired registrations**
- **Send tomorrow's reminders**

The corresponding endpoints are:

    POST /api/admin/scheduler/close-expired
    POST /api/admin/scheduler/send-tomorrow-reminders

Both endpoints require an authenticated administrator session.

To demonstrate a reminder, create a hike for the following day and sign up a hiker. Only confirmed participants receive reminders.

## External services

**Weather:** Open-Meteo provides weather forecasts. If the weather service is unavailable, the reminder operation continues without a weather warning.

**Email:** SMTP is optional. Configure `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, and `SMTP_FROM` to enable email delivery. Without a working SMTP configuration, notifications are retained in the database with `PENDING` status.

## Tests

Run backend tests from the repository root:

    ./gradlew test

## Build the frontend separately

The Angular application is in `frontend/`:

    cd frontend
    npm ci
    npm run build

The Docker build also builds Angular and packages its production files into the Spring Boot application. The frontend is served at http://localhost:8081.

## Database

The database schema is initialized from:

    src/main/resources/schema.sql

Connect to the Docker database:

    docker exec -it car-hms-postgres psql -U carhms -d car_hms

The default database credentials in Docker Compose are intended for local development and demonstration, not production deployment.

## Repository

https://github.com/Dac-cm/livrable-3-Infrastructure-et-systeme-complet
