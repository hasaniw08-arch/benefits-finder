from __future__ import annotations

import sqlite3
from pathlib import Path

from app.config import settings


def _db_path() -> Path:
    return settings.resolved_database_path


def get_connection() -> sqlite3.Connection:
    path = _db_path()
    path.parent.mkdir(parents=True, exist_ok=True)
    conn = sqlite3.connect(path)
    conn.row_factory = sqlite3.Row
    conn.execute("PRAGMA foreign_keys = ON")
    return conn


def init_db() -> None:
    with get_connection() as conn:
        conn.executescript(
            """
            CREATE TABLE IF NOT EXISTS users (
                id TEXT PRIMARY KEY,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP
            );
            CREATE TABLE IF NOT EXISTS user_preferences (
                user_id TEXT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
                zip_code TEXT NOT NULL DEFAULT '',
                category TEXT NOT NULL DEFAULT 'benefits',
                veteran INTEGER NOT NULL DEFAULT 0,
                disabled INTEGER NOT NULL DEFAULT 0,
                low_income INTEGER NOT NULL DEFAULT 0,
                unemployed INTEGER NOT NULL DEFAULT 0,
                favorite_program_ids TEXT NOT NULL DEFAULT '[]',
                updated_at TEXT DEFAULT CURRENT_TIMESTAMP
            );
            """
        )
