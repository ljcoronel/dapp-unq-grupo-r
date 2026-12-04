# Tasks: Integrate ranking navigation

**Input**: Design documents from `/specs/005-integrate-ranking-navigation/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, with no dependency on an incomplete task)
- **[Story]**: Which user story this task belongs to (US1, US2, US3)
- Include exact file paths in descriptions

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Confirm the feature inputs and existing implementation before changing routes or navigation

- [ ] T001 Review the feature scope and constraints in `frontend/specs/005-integrate-ranking-navigation/plan.md` and `frontend/specs/005-integrate-ranking-navigation/spec.md`
- [ ] T002 Confirm the existing route, layout, navigation, auth, and ranking components described by `frontend/specs/005-integrate-ranking-navigation/research.md`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Establish the route and validation baseline that supports all ranking navigation stories

**CRITICAL**: Complete these tasks before implementation across the user stories

- [ ] T003 Run the existing baseline static checks with `npm run lint`, `npm run typecheck`, and `npm run build` from `frontend/package.json`
- [ ] T004 [P] Preserve `frontend/src/pages/RankingPage.tsx`, `frontend/src/components/Ranking*.tsx`, ranking services, API modules, and backend contracts as unchanged implementation sources

**Checkpoint**: Route/navigation changes can proceed without altering ranking domain logic or backend behavior

---

## Phase 3: User Story 1 - Open ranking from the application (Priority: P1) 🎯 MVP

**Goal**: Make the existing ranking discoverable inside the shared `/app` layout from Home and the main navigation

**Independent Test**: From `/app/catalogo`, select the ranking entry and verify `/app/ranking` renders with the shared sidebar; from another `/app` destination, use “Ranking” in the sidebar and verify active styling and a transition back to Home without a reload.

### Implementation for User Story 1

- [ ] T005 [US1] Add a protected nested `/app/ranking` route rendering `frontend/src/pages/RankingPage.tsx` inside `frontend/src/components/AppLayout.tsx` in `frontend/src/App.tsx`
- [ ] T006 [P] [US1] Add a visible “Ranking” destination and existing active `NavLink` styling in `frontend/src/components/Sidebar.tsx`
- [ ] T007 [P] [US1] Add a visible React Router ranking entry in `frontend/src/pages/CatalogoPage.tsx`
- [ ] T008 [US1] Verify `/app/ranking` remains inside the shared layout and that Home/sidebar destinations use SPA navigation in `frontend/src/App.tsx`, `frontend/src/components/AppLayout.tsx`, and `frontend/src/components/Sidebar.tsx`

**Checkpoint**: User Story 1 is complete and independently testable from Home and other `/app` destinations

---

## Phase 4: User Story 2 - Continue using a saved ranking URL (Priority: P2)

**Goal**: Redirect the legacy `/ranking` URL to `/app/ranking` without losing opaque query parameters

**Independent Test**: Open `/ranking?page=2&league=Premier%20League&tag=&tag=blue%2Fgreen&unknown=1` and verify replacement navigation to `/app/ranking` with the entire original query string retained.

### Implementation for User Story 2

- [ ] T009 [US2] Replace the standalone `/ranking` route with a declarative history-replacement redirect to `/app/ranking` in `frontend/src/App.tsx`
- [ ] T010 [US2] Append `location.search` unchanged to the `/app/ranking` redirect so repeated, blank, encoded, page, filter, and unknown parameters are preserved in `frontend/src/App.tsx`
- [ ] T011 [US2] Verify the redirect does not parse or reconstruct query parameters and that `/ranking` is replaced rather than added to browser history in `frontend/src/App.tsx`

**Checkpoint**: Legacy URLs resolve at `/app/ranking` with complete query-string preservation

---

## Phase 5: User Story 3 - Keep ranking state and access behavior (Priority: P3)

**Goal**: Preserve ranking state/history and inherit the existing `/app` authentication and presentation behavior

**Independent Test**: Change ranking filters and pages at `/app/ranking`, use browser Back/Forward, exercise loading/error/empty states and 320px layout, and verify unauthenticated deep links return to the ranking after sign-in.

### Implementation for User Story 3

- [ ] T012 [US3] Update `frontend/src/components/ProtectedRoute.tsx` to record the complete requested internal location in React Router state, including `pathname`, `search`, and optional `hash`
- [ ] T013 [US3] Update `frontend/src/pages/LoginPage.tsx` to return to the recorded requested location after successful sign-in and retain `/app/catalogo` when no location was recorded
- [ ] T014 [US3] Confirm `frontend/src/pages/RankingPage.tsx` remains URL-backed through `useSearchParams` and add no route-specific ranking state or API changes
- [ ] T015 [US3] Validate that existing filter, pagination, loading, error, empty, and responsive behavior remains available at `/app/ranking` using `frontend/specs/005-integrate-ranking-navigation/quickstart.md`

**Checkpoint**: `/app/ranking` has inherited access behavior and retains ranking state, history, feedback, and responsive presentation

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Complete static validation and manual acceptance checks across the integrated feature

- [ ] T016 [P] Run `npm run lint` from `frontend/` and resolve all lint failures caused by the route and navigation changes
- [ ] T017 [P] Run `npm run typecheck` from `frontend/` and resolve all TypeScript failures caused by the route and navigation changes
- [ ] T018 [P] Run `npm run build` from `frontend/` and confirm the production bundle succeeds
- [ ] T019 Verify desktop and 320px navigation, legacy redirect query preservation, ranking feedback states, and session return behavior from `frontend/specs/005-integrate-ranking-navigation/quickstart.md`
- [ ] T020 Verify browser Back/Forward across ranking filters, pagination, and `/app` destinations using `frontend/specs/005-integrate-ranking-navigation/quickstart.md`
- [ ] T021 Confirm no files under ranking API/service/components or backend contracts were changed and no backend endpoints or ranking presentation were redesigned

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies; can start immediately
- **Foundational (Phase 2)**: Depends on Setup completion; blocks all user stories
- **User Story 1 (Phase 3)**: Depends on the foundational baseline
- **User Story 2 (Phase 4)**: Depends on the foundational baseline; can proceed independently of User Story 1
- **User Story 3 (Phase 5)**: Depends on the foundational baseline; auth and login behavior can proceed independently of navigation entry changes
- **Polish (Phase 6)**: Depends on all desired user stories being complete

### User Story Dependencies

- **User Story 1 (P1)**: Independent; depends only on the shared `/app` layout and existing ranking page
- **User Story 2 (P2)**: Independent; only needs the legacy route and target pathname
- **User Story 3 (P3)**: Independent of the other stories except for using the existing protected `/app` route and ranking page

### Within Each User Story

- Complete route behavior before navigation entry work when they share `frontend/src/App.tsx`
- Complete sidebar and Home entry changes in parallel when file edits remain separate
- Complete protected-route state before login return integration
- Preserve existing ranking implementation before manual validation
- Story complete before moving to the next priority

### Parallel Opportunities

- T006 and T007 can run in parallel because they edit separate navigation files
- T016, T017, and T018 can run in parallel as separate static validation commands
- T012 and T014 can start in parallel, after which T013 integrates login return behavior
- Once the foundational phase completes, US1, US2, and US3 can be implemented in parallel if staffed

---

## Parallel Example: User Story 1

```text
Task: "T006 Add the active Ranking NavLink in frontend/src/components/Sidebar.tsx"
Task: "T007 Add the ranking Link in frontend/src/pages/CatalogoPage.tsx"
```

## Parallel Example: User Story 2

```text
Task: "T009 Replace the standalone ranking route in frontend/src/App.tsx"
Task: "T010 Preserve location.search unchanged in the same redirect implementation"
Task: "T011 Verify history replacement and opaque query preservation"
```

## Parallel Example: User Story 3

```text
Task: "T012 Preserve the complete requested location in frontend/src/components/ProtectedRoute.tsx"
Task: "T014 Confirm RankingPage remains URL-backed in frontend/src/pages/RankingPage.tsx"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup
2. Complete Phase 2: Foundational
3. Complete Phase 3: User Story 1
4. Stop and validate the `/app/catalogo` and sidebar Ranking entry independently
5. Deploy/demo if ready

### Incremental Delivery

1. Complete Setup and Foundational
2. Add User Story 1: ranking is discoverable inside `/app`
3. Add User Story 2: legacy `/ranking` URLs remain compatible
4. Add User Story 3: login return and ranking state/history remain preserved
5. Complete static and manual polish validation

### Parallel Team Strategy

1. Complete Setup and Foundational together
2. Developer A: User Story 1
3. Developer B: User Story 2
4. Developer C: User Story 3
5. Finish Polish and cross-cutting validation together

---

## Notes

- [P] tasks = different files or independent validation commands
- [US1], [US2], and [US3] labels map tasks to their specification stories
- No automated test tasks were added because the specification did not request them and the plan states no frontend test runner
- Manual validation comes from `frontend/specs/005-integrate-ranking-navigation/quickstart.md`
- Commit after each task or logical group
- Stop at each checkpoint to validate the relevant story independently
