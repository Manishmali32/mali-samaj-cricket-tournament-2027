# MALI SAMAJ CRICKET TOURNAMENT 2027 – Player Registration Website

Registration-only website: players register (₹300 fee, verified manually), organizers review them in an admin dashboard.
The auction and team selection happen separately on CricketHeroes – nothing of that is built here.

* **Frontend:** React + Vite, React Router, Bootstrap 5, Axios, Lucide icons, custom CSS (`frontend/`)
* **Backend:** Java 21, Spring Boot 3.5, Spring Security + JWT, Spring Data JPA/Hibernate, Maven (`backend/`)
* **Database:** PostgreSQL (local) / Neon (production) · **Photos:** Cloudinary (or local folder in development)

## Status – please read

| Part | Status |
|------|--------|
| Frontend | Built (`npm run build` passes) and tested in a real browser against a mocked API: 34 checks (validation, register → dashboard, login errors, role redirects, public list privacy, admin approve/payment/eligibility rules, Excel download, mobile layout). |
| Backend | **All code is written, but it could NOT be compiled or run where this project was generated** (Maven Central was blocked there). It includes an integration test suite (`ApiFlowTest`, ~35 tests) that has never been executed. **Run `mvn clean verify` once on your PC (Step 4). If anything fails, send me the error text and I will fix it.** A GitHub Actions workflow (`.github/workflows/build.yml`) also builds both parts on every push. |
| Cloudinary | Fully coded. Not tested against a real account (no credentials). Until you add credentials, photos are saved in `backend/uploads/`. |
| Homepage | Recreated with React/CSS from your screenshot. The portrait and batsman/stadium pictures are cut from the screenshot, so they are low resolution – see "Replace the photos" below. |

## 1. Required software (Windows)

| Software | Version | Check |
|---|---|---|
| Node.js (LTS) | 20 or 22 | `node -v` |
| JDK | 21 | `java -version` |
| Maven | 3.9+ | `mvn -v` |
| PostgreSQL | 15 or 16 | `psql --version` |
| Git (optional) | any | `git --version` |

Install with winget if you like:
```powershell
winget install OpenJS.NodeJS.LTS
winget install EclipseAdoptium.Temurin.21.JDK
winget install Apache.Maven
winget install PostgreSQL.PostgreSQL.16
```
Close and re-open PowerShell afterwards.

## 2. Database (local PostgreSQL)

```powershell
psql -U postgres -c "CREATE DATABASE mali_samaj;"
```
Tables are created automatically on first start. (Using Neon instead? Skip to section 9.)

## 3. Install the frontend

```powershell
cd mali-samaj-tournament-2027\frontend
npm install
Copy-Item .env.example .env
```

## 4. Build and test the backend (do this first!)

```powershell
cd ..\backend
mvn clean verify
```
This compiles everything and runs the automated tests on an in-memory test database (your PostgreSQL is not touched). You should see `BUILD SUCCESS`.

## 5. Run the backend

Environment variables are set per PowerShell window. Replace the values:

```powershell
cd mali-samaj-tournament-2027\backend

$env:DB_URL      = "jdbc:postgresql://localhost:5432/mali_samaj"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "your-postgres-password"

# JWT secret: generate one random value (copy the output)
$bytes = New-Object byte[] 48; [Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)

# First admin (see section 6)
$env:ADMIN_USERNAME = "admin"
$env:ADMIN_PASSWORD = "choose-a-long-password"

mvn spring-boot:run
```
Open <http://localhost:8080/api/health> – you should see `{"status":"UP"}`.
If `JWT_SECRET` is not set, a temporary key is used and everyone is logged out whenever the server restarts (fine for a quick test only).

## 6. Create the first admin account securely

There is **no default admin password**. The admin is created at startup from `ADMIN_USERNAME` and `ADMIN_PASSWORD` (username must start with a letter; password at least 10 characters). It is created only once; after the log line `Created admin account`, **stop the server and start it again without `ADMIN_PASSWORD`**. Log in at <http://localhost:5173/admin/login>. On Render, set the two variables, deploy once, then delete `ADMIN_PASSWORD`.

## 7. Run the frontend

```powershell
cd mali-samaj-tournament-2027\frontend
npm run dev
```
Open <http://localhost:5173>.

## 8. Cloudinary (configure later)

Nothing to do now: with no credentials, photos go to `backend/uploads/` and are served from `/uploads/...`.
To switch later:
1. Create a free account at cloudinary.com, open **Dashboard → API Keys**.
2. Set the three variables and restart the backend (log shows `Image storage: Cloudinary`):
   ```powershell
   $env:CLOUDINARY_CLOUD_NAME = "your-cloud-name"
   $env:CLOUDINARY_API_KEY    = "123456789012345"
   $env:CLOUDINARY_API_SECRET = "your-secret"
   ```
3. On Render add the same three variables. The secret exists only in the backend – never in the frontend.

Photos already saved locally keep working only while the local folder exists, so switch before real registrations start. Render's free disk is wiped on each deploy – do not use local storage in production.

## 9. Neon PostgreSQL (production database)

1. Create a project at neon.tech. Copy the connection details (host, database, user, password).
2. Build the URL like this (note `jdbc:`, no username/password inside it, and `sslmode=require`):
   `jdbc:postgresql://ep-xxxx-pooler.ap-south-1.aws.neon.tech/neondb?sslmode=require`
3. Use that as `DB_URL`, with Neon's user as `DB_USERNAME` and its password as `DB_PASSWORD`.

## 10. Deploy the backend to Render

1. Push this project to GitHub (secrets are excluded by `.gitignore`).
2. Render → **New → Web Service** → pick the repo → **Root Directory:** `backend` → **Runtime:** Docker (the `Dockerfile` is included). Health check path: `/api/health`.
3. Environment variables: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` (32+ characters), `ADMIN_USERNAME`, `ADMIN_PASSWORD` (first deploy only), `CORS_ALLOWED_ORIGINS` (your Vercel address, e.g. `https://mali-samaj-2027.vercel.app`), `PUBLIC_BASE_URL` (your Render address), and the three `CLOUDINARY_*` values.
4. Free Render services sleep when idle, so the first request can take ~1 minute.

## 11. Deploy the frontend to Vercel

1. Vercel → **Add New → Project** → import the repo → **Root Directory:** `frontend` (Vite is detected automatically).
2. Environment variable: `VITE_API_URL` = your Render address (no trailing slash).
3. Deploy. `vercel.json` already makes page refreshes on `/register`, `/admin` etc. work.
4. Put the Vercel address into `CORS_ALLOWED_ORIGINS` on Render (several addresses may be separated by commas).

## How it works

* **Register:** `/register` (or the mini form on the homepage, which carries the values to `/register`). One request creates the login, the player, the registration and a **Pending** ₹300 payment. Duplicate mobile numbers are rejected.
* **Login:** players use mobile + password at `/login`; admins use `/admin/login` (player accounts cannot log in there, and vice versa).
* **Admin:** counters, T-shirt distribution, tournament date/location/rules, open/close registration, search (name or mobile), filters, full details with photo, approve/reject, manual payment verification (a payment reference is required to mark Paid), auction eligibility, Excel export.
* **Eligibility rule (enforced on the server):** *Eligible* only when the registration is **Approved** and payment is **Paid**. Un-marking a payment or rejecting a registration resets it.
* **Public players page:** approved players only – name, city, role, styles, photo. Never mobile, address, e-mail, date of birth or payment data; search is by name only.
* **Payments / Razorpay later:** all payment changes go through `PaymentService`; `PaymentGateway` is the interface to implement for Razorpay (instructions in that file). The `payments` table already has `gatewayOrderId`/`gatewayPaymentId`.

## API summary

| | |
|---|---|
| `POST /api/auth/register` | multipart: `data` (JSON) + `photo` – creates account + registration (replaces separate `POST /api/registrations`, so nothing is half-created) |
| `POST /api/auth/login`, `/api/auth/admin/login` | JWT |
| `GET /api/players/me`, `PUT /api/players/me/photo` | own profile / change photo (only editable field) |
| `GET /api/players`, `GET /api/players/{id}` | public, approved only |
| `GET /api/registrations/me` | dashboard data |
| `POST /api/images/upload` | logged-in users, JPG/PNG ≤ 2 MB |
| `GET /api/public/settings`, `GET /api/health` | public |
| `GET /api/admin/dashboard`, `/players`, `/players/export`, `/settings`; `PUT /registrations/{id}/approve|reject|eligibility`, `/payments/{id}/status`, `/settings` | ADMIN only |

## Replace the photos (recommended)

`frontend/src/assets/portrait.jpg` and `hero-right.jpg` were cut from your screenshot and are low resolution. Replace them with your original images using the same file names for a crisp homepage.
Edit footer contact details in `frontend/src/config/site.js` (empty until you add them).

## Common errors

| Problem | Fix |
|---|---|
| `'mvn' is not recognized` / `'java' …` | Install the software (section 1), re-open PowerShell. `java -version` must say 21. |
| `Connection to localhost:5432 refused` | PostgreSQL is not running – start the "postgresql" Windows service. |
| `password authentication failed for user "postgres"` | Wrong `DB_PASSWORD` in this PowerShell window (variables are per window). |
| `database "mali_samaj" does not exist` | Run the `CREATE DATABASE` command in section 2. |
| Neon: `SSL connection is required` | Add `?sslmode=require` to `DB_URL`. |
| `JWT_SECRET must be at least 32 characters` | Use the generator command in section 5. |
| `ADMIN_PASSWORD must be at least 10 characters` | Choose a longer admin password. |
| Browser: "blocked by CORS policy" | `CORS_ALLOWED_ORIGINS` must contain the exact frontend address (scheme + host + port, no trailing slash). Restart the backend. |
| "Cannot reach the server" on the website | Backend not running, or `VITE_API_URL` is wrong. Restart `npm run dev` after editing `.env`. |
| Port 8080 already in use | `$env:PORT = "8081"` and set `VITE_API_URL` accordingly. |
| Photo upload fails with 502 | Cloudinary credentials are wrong – check the three variables. |
| Photos disappear on Render | Local storage was used – configure Cloudinary. |
| `Too many failed login attempts` | 5 wrong attempts lock that username for 15 minutes (or restart the server). |
| Registration "currently closed" | Open it in Admin → Tournament settings. |
