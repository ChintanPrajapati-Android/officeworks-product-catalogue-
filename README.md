# Product Catalogue MVP

A full-stack Product Catalogue proof of concept designed as an extensible foundation rather than a throwaway prototype. Built with **Clean Architecture**, **SOLID** principles, **Lean MVI** on Android, and **Ports & Adapters** on the backend.

---

## Stack Choice & Rationale

| Layer | Choice | Why |
| :--- | :--- | :--- |
| **Client** | **Android (Kotlin + Jetpack Compose + Hilt)** | Plays to production Android expertise, delivers crisp Material 3 UI, and isolates look-and-feel tokens cleanly from MVI state/business logic. |
| **Backend** | **Node.js (TypeScript + Express + Zod)** | Fast to containerize and verify locally, enforces strict runtime schema validation, and keeps external integrations behind clean TypeScript ports. |
| **Local Email** | **Mailpit (Docker SMTP + Web UI)** | Satisfies end-to-end enquiry email verification locally with zero paid services, API keys, or external accounts. |

---

## Architecture Overview

- **No Direct Upstream Calls from Client:** The Android client communicates exclusively with the Node.js BFF API (`API_BASE_URL`). It has zero awareness of the Fake Store API.
- **Backend (`backend/` — Clean Architecture + Ports & Adapters):**
  - `domain/` — Pure models, domain errors, and port interfaces (`ProductCatalogPort`, `EmailSenderPort`).
  - `application/` — Single-purpose use cases (`GetHomeCatalogUseCase`, `GetCategoryCatalogUseCase`, `SearchProductsUseCase`, `GetProductDetailsUseCase`, `SubmitEnquiryUseCase`).
  - `infrastructure/` — Swappable adapters (`FakeStoreCatalogAdapter`, `CachedCatalogAdapter` decorator, `SmtpEmailAdapter`, `ConsoleEmailAdapter`).
  - `presentation/` — Thin HTTP routes + Zod validation + centralized error handler.
- **Android (`android/` — Multi-Module Clean Architecture + Lean MVI):**
  - `:domain` (pure Kotlin JVM) — models, segregated repository interfaces (`CatalogRepository`, `EnquiryRepository`), and use cases.
  - `:core` — shared `MviViewModel<State, Intent, Effect>`.
  - `:network` — Retrofit API client, `@Serializable` DTOs, `ApiExceptionMapper`, and `NetworkConfig`.
  - `:data` — explicit DTO-to-Domain mappers and Hilt-bound repository implementations.
  - `:designsystem` — Clarity Design System tokens & shopping UI components (`ClarityTheme`, `ClarityProductGridCard`, `ClarityFeaturedProductRowCard`, `ClaritySpecTable`, `ClaritySearchBar`).
  - `:app` — `CatalogueNavGraph` and 5 MVI feature screens (`home`, `category`, `search`, `detail`, `enquiry`).

---

## Local Setup (< 10 Minutes)

### Prerequisites
- **Docker & Docker Compose** (recommended 1-command backend + Mailpit setup), *or* **Node.js 20+** for running the backend directly.
- **Android Studio** (or JDK 17+ & Android SDK) with an **Android Emulator** (API 26+).

### 1. Configure Environment
```bash
cp .env.example .env
```
*(Safe defaults are preconfigured — no secrets or external API keys required.)*

### 2. Start Backend & Local Sales Inbox
```bash
docker compose up --build
```
- **API Base URL (host):** `http://localhost:3000` (`GET /health` → `{"status":"ok"}`)
- **Mailpit Sales Inbox UI:** `http://localhost:8025` (view submitted enquiry emails here)

<details>
<summary>Alternative: Run backend without Docker (Node.js 20+)</summary>

```bash
cd backend
npm install
EMAIL_PROVIDER=console npm run dev
```
*(Uses `ConsoleEmailAdapter` to log dispatched enquiry emails to stdout when Mailpit is not running.)*
</details>

### 3. Build & Run the Android App
1. Open the `android/` directory in **Android Studio**, select an Android Emulator (API 26+), and click **Run** — **or** run from CLI:
   ```bash
   cd android
   ./gradlew installDebug
   ```
2. By default, debug builds point `BuildConfig.API_BASE_URL` to **`http://10.0.2.2:3000/`** (Android Emulator loopback to host `localhost:3000`).
3. To target a different URL (e.g., physical device), pass `-PAPI_BASE_URL=http://<YOUR_LAN_IP>:3000/` or add `API_BASE_URL=...` to `android/local.properties`.

---

## Running Tests

### Backend (Vitest + Supertest)
```bash
cd backend
npm install
npm test
```

### Android Unit Tests (JUnit + Coroutines Test)
```bash
cd android
./gradlew testDebugUnitTest
```

---

## AWS Compatibility Path
- **Compute:** `backend/Dockerfile` builds a stateless Node.js container ready for **AWS App Runner** or **ECS Fargate** behind an ALB.
- **Email:** Replace `SmtpEmailAdapter` with an `AwsSesEmailAdapter` implementing `EmailSenderPort` via `EMAIL_PROVIDER=ses` — zero changes to routes, use cases, or the Android client.
- **Product Data:** Replace `FakeStoreCatalogAdapter` with an internal PIM / RDS PostgreSQL / DynamoDB adapter implementing `ProductCatalogPort`.

---

## Supporting Docs
- [AGENTS.md](./AGENTS.md) — Committed AI engineering rules & SOLID/Clean boundaries
- [DECISIONS.md](./DECISIONS.md) — Assumptions, trade-offs, extensibility, and time spent
- [AI_USAGE.md](./AI_USAGE.md) — AI tools, prompts, and review findings
