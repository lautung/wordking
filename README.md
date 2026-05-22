# WordKing

A Chinese learning app for non-native speakers. Monorepo with server, web, admin, and mobile modules.

## Tech Stack

| Module | Tech | Port |
|--------|------|------|
| `server/` | Java 21, Spring Boot 3.4, PostgreSQL, Flyway, JWT | 8080 |
| `web/` | React 19, TypeScript, Vite, Tailwind CSS | 5174 |
| `admin/` | React 19, TypeScript, Vite, Ant Design | 5173 |
| `mobile/` | Flutter 3.41 / Dart 3.11, Riverpod, GoRouter | — |

## Architecture

```
┌──────────┐  ┌──────────┐  ┌──────────┐
│   Web    │  │  Admin   │  │  Mobile  │
│ :5174    │  │ :5173    │  │  Flutter │
└────┬─────┘  └────┬─────┘  └────┬─────┘
     │             │             │
     └──────┬──────┘─────────────┘
            │ REST API /api/**
     ┌──────┴──────┐
     │   Server    │
     │   :8080     │
     └──────┬──────┘
            │ JDBC
     ┌──────┴──────┐
     │ PostgreSQL  │
     │   :5432     │
     └─────────────┘
```

## Quick Start

### Docker (Recommended)

```bash
# Build server JAR first
cd server && mvn package -DskipTests && cd ..

# Start all services
docker compose up -d
```

- Web: http://localhost:5174
- Admin: http://localhost:5173
- API: http://localhost:8080

### Local Development

```bash
# Server
cd server
mvn spring-boot:run

# Web
cd web
npm install && npm run dev

# Admin
cd admin
npm install && npm run dev

# Mobile
cd mobile
flutter pub get && flutter run
```

## Default Admin Account

| Email | Password |
|-------|----------|
| admin@wordking.com | admin123 |

> Seed user is created automatically by `DataSeeder` on first startup.

## API

All endpoints under `/api/**`.

- `/api/auth/**` — public (login, register, refresh)
- `/api/public/**` — public (health check)
- `/api/**` — authenticated (JWT Bearer token)
- Admin-only endpoints require `ROLE_ADMIN`

## Database

PostgreSQL 16, schema managed by Flyway migrations in `server/src/main/resources/db/migration/`.

## Project Structure

```
├── server/          Spring Boot REST API
│   ├── controller/  REST endpoints
│   ├── service/     Business logic
│   ├── model/       JPA entities
│   ├── repository/  Spring Data JPA
│   ├── dto/         Request/response DTOs
│   ├── config/      Security, CORS, JWT
│   └── util/        Helpers
├── web/             React web app (Tailwind CSS)
├── admin/           React admin panel (Ant Design)
├── mobile/          Flutter mobile app
│   ├── models/      Data models
│   ├── services/    API client (Dio)
│   ├── providers/   Riverpod state
│   ├── screens/     UI screens
│   └── router.dart  GoRouter config
├── docs/            Design docs & PRD
└── docker-compose.yml
```

## License

MIT
