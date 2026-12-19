# Campus Lost & Found

A full-stack web app where students post **lost** or **found** items, search them, and claim them. The poster reviews each claim and approves one, which marks the item as returned and reveals the claimant's contact email.

**Stack:** Java 17, Spring Boot 3.3, Spring Security + JWT, Spring Data JPA (Hibernate), MySQL, React 18 (Vite), React Router.

## Features
- Register / login with JWT (BCrypt-hashed passwords, stateless sessions)
- Post lost/found items with category, location, date and a photo upload (type-checked, max 5MB)
- Search and filter by text, type and status
- Claim flow: claimant describes a detail only the owner would know; owner approves or rejects
  - Approving one claim marks the item `RETURNED` and auto-rejects the other pending claims
  - The claimant's email stays hidden until a claim is approved
- Role-based access: users manage their own posts and claims; `ADMIN` can delete any post
- Validation, consistent JSON error messages, CORS config, integration tests

## Project structure
```
backend/    Spring Boot REST API (controller -> service -> repository)
frontend/   React app (Vite)
```

## Run it

### 1. Backend
Requires JDK 17+ and Maven.

**With MySQL** (default):
```bash
# create DB (or let Spring create it automatically)
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS lostfound;"

cd backend
export DB_USER=root DB_PASSWORD=your_password
export JWT_SECRET=put-a-long-random-string-of-at-least-32-characters-here
mvn spring-boot:run
```

**Without MySQL** (in-memory H2, handy for a quick demo):
```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```
On Windows PowerShell, put the option in quotes: `mvn spring-boot:run "-Dspring-boot.run.profiles=h2"`

API runs on http://localhost:8080. A seed admin account is created on first start:
`admin@campus.com` / `admin123` (change it in `application.properties` before deploying anywhere).

Run the tests: `cd backend && mvn test`

### 2. Frontend
Requires Node 18+.
```bash
cd frontend
npm install
npm run dev
```
Open http://localhost:5173. The dev server proxies `/api` and `/uploads` to port 8080.

## REST API
| Method | Endpoint | Auth | Purpose |
|---|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login` | - | Get a JWT |
| GET | `/api/items?type=&status=&q=` | - | Search items |
| GET | `/api/items/{id}` | - | Item details |
| GET | `/api/stats` | - | Totals for the home page |
| POST | `/api/items` | user | Post an item |
| PUT / DELETE | `/api/items/{id}` | owner or admin | Edit / delete |
| POST | `/api/files` | user | Upload an image |
| POST | `/api/items/{id}/claims` | user | Claim an item |
| GET | `/api/items/{id}/claims` | owner or admin | List claims |
| PUT | `/api/claims/{id}/approve`, `/reject` | owner or admin | Decide a claim |
| GET | `/api/me/items`, `/api/me/claims` | user | My activity |

## Design decisions
- **Claim verification instead of open contact details:** contact info is only revealed after the poster approves a claim, so strangers can't scrape emails.
- **Ownership checks live in the service layer**, not only in URL rules, so every endpoint is covered the same way.
- **Uploads:** the file extension is chosen from the validated content type, never from the client's filename.

## Ideas for next steps
Email notifications on new claims, pagination, image resizing, Docker Compose for MySQL + app, deploy (Render / Railway + Vercel).
