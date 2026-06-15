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

Open `android/` in Android Studio.

- **Emulator (debug builds):** uses `http://10.0.2.2:8000/` automatically.
- **Physical phone (release/sideload APK):** set `BASE_URL` in `android/gradle.properties` to your PC's LAN IP, e.g. `http://192.168.0.15:8000/`. The phone must be on the same WiFi as the PC. Mobile data cannot reach a home PC backend.
- **Production:** set `BASE_URL` to your deployed HTTPS API URL before building release.

Build release APK for sideload testing:

```bash
cd android
./gradlew assembleSideload
```

Use `assembleSideload` (release signing, no R8 minify) for phone testing on low-RAM machines. Use `assembleRelease` for Play Store builds.

If you already have a release APK with the old emulator URL, patch it after updating `gradle.properties`:

```bash
python android/scripts/patch_apk_base_url.py old.apk BenefitsFinder.apk
```

Build release AAB for Play Store:

```bash
cd android
./gradlew bundleRelease
```

#### Test on a physical phone (same WiFi)

1. Start the backend: `backend\run.bat` (listens on `0.0.0.0:8000`).
2. Find your PC's LAN IP: `ipconfig` → IPv4 Address (e.g. `192.168.0.15`).
3. Set `BASE_URL=http://<LAN_IP>:8000/` in `android/gradle.properties`.
4. Allow port 8000 through Windows Firewall if prompted.
5. Rebuild: `cd android && gradlew assembleRelease`.
6. Install the APK on your phone (same WiFi network).
7. Verify backend from the phone browser: `http://<LAN_IP>:8000/health` should return `{"status":"ok"}`.

## API keys

Register at [HUD USER](https://www.huduser.gov/portal/dataset/fmr-api.html) and [developer.va.gov](https://developer.va.gov/). The app works in catalog-only mode without keys; live facility and income data require them.

## Disclaimer

This app provides information only, not legal or benefits advice. Verify eligibility on official government sites.
