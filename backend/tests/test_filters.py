import pytest
from app.catalog import load_catalog
from app.filters import active_tags_from_toggles, filter_programs

@pytest.fixture(autouse=True)
def clear_catalog_cache():
    load_catalog.cache_clear()

def test_active_tags_from_toggles():
    assert active_tags_from_toggles(True, False, True, False) == ["veteran", "low_income"]

def test_filter_programs_no_toggles_shows_all_in_category():
    programs = filter_programs(load_catalog(), category="pay", state_code="VA", active_tags=[])
    assert programs
    assert all(program.category == "pay" for program in programs)

def test_filter_programs_with_veteran_tag():
    programs = filter_programs(load_catalog(), category="benefits", state_code="VA", active_tags=["veteran"])
    assert programs
    assert all("veteran" in program.tags for program in programs)

def test_filter_programs_state_specific():
    programs = filter_programs(load_catalog(), category="benefits", state_code="VA", active_tags=[])
    ids = {program.id for program in programs}
    assert "va-state-virginia" in ids
    assert "va-state-california" not in ids

def test_unknown_state_shows_federal_only():
    programs = filter_programs(load_catalog(), category="benefits", state_code=None, active_tags=[])
    ids = {program.id for program in programs}
    assert "hud-section-8" in ids
    assert "va-state-virginia" not in ids
