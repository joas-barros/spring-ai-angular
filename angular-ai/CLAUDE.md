# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project context

`angular-ai` is the Angular 22 frontend of the `spring-ai-angular` repo (git root is the parent directory), a sample project showcasing Spring AI capabilities. The Spring Boot backend is the sibling `../api-ai`, which has its own CLAUDE.md.

## Commands

Run from `angular-ai/`:

```bash
npm start                                  # dev server on localhost:4200
npm run build                              # production build into dist/ (enforces the bundle budgets in angular.json)
npm test -- --watch=false                  # run all tests once (Vitest + jsdom, via ng test)
npm test -- --watch=false --include=src/app/app.spec.ts   # single spec file
npm test -- --watch=false --filter="^SimpleChat"          # by suite/test name (regex)
npx prettier --write src                   # format
```

No linter or e2e framework is configured (`ng e2e` from the README does not work). `ng test` compiles the app first, so a template or type error anywhere fails every spec.

## Architecture

- Standalone components with no NgModules: each component lists what its template uses in its own `imports`, including Angular Material modules and `FormsModule` for `ngModel`.
- The app is zoneless (no `zone.js`), so state that changes asynchronously, such as HTTP results, must live in signals for the view to update.
- `App` is the shell: a Material toolbar with navigation links above a `<router-outlet>`. Each AI capability is a feature component under `src/app/chat/`, lazy-loaded with `loadComponent` in `app.routes.ts`. Adding one means adding a route and a toolbar button in `app.html`. Unknown paths redirect to `simple-chat`.
- Files and classes follow the suffix-less Angular naming style: `simple-chat.ts` exports `SimpleChat`.
- Global Material styling lives in `src/styles.scss`; icons use the Material Symbols Outlined font loaded in `index.html`.

## Backend integration

The frontend is not connected to the API yet. The backend exposes `GET http://localhost:8080/ai?userInput=...`, which returns the model's answer as plain text, not JSON (use `responseType: 'text'` with `HttpClient`). Neither a dev-server proxy here nor CORS in the backend is configured, so one of them is needed before the browser can call it.
