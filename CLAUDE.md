# Event Ticketing Platform

A full-stack event ticketing app with live seat booking. Organizers create events with a seat map; attendees pick seats in real time (10-minute holds, live updates over WebSockets), pay through a mock checkout and get a signed QR ticket that is scanned at check-in. The hard problem this project exists to solve: **two people must never book the same seat**, even under heavy load.

This is a portfolio and learning project. The owner is learning Claude Code and subagents, so explain decisions briefly and prefer clear, conventional code over clever code.

## Build plan
The phased plan is in `docs/BUILD_PLAN.md`. Work one phase at a time, and check which phase we are on before starting new work.

## Repository layout
- `frontend/`: React 19 + Vite 8 + Tailwind CSS 4, plain JavaScript (no TypeScript).
- `backend/`: Spring Boot 4.2, Java 21, Maven.
- `docs/`: build plan and design notes (e.g. WebSocket message formats).
- `.claude/`: Claude Code settings, and the subagents the owner creates in `.claude/agents/`.

## Commands
Frontend (run inside `frontend/`):
- `npm install`, `npm run dev` (http://localhost:5173), `npm run build`, `npm run lint`

Backend (run inside `backend/`):
- Needs the locally installed Postgres on port 5432 (no Docker). One-time setup: `scripts/setup-local-db.sql`.
- `./mvnw spring-boot:run` (http://localhost:8080), `./mvnw test`
- On Windows PowerShell use `.\mvnw.cmd` instead of `./mvnw`.

## Conventions
**General**
- The owner develops on Windows. Give commands that work in PowerShell, or give both forms.
- Don't add a dependency without saying why.
- Small, focused commits, one feature or fix each.

**Backend**
- Package by feature: `com.sakeer.ticketing.<feature>` (e.g. `event`, `seat`, `booking`, `auth`), each with its controller, service, repository, entity and DTOs.
- Controllers return DTOs, never JPA entities.
- All REST endpoints live under `/api`. Errors use one JSON shape: `{ "status", "error", "message", "path" }` via a `@RestControllerAdvice`.
- Every schema change is a new Flyway migration in `src/main/resources/db/migration` (`V<n>__description.sql`). Never edit a migration that has already run.
- Seat booking changes must be transactional and safe under concurrency, backed by a database constraint, and covered by a concurrency test.
- Tests: JUnit 5, Mockito, MockMvc; anything that touches Postgres runs against the local `ticketing_test` database (`@ActiveProfiles("test")`).

**Frontend**
- Function components and hooks only. Components in `src/components`, pages in `src/pages`, API calls in `src/api` (never call `fetch` directly from a component).
- Style with Tailwind utility classes; avoid new `.css` files.
- Every data-loading view handles loading, empty and error states.
- The seat map must work with the keyboard alone and have screen-reader labels.
- Because there is no TypeScript, keep request and response shapes documented next to each API function with JSDoc.

## Subagents
The owner is creating subagents by hand in `.claude/agents/` to learn how they work. Do not create or edit subagent files unless asked. When a task matches an existing subagent, suggest using it.
