# CLAUDE.md — server (WordKing Backend)

## Module
Java 21 / Spring Boot 3.4 REST API for WordKing.

## Commands
```bash
cd server
mvn spring-boot:run       # Start on :8080
mvn compile               # Compile
mvn test                  # Run tests
```

## Architecture
```
src/main/java/com/wordking/
├── controller/    REST endpoints (prefix: /api)
├── service/       Business logic
├── model/         JPA entities
├── repository/    Spring Data JPA repositories
├── dto/           Request/response DTOs
├── config/        Security, CORS, JWT
└── util/          Helpers
src/main/resources/
├── application.yml           Config (DB, JWT, port)
└── db/migration/             Flyway SQL migrations
```

## API Design
- `/api/auth/**` — public (login, register)
- `/api/public/**` — public (health check)
- `/api/**` — authenticated (JWT Bearer token)
- All responses: `ResponseEntity` with JSON bodies

## Database
- PostgreSQL on `localhost:5432/wordking`
- Schema managed by **Flyway** — NEVER edit tables manually, always create a new migration file `V{n}__description.sql`
- JPA `ddl-auto: validate` — entities must match migration schema exactly

## Core Tables
`users`, `words`, `user_progress`, `scenarios`, `chat_sessions`, `chat_messages`

## Conventions
- Package: `com.wordking`
- Use **Lombok** (`@Data`, `@Builder`, `@RequiredArgsConstructor`)
- Constructor injection (no `@Autowired` on fields)
- DTOs for all request/response bodies — never expose JPA entities directly
- `@RestController` + `@RequestMapping("/api/...")` for controllers
- `@Service` + `@Transactional` for services
- `@Entity` + `@Table` for models — match Flyway schema exactly

## Dependencies
`spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-security`, `spring-boot-starter-validation`, `postgresql`, `flyway-core`, `lombok`, `jjwt`
