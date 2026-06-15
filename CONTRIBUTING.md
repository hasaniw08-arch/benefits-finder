# Contributing

Thank you for contributing to Benefits Finder.

## Getting started

1. Fork the repository and clone your fork.
2. Backend: `cd backend && python -m venv .venv && pip install -r requirements.txt`
3. Android: open `android/` in Android Studio and sync Gradle.
4. Run backend tests: `pytest` from `backend/`
5. Build dev flavor: `./gradlew :app:assembleDevDebug`

## Branch and commit conventions

- Use descriptive branch names (`feature/tablet-layout`, `fix/cors-config`).
- Write commit messages in the imperative mood (`Add user preference sync`).
- Keep PRs focused; split unrelated changes.

## Code guidelines

- **Android**: Kotlin, Jetpack Compose, Hilt. Match existing naming and file layout.
- **Backend**: FastAPI, type hints, pydantic models. Add tests for new endpoints.
- Avoid committing secrets (`.env`, API keys, keystore files). `keystore.properties` is gitignored.

## Pull requests

1. Describe what changed and why.
2. Note how you tested (emulator, device, pytest).
3. For UI changes, include screenshots or mention preview composables updated.

## Reporting issues

Include Android flavor/build type, backend version, steps to reproduce, and expected vs actual behavior.

## License

By contributing, you agree that your contributions will be licensed under the MIT License.
