# CampusConnect — Backend

Backend API for **CampusConnect**, a trust-based campus social and mutual-aid app that helps students coordinate parcel pickups and small errands through their network of connections, using location-based alerts and a permission-controlled trust system.

This repository implements the REST API, real-time layer, and data model described in the [Backend Specification](./CampusConnect_Backend_Spec.md).

> **Status:** Version 1.0 — feature set below is considered final for this release.

---

## 1. Features (v1 scope)

- **Auth & Verification** — college email/student ID registration, OTP verification, JWT login/refresh/logout.
- **Connections** — send/accept/reject friend-style connection requests, list connections.
- **Rings of Trust** — create/edit/delete filterable subsets of connections (by hostel, gender, or manual selection) to control who sees a request.
- **Requests (Pickup / Errand Listings)** — post, list (mine/nearby), update, cancel requests scoped to a Ring of Trust.
- **Request Responses & OTP Handoff** — offer to help, confirm a helper, single-use time-limited OTP for secure parcel handoff, mark complete.
- **Personal Chat** — persistent 1-to-1 messaging between connections.
- **Request Chat** — short-lived thread auto-created per confirmed request, separate from personal chat, with lifecycle status (`active`/`completed`/`archived`).
- **Location Services** — transient location pings used only for proximity-matching (not stored long-term).
- **Real-Time Events** — WebSocket channel for nearby-request alerts, new messages, and response confirmations.
- **Notifications** — feed of nearby-request, offer, confirmation, and message events.

Full endpoint-by-endpoint contract (request/response shapes, status codes) is in [`CampusConnect_Backend_Spec.md`](./CampusConnect_Backend_Spec.md).

---

## 2. Tech Stack

| Layer | Technology |
|---|---|
| Runtime / Framework | Node.js (Express or NestJS) — or Django REST Framework |
| Database | PostgreSQL |
| Cache / Real-time presence | Redis |
| Real-time transport | WebSockets (Socket.io) |
| Push notifications | Firebase Cloud Messaging (FCM) |
| Auth | JWT (access + refresh tokens), OTP via college email |
| Hosting | AWS / GCP / Azure (free tier) or campus server |

---

## 3. Prerequisites

- Node.js ≥ 18 (or Python ≥ 3.11 if using the Django variant)
- PostgreSQL ≥ 14
- Redis ≥ 6
- An SMTP-capable email account or provider for OTP delivery
- Firebase project credentials (for FCM push notifications)

---

## 4. Getting Started

```bash
# Clone the repository
git clone https://github.com/<org>/campusconnect-backend.git
cd campusconnect-backend

# Install dependencies
npm install

# Copy environment template and fill in values
cp .env.example .env

# Run database migrations
npm run migrate

# Start the development server
npm run dev
```

The API will be available at `http://localhost:3000/api/v1` by default.

---

## 5. Environment Variables

| Variable | Description |
|---|---|
| `PORT` | Port the API server listens on (default `3000`) |
| `DATABASE_URL` | PostgreSQL connection string |
| `REDIS_URL` | Redis connection string |
| `JWT_ACCESS_SECRET` | Signing secret for access tokens |
| `JWT_REFRESH_SECRET` | Signing secret for refresh tokens |
| `JWT_ACCESS_EXPIRY` | Access token TTL (e.g. `15m`) |
| `JWT_REFRESH_EXPIRY` | Refresh token TTL (e.g. `7d`) |
| `OTP_EXPIRY_SECONDS` | OTP validity window for both auth and handoff OTPs |
| `SMTP_HOST` / `SMTP_PORT` / `SMTP_USER` / `SMTP_PASS` | Email provider config for sending OTPs |
| `ALLOWED_EMAIL_DOMAIN` | College email domain enforced at registration |
| `FCM_SERVER_KEY` | Firebase Cloud Messaging server key for push notifications |
| `WS_PORT` | Port for the WebSocket server (if run separately) |

See `.env.example` in the repo root for the full template.

---

## 6. Project Structure

```
src/
├── auth/              # register, OTP verification, login, token refresh
├── users/             # profile read/update
├── connections/       # friend graph — request/accept/reject/list
├── rings/             # rings of trust — CRUD + member/filter management
├── requests/          # pickup/errand listings — CRUD + nearby scope
├── responses/         # offer → confirm → OTP → complete lifecycle
├── chats/             # personal chat (persistent)
├── request-chats/     # request-scoped chat (short-lived, status-tracked)
├── location/          # transient location ping ingestion + proximity queries
├── notifications/     # notification feed
├── realtime/          # WebSocket gateway/event dispatch
├── common/            # shared middleware, error handling, validation
└── config/            # env loading, DB/Redis clients
```

---

## 7. Core Data Model (summary)

`User`, `Connection`, `Ring` / `RingMember`, `Request`, `RequestResponse`, `PersonalChat` / `PersonalMessage`, `RequestChat` / `RequestMessage`, `LocationPing`, `Notification`.

Full field-level schema is in [`CampusConnect_Backend_Spec.md`](./CampusConnect_Backend_Spec.md) §1.

---

## 8. API Overview

All endpoints are versioned under `/api/v1` and (except `/auth/*`) require `Authorization: Bearer <access_token>`.

| Module | Base Path |
|---|---|
| Auth | `/auth/register`, `/auth/verify-otp`, `/auth/login`, `/auth/refresh-token`, `/auth/logout` |
| Users | `/users/me`, `/users/:id` |
| Connections | `/connections`, `/connections/:id/accept`, `/connections/:id/reject` |
| Rings of Trust | `/rings`, `/rings/:id/members` |
| Requests | `/requests`, `/requests/:id` |
| Responses & OTP | `/requests/:id/responses`, `/responses/:id`, `/responses/:id/confirm-otp`, `/responses/:id/complete` |
| Personal Chat | `/chats`, `/chats/:id/messages` |
| Request Chat | `/requests/:id/chat`, `/requests/:id/chat/messages`, `/requests/:id/chat/status` |
| Location | `/location/ping` |
| Notifications | `/notifications`, `/notifications/:id/read` |
| Real-time | WebSocket `/ws` |

Full request/response payloads, error codes, and examples: see [`CampusConnect_Backend_Spec.md`](./CampusConnect_Backend_Spec.md).

---

## 9. Security & Privacy Notes

- Location pings are used transiently for proximity matching and are **not** persisted long-term.
- Handoff OTPs are single-use and time-limited; only the requester ever receives the raw code via the API.
- All write endpoints validate connection/ring ownership server-side (e.g. only a request's owner can confirm a helper or cancel the request).

---

## 10. Versioning

This README reflects **v1.0**, the finalized scope for the initial release: auth, connections, rings of trust, requests, OTP handoff, personal + request chat, location pings, and notifications. Future versions (geofencing, richer presence, media attachments in chat, etc.) will be tracked separately and are out of scope for v1.

---

## 11. License

Coursework project — license terms as specified by the course/institution, or update this section if open-sourcing beyond that context.