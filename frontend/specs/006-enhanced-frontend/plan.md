# Implementation Plan: Football Token Market UX

**Branch**: `006-enhanced-frontend` | **Date**: 2026-12-08 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `frontend/specs/006-enhanced-frontend/spec.md`.

## Summary

Redesign the existing React application into a responsive football-player token market while preserving current API contracts and business behavior. Reuse the existing React Router, TailwindCSS, `openapi-fetch` client, generated API types, domain services, pages, and authentication context; add shared semantic UI primitives and incrementally organize view components by market domain. Keep ranking state in `URLSearchParams`, make `/ranking` public as explicitly requested, and keep `/app/ranking` inside the protected application layout.

The current REST contract cannot provide a credit balance, invitation history/status, or an eligible invitation purchase benefit. Per the clarified scope, do not fabricate these values, add a wallet context with synthetic state, or change server contracts. Defer the live balance widget, balance-based client validation, invitation status badges, and benefit banner until those values are exposed by an approved API contract. Preserve the supported invite submission flow and current sell-side holding validation.

## Technical Context

**Language/Version**: TypeScript 5.9.3 with strict mode; React 19.2.8.

**Primary Dependencies**: Vite 8.3, React Router (`react-router`) 8.4, TailwindCSS 3.4, `openapi-fetch` 0.17, and `openapi-typescript` 7.13. No new dependencies are planned.

**Storage**: No new persistence. Continue using the existing JWT in `localStorage`; ranking filters and pagination remain address-backed.

**Testing**: No automated frontend test suite or test tooling may be introduced. Validate with existing `npm run lint`, `npm run typecheck`, and `npm run build`, plus documented manual browser scenarios.

**Target Platform**: Responsive web browsers, with manual visual and interaction checks from 320 px to 1440 px.

**Project Type**: Existing React + TypeScript + Vite frontend under `frontend/`.

**Performance Goals**: Do not add market polling or extra network requests solely for unavailable wallet/referral data. Reuse existing endpoint calls and preserve cancellable ranking requests; no new numeric latency target is specified.

**Constraints**:
- Do not change backend implementation, REST paths, request/response DTOs, or `docs/openapi.yaml`.
- Continue generating and consuming types from `docs/openapi.yaml` through the existing `openapi-typescript` setup.
- All API access remains in domain API/service modules and uses `openapi-fetch`.
- Do not add an automated frontend test suite or its dependencies.
- Show unavailable or deferred information as such; never derive a spendable balance or invitation benefit from unrelated data.
- The requested public `/ranking` route intentionally changes the current behavior, which redirects it to protected `/app/ranking`; `/app/ranking` remains protected.

**Scale/Scope**: Refresh the shared visual system, public and authenticated layouts, ranking, player market and valuation presentation, orders and portfolio, strategy, auth, invitation submission, and shared feedback states. Defer API-dependent balance and invitation-status/benefit displays.

## Constitution Check

**Pre-design gate: PASS**

- **Responsive application**: Tailwind responsive utilities; manually check 320 px, intermediate widths, and 1440 px.
- **Single responsibility**: shared primitives, layouts, pages, domain UI, and API services remain separate responsibilities.
- **Modular API consumption**: views call existing or domain-specific service functions; no HTTP requests in presentation components.
- **Request robustness and feedback**: retain typed `openapi-fetch`, explicit errors/null handling, Spanish loading/error/empty states, and recovery actions.
- **Technology and style**: React, strict TypeScript, React Router, TailwindCSS, and `openapi-fetch`; no replacement framework or styling/client library.
- **Testing restriction**: rely on existing lint/typecheck/build commands and manual validation; add no test runner or suite.
- **Contract boundary**: no server-contract or backend changes. Data not available from current REST responses is explicitly deferred.

**Post-design gate: PASS**. The design adds UI and client-side composition only. The public ranking route is an intentional user-requested routing behavior change; it uses the already-public `GET /players/ranking` operation. The missing balance and referral read data remain documented constraints, not contract or constitution exceptions.

## Research Decisions

See [research.md](./research.md) for evidence, alternatives, and contract limits.

1. Extend the existing pages/components/services architecture incrementally; add shared primitives under `src/components/ui/` and domain components under `src/features/` without wholesale migration of established API/services.
2. Use generated OpenAPI types and existing service methods. Keep backend contracts unchanged.
3. Use server-provided ranking origin to distinguish calculated strategy values from base quotes. Where a view response omits provenance, do not guess; display an explicit unknown/unavailable source.
4. Do not implement `WalletContext` or client-side spendable-credit checks until a supported balance field/endpoint exists. Do not poll.
5. Keep the existing supported invitation POST and purchase-history eligibility check; defer invitation listing/status and purchase-benefit UI.
6. `/ranking` is a public ranking route as requested; `/app/ranking` remains an authenticated route sharing the ranking view and query behavior.

## Project Structure

### Documentation (this feature)

```text
frontend/specs/006-enhanced-frontend/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
└── contracts/
    └── ui-contract.md
```

### Source Code (planned implementation)

```text
frontend/src/
├── api/                         # Existing generated schema, typed client, API wrappers
├── components/
│   ├── PublicLayout.tsx
│   └── ui/                      # BadgePosicion, CotizacionCredito, feedback/skeleton primitives
├── context/
│   └── AuthContext.tsx           # Existing session context; no synthetic WalletContext
├── features/
│   ├── ranking/                 # Podium, filter chips, responsive results, pagination
│   ├── players/                 # Player card and market entry composition
│   ├── strategies/              # Active strategy and weights presentation
│   ├── orders/                  # Buy/sell form and supported validation
│   ├── portfolio/               # Holdings, pending orders, transaction history
│   ├── auth/                    # Login/register presentation
│   └── invitations/             # Supported email invitation submission only
├── pages/                       # Existing route-level pages, composed from features
├── services/                    # Existing domain services; continue typed REST calls
└── utils/
    └── errorMapper.ts            # Spanish mapping for known response statuses/messages
```

`src/api/schema.d.ts` remains generated; do not edit it manually. `tailwind.config.js` and `src/index.css` define the semantic palette and shared numeric/focus styles. Existing `App.tsx`, `AppLayout.tsx`, and ranking components are extended or composed rather than replaced wholesale.

**Structure Decision**: retain the current single-frontend app with its `api/`, `components/`, `context/`, `pages/`, and `services/` boundaries. Use the requested `features/` folders for cohesive domain presentation code while keeping the route/page and API ownership in their existing layers.

## Design and Validation Sequence

1. Define Stadium Slate, semantic market colors, focus-visible treatment, and tabular-number conventions in Tailwind/global styles; add reusable UI primitives with accessible names and explicit provenance.
2. Add/adjust public and authenticated layouts and responsive navigation. Render `/ranking` publicly and `/app/ranking` under `ProtectedRoute`; retain requested URL state on navigation.
3. Refine ranking using the existing typed ranking/filter services: podium only on the unfiltered first page, combined filters and removable chips, responsive table/cards, pagination, and preservation of unrelated query parameters when changing ranking state.
4. Compose player and valuation views from existing catalog, ranking, and quote responses. Display only available fields and identify missing provenance as unavailable.
5. Refine order and portfolio views using current buy/sell, pending order, holdings, transaction, and strategy services. Keep server-side order acceptance authoritative; preserve current sell quantity validation against holdings and pending sell orders. Defer spendable-credit checks and any live balance display.
6. Align login/register and the supported invitation form with the design system. Show existing eligibility and submission feedback; defer invitation-status listings and benefit banners until supported API data exists.
7. Verify keyboard interaction, contrast, layout, URL Back/Forward, error/empty/loading states, and primary flows manually at 320 px through 1440 px. Run existing lint, typecheck, and production build only; no automated frontend tests are added.

## Complexity Tracking

No constitution violations or additional abstractions require justification. The deferred wallet and invitation-status capabilities are constrained by the existing REST contract and the user's instruction to preserve it.
