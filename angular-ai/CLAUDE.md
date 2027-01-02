# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project context

`angular-ai` is the Angular 22 frontend of the `spring-ai-angular` repo (git root is the parent directory), a sample project showcasing Spring AI capabilities. The Spring Boot backend is the sibling `../api-ai`, which has its own CLAUDE.md.

## Commands

Run from `angular-ai/`:

```bash
npm start                                  # dev server on localhost:4200, with the /api proxy
npm run build                              # production build into dist/ (enforces the bundle budgets in angular.json)
npm test -- --watch=false                  # run all tests once (Vitest + jsdom, via ng test)
npm test -- --watch=false --include=src/app/app.spec.ts   # single spec file
npm test -- --watch=false --filter="^SimpleChat"          # by suite/test name (regex)
npx prettier --write src                   # format
```

No linter or e2e framework is configured. `ng test` compiles the app first, so a template or type error anywhere fails every spec.

## Architecture

- Standalone components with no NgModules: each component lists what its template uses in its own `imports`, including Angular Material modules and `FormsModule` for `ngModel`.
- The app is zoneless (no `zone.js`), so state that changes asynchronously, such as HTTP results, must live in signals (or `httpResource`) for the view to update.
- `App` is the shell: a Material toolbar with navigation links above a `<router-outlet>`. Each AI capability is a feature folder, lazy-loaded with `loadComponent` in `app.routes.ts`. Adding one means adding a route and a toolbar link in `app.html`. Unknown paths redirect to `simple-chat`.
- Feature folders and their backend endpoints:
  - `chat/simple-chat` → `/api/chat`
  - `chat/memory-chat` (`chat-list` + `chat-panel`) → `/api/chat-memory`
  - `chat/document-chat` (+ `document-panel`) → `/api/rag`, answers streamed over SSE
  - `flight` (`flight-page`, `reservation-list`, `concierge-panel`, `cancel-confirmation`) → `/api/flight-reservations` and `/api/concierge`; a cancellation pauses until the user approves or denies it through `/api/concierge/{id}/decision`
  - `book/cover-page` → `/api/books`
  - `trip` (`trip-page` + one card per stage) → `/api/trip`, one SSE event per specialist (`details`, `flight`, `itinerary`, `budget`, `docs`, `error`, `done`)
- `shared/`: `SseClient` (POST that parses Server-Sent Events from `HttpClient` download progress, since `EventSource` only does GET), `shrinkImage` (re-encodes photos as JPEG up to 1600 px, dropping metadata, before upload) and the Markdown pipe (uses `marked`).
- Files and classes follow the suffix-less Angular naming style: `simple-chat.ts` exports `SimpleChat`.
- Global Material styling lives in `src/styles.scss`; icons use the Material Symbols Outlined font loaded in `index.html`.

## Backend integration

Services call relative `/api/...` URLs. `npm start` runs `ng serve --proxy-config proxy.conf.js`, which forwards `/api` to `http://localhost:8080`, so the backend has no CORS configuration. Plain `ng serve` skips the proxy and every call fails.
