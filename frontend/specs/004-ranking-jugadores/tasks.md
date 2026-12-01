# Tasks: Ranking global de jugadores

**Input**: Design documents from `/specs/004-ranking-jugadores/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Tests**: No automated test tasks are included because the specification and implementation plan do not request a new test framework or test runner.

**Organization**: Tasks are grouped by user story to keep public ranking, filters, pagination and feedback independently executable and verifiable.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1-US4)
- Include exact file paths in descriptions

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Establish the feature contract and source files needed across the implementation.

- [ ] T001 Review existing ranking source and contract references in `docs/openapi.yaml`, `backend/app/src/main/java/com/dappunq/controller/PlayerControllerRest.java`, `backend/app/src/main/java/com/dappunq/dto/ranking/RankingPageResponse.java`, and `backend/app/src/main/java/com/dappunq/dto/ranking/RankingPlayerResponse.java`
- [ ] T002 [P] Confirm the existing frontend API, service and component conventions in `frontend/src/api/players.ts`, `frontend/src/services/playerService.ts`, `frontend/src/pages/CatalogoPage.tsx`, and `frontend/src/components/FeedbackState.tsx`
- [ ] T003 [P] Create the ranking view source placeholders in `frontend/src/pages/RankingPage.tsx`, `frontend/src/components/RankingBanner.tsx`, `frontend/src/components/RankingFilters.tsx`, `frontend/src/components/RankingResults.tsx`, `frontend/src/components/RankingPagination.tsx`, `frontend/src/api/ranking.ts`, and `frontend/src/services/rankingService.ts`
- [ ] T004 Record implementation assumptions and public-route scope in `frontend/specs/004-ranking-jugadores/quickstart.md` if they differ during execution

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Align contracts and create shared ranking types/services before any user story UI work.

**WARNING**: No user story work should begin until this phase is complete.

- [ ] T005 Align the public ranking operation in `docs/openapi.yaml` with `page`, `limit`, `league`, `team`, `position`, `RankingPageResponse`, and `RankingPlayerResponse`
- [ ] T006 [P] Align the served backend OpenAPI operation in `backend/app/src/main/resources/static/openapi.yaml`
- [ ] T007 Generate frontend API types from `docs/openapi.yaml` into `frontend/src/api/schema.d.ts` using `npm run generate:api`
- [ ] T008 Implement typed `GET /players/ranking` access in `frontend/src/api/ranking.ts`, including public query parameters and shared `requireApiData` handling
- [ ] T009 Implement ranking response models, filter catalog derivation from `GET /players`, and friendly request error mapping in `frontend/src/services/rankingService.ts`
- [ ] T010 [P] Add reusable URL parsing and normalization helpers for positive integer page values and non-empty league, team and position filters in `frontend/src/pages/RankingPage.tsx`

**Checkpoint**: Public API, types, services and URL normalization are ready for all user stories.

---

## Phase 3: User Story 1 - Consultar el ranking global (Priority: P1) - MVP

**Goal**: Deliver a public ranking view showing the weekly update notice and correctly ranked player rows.

**Independent Test**: Open `/ranking` with and without authentication, verify the exact weekly notice, descending value order, all six data fields, top-three emphasis and global empty state.

- [ ] T011 [P] [US1] Implement the permanent Argentina update banner in `frontend/src/components/RankingBanner.tsx`
- [ ] T012 [P] [US1] Implement the desktop table and mobile-adaptive ranked player presentation in `frontend/src/components/RankingResults.tsx`
- [ ] T013 [US1] Format and present player position, full name, league, team, field position and representative value in `frontend/src/components/RankingResults.tsx`
- [ ] T014 [US1] Apply subtle visual distinction to ordinal ranks #1, #2 and #3 in `frontend/src/components/RankingResults.tsx`
- [ ] T015 [US1] Load page 1 of 20 ranking rows from `frontend/src/services/rankingService.ts` and calculate visible ordinals as `((page - 1) * 20) + itemIndex + 1` in `frontend/src/pages/RankingPage.tsx`
- [ ] T016 [US1] Register `/ranking` as a public route outside `ProtectedRoute` and add the page header, banner and initial results in `frontend/src/App.tsx` and `frontend/src/pages/RankingPage.tsx`
- [ ] T017 [US1] Render the global empty state with the no-players message and weekly update reminder in `frontend/src/pages/RankingPage.tsx`

**Checkpoint**: User Story 1 is independently usable through `/ranking`, including the public route and all initial data states.

---

## Phase 4: User Story 4 - Entender los estados de la consulta (Priority: P1)

**Goal**: Show clear loading, error and empty feedback while keeping the ranking view recoverable.

**Independent Test**: Simulate pending, failed and empty ranking requests at desktop and 320 px widths and verify loading suppression, friendly error copy, retry, empty recovery and no horizontal overflow.

- [ ] T018 [P] [US4] Add a loading indicator and disable controls that can start duplicate ranking requests in `frontend/src/pages/RankingPage.tsx`
- [ ] T019 [P] [US4] Add an accessible friendly error state with a visible “Reintentar” action in `frontend/src/pages/RankingPage.tsx`
- [ ] T020 [P] [US4] Reuse or extend `frontend/src/components/FeedbackState.tsx` for loading, error and empty variants without exposing technical details
- [ ] T021 [US4] Keep `frontend/src/components/RankingBanner.tsx` visible during loading, success, filtered-empty, global-empty and error states
- [ ] T022 [US4] Adapt `frontend/src/components/RankingResults.tsx` and ranking controls to remain readable and usable at 320 px without broken horizontal overflow
- [ ] T023 [US4] Ensure `frontend/src/pages/RankingPage.tsx` distinguishes a global empty ranking from an empty filtered result and provides the applicable recovery action

**Checkpoint**: Loading, error and both empty states are independently usable and understandable on desktop and mobile.

---

## Phase 5: User Story 2 - Filtrar jugadores (Priority: P2)

**Goal**: Combine league, team and position filters while preserving shareable URL state.

**Independent Test**: Apply and combine filter selections, clear them, use browser history and open shared URLs, including invalid page values and no-match combinations.

- [ ] T024 [P] [US2] Build unique sorted league, team and position options from `GET /players` in `frontend/src/services/rankingService.ts`
- [ ] T025 [P] [US2] Implement the league, team and position controls and visible “Limpiar filtros” action in `frontend/src/components/RankingFilters.tsx`
- [ ] T026 [US2] Synchronize active filters and page in `frontend/src/pages/RankingPage.tsx` with the `league`, `team`, `position` and `page` query parameters
- [ ] T027 [US2] Reset to page 1, omit empty filter values and preserve all active values when filters change in `frontend/src/pages/RankingPage.tsx`
- [ ] T028 [US2] Replace invalid or non-positive URL page values with page 1 before issuing the ranking request in `frontend/src/pages/RankingPage.tsx`
- [ ] T029 [US2] Render a filtered no-results state with a visible “Limpiar filtros” recovery action in `frontend/src/pages/RankingPage.tsx`

**Checkpoint**: Filters, clearing, URL restoration and invalid-page normalization work independently of pagination controls.

---

## Phase 6: User Story 3 - Recorrer páginas del ranking (Priority: P2)

**Goal**: Navigate ranked pages in 20-result increments without losing filters or ordinal continuity.

**Independent Test**: Move forward and backward with and without filters, verify page 2 starts at #21, URL updates, boundary controls and focus movement.

- [ ] T030 [P] [US3] Implement previous/next pagination and current/total page information in `frontend/src/components/RankingPagination.tsx`
- [ ] T031 [US3] Disable “Anterior” on page 1 and “Siguiente” on the last page in `frontend/src/components/RankingPagination.tsx`
- [ ] T032 [US3] Preserve active filters while updating `page` in the URL in `frontend/src/pages/RankingPage.tsx`
- [ ] T033 [US3] Move visual focus to the ranking list start after a page change and keep the page summary visible in `frontend/src/pages/RankingPage.tsx`
- [ ] T034 [US3] Prevent duplicate pagination requests while loading and recalculate continuous ordinals from the current URL page in `frontend/src/pages/RankingPage.tsx`

**Checkpoint**: Pagination maintains filters, URL state, continuous ordinals and navigation boundaries.

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: Complete responsive and repository-level validation without adding dependencies.

- [ ] T035 [P] Run the manual public-route, URL-history, filters, pagination, state and 320 px validation scenarios in `frontend/specs/004-ranking-jugadores/quickstart.md`
- [ ] T036 [P] Run `npm run lint` from `frontend/`
- [ ] T037 [P] Run `npm run typecheck` from `frontend/`
- [ ] T038 Run `npm run build` from `frontend/`
- [ ] T039 Review `frontend/src/App.tsx`, ranking components and ranking services for responsive TailwindCSS, TypeScript, arrow-function and 2-space indentation compliance
- [ ] T040 Remove development-only logging, unreachable fallbacks and duplicate request paths from `frontend/src/pages/RankingPage.tsx`, `frontend/src/api/ranking.ts`, and `frontend/src/services/rankingService.ts`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies; can start immediately.
- **Foundational (Phase 2)**: Depends on Setup; blocks every user story.
- **User Story 1 (Phase 3)**: Depends on Foundational completion.
- **User Story 4 (Phase 4)**: Depends on Foundational and integrates with User Story 1 components.
- **User Story 2 (Phase 5)**: Depends on Foundational and should integrate with, but remain independently testable from, User Story 1.
- **User Story 3 (Phase 6)**: Depends on Foundational and should integrate with User Story 1 and User Story 2.
- **Polish (Phase 7)**: Depends on all desired user stories.

### User Story Dependencies

- **User Story 1 (P1)**: Independent after Foundation; establishes the public ranking page.
- **User Story 4 (P1)**: Depends on the ranking page/results shell from US1 for feedback presentation.
- **User Story 2 (P2)**: Reuses US1 result rendering but is independently verifiable with URL and filter scenarios.
- **User Story 3 (P2)**: Reuses US1 and US2 state; pagination should remain independently verifiable with and without filters.

### Within Each User Story

- Contract/models precede API and service tasks.
- Service tasks precede page/component integration.
- Core ranking rendering precedes state and navigation integration.
- Each story is complete before moving to the next priority only when its independent test criteria pass.

---

## Parallel Opportunities

- Setup tasks T002 and T003 can proceed in parallel after T001.
- Foundational contract tasks T006 and T010 can proceed in parallel with API work once T005 establishes the contract shape.
- US1 UI tasks T011 and T012 can proceed in parallel; T013-T017 integrate those components with the page.
- US4 feedback and responsive tasks T018-T022 can proceed in parallel once US1 establishes the page shell.
- US2 filter tasks T024 and T025 can proceed in parallel; URL integration follows in T026-T029.
- US3 pagination UI T030-T031 can proceed in parallel with URL/page integration analysis for T032-T034.
- Polish tasks T035-T037 can run in parallel after implementation; T038 follows the static checks.

## Parallel Example: User Story 1

```text
T011 Implement `frontend/src/components/RankingBanner.tsx`
T012 Implement `frontend/src/components/RankingResults.tsx`
T013-T017 Integrate banner, results and `/ranking` after T011-T012
```

## Parallel Example: User Story 2

```text
T024 Derive filter options in `frontend/src/services/rankingService.ts`
T025 Implement controls in `frontend/src/components/RankingFilters.tsx`
T026-T029 Integrate URL and recovery behavior in `frontend/src/pages/RankingPage.tsx`
```

## Parallel Example: User Story 3

```text
T030 Implement pagination in `frontend/src/components/RankingPagination.tsx`
T031 Implement boundary disabling in `frontend/src/components/RankingPagination.tsx`
T032-T034 Integrate URL, focus and duplicate-request prevention in `frontend/src/pages/RankingPage.tsx`
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup.
2. Complete Phase 2: Foundational.
3. Complete Phase 3: User Story 1.
4. Stop and validate US1 independently in `/ranking` with and without authentication.
5. Deploy or demo the public ranking view before filters and pagination enhancements.

### Incremental Delivery

1. Setup and Foundation establish the ranking contract and API.
2. Add User Story 1 for the public ranked listing.
3. Add User Story 4 for robust loading, error and empty feedback.
4. Add User Story 2 for shareable filters.
5. Add User Story 3 for paginated exploration.
6. Finish with static checks and quickstart validation.

### Parallel Team Strategy

1. One developer completes contract alignment and API/service foundations.
2. After Foundation, Developer A owns US1/US4 presentation and feedback.
3. Developer B owns US2 URL/filter behavior.
4. Developer C owns US3 pagination and focus behavior.
5. The team completes polish and manual validation together.

---

## Notes

- [P] tasks affect different files or have no dependency on incomplete tasks.
- [US1], [US2], [US3] and [US4] labels map tasks to spec.md user stories.
- Every implementation task includes an exact repository-relative file path.
- Commit after each task or logical group.
