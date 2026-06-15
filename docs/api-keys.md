# API Keys Setup

The backend supports **catalog-only mode** without API keys. Live HUD income/FMR data and VA facility lookups require registration.

## HUD USER Token

1. Create an account at [HUD USER](https://www.huduser.gov/portal/register.html)
2. Go to [API registration](https://www.huduser.gov/hudapi/public/login)
3. Request access to:
   - Fair Market Rents (FMR)
   - Income Limits (IL)
   - USPS Crosswalk Files
4. Copy your token into `backend/.env`:

```
HUD_TOKEN=your_token_here
```

## VA API Key

1. Register at [developer.va.gov](https://developer.va.gov/)
2. Request sandbox access for:
   - **VA Facilities API** (open data)
   - **Benefits Reference Data API** (open data)
3. Copy your key into `backend/.env`:

```
VA_API_KEY=your_key_here
VA_SANDBOX=true
```

4. For production, set `VA_SANDBOX=false` after [go-live review](https://developer.va.gov/go-live).

## Verify

```bash
cd backend
.venv\Scripts\uvicorn app.main:app --reload
curl "http://localhost:8000/v1/benefits?zip=20001&category=benefits&veteran=true"
```

With keys configured, responses include HUD context (when low-income or benefits tab) and VA facilities (when veteran or medical tab).
