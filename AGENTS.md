# AGENTS.md — AI Engineering Rules & Architecture Guardrails

This file defines the architectural, quality, and security rules for all AI tools working in this repository.

## 1. Non-Negotiable System Boundaries
- **No direct Fake Store API calls from Android:** The mobile client must communicate exclusively with our Node.js backend (`API_BASE_URL`). Never import or call `fakestoreapi.com` from `android/`.
- **No committed secrets:** All runtime configuration lives in `.env` (gitignored) and is documented with safe defaults in `.env.example`.
- **Zero paid third-party dependencies locally:** Local email delivery uses `Mailpit` via SMTP in `docker-compose.yml` so reviewers need zero external accounts or API keys.

## 2. Backend Architecture (`backend/` — Node.js + TypeScript)
**Pattern:** Clean Architecture + Ports & Adapters (Hexagonal) + SOLID.
- `src/domain/`: Pure TypeScript models (`Product`, `CategoryCatalog`, `Enquiry`), outbound port interfaces (`ProductCatalogPort`, `EmailSenderPort`), and domain error classes. **Zero imports** from Express, Axios/fetch, Nodemailer, or Zod.
- `src/application/`: Single-purpose UseCases (`GetHomeCatalogUseCase`, `GetCategoryCatalogUseCase`, `SearchProductsUseCase`, `GetProductDetailsUseCase`, `SubmitEnquiryUseCase`). Depends only on `domain/`.
- `src/infrastructure/`: Concrete adapters (`FakeStoreCatalogAdapter`, `CachedCatalogAdapter` decorator, `SmtpEmailAdapter`) and env config. Never leak Fake Store raw DTOs outside `infrastructure/catalog/`.
- `src/presentation/`: Thin Express HTTP routes, Zod validation schemas, and centralized error middleware. Routes only validate input, invoke a UseCase, and serialize output.
- `src/container.ts`: Composition Root wiring adapters -> use cases -> routes (Dependency Inversion).

## 3. Android Architecture (`android/` — Kotlin + Jetpack Compose)
**Pattern:** Lean MVI + Clean Architecture + SOLID across 6 focused Gradle modules:
- `:domain`: Pure Kotlin (`jvm`) module — models, segregated repository interfaces (`CatalogRepository`, `EnquiryRepository`), `CatalogException`, and single-action UseCases. **Zero Android/Retrofit/Compose imports.**
- `:core`: Shared Android MVI base (`MviViewModel<State, Intent, Effect>`).
- `:network`: Retrofit `CatalogApiService`, `@Serializable` DTOs, `ApiExceptionMapper`, and `NetworkConfig` (injected from `:app`).
- `:data`: Explicit DTO-to-Domain mappers and Repository implementations bound via Hilt `@Binds`.
- `:designsystem`: Clarity Design System tokens (`ClarityColors`, `ClaritySpacing`, `ClarityRadius`), `ClarityTheme`, and stateless shopping UI components (`ClarityProductGridCard`, `ClarityFeaturedProductRowCard`, `ClaritySpecTable`, `ClaritySearchBar`).
- `:app`: Hilt setup, `CatalogueNavGraph`, and 5 MVI feature packages (`home`, `category`, `search`, `detail`, `enquiry`). Composables render `State`, dispatch `Intent`, and observe one-off `Effect`s with zero business logic.

## 4. SOLID Rules Checklist
- **Single Responsibility:** One UseCase per action; separate DTO mapping from network calls; separate validation from business logic.
- **Open/Closed:** Add new product sources or email providers (e.g., AWS SES) via new adapter classes implementing domain ports, wired in `container.ts`.
- **Liskov Substitution:** Test fakes (`InMemoryCatalogAdapter`, `FakeCatalogRepository`) must obey the exact same error and return contracts as production adapters.
- **Interface Segregation:** Keep repository and port interfaces focused by capability (read/search catalog vs. submit enquiry).
- **Dependency Inversion:** High-level UseCases and ViewModels depend strictly on abstractions (`domain/` interfaces).

## 5. Testing & Code Quality Requirements
- Every UseCase on the backend must have unit tests (Vitest) plus HTTP integration tests (Supertest) covering happy paths, validation errors (`400`), missing resources (`404`), and upstream failures.
- Every Android MVI ViewModel and DTO mapper must have JVM unit tests (JUnit + Coroutines Test) using fake repositories.
- Keep functions small, avoid duplicated logic, handle upstream/network errors gracefully, and never swallow exceptions silently.
