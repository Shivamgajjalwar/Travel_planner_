# Travel Planner

Travel Planner is a full-stack application for planning trips, comparing travel options, managing bookings and budgets, and administering users, trips, bookings, reports, and platform settings.

## Tech stack

- Backend: Java 17, Spring Boot, Spring Security, JWT, Spring Data JPA, MySQL
- Frontend: React 19, Vite, React Router, Bootstrap, Lucide icons
- External integrations: Geoapify, OpenWeather, Aviationstack, OpenRouteService, and Indian Railway RapidAPI

## Prerequisites

- JDK 17+
- Node.js 20+
- MySQL 8+

## Database setup

Create a local database before starting the backend:

```sql
CREATE DATABASE travel_planner CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

The development configuration uses `spring.jpa.hibernate.ddl-auto=update`; use a managed migration strategy before production deployment.

## Environment variables

Copy [`backend/.env.example`](backend/.env.example) into your deployment-secret store and set the variables in your shell or runtime environment. `.env` files are intentionally ignored and are not loaded automatically by Spring Boot.

Required:

- `DB_PASSWORD` – password for the configured MySQL account
- `JWT_SECRET` – Base64-encoded signing key of at least 32 bytes

Optional integration and mail variables are listed in the example file. Leave an integration key unset only when the related service is not being demonstrated.

PowerShell example:

```powershell
$env:DB_PASSWORD = 'your-mysql-password'
$env:JWT_SECRET = 'your-base64-encoded-32-byte-secret'
```

## Run locally

Start the API:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Start the web application in a separate terminal:

```powershell
cd frontend
npm install
npm run dev
```

The frontend is served at `http://localhost:5173` and proxies API calls to `http://localhost:8080/api`. Set `VITE_API_BASE_URL` when deploying the frontend against another API origin.

## Verification commands

```powershell
cd backend
.\mvnw.cmd clean compile
.\mvnw.cmd test

cd ..\frontend
npm run lint
npm run build
```

## API overview

The API base path is `/api`. Key route groups are:

- `/api/auth` – registration, sign-in, OTP and password reset
- `/api/trips`, `/api/bookings`, `/api/budgets`, `/api/expenses` – authenticated user workflows
- `/api/flights`, `/api/trains`, `/api/cabs` – travel discovery and booking support
- `/api/recommendations`, `/api/places`, `/api/weather`, `/api/hotels` – planning assistance
- `/api/admin` – administrator-only dashboard, users, trips, bookings, reports, profile, and settings

Authenticated requests use `Authorization: Bearer <token>`. Validation and service errors use the shared `ApiResponse` envelope where applicable.

## Project structure

```text
backend/                 Spring Boot API
  src/main/java/         controllers, services, repositories, security, integrations
  src/main/resources/    runtime configuration
frontend/                React/Vite application
  src/api/               API client modules
  src/components/        reusable UI components
  src/pages/             user and admin routes
```

## Security notes

Do not commit database credentials, JWT signing keys, or third-party API keys. Use HTTPS, environment-managed secrets, a restricted CORS allow-list, and database migrations in production.
