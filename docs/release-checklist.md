# Release Checklist

## Backend deployment

1. Deploy `backend/` to a cloud host with Python 3.11+
2. Set environment variables: `HUD_TOKEN`, `VA_API_KEY`, `VA_SANDBOX=false` (production)
3. Verify health: `GET /health`
4. Verify benefits: `GET /v1/benefits?zip=20001&category=medical&veteran=true`

## Android signing

1. Create release keystore (see play-store-listing.md)
2. Configure signing in `android/app/build.gradle.kts` or via Android Studio
3. Build release AAB: `./gradlew bundleRelease`

## Play Console

1. Create app with package `com.benefitsfinder.app`
2. Upload AAB to Internal testing
3. Add testers by email
4. Submit for review after internal validation

## Post-release

- Monitor backend API rate limits (HUD, VA)
- Expand `data/benefits-catalog.json` with additional states
- Rotate API keys if exposed
