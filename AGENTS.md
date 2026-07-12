# AgentPublish — Copilot Agent Instructions

Multi-platform content publishing SaaS. Spring Boot 4 backend + React 19 frontend in `agent-content-ui/`.

---

## Build & Run

### Backend
```bash
./mvnw spring-boot:run          # dev server on :8080
./mvnw package -DskipTests      # produce JAR
./mvnw test                     # run tests
```

### Frontend
```bash
cd agent-content-ui
npm install
npm run dev                     # Vite dev server on :5173 (proxies /api → :8080)
npm run build                   # tsc + vite build
npm run lint                    # ESLint
```

> Vite proxies `/api` and `/uploads` to `http://127.0.0.1:8080`. No CORS config needed in dev.

---

## Project Structure

```
/                                # Spring Boot root (pom.xml, mvnw)
├── src/main/java/com/project/agent_content/
│   ├── adapter/                 # PlatformAdapter implementations (one per platform)
│   ├── config/                  # Security, async, REST client, JWT filter, OAuth2 handler
│   ├── controller/              # REST controllers (@RestController)
│   ├── exception/               # GlobalExceptionHandler, PlatformException
│   ├── model/
│   │   ├── dto/                 # Request/response DTOs
│   │   ├── entity/              # JPA entities (Content, User, PlatformCredential, PublishRecord, ...)
│   │   └── enums/               # PlatformType, ContentStatus, PublishStatus
│   ├── repository/              # Spring Data JPA repositories
│   ├── service/                 # Business logic services
│   └── util/
├── src/main/resources/
│   └── application.properties  # All config with env-var overrides
├── uploads/                     # Uploaded media (served as static files)
└── agent-content-ui/            # React frontend (separate npm workspace)
    └── src/
        ├── components/          # layout/, home/, ui/ reusable components
        ├── lib/api.ts           # All fetch calls to the backend
        ├── pages/               # Route-level components
        └── store/useAppStore.ts # Zustand global state
```

---

## Key Patterns

### Adding a new platform adapter (backend)
1. Add the value to `PlatformType` enum.
2. Create a `@Component` class in `adapter/` implementing `PlatformAdapter`.
3. Implement `getPlatformType()`, `getCapabilities()`, `validateCredentials()`, and `publish()`.
4. `PlatformRegistryService` auto-discovers all `PlatformAdapter` beans — no manual registration needed.

### Authentication & Security
- **Stateless JWT** — tokens stored client-side in `localStorage` as `openflux_token`, sent as `Bearer <token>`.
- `JwtAuthenticationFilter` validates every request before the security chain.
- **OAuth2** (Google, GitHub) handled by `CustomOAuth2UserService` + `OAuth2AuthenticationSuccessHandler` (issues a JWT on success).
- **Credential vault** — `CredentialVaultService` encrypts platform credentials with AES-256-GCM using `app.vault.master-key`.
- Public endpoints: `/api/auth/**`, `/login/**`, `/oauth2/**`, `/swagger-ui/**`, `/v3/api-docs/**`, static assets.

### Publish flow
`PublishController` → `PublishOrchestrator` → per-platform `@Async` task → `PlatformAdapter.publish()` → retry up to `app.publish.max-retries` with `app.publish.retry-delay-ms` backoff → `PublishRecord` ledger updated → `NotificationService`.

### Frontend API calls
All HTTP calls go through `src/lib/api.ts`. The `getHeaders()` helper attaches the JWT automatically. `useAppStore` (Zustand) holds auth state and `connectedPlatforms`. Dashboard data auto-refreshes every 30 s.

---

## Required Environment Variables

| Variable | Purpose |
|---|---|
| `DATABASE_JDBC_URL` | PostgreSQL connection string (Neon) |
| `DATABASE_USERNAME` / `DATABASE_PASSWORD` | DB credentials |
| `GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET` | Google OAuth2 |
| `GITHUB_CLIENT_ID` / `GITHUB_CLIENT_SECRET` | GitHub OAuth2 |
| `SMTP_USERNAME` / `SMTP_PASSWORD` | Gmail SMTP for OTP email |
| `app.vault.master-key` | 64-char hex → 32-byte AES-256 key (change in production) |

Defaults are provided in `application.properties` for local dev, but **never commit real secrets**.

---

## Tech Stack Quick Reference

| Layer | Technology |
|---|---|
| Java | 25, Spring Boot 4.0.6 |
| ORM | Spring Data JPA / Hibernate (ddl-auto=update) |
| Auth | JJWT 0.12.5 (JWT) + Spring OAuth2 Client |
| Database | PostgreSQL (Neon) |
| API docs | SpringDoc OpenAPI 3 → `/swagger-ui/index.html` |
| Frontend | React 19, TypeScript ~6, Vite 8 |
| Styling | Tailwind CSS v3, framer-motion |
| State | Zustand v5 |
| Charts | Recharts |
| Icons | lucide-react |

---

## Conventions

- **Lombok** is used extensively (`@Slf4j`, `@RequiredArgsConstructor`, `@Data`, etc.) — do not write boilerplate constructors/getters manually.
- Controllers are thin — delegate to services immediately.
- Entity IDs are `String` (UUID), not `Long`.
- All async publishing runs on the `publishExecutor` thread pool configured in `AsyncConfig`.
- Frontend components use named exports (`export const MyComponent = ...`), not default exports (except `App.tsx`).
- `clsx` + `tailwind-merge` (via `lib/utils.ts`) for conditional class merging on the frontend.
