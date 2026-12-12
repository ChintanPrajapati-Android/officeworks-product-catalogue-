# AI Usage Notes

## 1. Tools & Models Used
- **AI Assistant:** Antigravity IDE Agent (Google Gemini model)
- **Agent Instruction File Committed:** [`AGENTS.md`](./AGENTS.md) — defines Clean Architecture boundaries, SOLID rules, Lean MVI contracts, no-secret policy, and the rule forbidding direct Fake Store calls from the Android client.

---

## 2. Plan / Spec Used
Before generating application code, we locked a 4-phase plan:
1. Initialize `main` baseline + `AGENTS.md`, then work exclusively on `feat/product-catalogue-mvp` for a clean open PR.
2. Build a Node.js + TypeScript BFF backend using Ports & Adapters (`ProductCatalogPort`, `EmailSenderPort`) + Docker Compose (`api` + `mailpit`).
3. Build a 6-module Kotlin + Jetpack Compose Android client (`:core`, `:designsystem`, `:domain`, `:network`, `:data`, `:app`) using Lean MVI + Clean Architecture + Clarity Design System tokens.
4. Verify critical-path tests on both sides, harden API/network/data security, audit edge cases, and document assumptions/AI findings.

---

## 3. Key Prompts & Moments That Shaped the Solution
1. **Stack Selection & BFF Boundary:** Evaluated React vs. Kotlin Android alongside Node.js TypeScript. Chose **Kotlin Android + Node.js TS** to showcase native mobile architecture (MVI + Clean + SOLID) while keeping the backend lightweight and easy to defend in a live walkthrough.
2. **Evaluating MVVM vs. MVI + SOLID:** Initially considered MVVM with UDF for speed, then explicitly chose **Lean MVI (`MviViewModel<State, Intent, Effect>`) + Clean Architecture + SOLID** to guarantee strict unidirectional state, clean one-off navigation/snackbar `Effect` handling, and isolated `domain/` use cases.
3. **6-Module Refactor & Clarity Design System:** Directed the AI to refactor the initial single-module Android app into 6 focused Gradle modules (`:core`, `:designsystem`, `:domain`, `:network`, `:data`, `:app`) and apply VMware Clarity-inspired design tokens & shopping components (2-column product grid, structured specification table, sticky Enquire CTA).
4. **Backend Symmetry (Ports & Adapters + Decorator Caching):** Directed the AI to apply matching Clean Architecture + SOLID ports (`ProductCatalogPort`, `EmailSenderPort`) and a `CachedCatalogAdapter` decorator so swapping Fake Store or Mailpit (to AWS SES) requires zero changes to core use cases or HTTP routes.
5. **Security & Zero-Friction Reviewer Setup:** Directed the AI to wire **Mailpit** inside `docker-compose.yml` (plus `ConsoleEmailAdapter` fallback), add API rate limiting, CRLF email header sanitization, scoped `network_security_config.xml`, and `android:allowBackup="false"`.

---

## 4. Where the AI (or Initial Spec) Had Issues & How They Were Caught
1. **Express Type Definition Version Mismatch (`package.json`):**
   - *Issue:* Initial `backend/package.json` specified `"express": "^4.21.1"` paired with `"@types/express": "^5.0.0"`, which introduces breaking TypeScript type differences.
   - *Fix:* Caught during dependency review and pinned `"@types/express": "^4.17.21"` to match Express 4, and added an explicit `asyncHandler` wrapper so async route errors forward cleanly to Express 4's error middleware.
2. **Fake Store API Edge Case on Missing Product IDs:**
   - *Issue:* Naive `fetch().json()` fails or misbehaves because Fake Store returns HTTP `200 OK` with an empty body or `null` for non-existent product IDs rather than HTTP `404`.
   - *Fix:* Updated `FakeStoreCatalogAdapter.fetchJson` to read raw response text first and map empty/`null` responses to `null`, allowing `GetProductDetailsUseCase` to raise a clean `ProductNotFoundError` (`404`).
3. **Android Emulator Cleartext & Navigation Route Encoding:**
   - *Issue:* Android 9+ blocks cleartext `http://10.0.2.2:3000` by default, and category/product strings like `"men's clothing"` or titles containing `/` break path-based Compose Navigation routes.
   - *Fix:* Added a scoped `network_security_config.xml` permitting HTTP only for `10.0.2.2`, `localhost`, and `127.0.0.1`, URL-encoded route arguments with `Uri.encode`, and passed `productTitle` to `EnquiryScreen` via query parameter (`enquiry/{productId}?title={title}`).
4. **Sub-module `build/` Artifacts Staged After Modularization:**
   - *Issue:* Initial `.gitignore` only excluded `android/app/build/`, so refactoring into 6 modules (`:core`, `:data`, `:designsystem`, `:domain`, `:network`, `:app`) caused sub-module `build/` outputs to be tracked by Git.
   - *Fix:* Caught during commit review, updated `.gitignore` with `android/*/build/`, and removed the cached build directories from the Git index.
