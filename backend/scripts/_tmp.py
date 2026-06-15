"""100 random input reliability tests with invariant checks."""
from __future__ import annotations

import random
from dataclasses import dataclass

import pytest
from fastapi.testclient import TestClient

from app.catalog import load_catalog
from app.filters import program_matches_state
from app.main import app
from app.schemas import BenefitsResponse

SEED = 42
CATEGORIES = ["benefits", "pay", "compensation", "medical"]
KNOWN_ZIPS = ["20001", "22101", "90210", "77001", "24153", "10001", "60601", "33101", "98101", "20002"]


@dataclass
class RandomCase:
    index: int
    zip: str
    category: str
    veteran: bool
    disabled: bool
    low_income: bool
    unemployed: bool


def _generate_cases() -> list[RandomCase]:
    rng = random.Random(SEED)
    cases: list[RandomCase] = []
    for i in range(80):
        cases.append(RandomCase(
            index=i + 1,
            zip=f"{rng.randint(10000, 99999):05d}",
            category=rng.choice(CATEGORIES),
            veteran=rng.choice([True, False]),
            disabled=rng.choice([True, False]),
            low_income=rng.choice([True, False]),
            unemployed=rng.choice([True, False]),
        ))
    for i, z in enumerate(KNOWN_ZIPS * 2):
        rng2 = random.Random(SEED + i)
        cases.append(RandomCase(
            index=81 + i,
            zip=z,
            category=rng2.choice(CATEGORIES),
            veteran=rng2.choice([True, False]),
            disabled=rng2.choice([True, False]),
            low_income=rng2.choice([True, False]),
            unemployed=rng2.choice([True, False]),
        ))
    return cases[:100]


RANDOM_CASES = _generate_cases()
client = TestClient(app)


def _assert_invariants(data: BenefitsResponse, case: RandomCase) -> list[str]:
    failures: list[str] = []
    active_tags = []
    if case.veteran:
        active_tags.append("veteran")
    if case.disabled:
        active_tags.append("disabled")
    if case.low_income:
        active_tags.append("low_income")
    if case.unemployed:
        active_tags.append("unemployed")

    for program in data.programs:
        if program.category != case.category:
            failures.append(f"category mismatch: {program.id}")
        if active_tags and not set(program.tags).intersection(active_tags):
            failures.append(f"tag mismatch: {program.id}")
        if data.location.state not in ("US", "") and not program_matches_state(program, data.location.state):
            failures.append(f"state mismatch: {program.id} state={data.location.state}")

    program_urls = {link.url for p in data.programs for link in p.links}
    for link in data.service_links:
        if not link.url.startswith("https://"):
            failures.append(f"non-https link: {link.url}")
        if link.url not in program_urls:
            failures.append(f"orphan service link: {link.url}")

    if hasattr(data, "hud_context"):
        failures.append("hud_context should be removed")

    if case.low_income and case.category == "benefits" and not active_tags:
        ids = {p.id for p in data.programs}
        if not ids.intersection({"hud-section-8", "hud-public-housing"}):
            failures.append("missing HUD catalog entries for low_income+benefits")

    return failures


@pytest.fixture(autouse=True)
def clear_catalog_cache():
    load_catalog.cache_clear()


@pytest.mark.parametrize("case", RANDOM_CASES, ids=[f"case-{c.index}" for c in RANDOM_CASES])
def test_benefits_random_case(case: RandomCase):
    response = client.get("/v1/benefits", params={
        "zip": case.zip,
        "category": case.category,
        "veteran": case.veteran,
        "disabled": case.disabled,
        "low_income": case.low_income,
        "unemployed": case.unemployed,
    })
    assert response.status_code == 200, f"case {case.index} zip={case.zip} status={response.status_code}"
    data = BenefitsResponse.model_validate(response.json())
    failures = _assert_invariants(data, case)
    assert not failures, f"case {case.index} zip={case.zip}: " + "; ".join(failures)


@pytest.mark.parametrize("zip_code,expected", [
    ("abcde", 400),
    ("12ab3", 400),
])
def test_invalid_zip_rejected(zip_code, expected):
    response = client.get("/v1/benefits", params={"zip": zip_code, "category": "benefits"})
    assert response.status_code == expected


def test_invalid_category():
    response = client.get("/v1/benefits", params={"zip": "20001", "category": "invalid"})
    assert response.status_code == 400


def test_unknown_program():
    response = client.get("/v1/benefits/nonexistent-program", params={"zip": "20001"})
    assert response.status_code == 404

