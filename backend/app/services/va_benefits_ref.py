from __future__ import annotations
import httpx
from app.cache import VA_TTL, va_cache
from app.config import settings

async def fetch_va_benefit_types() -> list[dict[str, str]]:
    cache_key = "va:benefit_types"
    cached = va_cache.get(cache_key)
    if cached is not None:
        return cached
    if not settings.va_api_key:
        return []
    headers = {"apikey": settings.va_api_key, "Accept": "application/json"}
    try:
        async with httpx.AsyncClient(timeout=20.0) as client:
            response = await client.get(f"{settings.va_base_url}/services/benefits-reference-data/v1/benefit-types", headers=headers)
            response.raise_for_status()
            payload = response.json()
            items = [{"id": item.get("id", ""), "name": item.get("attributes", {}).get("name", "")} for item in payload.get("data", [])]
            va_cache.set(cache_key, items, VA_TTL)
            return items
    except Exception:
        return []
