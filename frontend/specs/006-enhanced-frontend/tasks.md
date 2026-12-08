# Tasks: Football Token Market UX

**Input**: Design documents from `frontend/specs/006-enhanced-frontend/`

**Prerequisites**: plan.md (required), spec.md (required), research.md, data-model.md, contracts/ui-contract.md, quickstart.md

**Tests**: No automated frontend test suite or test tooling may be added. Validation uses the existing lint, typecheck, build, and manual browser scenarios.

**Organization**: Tasks are grouped by user story so each story can be implemented and validated independently.

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Confirm the existing frontend workspace and prepare the feature directories.

- [X] T001 Verify the feature workspace and existing scripts in `frontend/package.json`
- [X] T002 [P] Create the planned feature presentation folders under `frontend/src/features/ranking/`, `frontend/src/features/players/`, `frontend/src/features/strategies/`, `frontend/src/features/orders/`, `frontend/src/features/portfolio/`, `frontend/src/features/auth/`, and `frontend/src/features/invitations/`
- [X] T003 Create the shared UI primitives directory `frontend/src/components/ui/`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Establish the shared visual system and route/layout primitives required before story work.

**CRITICAL**: No user story implementation should begin until this phase is complete.

- [X] T004 Configure Stadium Slate, emerald, amber, coral, and position semantic colors plus shared focus and tabular-numeral utilities in `frontend/tailwind.config.js`
- [X] T005 Update global backgrounds, typography, focus-visible styles, numeric formatting, overflow, and base reset rules in `frontend/src/index.css`
- [X] T006 [P] Create the reusable `BadgePosicion` primitive in `frontend/src/components/ui/BadgePosicion.tsx`
- [X] T007 [P] Create the reusable `CotizacionCredito` primitive and explicit unavailable-source presentation in `frontend/src/components/ui/CotizacionCredito.tsx`
- [X] T008 [P] Extend `frontend/src/components/FeedbackState.tsx` for consistent Spanish loading, empty, error, retry, and unavailable states
- [X] T009 [P] Create the shared public layout shell in `frontend/src/components/PublicLayout.tsx`
- [X] T010 Add the market update schedule and unavailable-data presentation to `frontend/src/components/RankingBanner.tsx`

**Checkpoint**: Foundation ready; user story work can now begin.

---

## Phase 3: User Story 1 - Navigate the market consistently (Priority: P1) MVP

**Goal**: Provide coherent public and authenticated navigation with a responsive market identity and active destination feedback.

**Independent Test**: At 320 px and 1440 px, open public ranking and all protected destinations, verify active navigation and mobile menus, and confirm no live or synthetic balance/credit UI is displayed.

- [ ] T011 [P] [US1] Update public/auth route composition and `/ranking` public behavior in `frontend/src/App.tsx`
- [ ] T012 [P] [US1] Add a public header and ranking entry layout in `frontend/src/components/PublicLayout.tsx`
- [ ] T013 [P] [US1] Redesign desktop and compact mobile navigation labels and active states in `frontend/src/components/Sidebar.tsx`
- [ ] T014 [US1] Align the authenticated header and profile area with the market identity in `frontend/src/components/AppLayout.tsx`
- [ ] T015 [P] [US1] Improve accessible compact navigation behavior and focus handling in `frontend/src/components/ProfileMenu.tsx`
- [ ] T016 [US1] Preserve protected-route behavior and post-login destination handling in `frontend/src/components/ProtectedRoute.tsx`
- [ ] T017 [US1] Remove or avoid any fabricated balance or synthetic wallet presentation across `frontend/src/components/AppLayout.tsx`, `frontend/src/components/Sidebar.tsx`, and `frontend/src/components/ProfileMenu.tsx`

**Checkpoint**: User Story 1 navigation is complete and independently usable.

---

## Phase 4: User Story 2 - Compare players in the global ranking (Priority: P1)

**Goal**: Make ranking discovery public and synchronized with filters, pagination, podium emphasis, and responsive layouts.

**Independent Test**: Open `/ranking` signed out and `/app/ranking` signed in, combine/remove filters, change pages, use Back/Forward, retain unrelated query parameters, and verify cards/table/podium behavior.

- [ ] T018 [P] [US2] Render `/ranking` with `PublicLayout` and preserve ranking query state in `frontend/src/App.tsx`
- [ ] T019 [P] [US2] Compose the ranking page shell and public/auth reuse contract in `frontend/src/pages/RankingPage.tsx`
- [ ] T020 [P] [US2] Add removable league, team, and position chips plus a clear-all control in `frontend/src/components/RankingFilters.tsx`
- [ ] T021 [US2] Fix filter changes and page changes to preserve unrelated query parameters in `frontend/src/pages/RankingPage.tsx`
- [ ] T022 [US2] Normalize invalid `page` values and trim/normalize filter values in `frontend/src/pages/RankingPage.tsx`
- [ ] T023 [P] [US2] Add podium-only-on-page-one-and-no-filters behavior to `frontend/src/components/RankingResults.tsx`
- [ ] T024 [P] [US2] Convert ranking mobile cards and desktop table rows to semantic player context and `BadgePosicion`/`CotizacionCredito` presentation in `frontend/src/components/RankingResults.tsx`
- [ ] T025 [P] [US2] Improve current-page, total-results, and keyboard focus behavior in `frontend/src/components/RankingPagination.tsx`
- [ ] T026 [US2] Add ranked loading, empty, filter-reset, and recoverable-error states in `frontend/src/pages/RankingPage.tsx`

**Checkpoint**: User Story 2 ranking is complete and independently testable at 320 px and 1440 px.

---

## Phase 5: User Story 3 - Understand a player's market value (Priority: P1)

**Goal**: Present football identity, credit value, explicit value provenance, and strategy context without inferring unavailable data.

**Independent Test**: Inspect ranking, catalog, holdings, order controls, and strategy views for name/team/league/position/value/source; verify missing provenance is labeled unavailable and schedule text is Tuesday 13:00 Argentina time.

- [ ] T027 [P] [US3] Create domain player market composition components under `frontend/src/features/players/`
- [ ] T028 [P] [US3] Redesign the catalog header, player context, filters, and market actions in `frontend/src/pages/CatalogoPage.tsx`
- [ ] T029 [P] [US3] Update `frontend/src/components/PlayerTable.tsx` for football identity, responsive cards/table behavior, tabular credits, and unavailable fields
- [ ] T030 [P] [US3] Ensure ranking provenance uses only `RankingPlayer.origin` in `frontend/src/components/RankingResults.tsx`
- [ ] T031 [P] [US3] Explain active strategy roles and relative weights using existing response fields in `frontend/src/components/StrategyDisplay.tsx`
- [ ] T032 [US3] Refine the valuation strategy page and schedule context in `frontend/src/pages/EstrategiaPage.tsx`
- [ ] T033 [P] [US3] Add consistent unavailable/unknown provenance text to `frontend/src/components/BuyModal.tsx` and `frontend/src/components/SellModal.tsx`
- [ ] T034 [US3] Preserve the current quote and player-service boundaries in `frontend/src/services/playerService.ts` and `frontend/src/services/rankingService.ts`

**Checkpoint**: User Story 3 market context and provenance are complete without fabricated values.

---

## Phase 6: User Story 4 - Place orders and manage a portfolio (Priority: P1)

**Goal**: Deliver clear buy/sell flows and organized holdings, pending orders, and transaction history using existing server-authoritative rules.

**Independent Test**: Submit valid/invalid buy and sell orders, verify sell limits against holdings minus pending sells, confirm/cancel an order, and refresh holdings/pending/transactions without showing balance or benefit affordances.

- [ ] T035 [P] [US4] Refine the buy dialog operation label, unit price, quantity, tolerance, and estimated totals in `frontend/src/components/BuyModal.tsx`
- [ ] T036 [P] [US4] Refine the sell dialog and preserve available-holding validation in `frontend/src/components/SellModal.tsx`
- [ ] T037 [US4] Keep buy affordability deferred and remove any implication that estimated totals prove available credits in `frontend/src/components/BuyModal.tsx`
- [ ] T038 [P] [US4] Update pending-order presentation and add accessible cancellation confirmation in `frontend/src/components/OrderList.tsx`
- [ ] T039 [P] [US4] Add distinct Spanish holding, valuation, and unavailable identity states in `frontend/src/components/HoldingList.tsx`
- [ ] T040 [P] [US4] Improve transaction history readability and player-context presentation in `frontend/src/components/TransactionHistory.tsx`
- [ ] T041 [US4] Refresh players, holdings, pending orders, and strategy after successful operations in `frontend/src/pages/ComerciarPage.tsx`
- [ ] T042 [US4] Redesign portfolio sections for holdings, pending orders, and executed transactions in `frontend/src/pages/PortfolioPage.tsx`
- [ ] T043 [US4] Preserve existing integer quantity, tolerance, quote, cancellation, and sellable-token validation in `frontend/src/utils/orderValidation.ts`

**Checkpoint**: User Story 4 trading and portfolio flows are complete and server-authoritative.

---

## Phase 7: User Story 5 - Join and participate in the market (Priority: P2)

**Goal**: Align auth and supported invitation submission while avoiding unsupported invitation status and benefit claims.

**Independent Test**: Review login/register Spanish feedback and successful navigation, then submit an eligible invitation and verify only supported eligibility/submission results are shown.

- [ ] T044 [P] [US5] Align login presentation and market identity with the public layout in `frontend/src/pages/LoginPage.tsx`
- [ ] T045 [P] [US5] Align registration presentation and Spanish validation feedback in `frontend/src/pages/RegisterPage.tsx`
- [ ] T046 [P] [US5] Improve accessible field labels, validation alerts, loading, and server feedback in `frontend/src/components/AuthForm.tsx`
- [ ] T047 [P] [US5] Redesign supported invitation email submission and eligibility feedback in `frontend/src/pages/ReferidosPage.tsx`
- [ ] T048 [US5] Remove unsupported invitation-status, benefit-applied, and purchase-benefit claims from `frontend/src/pages/ReferidosPage.tsx` and `frontend/src/services/invitationService.ts`

**Checkpoint**: User Story 5 auth and supported invitation submission are complete.

---

## Phase 8: User Story 6 - Use a resilient, accessible market interface (Priority: P2)

**Goal**: Provide predictable Spanish loading, empty, error, keyboard, contrast, and responsive behavior across every journey.

**Independent Test**: Trigger loading/empty/error states, complete keyboard navigation at 320 px and 1440 px, retry recoverable requests, and verify no page-level horizontal overflow.

- [ ] T049 [P] [US6] Audit and add loading skeletons for ranking and catalog views in `frontend/src/components/FeedbackState.tsx`, `frontend/src/pages/RankingPage.tsx`, and `frontend/src/components/PlayerTable.tsx`
- [ ] T050 [P] [US6] Add relevant empty-state actions for ranking, catalog, portfolio, and invitation journeys across `frontend/src/pages/RankingPage.tsx`, `frontend/src/pages/CatalogoPage.tsx`, `frontend/src/pages/PortfolioPage.tsx`, and `frontend/src/pages/ReferidosPage.tsx`
- [ ] T051 [P] [US6] Standardize Spanish request and business feedback via `frontend/src/api/client.ts` and `frontend/src/utils/errorMapper.ts`
- [ ] T052 [P] [US6] Audit labels, associated errors, dialog semantics, keyboard focus, and color-plus-text indicators across `frontend/src/components/` and `frontend/src/pages/`
- [ ] T053 [P] [US6] Verify all `320 px` layouts switch cards/navigation/forms before tables and avoid horizontal overflow in `frontend/src/components/`, `frontend/src/pages/`, and `frontend/src/index.css`
- [ ] T054 [US6] Preserve cancellable ranking and catalog requests and abort stale responses in `frontend/src/pages/RankingPage.tsx` and `frontend/src/pages/CatalogoPage.tsx`
- [ ] T055 [US6] Add tabular-number and high-contrast status conventions consistently in `frontend/src/index.css` and `frontend/src/components/ui/`

**Checkpoint**: User Story 6 accessibility and resilience behaviors are complete.

---

## Phase 9: Polish & Cross-Cutting Concerns

**Purpose**: Final consistency checks and manual validation across all stories.

- [ ] T056 [P] Document the final public/protected route and ranking URL behavior in `frontend/specs/006-enhanced-frontend/quickstart.md`
- [ ] T057 [P] Remove unused presentation styles and isolate feature-specific composition in `frontend/src/components/` and `frontend/src/features/`
- [ ] T058 [P] Run `npm run lint` from `frontend/`
- [ ] T059 [P] Run `npm run typecheck` from `frontend/`
- [ ] T060 [P] Run `npm run build` from `frontend/`
- [ ] T061 Perform the responsive and keyboard manual browser pass at 320 px, intermediate width, and 1440 px
- [ ] T062 Perform the public/protected ranking, Back/Forward, filter, order, portfolio, auth, and invitation manual scenarios in `frontend/specs/006-enhanced-frontend/quickstart.md`
- [ ] T063 Review the final diff against `frontend/.specify/memory/constitution.md` and confirm no backend contract or new test-suite changes

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies; can start immediately.
- **Foundational (Phase 2)**: Depends on Setup completion; blocks every user story.
- **User Stories (Phases 3-8)**: Depend on Foundational completion. P1 stories should be delivered first where staffing is serial.
- **Polish (Phase 9)**: Depends on all selected user stories being complete.

### User Story Dependencies

- **User Story 1 (P1)**: No dependency on other stories after the foundation.
- **User Story 2 (P1)**: No dependency on US1; reuses shared layout primitives and can run independently.
- **User Story 3 (P1)**: Depends on shared UI primitives; may compose ranking/catalog/strategy data.
- **User Story 4 (P1)**: Depends on shared feedback and player/position primitives; preserves existing services and validation.
- **User Story 5 (P2)**: No dependency on P1 user stories for auth/invitation presentation.
- **User Story 6 (P2)**: Cross-cutting; apply after story phases have implemented their primary states.

### Within Each User Story

- Shared presentation primitives before story composition.
- URL/API state behavior before visual refinements.
- Loading, empty, and error states alongside implementation.
- Server-authoritative operations before dependent refresh behavior.
- Complete and manually validate one story before moving to lower priority work.

---

## Parallel Opportunities

- Setup: feature folders and UI primitives can be created in parallel after workspace confirmation.
- Foundational: colors, primitive components, feedback, and public layout can proceed in parallel.
- Ranking: filters, results/cards/table, pagination, and page composition have separate file ownership.
- Market: catalog table, player composition, strategy display, and quote-source presentation can proceed in parallel.
- Trading: buy, sell, holdings, pending orders, and transaction components can be changed independently.
- Auth/invitations: login, registration, auth form, and referral page changes can proceed in separate files.
- Polish: lint, typecheck, build, and documentation can run in parallel only after implementation changes settle.

---

## Parallel Example: User Story 1

```text
T012 Update PublicLayout
T013 Update Sidebar
T015 Improve ProfileMenu
T011 Update App routes
```

## Parallel Example: User Story 2

```text
T020 Update RankingFilters
T023 Update podium behavior
T024 Update RankingResults
T025 Update RankingPagination
```

## Parallel Example: User Story 4

```text
T035 Update BuyModal
T036 Update SellModal
T038 Update OrderList
T039 Update HoldingList
T040 Update TransactionHistory
```

---

## Implementation Strategy

### MVP First (User Story 1 through User Story 4)

1. Complete Phase 1: Setup.
2. Complete Phase 2: Foundational.
3. Complete Phase 3: US1 navigation.
4. Complete Phase 4: US2 public ranking.
5. Complete Phase 5: US3 market/valuation context.
6. Complete Phase 6: US4 trading and portfolio.
7. **STOP and VALIDATE**: run static/build checks and manual P1 scenarios.
8. Deploy/demo the MVP once P1 behavior is independently validated.

### Incremental Delivery

1. Add US5 auth and supported invitation submission.
2. Add US6 resilience and accessibility cross-cutting fixes.
3. Complete polish and quickstart manual validation.
4. Each increment reuses existing API services and leaves server contracts unchanged.

### Contract-Deferred Scope

- Do not implement a wallet context or live balance display.
- Do not add client affordability checks based on simulated/synthetic credits.
- Do not fabricate base provenance, invitation status, or purchase benefits.
- Defer these capabilities until approved API fields/endpoints exist.

---

## Notes

- [P] tasks = different files or independently mergeable work with no dependency on incomplete tasks.
- [Story] labels map tasks to `US1` through `US6`.
- Every user story should be independently completable and manually testable.
- Commit after each task or logical task group.
- Stop at each checkpoint to validate the story independently.
