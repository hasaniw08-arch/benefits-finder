# Benefits Finder

Native Android app + FastAPI backend for discovering VA, HUD, and federal benefits by ZIP code and eligibility filters.

Open source under the [MIT License](LICENSE). See [ARCHITECTURE.md](ARCHITECTURE.md) for system design and [CONTRIBUTING.md](CONTRIBUTING.md) to contribute.

## Structure

- `android/` — Kotlin + Jetpack Compose app
- `backend/` — FastAPI API server
- `data/` — Curated benefits catalog
- `docs/` — Deployment, privacy policy, and Play Store assets

## Quick start

### Backend

```bash
cd backend
python -m venv .venv
.venv\Scripts\activate   # Windows
pip install -r requirements.txt
cp .env.example .env     # add HUD_TOKEN and VA_API_KEY when available
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

### Android

Open `android/` in Android Studio.

#### Build flavors

| Flavor | Use case | Default API URL |
|--------|----------|-----------------|
| `dev` | Emulator / same-WiFi phone | `http://10.0.2.2:8000/` |
| `staging` | Pre-production HTTPS testing | `STAGING_BASE_URL` in `gradle.properties` |
| `production` | Mobile data / Play Store | `PRODUCTION_BASE_URL` in `gradle.properties` |

Override URLs in `android/gradle.properties`:

```properties
DEV_BASE_URL=http://192.168.0.15:8000/
STAGING_BASE_URL=https://your-staging-api.onrender.com/
PRODUCTION_BASE_URL=https://your-api.onrender.com/
```

Common builds:

```bash
cd android
./gradlew :app:assembleDevDebug              # emulator + local backend
./gradlew :app:assembleDevSideload             # physical phone on same WiFi
./gradlew :app:assembleProductionSideload      # HTTPS API, sideload testing
./gradlew :app:bundleProductionRelease         # Play Store AAB
```

**Mobile data** requires a deployed HTTPS API — see [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md).

Network security: cleartext HTTP is allowed only for the `dev` flavor. Staging and production require HTTPS.

#### Test on a physical phone (same WiFi)

1. Start the backend: `backend\run.bat` (listens on `0.0.0.0:8000`).
2. Find your PC's LAN IP: `ipconfig` → IPv4 Address (e.g. `192.168.0.15`).
3. Set `DEV_BASE_URL=http://<LAN_IP>:8000/` in `android/gradle.properties`.
4. Build: `./gradlew :app:assembleDevSideload` and install the APK.
5. Verify from the phone browser: `http://<LAN_IP>:8000/health` → `{"status":"ok"}`.

## Multi-user sync (MVP)

Each install gets an anonymous UUID (`X-User-Id` header). Saved ZIP, filters, and favorites sync to the backend when online so preferences can follow the same user across devices.

**Roadmap:** email magic-link accounts, JWT auth, favorites UI, Postgres for production.

Details: [ARCHITECTURE.md](ARCHITECTURE.md).

## Responsive UI

- **Phone:** single-column layout
- **Tablet / landscape (≥ 600dp):** two-pane layout — filters left, results right
- Compose previews at 320dp and 840dp widths

## API keys

Register at [HUD USER](https://www.huduser.gov/portal/dataset/fmr-api.html) and [developer.va.gov](https://developer.va.gov/). The app works in catalog-only mode without keys; live facility and income data require them.

## Licensing

- **App code**: MIT ([LICENSE](LICENSE))
- **Source Sans 3 font**: SIL OFL 1.1 (in-app license link)
- **Benefits catalog**: public program information; verify upstream terms before commercial redistribution

## Disclaimer

This app provides information only, not legal or benefits advice. Verify eligibility on official government sites.
