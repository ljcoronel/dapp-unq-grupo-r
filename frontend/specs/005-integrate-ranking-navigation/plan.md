# Implementation Plan: Integrate ranking navigation

**Branch**: `feature/ranking-ruteo` | **Date**: 2026-12-03 | **Spec**:
[spec.md](./spec.md)

**Input**: Feature specification from
`frontend/specs/005-integrate-ranking-navigation/spec.md`.

## Summary

Integrate the existing Global Player Ranking at `/app/ranking` as a protected
child route rendered in the shared application layout. Add React Router
navigation from the shared sidebar and current `/app` landing view, redirect
legacy `/ranking` requests to the new route with the original query string
preserved, and return users to the requested internal destination (including
query parameters) after sign-in. Keep the existing ranking view, components,
API calls, and presentation intact.

## Technical Context

**Language/Version**: TypeScript 5.9.3

**Primary Dependencies**: React 19.2, React Router 8.4, TailwindCSS 3.4,
Vite 8.3, and existing `openapi-fetch` 0.17.

**Storage**: None added. Ranking page and filters remain URL-backed.

**Testing**: Existing `npm run lint`, `npm run typecheck`, and `npm run build`.
No automated frontend test suite or new testing dependencies; UI verification
is documented in [quickstart.md](./quickstart.md).

**Target Platform**: Web browsers; verify responsive behavior at 320px.

**Project Type**: React + Vite frontend web application.

**Performance Goals**: No change to ranking request count, payload size, or
ranking rendering behavior; route transitions remain SPA navigation.

**Constraints**: Frontend navigation only. Do not modify backend code, OpenAPI
contracts, `GET /players/ranking`, or `GET /players`. Do not rewrite the
existing ranking logic or redesign its components. Preserve the legacy query
string through redirection and preserve the requested location through
authentication.

**Scale/Scope**: Route registration, sidebar navigation, one link in the
current landing view, and login return-location handling. Add design artifacts
and manual validation instructions under this feature directory.

## Constitution Check

**Pre-design gate: PASS**

- **Technology stack**: React, TypeScript, React Router, TailwindCSS, and
  `openapi-fetch` only; no new dependencies.
- **Responsive application**: reuse existing responsive sidebar and ranking
  view; manually check 320px.
- **Single responsibility**: routing, navigation, and auth-return behavior stay
  in the existing route/layout/auth components; ranking logic remains in the
  current page and service.
- **Modular API consumption and failure handling**: API calls and request
  behavior are unchanged; no API code is added to navigation components.
- **User feedback**: existing ranking loading, error, and empty states remain
  unchanged.

**Post-design gate: PASS**. Artifacts define only route/navigation behavior and
manual verification. They introduce no data persistence, API changes,
dependencies, or exceptions to the constitution.

## Project Structure

### Documentation (this feature)

```text
frontend/specs/005-integrate-ranking-navigation/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
└── contracts/
    └── navigation.md
```

### Source Code (planned implementation)

```text
frontend/src/
├── App.tsx                         # Nested /app/ranking route and legacy redirect
├── components/
│   ├── ProtectedRoute.tsx          # Preserve requested internal location
│   └── Sidebar.tsx                 # Active Ranking NavLink
└── pages/
    ├── CatalogoPage.tsx            # Home/catalog Ranking shortcut
    └── LoginPage.tsx               # Return to requested location after sign-in
```

`AppLayout.tsx` already renders the shared sidebar and nested `<Outlet />`.
`RankingPage.tsx`, ranking components, API modules, and service modules are
reused without changes.

**Structure Decision**: extend the existing React Router configuration and
shared application navigation. Use the existing `/app/catalogo` destination as
Home; the repository has no separate Home page and the user confirmed this
destination.

## Design and Validation Sequence

1. Add `/app/ranking` beneath the protected `/app` route and redirect `/ranking`
   with `<Navigate replace>` while appending `location.search` unchanged.
2. Add the active sidebar navigation entry and a `Link` from `CatalogoPage`.
3. Carry the requested internal location through sign-in and return there after
   a successful login, retaining the existing catalog fallback for direct
   visits to `/login`.
4. Leave ranking filters, pagination, URL-state handling, API requests,
   feedback states, and presentation unchanged.
5. Run lint, typecheck, and build; complete the manual checks in
   [quickstart.md](./quickstart.md), including 320px and browser
   Back/Forward scenarios.

## Complexity Tracking

No constitution violations or additional abstractions require justification.
