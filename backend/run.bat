@echo off
cd /d "%~dp0"
if exist .venv\Scripts\uvicorn.exe (
    .venv\Scripts\uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
) else (
    echo Create venv first: python -m venv .venv ^& .venv\Scripts\pip install -r requirements.txt
    exit /b 1
)
