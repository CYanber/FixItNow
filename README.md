# FixItNow – Local Home Service Booking Platform

**Project Development Increment 2: User Profile and Service Booking**

FixItNow connects households with local service providers (plumbers, electricians, aircon technicians, cleaners).
This increment implements the core account module: **registration, login/logout, and role-based dashboards**
for the three SRS roles: **Customer, Provider, Admin**.

**Stack:** Spring Boot 3 (Java 17) · ReactJS (Vite) · Cloud Firestore · Spring Security · JWT in an HttpOnly cookie · BCrypt

## Features in this increment

| Feature | What is implemented |
|---|---|
| Account creation | Register as Customer or Provider; required-field validation (frontend and backend); duplicate email prevention (checked and enforced by a Firestore transaction); BCrypt password hashing; role assignment. Admin accounts cannot self-register. |
| Login / logout | Login form with a generic "Invalid email or password" error; JWT stored in an HttpOnly, SameSite=Lax cookie; logout expires the cookie; protected pages and endpoints return 401 when unauthenticated. |
| Role-based dashboards | Separate Customer, Provider, and Admin dashboards; redirect to the right dashboard after login; role-specific navigation menus; access control enforced in the **frontend** (protected routes) and **backend** (Spring Security rules, 403 on wrong role). |

Admin dashboard also lets the admin see all users and verify pending providers (SRS objective 6). Menu items for later
increments (search, bookings, payments, reviews) are shown disabled.

## Service Booking (core feature)

| Role | What they can do |
|---|---|
| Customer | Book a verified provider; view, edit (while pending), cancel, and delete (once cancelled or declined) their bookings |
| Provider | View requests sent to them; accept, decline, and mark accepted jobs completed; see earnings from paid jobs |
| Admin | View all bookings; revenue report (total, by service, by provider) |

| Customer | Find providers by service, minimum rating and maximum price; pay a completed booking (demo payment) and get a receipt; rate a completed booking once (1-5 stars) |

Rules: a booking can be paid once and reviewed once, and only after the provider marks it completed. The payment is a demo: it records the method and issues a receipt number, no money moves. Hourly slots 08:00-17:00, in the future, up to 90 days ahead; one active booking per provider per slot.
Providers must be verified **and** choose or add their own services and set a rate per visit under **My Profile** before customers can book them.

## Prerequisites

- JDK 17+
- Maven 3.9+ (or use your IDE's Maven support)
- Node.js 18+ and npm
- A Firebase project with Firestore, **or** the Firebase CLI to run the local emulator (needs Node.js and a JDK; recent CLI versions require JDK 21+)

## Setup and run

### 1. Database and secrets
Pick one of the two options. Commands are for macOS / Linux; on Windows PowerShell use `$env:NAME="value"`.

**Option A: local emulator** (no Firebase account; data is lost when the emulator stops).
In a separate terminal, from the project root:
```bash
npm install -g firebase-tools
firebase emulators:start --only firestore --project demo-fixitnow
```
Then, in the terminal that will run the backend:
```bash
export FIRESTORE_EMULATOR_HOST=localhost:8081
export FIRESTORE_PROJECT_ID=demo-fixitnow
```

**Option B: real Firestore**
1. In the [Firebase console](https://console.firebase.google.com), create a project and a Firestore database
   (database ID `(default)`, Native mode).
2. Project settings > Service accounts > Generate new private key. Keep the file outside the repository.
3. In the terminal that will run the backend:
```bash
export GOOGLE_APPLICATION_CREDENTIALS=/path/to/key.json
export FIRESTORE_PROJECT_ID=your-project-id
```
4. Optionally lock out direct client access: `firebase deploy --only firestore:rules --project your-project-id`
   (this replaces the project's existing Firestore rules).

**Both options** also need these two variables, which have no default:
```bash
export JWT_SECRET=replace-with-a-random-string-of-32-or-more-characters
export ADMIN_PASSWORD=Admin12345
```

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
| Admin | admin@fixitnow.test | value of `ADMIN_PASSWORD` |
| Customer | customer@fixitnow.test | Customer123 |
| Provider (verified) | provider@fixitnow.test | Provider123 |
| Provider (pending) | pending@fixitnow.test | Pending123 |

You can also create new Customer/Provider accounts from the Register page. Set `SEED_DEMO=false` to skip demo accounts. With a real Firestore project, set it, because the demo passwords are public.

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
| GET, PUT | `/api/profile` | Authenticated |
| GET | `/api/customer/services` | CUSTOMER |
| GET | `/api/customer/providers?service=&minRating=&maxPrice=` | CUSTOMER |
| GET, POST | `/api/customer/bookings` | CUSTOMER |
| PUT, DELETE | `/api/customer/bookings/{id}` | CUSTOMER |
| PATCH | `/api/customer/bookings/{id}/cancel` | CUSTOMER |
| POST | `/api/customer/bookings/{id}/review` | CUSTOMER |
| PATCH | `/api/customer/bookings/{id}/pay` | CUSTOMER |
| GET | `/api/provider/earnings` | PROVIDER |
| GET | `/api/admin/revenue` | ADMIN |
| GET | `/api/provider/bookings` | PROVIDER |
| PATCH | `/api/provider/bookings/{id}/accept`, `/decline`, `/complete` | PROVIDER |
| GET | `/api/admin/bookings` | ADMIN |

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
