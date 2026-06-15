from __future__ import annotations
from fastapi import Depends, FastAPI, Header, HTTPException, Query
from fastapi.middleware.cors import CORSMiddleware
from app.catalog import get_program_by_id, load_catalog
from app.config import settings
from app.db import init_db
from app.filters import VALID_CATEGORIES, active_tags_from_toggles, collect_service_links, filter_programs
from app.schemas import (
    AnonymousUserResponse,
    BenefitsResponse,
    ContextResponse,
    LocationResponse,
    UserPreferencesPayload,
    UserPreferencesResponse,
)
from app.services.va_benefits_ref import fetch_va_benefit_types
from app.services.va_client import fetch_nearby_facilities
from app.services.zip_resolver import resolve_location
from app import user_prefs

app = FastAPI(title="Benefits Finder API", version="1.2.0")
app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.cors_origin_list,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

@app.on_event("startup")
async def on_startup():
    init_db()
LOCATION_WARNING = "Showing federal programs only — ZIP not recognized. Enter a valid U.S. ZIP code for state-specific results."

def _state_code_from_location(location: LocationResponse) -> str | None:
    if location.state in ("US", ""):
        return None
    return location.state

def _location_warning(location: LocationResponse) -> str | None:
    if location.state in ("US", "") or location.source == "unknown":
        return LOCATION_WARNING
    return None

@app.get("/health")
async def health():
    return {"status": "ok"}

@app.get("/v1/location", response_model=LocationResponse)
async def get_location(zip: str = Query(min_length=5, max_length=10)):
    zip_code = zip.strip()[:5]
    if not zip_code.isdigit():
        raise HTTPException(status_code=400, detail="ZIP code must be numeric")
    return await resolve_location(zip_code)

@app.get("/v1/context", response_model=ContextResponse)
async def get_context(zip: str = Query(min_length=5, max_length=10)):
    zip_code = zip.strip()[:5]
    if not zip_code.isdigit():
        raise HTTPException(status_code=400, detail="ZIP code must be numeric")
    location = await resolve_location(zip_code)
    return ContextResponse(zip=zip_code, location=location, location_warning=_location_warning(location))

@app.get("/v1/facilities")
async def get_facilities(zip: str = Query(min_length=5, max_length=10), type: str = Query(default="health")):
    zip_code = zip.strip()[:5]
    if not zip_code.isdigit():
        raise HTTPException(status_code=400, detail="ZIP code must be numeric")
    location = await resolve_location(zip_code)
    facilities = await fetch_nearby_facilities(zip_code, location, type)
    return {"zip": zip_code, "type": type, "facilities": facilities}

@app.get("/v1/benefits", response_model=BenefitsResponse)
async def get_benefits(
    zip: str = Query(min_length=5, max_length=10),
    category: str = Query(default="benefits"),
    veteran: bool = Query(default=False),
    disabled: bool = Query(default=False),
    low_income: bool = Query(default=False),
    unemployed: bool = Query(default=False),
):
    zip_code = zip.strip()[:5]
    if not zip_code.isdigit():
        raise HTTPException(status_code=400, detail="ZIP code must be numeric")
    if category not in VALID_CATEGORIES:
        raise HTTPException(status_code=400, detail=f"Invalid category. Use one of: {sorted(VALID_CATEGORIES)}")
    location = await resolve_location(zip_code)
    state_code = _state_code_from_location(location)
    tags = active_tags_from_toggles(veteran, disabled, low_income, unemployed)
    programs = filter_programs(load_catalog(), category=category, state_code=state_code, active_tags=tags)
    service_links = collect_service_links(programs)
    facilities = []
    if veteran or category == "medical":
        facility_type = "health" if category == "medical" else "benefits"
        facilities = await fetch_nearby_facilities(zip_code, location, facility_type)
    return BenefitsResponse(
        zip=zip_code, category=category, location=location, active_tags=tags,
        programs=programs, service_links=service_links, facilities=facilities,
        location_warning=_location_warning(location),
    )

@app.get("/v1/va/benefit-types")
async def get_va_benefit_types():
    types = await fetch_va_benefit_types()
    return {"source": "va" if types else "unavailable", "benefit_types": types}

@app.get("/v1/benefits/{program_id}")
async def get_benefit_detail(program_id: str, zip: str = Query(min_length=5, max_length=10)):
    zip_code = zip.strip()[:5]
    if not zip_code.isdigit():
        raise HTTPException(status_code=400, detail="ZIP code must be numeric")
    program = get_program_by_id(program_id)
    if program is None:
        raise HTTPException(status_code=404, detail="Program not found")
    location = await resolve_location(zip_code)
    return {"zip": zip_code, "location": location, "location_warning": _location_warning(location), "program": program}

def _require_user_id(x_user_id: str | None = Header(default=None, alias="X-User-Id")) -> str:
    if not x_user_id or not x_user_id.strip():
        raise HTTPException(status_code=401, detail="Missing X-User-Id header")
    return x_user_id.strip()

@app.post("/v1/users/anonymous", response_model=AnonymousUserResponse)
async def create_anonymous_user():
    user_id = user_prefs.create_anonymous_user()
    return AnonymousUserResponse(user_id=user_id)

@app.get("/v1/users/me/preferences", response_model=UserPreferencesResponse)
async def get_user_preferences(user_id: str = Depends(_require_user_id)):
    prefs = user_prefs.get_preferences(user_id)
    if prefs is None:
        raise HTTPException(status_code=404, detail="Preferences not found")
    return UserPreferencesResponse(**prefs)

@app.put("/v1/users/me/preferences", response_model=UserPreferencesResponse)
async def put_user_preferences(payload: UserPreferencesPayload, user_id: str = Depends(_require_user_id)):
    try:
        saved = user_prefs.save_preferences(user_id, payload.model_dump())
    except ValueError as exc:
        raise HTTPException(status_code=400, detail=str(exc)) from exc
    return UserPreferencesResponse(**saved)
