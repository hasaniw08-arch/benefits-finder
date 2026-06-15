from __future__ import annotations

import json
import sqlite3
import uuid

from app.db import get_connection, init_db
from app.filters import VALID_CATEGORIES


def ensure_user(user_id: str) -> None:
    init_db()
    with get_connection() as conn:
        conn.execute("INSERT OR IGNORE INTO users (id) VALUES (?)", (user_id,))
        conn.execute(
            "INSERT OR IGNORE INTO user_preferences (user_id) VALUES (?)",
            (user_id,),
        )


def create_anonymous_user() -> str:
    init_db()
    user_id = str(uuid.uuid4())
    with get_connection() as conn:
        conn.execute("INSERT INTO users (id) VALUES (?)", (user_id,))
        conn.execute(
            """
            INSERT INTO user_preferences (user_id)
            VALUES (?)
            """,
            (user_id,),
        )
    return user_id


def get_preferences(user_id: str) -> dict | None:
    init_db()
    ensure_user(user_id)
    with get_connection() as conn:
        row = conn.execute(
            """
            SELECT zip_code, category, veteran, disabled, low_income, unemployed,
                   favorite_program_ids, updated_at
            FROM user_preferences
            WHERE user_id = ?
            """,
            (user_id,),
        ).fetchone()
    if row is None:
        return None
    return _row_to_dict(row)


def save_preferences(user_id: str, payload: dict) -> dict:
    init_db()
    ensure_user(user_id)
    category = payload.get("category", "benefits")
    if category not in VALID_CATEGORIES:
        raise ValueError(f"Invalid category: {category}")
    favorites = payload.get("favorite_program_ids", [])
    if not isinstance(favorites, list):
        raise ValueError("favorite_program_ids must be a list")
    with get_connection() as conn:
        conn.execute(
            """
            INSERT INTO user_preferences (
                user_id, zip_code, category, veteran, disabled, low_income, unemployed,
                favorite_program_ids, updated_at
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
            ON CONFLICT(user_id) DO UPDATE SET
                zip_code = excluded.zip_code,
                category = excluded.category,
                veteran = excluded.veteran,
                disabled = excluded.disabled,
                low_income = excluded.low_income,
                unemployed = excluded.unemployed,
                favorite_program_ids = excluded.favorite_program_ids,
                updated_at = CURRENT_TIMESTAMP
            """,
            (
                user_id,
                payload.get("zip_code", ""),
                category,
                int(bool(payload.get("veteran", False))),
                int(bool(payload.get("disabled", False))),
                int(bool(payload.get("low_income", False))),
                int(bool(payload.get("unemployed", False))),
                json.dumps(favorites),
            ),
        )
    saved = get_preferences(user_id)
    assert saved is not None
    return saved


def _row_to_dict(row: sqlite3.Row) -> dict:
    return {
        "zip_code": row["zip_code"],
        "category": row["category"],
        "veteran": bool(row["veteran"]),
        "disabled": bool(row["disabled"]),
        "low_income": bool(row["low_income"]),
        "unemployed": bool(row["unemployed"]),
        "favorite_program_ids": json.loads(row["favorite_program_ids"] or "[]"),
        "updated_at": row["updated_at"],
    }
