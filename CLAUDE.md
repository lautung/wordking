# CLAUDE.md — WordKing Monorepo

WordKing — a Chinese learning app for non-native speakers.

## Tech Stack
| Module | Tech | Port |
|---|---|---|
| `server/` | Java 21, Spring Boot 3.4, PostgreSQL, Flyway, JWT | 8080 |
| `admin/` | React, TypeScript, Vite, Ant Design | 5173 |
| `web/` | React, TypeScript, Vite, Tailwind CSS | 5174 |
| `mobile/` | Flutter 3.41 / Dart 3.11, Riverpod, Firebase AI | — |

## Architecture
- `server/` provides REST API at `/api/**`
- `admin/` and `web/` proxy `/api` → `localhost:8080`
- `mobile/` calls the same API directly
- PostgreSQL, schema managed by Flyway migrations

## Module Docs
Each module has its own `CLAUDE.md` — see `server/`, `admin/`, `web/`, `mobile/`.

## i18n
All user-facing strings: English + Chinese.
