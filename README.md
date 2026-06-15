# Benefits Finder

Native Android app + FastAPI backend for discovering VA, HUD, and federal benefits by ZIP code and eligibility filters.

## Structure

- `android/` — Kotlin + Jetpack Compose app
- `backend/` — FastAPI API server
- `data/` — Curated benefits catalog
- `docs/` — Privacy policy and Play Store assets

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

Open `android/` in Android Studio. Set `BASE_URL` in `gradle.properties` (default `http://10.0.2.2:8000/` for emulator).

Build release AAB:

```bash
cd android
./gradlew bundleRelease
```

## API keys

Register at [HUD USER](https://www.huduser.gov/portal/dataset/fmr-api.html) and [developer.va.gov](https://developer.va.gov/). The app works in catalog-only mode without keys; live facility and income data require them.

## Disclaimer

This app provides information only, not legal or benefits advice. Verify eligibility on official government sites.
