# CLAUDE.md — mobile (WordKing Flutter App)

## Module
Flutter 3.41 / Dart 3.11. Cross-platform mobile app (Android, Web, Windows).

## Commands
```bash
cd mobile
flutter pub get                # Install deps
flutter run -d chrome          # Web
flutter run -d windows         # Windows
flutter run -d android         # Android
flutter analyze                # Lint
flutter test                   # Tests
dart format lib/               # Format
```

## Architecture (planned)
```
lib/
├── main.dart              Entry point
├── app.dart               MaterialApp/router setup
├── router.dart            GoRouter config
├── models/                Data models
├── providers/             Riverpod providers
├── screens/               UI screens
├── widgets/               Reusable widgets
└── services/              AI, audio, storage
```

## Screens (from PRD)
| Screen | Description |
|--------|-------------|
| Home | Main hub with 6 feature tiles |
| WordList / Catalog | Browse words by HSK level |
| WordInfo | Word detail (pinyin, meaning, audio, examples) |
| Review | Spaced repetition flashcard |
| FreeChat | AI free conversation |
| ScenarioChat | AI role-play practice |
| Profile | User stats and settings |
| Login | Authentication |
| Settings | App preferences |
| Level | HSK level selection |

## Key Dependencies
| Package | Purpose |
|---------|---------|
| `flutter_riverpod` | State management |
| `go_router` | Declarative routing |
| `firebase_core` + `firebase_ai` | Generative AI (Gemini) |
| `just_audio` | Pronunciation playback |
| `flutter_tts` | Text-to-speech |
| `shared_preferences` | Local storage |

## Conventions
- Use `const` constructors where possible
- Prefer `StatelessWidget` + Riverpod over `StatefulWidget`
- Use `ConsumerWidget` for Riverpod-dependent widgets
- Keep widget files small — extract sub-widgets
- Named routes via go_router
- All user-facing strings support i18n (English + Chinese)

## MCP Server
Dart MCP server is configured (`dart mcp-server`).
Provides: pub.dev search, dependency management, error analysis, test running, code formatting.
