from __future__ import annotations
import time
from typing import Any, Generic, TypeVar
T = TypeVar("T")

class TTLCache(Generic[T]):
    def __init__(self) -> None:
        self._store: dict[str, tuple[float, T]] = {}
    def get(self, key: str) -> T | None:
        entry = self._store.get(key)
        if entry is None:
            return None
        expires_at, value = entry
        if time.time() > expires_at:
            del self._store[key]
            return None
        return value
    def set(self, key: str, value: T, ttl_seconds: int) -> None:
        self._store[key] = (time.time() + ttl_seconds, value)
    def clear(self) -> None:
        self._store.clear()

location_cache: TTLCache[dict[str, Any]] = TTLCache()
va_cache: TTLCache[dict[str, Any]] = TTLCache()
facilities_cache: TTLCache[list[dict[str, Any]]] = TTLCache()
ZIP_TTL = 24 * 60 * 60
VA_TTL = 7 * 24 * 60 * 60
FACILITIES_TTL = 12 * 60 * 60
