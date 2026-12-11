# Event Ticketing Platform: Build Plan

A phased plan for building the platform yourself with Claude Code. Each phase lists what to build, which subagents to use and when, and a "done when" check. Finish and commit each phase before starting the next.

**Stack:** Spring Boot 4.2 (Java 21, Maven, PostgreSQL, Flyway, Spring Security, STOMP WebSockets) in `backend/`, React + Vite + Tailwind CSS (plain JavaScript) in `frontend/`, Docker Compose for local services.

**How to use the subagents in every phase**
1. Start with **planner**: "Use the planner agent to plan phase N from BUILD_PLAN.md."
2. Build the feature with Claude, calling the builder agents named in the phase.
3. Before committing, run **code-reviewer** on your diff, and **test-writer** for any untested logic.
4. When something breaks, hand it to **debugger** with the error and the steps to reproduce.
5. At the end of the phase, run **docs-updater** to bring the README up to date.

---

## Phase 0: Foundation
> Changed: local development uses an installed PostgreSQL instead of Docker Compose, and tests use a local test database instead of Testcontainers. Mailpit is deferred to Phase 5. Phase 7 still needs Docker.

**Build**
- Docker Compose with Postgres (and Mailpit for catching test emails later).
- Backend connects to Postgres; first Flyway migration `V1__init.sql`.
- `GET /api/health` returns `{ "status": "ok" }`; Spring Security permits it.
- Frontend landing page with Tailwind; Vite dev proxy sends `/api` to the backend; the page shows the health status.
- `CLAUDE.md` with the project description, commands and conventions.

**Agents:** planner (to agree on folder structure and conventions), docs-updater (README setup section).

**Done when:** with local Postgres running, `./mvnw spring-boot:run` and `npm run dev` both work, and the landing page shows "API: ok".

## Phase 1: Accounts and roles
**Build**
- `users` table with roles `ORGANIZER` and `ATTENDEE`.
- Register, login, logout. Use JWT in an httpOnly cookie (or a session cookie); decide with the planner.
- Frontend: login and register pages, an auth context, protected routes per role.

**Agents:** planner, api-designer (auth endpoints and error format), database-specialist (users migration), security-reviewer (password hashing, cookie flags, CSRF, CORS), react-component-builder (forms), test-writer (MockMvc tests for 401/403).

**Done when:** an attendee cannot reach organizer endpoints (403), and tests prove it.

## Phase 2: Events and the seat map
**Build**
- Organizer creates, edits and publishes events (name, venue, date, description).
- Seat map editor: sections, rows, seats, price tiers. Store seats as rows in a `seats` table (event_id, section, row, number, price, status).
- Public event list and event detail page with a read-only seat map.

**Agents:** planner, database-specialist (schema, indexes on `(event_id, status)`), api-designer (event and seat endpoints, pagination), react-component-builder (seat map grid), a11y-ux-reviewer (seat map keyboard navigation and screen-reader labels like "Row C, seat 12, $40, available"), api-contract-checker (frontend calls vs DTOs).

**Done when:** an organizer builds a 10x20 seat map, publishes it, and an attendee sees it using only the keyboard.

## Phase 3: Seat holds without double booking (the core of the project)
**Build**
- `POST /api/events/{id}/holds` holds selected seats for 10 minutes for one user.
- Prevent double booking with either optimistic locking (`@Version` on the seat) or `SELECT ... FOR UPDATE`. Try both and write down why you picked one.
- Scheduled job releases expired holds.
- A unique constraint as the last line of defence.

**Agents:** planner (draw the state machine AVAILABLE → HELD → SOLD, and back), database-specialist (locking strategy and constraints), test-writer (a concurrency test where 50 threads hold the same seat and exactly one succeeds), debugger (for the race conditions you will hit), code-reviewer (transaction boundaries).

**Done when:** the 50-thread test passes reliably 20 runs in a row.

## Phase 4: Live seat updates over WebSockets
**Build**
- STOMP endpoint `/ws`; topic `/topic/events/{id}/seats` broadcasts seat status changes.
- Frontend subscribes with `@stomp/stompjs`, updates the map live, and shows a hold countdown timer.
- Reconnect handling and a resync via REST after reconnect.

**Agents:** planner, api-designer (message formats, written down in `docs/websocket-messages.md`), api-contract-checker (React handlers vs those formats), security-reviewer (authenticated WebSocket connections), e2e-tester (two Playwright browser contexts racing for one seat).

**Done when:** two browsers side by side see a seat turn "held" within a second, and only one of them gets it.

## Phase 5: Checkout, QR tickets and check-in
**Build**
- Mock payment step (success and failure paths) that turns HELD seats into SOLD and creates an order and tickets.
- Each ticket gets a QR code containing a signed token (HMAC or JWT), so it can't be forged.
- Email the ticket (Mailpit locally).
- "My tickets" page, and an organizer check-in page that scans a QR with the camera and marks the ticket used once.

**Agents:** planner (hold → pay → confirm flow, including payment failure and hold expiry mid-checkout), security-reviewer (tamper-proof tokens, users can only see their own orders, replayed check-ins), test-writer, e2e-tester (full purchase flow), a11y-ux-reviewer (checkout states: loading, error, expired hold).

**Done when:** a ticket can be scanned once, a second scan is rejected, and an edited QR token is rejected.

## Phase 6: Organizer dashboard
**Build**
- Sales, revenue and attendance per event, plus tickets sold over time.
- Charts with Recharts.

**Agents:** database-specialist (aggregate queries, avoid N+1), performance-reviewer (query plans, caching), react-component-builder, a11y-ux-reviewer (charts need text alternatives).

**Done when:** the dashboard loads in under 500 ms for an event with 5,000 tickets.

## Phase 7: Proving it under load, and shipping
**Build**
- k6 load test: 500 virtual users hit the same event's seats at once.
- A query after the run that proves zero double bookings, and a chart of the results in the README.
- Dockerfiles for both apps and a full `docker-compose.yml` that runs everything with one command.
- GitHub Actions CI running backend and frontend tests.

**Agents:** performance-reviewer (WebSocket fan-out, connection pool size, caching), debugger (whatever the load test breaks), docs-updater (README with architecture diagram, load test chart and setup steps).

**Done when:** `docker compose up` runs the whole app and the README shows the load test with zero double bookings.

## Bonus phases
- **Waitlist:** join a waitlist for sold-out events; notify when a seat is released.
- **Discount codes:** percentage or fixed, with usage limits (another concurrency problem).
- **Refunds:** cancel a ticket, release the seat, notify the waitlist.

---

## Portfolio checklist
- [ ] README with screenshots, an architecture diagram and the load test chart
- [ ] A short write-up of how double booking is prevented and why
- [ ] Concurrency test and Playwright race test in CI
- [ ] One-command start with Docker Compose
- [ ] A 60-second demo GIF of two browsers racing for a seat
