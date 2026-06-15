from __future__ import annotations

import httpx

from app.cache import FACILITIES_TTL, facilities_cache
from app.config import settings
from app.schemas import FacilitySummary, LocationResponse


async def fetch_nearby_facilities(
    zip_code: str,
    location: LocationResponse,
    facility_type: str = "health",
) -> list[FacilitySummary]:
    cache_key = f"fac:{zip_code}:{facility_type}"
    cached = facilities_cache.get(cache_key)
    if cached is not None:
        return [FacilitySummary(**item) for item in cached]

    if not settings.va_api_key:
        facilities_cache.set(cache_key, [], FACILITIES_TTL)
        return []

    headers = {"apikey": settings.va_api_key, "Accept": "application/json"}
    params = {
        "address": f"{zip_code}, United States",
        "type": _map_facility_type(facility_type),
        "page": 1,
        "per_page": 5,
    }

    try:
        async with httpx.AsyncClient(timeout=20.0) as client:
            response = await client.get(
                f"{settings.va_base_url}/services/va_facilities/v1/facilities",
                headers=headers,
                params=params,
            )
            response.raise_for_status()
            payload = response.json()
    except Exception:
        facilities_cache.set(cache_key, [], FACILITIES_TTL)
        return []

    facilities: list[FacilitySummary] = []
    for item in payload.get("data", [])[:5]:
        attrs = item.get("attributes", {})
        address = attrs.get("address", {}).get("physical", {})
        address_parts = [
            address.get("address1"),
            address.get("city"),
            address.get("state"),
            address.get("zip"),
        ]
        facilities.append(
            FacilitySummary(
                id=item.get("id", ""),
                name=attrs.get("name", "VA Facility"),
                facility_type=attrs.get("facilityType", facility_type),
                address=", ".join(part for part in address_parts if part),
                phone=attrs.get("phone", {}).get("main"),
                distance_miles=_to_float(attrs.get("distance")),
                url=f"https://www.va.gov/find-locations/facility/{item.get('id', '')}",
            )
        )

    facilities_cache.set(cache_key, [item.model_dump() for item in facilities], FACILITIES_TTL)
    return facilities


def _map_facility_type(facility_type: str) -> str:
    mapping = {
        "health": "health",
        "medical": "health",
        "benefits": "benefits",
        "vet_center": "vet_center",
        "cemetery": "cemetery",
        "all": "all",
    }
    return mapping.get(facility_type, "health")


def _to_float(value: object) -> float | None:
    if value is None:
        return None
    try:
        return float(value)
    except (TypeError, ValueError):
        return None
