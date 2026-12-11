# Event Ticketing Platform

Event ticketing with live seat booking, built with Spring Boot, React and PostgreSQL.
The roadmap is in [docs/BUILD_PLAN.md](docs/BUILD_PLAN.md).

## Prerequisites
- JDK 21
- Node.js 22.13+ or 24+
- PostgreSQL 18, running locally on port 5432

## Run it locally
Run the backend and frontend in separate terminals. All commands start from the project root.

1. Once only: create the database user and databases (PowerShell). It asks for your `postgres` password.

   ```
   & "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -h localhost -f scripts\setup-local-db.sql
   ```

2. Start the backend (PowerShell; in bash use `./mvnw`):

   ```
   cd backend
   .\mvnw.cmd spring-boot:run
   ```

3. Start the frontend:

   ```
   cd frontend
   npm install
   npm run dev
   ```

Open http://localhost:5173. It should show **API: ok**.

| Service | Address |
|---|---|
| Frontend | http://localhost:5173 |
| API health | http://localhost:8080/api/health |
| Postgres | localhost:5432 |

To change the database settings, copy `.env.example` to `.env` and edit it.

## Tests
- Backend: `cd backend`, then `.\mvnw.cmd test` (needs Postgres running and step 1 done)
- Frontend: `cd frontend`, then `npm run lint` and `npm run build`
