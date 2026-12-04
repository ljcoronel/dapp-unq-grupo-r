---

description: "Task list for advanced business metrics"
---

# Tasks: Métricas de negocio ampliadas

**Input**: Design documents from `/backend/specs/021-metricas-avanzadas/`

**Prerequisites**: [plan.md](./plan.md), [spec.md](./spec.md), [research.md](./research.md), [data-model.md](./data-model.md), [contracts/actuator-metrics.md](./contracts/actuator-metrics.md), [quickstart.md](./quickstart.md)

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Confirm the existing backend feature structure and validation inputs.

- [x] T001 Review the implementation plan and architecture constraints in backend/specs/021-metricas-avanzadas/plan.md
- [x] T002 Review the existing order persistence and metric instrumentation surfaces in backend/app/src/main/java/com/dappunq/persistence/order/ and backend/app/src/main/java/com/dappunq/config/MetricsConfig.java
- [x] T003 [P] Confirm the Actuator and aspect test locations in backend/app/src/test/java/com/dappunq/e2e/ActuatorMetricsE2ETest.java and backend/app/src/test/java/com/dappunq/aspect/EndpointAuditAspectTest.java

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Add the shared read-only persistence aggregates and metric registry scaffolding required by every user story.

**CRITICAL**: No user story implementation can begin until this phase is complete.

- [x] T004 Add read-only aggregate queries for executed purchases in backend/app/src/main/java/com/dappunq/persistence/order/JpaOrdenEntityRepository.java
- [x] T005 Expose transaction count, traded-token count and traded-volume aggregate methods through backend/app/src/main/java/com/dappunq/persistence/order/OrdenRepository.java
- [x] T006 Implement the aggregate delegation and empty-history zero handling in backend/app/src/main/java/com/dappunq/persistence/order/OrdenRepositoryImpl.java
- [x] T007 Inject OrdenRepository and register the shared MeterRegistry scaffolding in backend/app/src/main/java/com/dappunq/config/MetricsConfig.java

**Checkpoint**: Shared persistence and registry infrastructure is ready for the user stories.

---

## Phase 3: User Story 1 - Supervisar la actividad liquidada del mercado (Priority: P1) 🎯 MVP

**Goal**: Expose three historical Gauge values that count completed purchases once and preserve exact traded units and decimal volume.

**Independent Test**: Persist known executed, pending, cancelled and rejected orders; verify zero for no history, exact counts/tokens/volume for executed purchase rows, exclusion of non-purchase or non-executed rows, and recovery after recreating the application context.

### Tests for User Story 1

- [x] T008 [P] [US1] Add unit tests for Gauge values, empty history and decimal volume conversion in backend/app/src/test/java/com/dappunq/config/MetricsConfigTest.java
- [x] T009 [P] [US1] Add PostgreSQL/Testcontainers integration coverage for executed purchases, excluded states, superuser liquidity and historical recovery in backend/app/src/test/java/com/dappunq/integration/order/OrderMetricsIntegrationTest.java

### Implementation for User Story 1

- [x] T010 [US1] Register dapp.market.transactions.total in backend/app/src/main/java/com/dappunq/config/MetricsConfig.java with transactions unit and a clear description
- [x] T011 [US1] Register dapp.market.tokens.traded.total in backend/app/src/main/java/com/dappunq/config/MetricsConfig.java with tokens unit and a clear description
- [x] T012 [US1] Register dapp.market.volume.traded.total in backend/app/src/main/java/com/dappunq/config/MetricsConfig.java with credits unit, BigDecimal aggregation and only final double conversion for Micrometer
- [x] T013 [US1] Verify that only EstadoOrden.EJECUTADA and TipoOperacionOrden.COMPRA rows contribute to the three historical aggregates

**Checkpoint**: User Story 1 is independently functional and reflects persisted executed purchase history.

---

## Phase 4: User Story 2 - Observar las ejecuciones del scraping (Priority: P1)

**Goal**: Maintain a per-instance Counter that increases exactly once when POST /quotes/scrape reaches the effective scrape method.

**Independent Test**: Start a new instance and verify zero; invoke scrape with and without a subsequent external failure; verify exactly one increment on effective method entry and no increment for validation or other routes.

### Tests for User Story 2

- [x] T014 [P] [US2] Add aspect unit tests for effective scrape entry, downstream failure and unrelated routes in backend/app/src/test/java/com/dappunq/aspect/EndpointAuditAspectTest.java
- [x] T015 [P] [US2] Add public scraping E2E coverage for success, downstream failure and invalid requests in backend/app/src/test/java/com/dappunq/e2e/ScrapingApiKeyE2ETest.java

### Implementation for User Story 2

- [x] T016 [US2] Register dapp.scraping.executions.total Counter with executions unit in backend/app/src/main/java/com/dappunq/config/MetricsConfig.java
- [x] T017 [US2] Inject the scraping Counter into backend/app/src/main/java/com/dappunq/aspect/EndpointAuditAspect.java
- [x] T018 [US2] Increment the Counter exactly once before proceed only for QuoteControllerRest.scrape and POST /quotes/scrape in backend/app/src/main/java/com/dappunq/aspect/EndpointAuditAspect.java

**Checkpoint**: User Story 2 is independently functional and the Counter remains incremented even after a downstream scraping failure.

---

## Phase 5: User Story 3 - Consultar métricas sin alterar la seguridad (Priority: P1)

**Goal**: Expose identifiable, described and unit-labelled metrics through existing Actuator channels while preserving public/protected access rules.

**Independent Test**: Read health and Prometheus without JWT; confirm metrics catalog/detail require JWT; invoke public scrape without credentials; verify Prometheus and Actuator names, descriptions, units and values.

### Tests for User Story 3

- [x] T019 [P] [US3] Extend Actuator/Prometheus MockMvc coverage for public health and export, protected catalog/detail and public scrape in backend/app/src/test/java/com/dappunq/e2e/ActuatorMetricsE2ETest.java
- [x] T020 [P] [US3] Add metric contract tests for names, normalized Prometheus names, HELP/TYPE, descriptions and units in backend/app/src/test/java/com/dappunq/contract/ActuatorMetricsContractTest.java

### Implementation for User Story 3

- [x] T021 [US3] Verify and document the Prometheus normalization of all four metric names in backend/specs/021-metricas-avanzadas/contracts/actuator-metrics.md
- [x] T022 [US3] Preserve public health and Prometheus access and JWT-protected metrics access without modifying backend/app/src/main/java/com/dappunq/security/SecurityConfig.java
- [x] T023 [US3] Verify that business routes and POST /quotes/scrape keep their existing HTTP responses and authentication rules

**Checkpoint**: All user stories are observable through the existing channels with the original security boundaries.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Complete constitutional quality gates and feature documentation.

- [x] T024 [P] Run focused Unit and integration tests for MetricsConfig and order aggregates in backend/app/src/test/java/com/dappunq/config/ and backend/app/src/test/java/com/dappunq/integration/order/
- [x] T025 [P] Run focused E2E and aspect tests in backend/app/src/test/java/com/dappunq/e2e/ and backend/app/src/test/java/com/dappunq/aspect/
- [x] T026 Run ArchitectureRulesTest and confirm production code architecture and package conventions in backend/app/src/test/java/com/dappunq/architecture/ArchitectureRulesTest.java
- [x] T027 Verify that no model, service, controller, scraper or security source file in the excluded scope was changed
- [x] T028 Update backend/specs/021-metricas-avanzadas/quickstart.md with the final executable validation commands and observed metric behavior
- [x] T029 Run the complete backend verification from backend/ using .\gradlew test

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies; can start immediately.
- **Foundational (Phase 2)**: Depends on Setup completion and blocks all user stories.
- **User Stories (Phase 3+)**: Depend on Foundational completion. They may proceed in parallel after the checkpoint.
- **Polish (Phase 6)**: Depends on all three user stories being complete.

### User Story Dependencies

- **User Story 1 (P1)**: Independent; MVP scope.
- **User Story 2 (P1)**: Independent of market Gauge implementation but shares MetricsConfig and MeterRegistry infrastructure.
- **User Story 3 (P1)**: Independent for implementation but validates the outputs and access rules produced by User Stories 1 and 2.

### Within Each User Story

- Write tests before implementation where test tasks are included.
- Persistence foundations precede User Story 1 Gauge tasks.
- MeterRegistry foundations precede the User Story 2 Counter tasks.
- Contract and E2E verification follow implementation of the four meters.
- Each story checkpoint should pass before the next independent increment is considered complete.

---

## Parallel Opportunities

- T002 and T003 can run independently during Setup.
- T004, T005 and T006 must be completed in dependency order for the persistence layers.
- T008 and T009 can run in parallel within User Story 1.
- T014 and T015 can run in parallel within User Story 2.
- T019 and T020 can run in parallel within User Story 3.
- After Foundational completion, the three user-story phases can be assigned to separate developers.
- T024 and T025 can run in parallel during Polish before T026 and T029.

---

## Parallel Example: User Story 1

```text
T008 Add MetricsConfig Gauge unit tests
T009 Add PostgreSQL/Testcontainers order aggregate integration tests
T010-T013 Implement and verify the three market Gauges
```

---

## Parallel Example: User Story 2

```text
T014 Add EndpointAuditAspect unit tests
T015 Add public scraping E2E tests
T016-T018 Register and increment the scraping Counter
```

---

## Parallel Example: User Story 3

```text
T019 Add Actuator and security E2E coverage
T020 Add metric contract coverage
T021-T023 Preserve names, units and access boundaries
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup.
2. Complete Phase 2: Foundational.
3. Complete Phase 3: User Story 1.
4. Stop and validate historical counts, units and decimal volume independently.
5. Demonstrate the three market Gauges before adding the scraping and security validation work.

### Incremental Delivery

1. Complete Setup and Foundational.
2. Add User Story 1 and validate persisted market totals.
3. Add User Story 2 and validate per-instance scraping execution counting.
4. Add User Story 3 and validate observable channels and security boundaries.
5. Run architecture, contract and complete backend verification.

---

## Notes

- [P] tasks affect different files or independent validation work.
- [US1], [US2] and [US3] labels identify tasks belonging to a user-story phase.
- All descriptions include exact repository paths.
- No new metric entities, tables, domain calculations, order-service changes or external monitoring services are required.
