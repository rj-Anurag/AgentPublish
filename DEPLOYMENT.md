# Zero-Cost Deployment Guide

This guide deploys the application with free-tier services only:

- Frontend: Vercel Free or Cloudflare Pages Free
- Backend: Render Free or Koyeb Free
- Database: Neon PostgreSQL Free or Supabase PostgreSQL Free
- CI/CD: GitHub Actions Free
- Monitoring: provider logs plus free uptime checks

## 1. Deployment Architecture

Recommended zero-cost architecture:

```text
User
  |
  v
Vercel Free or Cloudflare Pages Free
  |
  | HTTPS API calls with VITE_API_BASE_URL
  v
Render Free or Koyeb Free
  |
  | JDBC over SSL
  v
Neon PostgreSQL Free or Supabase PostgreSQL Free
```

Primary recommendation:

- Frontend: Vercel Free
- Backend: Render Free
- Database: Neon PostgreSQL Free
- CI/CD: GitHub Actions Free

Good alternate stack:

- Frontend: Cloudflare Pages Free
- Backend: Koyeb Free
- Database: Supabase PostgreSQL Free
- CI/CD: GitHub Actions Free

## 2. Free-Tier Comparison

| Layer | Option | Free fit | Pros | Limitations |
| --- | --- | --- | --- | --- |
| Frontend | Vercel Free | Excellent | Very easy Vite deploys, GitHub integration, preview deploys | Commercial/team usage rules can matter; serverless quotas are irrelevant for this static frontend |
| Frontend | Cloudflare Pages Free | Excellent | Strong global CDN, generous static hosting, free custom domains | Build/deploy setup has a few more steps than Vercel |
| Frontend | Netlify Free | Good | Simple static deploys, forms/functions available | Build minute and bandwidth quotas apply |
| Backend | Render Free | Good | Simple Docker web service, free deploy hooks, GitHub integration | Free services can sleep after inactivity and cold-start slowly |
| Backend | Koyeb Free | Good | Docker deploys, global edge network, GitHub integration | Free instance availability/quotas can change by region |
| Backend | Railway | Conditional | Smooth developer experience | Free tier availability has changed over time; use only if your account has free credits/tier |
| Backend | Fly.io | Conditional | Strong Docker/runtime platform | Free allowances vary by account and region; may require a card |
| Backend | Northflank | Conditional | Good container platform | Free developer tier availability should be confirmed in your account |
| Database | Neon PostgreSQL Free | Excellent | Serverless Postgres, pooled connection URLs, easy SSL | Compute can suspend; storage/compute quotas apply |
| Database | Supabase PostgreSQL Free | Excellent | Postgres plus dashboard/auth/storage options | Projects can pause after inactivity; quotas apply |
| Database | Turso SQLite Free | Good | Fast edge SQLite | App currently uses PostgreSQL/JPA; migrating from Postgres is extra work |
| CI/CD | GitHub Actions Free | Excellent | Native repo automation, enough for this app | Public repos are most generous; private repos have monthly minute quotas |
| Monitoring | UptimeRobot/Better Stack free checks | Good | External uptime checks at $0 | Free intervals are slower; advanced alerting is limited |

## 3. Dockerfiles

Backend Dockerfile:

- File: `Dockerfile`
- Builds the Spring Boot jar with Maven and runs it on Eclipse Temurin JRE.
- Uses the platform-provided `PORT` env var through Spring config.

Frontend Dockerfile:

- File: `agent-content-ui/Dockerfile`
- Builds the Vite app and serves static files with nginx.
- Mainly useful for Koyeb, Render static alternatives, or local container testing. Prefer Vercel or Cloudflare Pages for $0 static hosting.

## 4. CI/CD Workflows

Files added:

- `.github/workflows/ci.yml`
- `.github/workflows/deploy-render.yml`
- `.github/workflows/deploy-vercel.yml`
- `.github/workflows/deploy-cloudflare-pages.yml`

Recommended CI/CD path:

- CI runs backend tests and frontend lint/build on pull requests and pushes to `main`.
- Render deploys are triggered with a free deploy hook.
- Vercel deploys use the Vercel CLI from GitHub Actions.
- Cloudflare Pages deploy is available as a manual workflow if you choose Cloudflare instead of Vercel.

## 5. Environment Variables

Backend required variables:

| Variable | Example | Notes |
| --- | --- | --- |
| `DATABASE_JDBC_URL` | `jdbc:postgresql://HOST/DB?sslmode=require` | Use Neon or Supabase pooled Postgres URL converted to JDBC format |
| `DATABASE_USERNAME` | `neondb_owner` | Database user |
| `DATABASE_PASSWORD` | `...` | Database password |
| `JWT_SECRET` | generated 48+ char string | Required for production auth tokens |
| `VAULT_MASTER_KEY` | output of `openssl rand -hex 32` | Required for encrypted platform credentials |
| `FRONTEND_URL` | `https://your-app.vercel.app` | Used for OAuth redirects and logout |
| `CORS_ALLOWED_ORIGINS` | `https://your-app.vercel.app` | Comma-separated allowed frontend origins |
| `COOKIE_SECURE` | `true` | Use true in production |
| `SMTP_HOST` | `smtp.gmail.com` | Optional, required for email OTP delivery |
| `SMTP_PORT` | `587` | Optional |
| `SMTP_USERNAME` | email/account | Optional |
| `SMTP_PASSWORD` | app password | Optional |
| `GOOGLE_CLIENT_ID` | OAuth client id | Optional |
| `GOOGLE_CLIENT_SECRET` | OAuth secret | Optional |
| `GITHUB_CLIENT_ID` | OAuth client id | Optional |
| `GITHUB_CLIENT_SECRET` | OAuth secret | Optional |

Frontend required variable:

| Variable | Example | Notes |
| --- | --- | --- |
| `VITE_API_BASE_URL` | `https://agent-content-api.onrender.com` | Backend origin only, no trailing `/api` |

GitHub Actions secrets:

| Secret | Used by |
| --- | --- |
| `RENDER_DEPLOY_HOOK_URL` | `.github/workflows/deploy-render.yml` |
| `VERCEL_TOKEN` | `.github/workflows/deploy-vercel.yml` |
| `VERCEL_ORG_ID` | `.github/workflows/deploy-vercel.yml` |
| `VERCEL_PROJECT_ID` | `.github/workflows/deploy-vercel.yml` |
| `VITE_API_BASE_URL` | `.github/workflows/deploy-cloudflare-pages.yml` |
| `CLOUDFLARE_API_TOKEN` | `.github/workflows/deploy-cloudflare-pages.yml` |
| `CLOUDFLARE_ACCOUNT_ID` | `.github/workflows/deploy-cloudflare-pages.yml` |
| `CLOUDFLARE_PAGES_PROJECT` | `.github/workflows/deploy-cloudflare-pages.yml` |

Generate production secrets:

```bash
openssl rand -base64 48
openssl rand -hex 32
```

## 6. Deployment Configuration

Backend:

- `render.yaml` defines a free Render Docker web service with `/api/health` as the health check.
- `koyeb.yaml` provides a starter Koyeb Docker service spec.
- `src/main/resources/application.properties` now reads deployment settings from environment variables.

Frontend:

- `agent-content-ui/vercel.json` configures Vercel for a Vite SPA.
- `agent-content-ui/public/_redirects` configures Cloudflare Pages/Netlify SPA fallback.
- `agent-content-ui/src/lib/api.ts` reads `VITE_API_BASE_URL` for cross-origin production API calls.

## 7. Step-By-Step Deployment

### A. Create the Free Database on Neon

1. Create a free Neon project.
2. Copy the pooled connection string.
3. Convert it to JDBC:

```text
postgresql://USER:PASSWORD@HOST/DB?sslmode=require
```

becomes:

```text
jdbc:postgresql://HOST/DB?sslmode=require
```

4. Keep `USER` and `PASSWORD` as separate backend env vars.

### B. Deploy Backend to Render Free

1. Push this repo to GitHub.
2. In Render, create a new Blueprint or Web Service from the repo.
3. Select the root Dockerfile.
4. Use the free instance type.
5. Add backend environment variables from section 5.
6. Deploy.
7. Confirm health:

```bash
curl https://YOUR_RENDER_SERVICE.onrender.com/api/health
```

### C. Deploy Frontend to Vercel Free

1. Import the GitHub repo into Vercel.
2. Set root directory to:

```text
agent-content-ui
```

3. Set build settings:

```text
Install Command: npm ci
Build Command: npm run build
Output Directory: dist
```

4. Add env var:

```text
VITE_API_BASE_URL=https://YOUR_RENDER_SERVICE.onrender.com
```

5. Deploy.
6. Update backend env vars:

```text
FRONTEND_URL=https://YOUR_VERCEL_APP.vercel.app
CORS_ALLOWED_ORIGINS=https://YOUR_VERCEL_APP.vercel.app
COOKIE_SECURE=true
```

7. Redeploy backend after changing env vars.

### D. Optional: Deploy Frontend to Cloudflare Pages

1. Create a Cloudflare Pages project from GitHub.
2. Set root directory:

```text
agent-content-ui
```

3. Set build settings:

```text
Build command: npm run build
Build output directory: dist
```

4. Add env var:

```text
VITE_API_BASE_URL=https://YOUR_RENDER_SERVICE.onrender.com
```

5. Deploy.
6. Update backend:

```text
FRONTEND_URL=https://YOUR_PROJECT.pages.dev
CORS_ALLOWED_ORIGINS=https://YOUR_PROJECT.pages.dev
COOKIE_SECURE=true
```

## 8. Scaling Limitations of Free Plans

- Render Free can sleep after inactivity, causing cold starts.
- Koyeb Free capacity and free instance availability may vary.
- Neon/Supabase free databases have storage, compute, connection, and inactivity limits.
- Vercel/Cloudflare Pages free tiers are strong for static frontend hosting, but custom team/commercial terms and usage quotas still apply.
- GitHub Actions private repositories have monthly minute quotas.
- Local file uploads in `uploads/` are ephemeral on many free container hosts. For real production, replace local uploads with a free object store or store remote platform URLs only.
- `spring.jpa.hibernate.ddl-auto=update` is convenient for demos but should be replaced with migrations before serious production usage.

## 9. Production-Readiness Recommendations

Highest priority while staying near $0:

- Use Neon or Supabase Postgres, not the local H2 default.
- Set `JWT_SECRET` and `VAULT_MASTER_KEY` before deploying.
- Use a real SMTP provider or disable OTP flows that require email.
- Configure OAuth callback URLs in Google/GitHub to point at the backend host.
- Replace local image uploads with durable object storage before depending on uploads.
- Add database migrations with Flyway or Liquibase.
- Add rate limiting for auth and OTP endpoints.
- Add structured logs and free external uptime monitoring.
- Use custom domains only if your DNS/domain costs are already covered.

Free monitoring options:

- Render/Koyeb logs for runtime debugging.
- GitHub Actions logs for CI/CD.
- UptimeRobot free monitor against `/api/health`.
- Better Stack free uptime monitor as an alternative.
- Sentry free tier can be added later for frontend/backend error tracking.

## 10. Exact Commands

Local backend:

```bash
./mvnw spring-boot:run
```

Local frontend:

```bash
cd agent-content-ui
npm ci
npm run dev
```

Run tests/builds:

```bash
./mvnw test
cd agent-content-ui
npm ci
npm run lint
npm run build
```

Build backend Docker image:

```bash
docker build -t agent-content-api:local .
```

Run backend Docker image locally:

```bash
docker run --rm -p 8080:8080 \
  -e DATABASE_JDBC_URL='jdbc:h2:file:./data/agent-content-db' \
  -e JWT_SECRET='change-me-local-dev-secret-key-at-least-32-chars' \
  -e VAULT_MASTER_KEY='0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef' \
  agent-content-api:local
```

Build frontend Docker image:

```bash
cd agent-content-ui
docker build -t agent-content-ui:local .
```

Run frontend Docker image locally:

```bash
docker run --rm -p 8081:80 agent-content-ui:local
```

Vercel CLI deployment:

```bash
cd agent-content-ui
npm ci
npx vercel link
npx vercel env add VITE_API_BASE_URL production
npx vercel deploy --prod
```

Cloudflare Pages deployment with Wrangler:

```bash
cd agent-content-ui
npm ci
VITE_API_BASE_URL='https://YOUR_BACKEND_HOST' npm run build
npx wrangler pages deploy dist --project-name agent-content-ui
```

Render deploy hook:

```bash
curl -fsS -X POST "$RENDER_DEPLOY_HOOK_URL"
```

Smoke checks after deployment:

```bash
curl https://YOUR_BACKEND_HOST/api/health
curl -I https://YOUR_FRONTEND_HOST
```
