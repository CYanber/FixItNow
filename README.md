# FixItNow – Local Home Service Booking Platform

**Project Development Increment 1: User Accounts and Authentication**

FixItNow connects households with local service providers (plumbers, electricians, aircon technicians, cleaners).
This increment implements the core account module: **registration, login/logout, and role-based dashboards**
for the three SRS roles: **Customer, Provider, Admin**.

**Stack:** Spring Boot 3 (Java 17) · ReactJS (Vite) · MySQL · Spring Security · JWT in an HttpOnly cookie · BCrypt

## Features in this increment

| Feature | What is implemented |
|---|---|
| Account creation | Register as Customer or Provider; required-field validation (frontend and backend); duplicate email prevention (checked and enforced by a unique DB constraint); BCrypt password hashing; role assignment. Admin accounts cannot self-register. |
| Login / logout | Login form with a generic "Invalid email or password" error; JWT stored in an HttpOnly, SameSite=Lax cookie; logout expires the cookie; protected pages and endpoints return 401 when unauthenticated. |
| Role-based dashboards | Separate Customer, Provider, and Admin dashboards; redirect to the right dashboard after login; role-specific navigation menus; access control enforced in the **frontend** (protected routes) and **backend** (Spring Security rules, 403 on wrong role). |

Admin dashboard also lets the admin see all users and verify pending providers (SRS objective 6). Menu items for later
increments (search, bookings, payments, reviews) are shown disabled.

## Prerequisites

- JDK 17+
- Maven 3.9+ (or use your IDE's Maven support)
- Node.js 18+ and npm
- MySQL 8 running on `localhost:3306`

## Setup and run

### 1. Database
The database `fixitnow` is created automatically on first start (`createDatabaseIfNotExist=true`), and tables are
created by Hibernate. You only need MySQL running. If your MySQL root user has a password:

```bash
# Windows PowerShell
$env:DB_PASSWORD="your_password"
# macOS / Linux
export DB_PASSWORD=your_password
```

You can also edit `backend/src/main/resources/application.properties` (`DB_USERNAME`, `DB_PASSWORD`).

### 2. Backend (port 8080)
```bash
cd backend
mvn spring-boot:run
```
On first start the app seeds the admin account and demo accounts (see below).

### 3. Frontend (port 5173)
```bash
cd frontend
npm install
npm run dev
```
Open **http://localhost:5173**. The Vite dev server proxies `/api` to the backend, so the session cookie works
without CORS setup.

## Test accounts (seeded automatically)

| Role | Email | Password |
|---|---|---|
| Admin | admin@fixitnow.test | Admin12345 |
| Customer | customer@fixitnow.test | Customer123 |
| Provider (verified) | provider@fixitnow.test | Provider123 |
| Provider (pending) | pending@fixitnow.test | Pending123 |

You can also create new Customer/Provider accounts from the Register page. Set `SEED_DEMO=false` to skip demo accounts.

## API summary

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public (sets session cookie) |
| POST | `/api/auth/logout` | Public (clears cookie) |
| GET | `/api/auth/me` | Authenticated |
| GET | `/api/customer/dashboard` | CUSTOMER |
| GET | `/api/provider/dashboard` | PROVIDER |
| GET | `/api/admin/dashboard`, `/api/admin/users` | ADMIN |
| PATCH | `/api/admin/providers/{id}/verify` | ADMIN |

## Security notes

- Passwords are hashed with BCrypt; plain-text passwords are never stored or logged.
- The JWT is in an HttpOnly cookie, so JavaScript cannot read it. The user's role is re-read from the database on every
  request, so it cannot be tampered with through the token.
- Set `JWT_SECRET` (32+ characters) and `COOKIE_SECURE=true` for any deployment over HTTPS.

## Project structure

```
backend/   Spring Boot API (controller, service, repository, model, security, config)
frontend/  React app (pages, components, AuthContext, ProtectedRoute)
docs/      Completion report (PDF)
```
