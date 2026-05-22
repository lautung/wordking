# CLAUDE.md — admin (WordKing Admin Dashboard)

## Module
React 19 + TypeScript + Vite + Ant Design. Admin management dashboard.

## Commands
```bash
cd admin
npm install
npm run dev          # Dev server on :5173
npm run build        # Production build
npm run lint         # ESLint
```

## Architecture
```
src/
├── api/             Axios client, API calls (JWT auto-attached)
├── components/      Shared UI (Sidebar, etc.)
├── pages/           Route pages (Dashboard, Users, Words, Scenarios)
├── styles/          CSS overrides
├── App.tsx          Router + Layout
└── main.tsx         Entry point with Ant Design ConfigProvider
```

## Pages
| Route | Component | Description |
|-------|-----------|-------------|
| `/dashboard` | Dashboard | Stats overview (users, words, scenarios, chats) |
| `/users` | Users | User management table |
| `/words` | Words | Vocabulary management table |
| `/scenarios` | Scenarios | Scenario management table |

## Routing
`react-router-dom` with `<BrowserRouter>`, routes in `App.tsx`.

## API Integration
- Base URL: `/api` (Vite proxy → `localhost:8080`)
- Axios instance in `api/client.ts` — auto-attaches JWT from `localStorage`
- Backend prefix: `/api/**` (authenticated)

## Conventions
- TypeScript strict mode
- Functional components, no class components
- Ant Design components (`Table`, `Card`, `Statistic`, `Menu`, `Layout`)
- Icons from `@ant-design/icons`
- Ant Design theme via `<ConfigProvider>` in `main.tsx`
