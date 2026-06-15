# Deploying the API for mobile data

The Android app on **mobile data** cannot reach a home PC or LAN IP. Deploy the FastAPI backend to a public HTTPS host, then point the `staging` or `production` flavor at that URL.

## Recommended free-tier hosts

| Platform | Free tier notes | Docs |
|----------|-----------------|------|
| [Render](https://render.com) | Web service sleeps after inactivity; persistent disk for SQLite | [Render Python](https://render.com/docs/deploy-fastapi) |
| [Railway](https://railway.app) | Monthly usage credits | [Railway FastAPI](https://docs.railway.app/) |
| [Fly.io](https://fly.io) | Small VM allowance | [Fly Python](https://fly.io/docs/languages-and-frameworks/python/) |

Render is the simplest path for this repo.

## Render quick deploy

1. Push this repository to GitHub.
2. In Render: **New → Web Service**, connect the repo.
3. Settings:
   - **Root directory**: `backend`
   - **Build command**: `pip install -r requirements.txt`
   - **Start command**: `uvicorn app.main:app --host 0.0.0.0 --port $PORT`
   - **Health check path**: `/health`
4. Environment variables (Render dashboard):
   - `VA_API_KEY` — optional, from [developer.va.gov](https://developer.va.gov/)
   - `VA_SANDBOX` — `true` for sandbox
   - `CORS_ORIGINS` — `*` for testing; restrict to your domain in production
   - `DATABASE_PATH` — `/var/data/users.db` if you attach a persistent disk
5. Deploy and copy the service URL, e.g. `https://benefits-finder.onrender.com`.

## Android build after deploy

Set in `android/gradle.properties`:

```properties
PRODUCTION_BASE_URL=https://your-service.onrender.com/
```

Build:

```bash
cd android
./gradlew :app:assembleProductionRelease
# or sideload variant:
./gradlew :app:assembleProductionSideload
```

Install the APK/AAB. The production flavor uses HTTPS-only network security (no cleartext).

## Staging vs production

- Use two Render services (or Railway environments) with different URLs.
- Map them to Gradle flavors:
  - `STAGING_BASE_URL` → `assembleStagingRelease`
  - `PRODUCTION_BASE_URL` → `assembleProductionRelease`

## Local dev (unchanged)

- **Emulator**: `devDebug` → `http://10.0.2.2:8000/`
- **Phone on same WiFi**: set `DEV_BASE_URL=http://<LAN_IP>:8000/` and build `devRelease` or `devSideload`

## Verify deployment

```bash
curl https://your-service.onrender.com/health
# {"status":"ok"}
```

From the phone browser (mobile data): open the same `/health` URL before installing the app.

## Security checklist

- Do not commit `.env` or API keys.
- Set `CORS_ORIGINS` to specific origins when you have a web client.
- Prefer Postgres over SQLite for multi-instance production (roadmap item).
- Add rate limiting before public launch (roadmap item).
