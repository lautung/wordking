# CLAUDE.md — web (WordKing User Frontend)

## Module
React 19 + TypeScript + Vite + Tailwind CSS. User-facing web app.

## Commands
```bash
cd web
npm install
npm run dev          # Dev server on :5174
npm run build        # Production build
npm run lint         # ESLint
```

## Architecture
```
src/
├── api/             Axios client (JWT auto-attached)
├── components/      Shared UI (Navbar, etc.)
├── pages/           Route pages
├── styles/          CSS (Tailwind)
├── App.tsx          Router
└── main.tsx         Entry point
```

## Pages
| Route | Component | Description |
|-------|-----------|-------------|
| `/` | Home | Landing page with feature overview |
| `/login` | Login | Email/password sign-in |
| `/catalog` | Catalog | Browse words by HSK level |
| `/review` | Review | Spaced repetition flashcard practice |
| `/chat` | FreeChat | AI conversation practice |
| `/profile` | Profile | User stats and settings |

## Routing
`react-router-dom` with `<BrowserRouter>`, routes in `App.tsx`.

## Styling
- **Tailwind CSS** via `@tailwindcss/vite` plugin
- Import in `index.css`: `@import "tailwindcss";`
- Utility-first classes, no CSS modules

## API Integration
- Base URL: `/api` (Vite proxy → `localhost:8080`)
- Axios instance in `api/client.ts` — auto-attaches JWT from `localStorage`

## Conventions
- TypeScript strict mode
- Functional components, no class components
- Tailwind utility classes for all styling
- All user-facing strings support i18n (English + Chinese)
