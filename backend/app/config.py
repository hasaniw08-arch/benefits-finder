from pathlib import Path
from pydantic_settings import BaseSettings, SettingsConfigDict

class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_file=".env", env_file_encoding="utf-8", extra="ignore")
    va_api_key: str = ""
    va_sandbox: bool = True
    catalog_path: str = ""

    @property
    def resolved_catalog_path(self) -> Path:
        if self.catalog_path:
            return Path(self.catalog_path)
        return Path(__file__).resolve().parents[2] / "data" / "benefits-catalog.json"

    @property
    def va_base_url(self) -> str:
        if self.va_sandbox:
            return "https://sandbox-api.va.gov"
        return "https://api.va.gov"

settings = Settings()
