from __future__ import annotations

import zipcodes

from app.cache import ZIP_TTL, location_cache
from app.schemas import LocationResponse
from app.services.zip_data import STATE_NAMES


async def resolve_location(zip_code: str) -> LocationResponse:
    zip_code = zip_code.strip()[:5]
    cached = location_cache.get(f"loc:{zip_code}")
    if cached:
        return LocationResponse(**cached)

    location = _resolve_from_zipcodes(zip_code)
    location_cache.set(f"loc:{zip_code}", location.model_dump(), ZIP_TTL)
    return location


def _resolve_from_zipcodes(zip_code: str) -> LocationResponse:
    if not zipcodes.is_real(zip_code):
        return LocationResponse(
            zip=zip_code,
            state="US",
            state_name="United States",
            county="Unknown County",
            source="unknown",
        )

    matches = zipcodes.matching(zip_code)
    if not matches:
        return LocationResponse(
            zip=zip_code,
            state="US",
            state_name="United States",
            county="Unknown County",
            source="unknown",
        )

    row = matches[0]
    state = row.get("state", "US")
    county = row.get("county") or "Unknown County"
    return LocationResponse(
        zip=zip_code,
        state=state,
        state_name=STATE_NAMES.get(state, state),
        county=county,
        source="zipcodes",
    )
