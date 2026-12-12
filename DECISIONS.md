# Decisions, Assumptions & Trade-Offs

## 1. Assumptions Made Where Acceptance Criteria Left Gaps

| Area | Ambiguity in Brief | Assumption Made |
| :--- | :--- | :--- |
| **Home Page ("chosen 5 products to be top rated")** | Fake Store has no "featured" flag; unclear if "chosen" means editorial curation or rating-sorted. | Selected top 5 products ranked by `rating.rate` descending (tie-broken by `rating.count` descending, then `id` ascending) inside `GetHomeCatalogUseCase`. Isolated behind `HOME_TOP_RATED_COUNT` and a dedicated use case so editorial/CMS IDs can replace it cleanly later. |
| **Category Page ("top rated + additional")** | No split threshold specified between "top rated" and "additional". | Top `CATEGORY_TOP_RATED_COUNT` (default `2`) products in the category render in **Top Rated in Category**; remaining products render in **Additional Products**. |
| **Search** | Fake Store API has no search endpoint; unclear which fields match and when search triggers. | Backend performs case-insensitive substring matching across `title`, `description`, and `category` (`GET /api/catalog/search?q=...`). Client triggers navigation/search explicitly when the user taps the **Search** button (or IME Search action), matching the Gherkin criterion. |
| **Product Page** | Unclear which product metadata or layout to prioritize beyond basic details. | Displays full image showcase, availability badge, structured Clarity specification table (SKU `#id`, category, rating, review count), description, and a sticky **Enquire** CTA bar. |
| **Enquiry Form & Sales Inbox** | Contact fields, validation rules, and local email delivery mechanism were unspecified. | Required fields: `customerName` (min 2 chars), `customerEmail` (valid email), `message` (min 5 chars), plus optional `customerPhone`. Validated on both Android (`SubmitEnquiryUseCase`) and Backend (Zod). Locally dispatched via SMTP to **Mailpit** (`http://localhost:8025`) so reviewers require zero paid accounts or secrets. |

---

## 2. Requirements Simplified or Deferred (and Why)

1. **Focused 6-Module Android Architecture (`:core`, `:designsystem`, `:domain`, `:network`, `:data`, `:app`):**
   - *Decision:* Structured Android into 6 cohesive Gradle modules (with `:domain` as a pure Kotlin JVM module and `:designsystem` implementing VMware Clarity-inspired tokens/components) instead of splitting every screen into separate `:feature:*` modules.
   - *Why:* Enforces Clean Architecture & Dependency Inversion at the compiler level, cleanly isolates **look & feel** (`:designsystem`) and **networking** (`:network` / `:data`), and avoids micro-module Gradle boilerplate inside the time-box.
2. **In-Memory TTL Cache Instead of Database Persistence:**
   - *Decision:* Added `CachedCatalogAdapter` (Decorator over `ProductCatalogPort`, 300s TTL) rather than standing up PostgreSQL/Redis.
   - *Why:* Keeps reviewer setup to a single lightweight `docker compose up`, shields against Fake Store latency during search/category browsing, and leaves persistence easy to plug in later.
3. **No Authentication, Cart, or Enquiry History Persistence:**
   - *Decision:* Focused strictly on the 5 acceptance criteria on the critical path.
4. **Local Cleartext Traffic & Baseline Security Hardening:**
   - *Decision:* Configured `network_security_config.xml` to enforce HTTPS globally while permitting HTTP *only* for `10.0.2.2`, `localhost`, and `127.0.0.1`, set `android:allowBackup="false"`, enabled R8 release minification, and added an in-memory fixed-window rate limiter (`120/min` catalog, `10/min` enquiries) plus CRLF email header sanitization on the backend.
   - *Why:* Protects public enquiry endpoints and local builds without requiring Redis or TLS certificates in the reviewer's local setup.

---

## 3. How the Design Grows Beyond the PoC

The scenario highlights three areas expected to change:

1. **Product Data Source:**
   - Backend `Application` and `Presentation` layers depend only on `ProductCatalogPort` and canonical internal `Product` models. Fake Store JSON structures never leave `infrastructure/catalog/`. Replacing Fake Store with an internal PIM, Shopify, or PostgreSQL requires implementing `ProductCatalogPort` and wiring it in `container.ts`.
2. **Look & Feel:**
   - Android UI uses an isolated `:designsystem` module (`ClarityColors`, `ClaritySpacing`, `ClarityRadius`, `ClarityTheme`, and stateless shopping components) driven by immutable MVI `State` objects. Rebranding or redesigning layouts requires zero changes to `ViewModel`, `:domain`, `:data`, or `:network`.
3. **Email Provider (AWS-Ready):**
   - `SubmitEnquiryUseCase` depends solely on `EmailSenderPort`. Swapping local Mailpit (`SmtpEmailAdapter`) for **AWS SES** (`AwsSesEmailAdapter`) is an isolated adapter addition controlled via `EMAIL_PROVIDER` env configuration.

---

## 4. What I Would Do Next With Another Day

- Add Compose UI tests (`createComposeRule`) and backend end-to-end tests against a mock HTTP server for `FakeStoreCatalogAdapter`.
- Persist submitted enquiries in PostgreSQL (RDS-compatible) alongside an asynchronous outbox/queue (SQS) so email delivery retries safely on transient SES failures.
- Add AWS CDK / Terraform infrastructure definitions (ECS Fargate or App Runner + SES + Secrets Manager) and move rate limiting from in-memory to **Redis** or **AWS WAF / API Gateway** for multi-instance scaling.
- Add category/price sorting controls, search debouncing/recent searches, and offline read caching on Android using Room.
- Add GitHub Actions CI running `npm test`, `npm run typecheck`, and `./gradlew testDebugUnitTest` on every PR.

---

## 5. Time Spent

| Activity | Approx. Time | Notes |
| :--- | :--- | :--- |
| **Planning & Building** | 1 hr 00 min | Architecture design (`AGENTS.md`, Ports & Adapters, 6-module MVI + Clarity UI), AI-assisted backend & Android build |
| **Testing** | 30 min | Backend Vitest/Supertest suite, Android JUnit unit tests, and live Pixel 6a E2E verification |
| **Review & Documentation** | 40 min | Line-by-line code review, multi-module & security hardening, `.gitignore` cleanup, `README.md`, `DECISIONS.md`, `AI_USAGE.md` |
| **Total** | **~2 hrs 10 min** | Completed comfortably within the 2–3 hour time-box |
