from __future__ import annotations
from app.schemas import BenefitProgram, ServiceLink

VALID_CATEGORIES = {"benefits", "pay", "compensation", "medical"}
TAG_ORDER = ["veteran", "disabled", "low_income", "unemployed"]
LEVEL_ORDER = {"federal": 0, "state": 1, "county": 2}

def active_tags_from_toggles(veteran, disabled, low_income, unemployed):
    mapping = {"veteran": veteran, "disabled": disabled, "low_income": low_income, "unemployed": unemployed}
    return [tag for tag in TAG_ORDER if mapping[tag]]

def program_matches_state(program: BenefitProgram, state_code: str | None) -> bool:
    if "ALL" in program.states:
        return True
    if state_code is None or state_code in ("US", "ALL"):
        return False
    return state_code.upper() in {state.upper() for state in program.states}

def filter_programs(programs, *, category, state_code, active_tags):
    if category not in VALID_CATEGORIES:
        raise ValueError(f"Invalid category: {category}")
    filtered = []
    for program in programs:
        if program.category != category:
            continue
        if not program_matches_state(program, state_code):
            continue
        if active_tags and not set(program.tags).intersection(active_tags):
            continue
        filtered.append(program)
    def sort_key(program):
        level_rank = min(LEVEL_ORDER.get(level, 99) for level in program.levels)
        tag_overlap = -len(set(program.tags).intersection(active_tags)) if active_tags else 0
        return (level_rank, tag_overlap, program.title.lower())
    return sorted(filtered, key=sort_key)

def collect_service_links(programs):
    seen = set()
    links = []
    for program in programs:
        for link in program.links:
            if link.url in seen:
                continue
            seen.add(link.url)
            links.append(link)
    return links
