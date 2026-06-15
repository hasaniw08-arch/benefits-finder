# Architecture

Benefits Finder is an open-source Android client plus FastAPI backend for discovering federal, state, and local benefit programs by ZIP code and eligibility filters.

## Components

| Layer | Location | Role |
|-------|----------|------|
| Android app | `android/` | Compose UI, local DataStore, Retrofit API client |
| API server | `backend/` | Benefits catalog, ZIP resolution, VA/HUD integrations, user preference sync |
| Catalog data | `data/benefits-catalog.json` | Curated program metadata (verify upstream licensing before redistribution) |

## Network environments

Build flavors inject `BuildConfig.BASE_URL`:

| Flavor | Default URL | Cleartext HTTP |
|--------|-------------|----------------|
| `dev` | `http://10.0.2.2:8000/` (override with `DEV_BASE_URL`) | Allowed |
| `staging` | `https://benefits-finder-staging.onrender.com/` | Blocked |
| `production` | `https://benefits-finder.onrender.com/` | Blocked |

Mobile data requires a publicly reachable **HTTPS** API (see `docs/DEPLOYMENT.md`).

## Responsive UI

The main screen uses Material 3 `WindowSizeClass`:

- **Compact** (< 600dp): single-column `LazyColumn` (phone portrait)
- **Medium / Expanded** (≥ 600dp): two-pane layout — search, category tabs, and eligibility filters on the left; facilities and program results on the right (tablet and landscape)

## Multi-user data flow (MVP)

Authentication is **anonymous UUID** for now. Optional email magic-link accounts are planned.

```
┌─────────────┐     X-User-Id header      ┌──────────────────┐
│ Android app │ ────────────────────────► │ FastAPI backend  │
│ DataStore   │ ◄── GET/PUT preferences ─ │ SQLite users.db│
└─────────────┘                           └──────────────────┘
```

1. On first launch the app generates a UUID and stores it in DataStore (`UserIdentity`).
2. OkHttp adds `X-User-Id` to every API request.
3. On startup, the app attempts `GET /v1/users/me/preferences` and merges into local DataStore.
4. On ZIP/filter changes, the app saves locally then `PUT`s preferences to the server (best-effort; offline-safe).

### Synced fields

- ZIP code
- Active category tab
- Eligibility filter toggles (veteran, disabled, low income, unemployed)
- Favorite program IDs (schema ready; UI toggle planned)

### Future auth roadmap

- Email magic-link or OAuth → bind anonymous UUID to verified account
- JWT sessions replacing raw `X-User-Id` header
- Postgres on managed hosting for production scale

## Licensing

- **Application code**: MIT (see `LICENSE`)
- **Source Sans 3 font**: SIL Open Font License 1.1 (bundled in app assets)
- **Benefits catalog**: curated from public program pages; maintain attribution and verify terms before commercial use
