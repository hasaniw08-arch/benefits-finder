from __future__ import annotations

import json
from functools import lru_cache

from app.config import settings
from app.schemas import BenefitProgram


@lru_cache(maxsize=1)
def load_catalog() -> list[BenefitProgram]:
    path = settings.resolved_catalog_path
    with path.open(encoding="utf-8") as handle:
        payload = json.load(handle)
    return [BenefitProgram.model_validate(item) for item in payload["programs"]]


def get_program_by_id(program_id: str) -> BenefitProgram | None:
    for program in load_catalog():
        if program.id == program_id:
            return program
    return None
