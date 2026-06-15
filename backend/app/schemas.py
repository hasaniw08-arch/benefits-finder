from pydantic import BaseModel, Field

class ServiceLink(BaseModel):
    label: str
    url: str

class BenefitProgram(BaseModel):
    id: str
    title: str
    category: str
    tags: list[str]
    levels: list[str]
    states: list[str]
    summary: str
    links: list[ServiceLink]

class LocationResponse(BaseModel):
    zip: str
    state: str
    state_name: str
    county: str
    county_fips: str | None = None
    source: str = "zipcodes"

class FacilitySummary(BaseModel):
    id: str
    name: str
    facility_type: str
    address: str
    phone: str | None = None
    distance_miles: float | None = None
    url: str | None = None

class ContextResponse(BaseModel):
    zip: str
    location: LocationResponse
    location_warning: str | None = None

class BenefitsResponse(BaseModel):
    zip: str
    category: str
    location: LocationResponse
    active_tags: list[str]
    programs: list[BenefitProgram]
    service_links: list[ServiceLink]
    facilities: list[FacilitySummary] = Field(default_factory=list)
    location_warning: str | None = None
    disclaimer: str = (
        "This app provides information only, not legal or benefits advice. "
        "Verify eligibility on official government sites."
    )

class UserPreferencesPayload(BaseModel):
    zip_code: str = ""
    category: str = "benefits"
    veteran: bool = False
    disabled: bool = False
    low_income: bool = False
    unemployed: bool = False
    favorite_program_ids: list[str] = Field(default_factory=list)

class UserPreferencesResponse(UserPreferencesPayload):
    updated_at: str | None = None

class AnonymousUserResponse(BaseModel):
    user_id: str
