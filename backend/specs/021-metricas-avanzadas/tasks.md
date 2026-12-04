# Tasks: Métricas de negocio ampliadas

**Input**: Design documents from `/backend/specs/021-metricas-avanzadas/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2, US3)
- Include exact file paths in descriptions

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Confirm and prepare the existing backend for the feature

- [ ] T001 Review the implementation plan and existing matching/settlement flow in `backend/specs/021-metricas-avanzadas/plan.md` and `backend/app/src/main/java/com/dappunq/service/order/`
- [ ] T002 Review the observability contract and existing security configuration in `backend/specs/021-metricas-avanzadas/contracts/actuator-metrics.md` and `backend/app/src/main/java/com/dappunq/security/SecurityConfig.java`
- [ ] T003 Confirm the baseline Testcontainers, MockMvc, Actuator, Micrometer, PostgreSQL, and ArchUnit configuration in `backend/app/build.gradle` and `backend/app/src/test/java/com/dappunq/`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Core persistence and model support that MUST be complete before ANY user story can be implemented

**CRITICAL**: No user story work can begin until this phase is complete

- [ ] T004 Add order-level invariants that permit settlement only for the complete order quantity in `backend/app/src/main/java/com/dappunq/model/order/Orden.java`
- [ ] T005 Create the immutable execution model for one fully settled transaction in `backend/app/src/main/java/com/dappunq/model/order/EjecucionLiquidada.java`
- [ ] T006 Create `EjecucionLiquidadaEntity` with JPA mappings and indexes in `backend/app/src/main/java/com/dappunq/persistence/order/EjecucionLiquidadaEntity.java`
- [ ] T007 [P] Create the execution repository interface in `backend/app/src/main/java/com/dappunq/persistence/order/EjecucionLiquidadaRepository.java`
- [ ] T008 [P] Create the Spring Data repository in `backend/app/src/main/java/com/dappunq/persistence/order/JpaEjecucionLiquidadaEntityRepository.java`
- [ ] T009 Implement complete-execution persistence and aggregate queries in `backend/app/src/main/java/com/dappunq/persistence/order/EjecucionLiquidadaRepositoryImpl.java`
- [ ] T010 Add the versioned historical backfill and marker for existing executed order pairs to `backend/app/src/main/resources/schema.sql`
- [ ] T011 Add baseline unit tests for full-quantity settlement and all-or-nothing invariants in `backend/app/src/test/java/com/dappunq/unit/order/OrdenLiquidacionTest.java`

**Checkpoint**: Foundation ready - fully settled transactions, aggregate queries, and all-or-nothing order invariants are available

---

## Phase 3: User Story 1 - Supervisar la actividad liquidada del mercado (Priority: P1) - MVP

**Goal**: Expose durable, historically reconstructed totals for transactions, transferred tokens, and monetary volume

**Independent Test**: Start with a known historical database, create pending/rejected/cancelled orders, execute complete transactions including superuser liquidity, and verify exactly one execution record and exact PostgreSQL aggregates per settled transaction. Confirm that insufficient counterpart quantity leaves the order pending with no transfer or metric change.

### Tests for User Story 1

- [ ] T012 [P] [US1] Add matching integration tests for complete execution and insufficient counterpart quantity in `backend/app/src/test/java/com/dappunq/integration/order/OrderMarketIntegrationTest.java`
- [ ] T013 [US1] Add integration tests for pending, cancelled, rejected, and superuser settlements in `backend/app/src/test/java/com/dappunq/integration/order/OrderMarketIntegrationTest.java`
- [ ] T014 [P] [US1] Add repository tests for count, token sum, decimal volume sum, empty history, and backfill in `backend/app/src/test/java/com/dappunq/integration/order/EjecucionLiquidadaRepositoryIntegrationTest.java`
- [ ] T015 [P] [US1] Add end-to-end order tests for complete liquidations and pending orders without sufficient counterpart quantity in `backend/app/src/test/java/com/dappunq/e2e/OrderManagementControllerE2ETest.java`

### Implementation for User Story 1

- [ ] T016 [US1] Update `OrderMatchingService.intentarCoincidencia` to settle only when the counterpart supports the complete order quantity and otherwise leave the order pending in `backend/app/src/main/java/com/dappunq/service/order/OrderMatchingService.java`
- [ ] T017 [US1] Update `OrderSettlementService.liquidar` to settle the complete order quantity at the execution price and atomically persist one execution in `backend/app/src/main/java/com/dappunq/service/order/OrderSettlementService.java`
- [ ] T018 [P] [US1] Update order persistence to save and lock complete-order settlement state consistently in `backend/app/src/main/java/com/dappunq/persistence/order/OrdenRepositoryImpl.java`
- [ ] T019 [US1] Integrate complete-execution persistence with asset reservation and settlement in `backend/app/src/main/java/com/dappunq/service/order/OrderAssetService.java`
- [ ] T020 [P] [US1] Add persistence methods for transaction count and `COALESCE` sums in `backend/app/src/main/java/com/dappunq/persistence/order/EjecucionLiquidadaRepository.java`
- [ ] T021 [US1] Register the transaction, tokens, and volume gauges in `backend/app/src/main/java/com/dappunq/config/MetricsConfig.java`
- [ ] T022 [US1] Preserve the three historical totals across application restarts through persisted complete-execution aggregation in `backend/app/src/main/resources/schema.sql`
- [ ] T023 [US1] Verify decimal volume calculation without extra rounding in `backend/app/src/test/java/com/dappunq/integration/order/EjecucionLiquidadaRepositoryIntegrationTest.java`

**Checkpoint**: User Story 1 is fully functional and independently testable

---

## Phase 4: User Story 2 - Observar las ejecuciones del scraping (Priority: P1)

**Goal**: Count effective starts of `POST /quotes/scrape` once per instance, independently of later scraping success or failure

**Independent Test**: Start a fresh instance, verify the scraping counter is zero, invoke `/quotes/scrape` with available and failing external sources, and verify exactly one increment for each effective start; restart and verify zero again.

### Tests for User Story 2

- [ ] T024 [P] [US2] Add unit tests for initial zero and one increment on successful and failed scraping starts in `backend/app/src/test/java/com/dappunq/aspect/EndpointAuditAspectTest.java`
- [ ] T025 [P] [US2] Add MockMvc tests proving public scraping and no increment for requests that do not reach the service in `backend/app/src/test/java/com/dappunq/e2e/ScrapingApiKeyE2ETest.java`
- [ ] T026 [P] [US2] Add integration tests verifying scraping failure does not revert the counter in `backend/app/src/test/java/com/dappunq/integration/WhoScoredScrapingServiceTest.java`

### Implementation for User Story 2

- [ ] T027 [US2] Register the `dapp.scraping.executions.total` Counter with an initial zero in `backend/app/src/main/java/com/dappunq/config/MetricsConfig.java`
- [ ] T028 [US2] Increment the scraping Counter from `EndpointAuditAspect` only when `POST /quotes/scrape` reaches method execution in `backend/app/src/main/java/com/dappunq/aspect/EndpointAuditAspect.java`
- [ ] T029 [US2] Ensure the counter remains instance-local and resets at new application startup in `backend/app/src/main/java/com/dappunq/config/MetricsConfig.java`

**Checkpoint**: User Stories 1 and 2 are independently functional

---

## Phase 5: User Story 3 - Consultar métricas sin alterar la seguridad (Priority: P1)

**Goal**: Publish the four metrics through the existing public and protected observability channels without changing JWT, API Key, scraping, or business route behavior

**Independent Test**: Read health and Prometheus without JWT, read metrics catalog/detail with and without JWT, invoke public scraping without credentials, and verify all four names, descriptions, units, and types in the real registry.

### Tests for User Story 3

- [ ] T030 [P] [US3] Extend E2E security tests for public Prometheus/health and protected metrics catalog/detail in `backend/app/src/test/java/com/dappunq/e2e/ActuatorMetricsE2ETest.java`
- [ ] T031 [P] [US3] Add tests for public scraping and unchanged protected business routes in `backend/app/src/test/java/com/dappunq/e2e/ScrapingApiKeyE2ETest.java`
- [ ] T032 [P] [US3] Add contract tests for normalized Prometheus names, HELP/TYPE, descriptions, and units in `backend/app/src/test/java/com/dappunq/e2e/ActuatorMetricsE2ETest.java`
- [ ] T033 [P] [US3] Verify the existing OpenAPI contract remains unchanged in `backend/app/src/test/java/com/dappunq/contract/OrdersOpenApiContractTest.java` and `backend/app/src/test/java/com/dappunq/contract/ScrapingOpenApiContractTest.java`

### Implementation for User Story 3

- [ ] T034 [US3] Add coherent descriptions and units to all gauges and the scraping Counter in `backend/app/src/main/java/com/dappunq/config/MetricsConfig.java`
- [ ] T035 [US3] Keep `/actuator/prometheus` and `/actuator/health` public and `/actuator/metrics` protected without changing `backend/app/src/main/java/com/dappunq/security/SecurityConfig.java`
- [ ] T036 [US3] Verify `POST /quotes/scrape` remains public and does not alter its HTTP result in `backend/app/src/main/java/com/dappunq/controller/QuoteControllerRest.java`
- [ ] T037 [US3] Document the four metric names, Prometheus names, types, units, and access rules in `backend/specs/021-metricas-avanzadas/contracts/actuator-metrics.md`
- [ ] T038 [US3] Update the observability Postman collection with public/protected metric checks and scraping in `backend/postman/observability.postman_collection.json`

**Checkpoint**: All user stories are independently functional and observability/security behavior is preserved

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Final quality, architecture, documentation, and delivery validation

- [ ] T039 [P] Add architecture tests for the execution persistence entity and repository suffixes in `backend/app/src/test/java/com/dappunq/architecture/ArchitectureRulesTest.java`
- [ ] T040 [P] Update feature documentation and quickstart verification steps in `backend/specs/021-metricas-avanzadas/quickstart.md`
- [ ] T041 [P] Add or update Postman examples for the final metric values in `backend/postman/observability.postman_collection.json`
- [ ] T042 Verify no technical infrastructure metrics or external Prometheus/Grafana deployment were introduced in `backend/app/src/main/java/com/dappunq/config/MetricsConfig.java`
- [ ] T043 Run the complete backend test suite, including ArchUnit and Testcontainers, with `backend/.` using `.\gradlew test`
- [ ] T044 Start the backend locally and validate public health/Prometheus, protected metrics catalog/detail, public scraping, and restart behavior from `backend/specs/021-metricas-avanzadas/quickstart.md`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies - can start immediately
- **Foundational (Phase 2)**: Depends on Setup completion - BLOCKS all user stories
- **User Stories (Phase 3+)**: Depend on Foundational completion
  - All three user stories can proceed in parallel after the foundation
  - Recommended priority order: US1 → US2 → US3
- **Polish (Phase 6)**: Depends on all desired user stories being complete

### User Story Dependencies

- **User Story 1 (P1)**: Can start after Foundational; no dependency on US2 or US3
- **User Story 2 (P1)**: Can start after Foundational; no dependency on US1
- **User Story 3 (P1)**: Depends on the metric registries from US1 and US2 to validate complete output

### Within Each User Story

- Tests must be written and observed failing before their corresponding implementation when tests are included
- Domain/model changes precede persistence implementations
- Persistence and matching precede gauge exposure
- Centralized aspect changes precede cross-channel security verification
- Story completion precedes moving to the next priority checkpoint

---

## Parallel Execution Examples

### Parallel Example: User Story 1

```text
T012 [P] [US1] Complete-execution and insufficient-liquidity integration tests
T014 [P] [US1] Repository aggregate/backfill tests
T015 [P] [US1] Complete settlement and pending-order E2E tests
T018 [P] [US1] Order persistence remaining-quantity update
T020 [P] [US1] Repository aggregate methods
```

### Parallel Example: User Story 2

```text
T024 [P] [US2] Aspect unit tests
T025 [P] [US2] Public scraping MockMvc tests
T026 [P] [US2] Scraping failure integration tests
```

### Parallel Example: User Story 3

```text
T030 [P] [US3] Actuator security E2E tests
T031 [P] [US3] Public scraping security tests
T032 [P] [US3] Prometheus contract tests
T033 [P] [US3] OpenAPI contract tests
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup
2. Complete Phase 2: Foundational
3. Complete Phase 3: User Story 1
4. Stop and validate historical, all-or-nothing, superuser, rejected/cancelled, and decimal-volume behavior independently
5. Deploy or demo the three durable transaction gauges

### Incremental Delivery

1. Complete Setup + Foundational
2. Add User Story 1 and validate persisted market totals
3. Add User Story 2 and validate instance-local scraping starts
4. Add User Story 3 and validate metric channels and security preservation
5. Complete polish and run the full quality gate

### Parallel Team Strategy

1. Team completes Setup + Foundational together
2. Once Foundational is complete:
   - Developer A: User Story 1
   - Developer B: User Story 2
   - Developer C: User Story 3
3. Integrate at each checkpoint and finish with the shared polish phase

---

## Notes

- [P] tasks affect different files or independent workstreams
- [Story] labels map implementation and tests to their traceable user story
- Every task is specific to a file or runnable command
- The full historical metric gauges come from persisted complete executions, not in-memory counters
- The scraping counter is instance-local and instrumented only through centralized AOP
