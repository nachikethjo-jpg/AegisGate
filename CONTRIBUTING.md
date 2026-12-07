# Contributing to AegisGate

Thank you for contributing to **AegisGate**!

## Development Workflow

1. Fork the repository and create a descriptive feature branch (`feat/dlp-export` or `fix/routing-cap`).
2. Install web dependencies and start the local dev server:
   ```bash
   npm install
   npm run dev
   ```
3. Before opening a Pull Request, verify TypeScript and production bundling:
   ```bash
   npm run typecheck
   npm run build
   ```
4. If your change updates the Android companion in `/app`, verify the Gradle build:
   ```bash
   gradle :app:assembleDebug
   ```

## Coding Standards

- **Web (`src/`)**: Strict TypeScript, modular React functional components, Tailwind semantic tokens (`obsidian-*` and `professional-*`), and persisted Zustand state transitions with zero dead UI controls.
- **Android Companion (`app/`)**: Kotlin + Jetpack Compose + Material Design 3 + Room MVVM architecture with `Modifier.testTag` coverage on interactive controls.
- **Security**: Never commit `.env` files, real API secrets, or real PII/PCI payloads.
