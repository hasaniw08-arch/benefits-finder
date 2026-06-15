# Google Play Store Listing

## App name

**Benefits Finder**

## Short description (80 chars max)

Find VA, HUD, and federal benefits by ZIP code and eligibility filters.

## Full description

Benefits Finder helps veterans, people with disabilities, low-income households, and unemployed workers discover government programs in their area.

**Features:**
- Enter your ZIP code to see state and county
- Filter by eligibility: Veteran, Disabled, Low Income, Unemployed
- Browse four categories: Benefits, Pay, Compensation, Medical
- View matched programs from VA.gov, HUD, and federal sources
- Tap official service links at the bottom to apply or learn more

**Includes programs such as:**
- VA disability compensation, health care, pension, and education benefits
- HUD housing vouchers, public housing, and income limits
- SNAP, Medicaid, SSI, SSDI, unemployment insurance, and more

**Disclaimer:** This app provides information only, not legal or benefits advice. Always verify eligibility on official .gov websites.

## Category

Tools or Productivity

## Content rating

Everyone / General audience (informational app, no user-generated content)

## Data safety (Play Console)

| Data type | Collected | Shared | Purpose |
|-----------|-----------|--------|---------|
| Approximate location (ZIP) | Yes | No | App functionality |
| App interactions (toggles) | Yes | No | App functionality |

Data is not sold. Data is not used for advertising.

## Screenshots checklist

Capture these screens for the store listing:

1. Main screen with ZIP input and category tabs
2. Eligibility toggles enabled (veteran + low income)
3. Results list with benefit cards
4. Available services footer with .gov links
5. HUD income context card (requires API key in backend)

## Release build

```bash
cd android
# Generate signing key (once):
keytool -genkey -v -keystore benefits-finder-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias benefits-finder

# Add to android/keystore.properties (do not commit):
# storeFile=../benefits-finder-release.jks
# storePassword=...
# keyAlias=benefits-finder
# keyPassword=...

./gradlew bundleRelease
```

Output: `android/app/build/outputs/bundle/release/app-release.aab`

Upload to Play Console → Internal testing → Closed testing → Production.

## Pre-launch checklist

- [ ] Host privacy policy at a public URL (GitHub Pages, your website)
- [ ] Replace `support@example.com` in privacy policy
- [ ] Deploy backend to a production host (Railway, Fly.io, Render, etc.)
- [ ] Update `BASE_URL` in `android/gradle.properties` for production
- [ ] Complete Play Console data safety form
- [ ] Add content rating questionnaire
- [ ] Upload AAB to internal testing track
- [ ] Test on physical device with production backend URL
