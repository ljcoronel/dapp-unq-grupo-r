# Tasks: Auditoría transversal de endpoints REST

**Input**: Design documents from `backend/specs/020-web-services/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, quickstart.md

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Prepare the backend module and logging dependencies required by the audit feature.

- [X] T001 Add `org.springframework.boot:spring-boot-starter-aspectj` to `backend/app/build.gradle`.
- [X] T002 [P] Create the audit source package directory `backend/app/src/main/java/com/dappunq/aspect/`.
- [X] T003 [P] Create the audit unit-test package directory `backend/app/src/test/java/com/dappunq/aspect/`.
- [X] T004 [P] Add the configurable `LOG_FILE` property to `backend/app/src/main/resources/application.properties`.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Implement the shared aspect skeleton and logging infrastructure that every user story depends on.

**CRITICAL**: No user story work can begin until this phase is complete.

- [X] T005 Create the central `EndpointAuditAspect` class with Spring `@Aspect`, `@Around`, and one global `@Pointcut` in `backend/app/src/main/java/com/dappunq/aspect/EndpointAuditAspect.java`.
- [X] T006 Implement monotonic start/end timing and `finally`-based advice execution in `backend/app/src/main/java/com/dappunq/aspect/EndpointAuditAspect.java`.
- [X] T007 Implement safe parameter collection and infrastructure-argument exclusions in `backend/app/src/main/java/com/dappunq/aspect/EndpointAuditAspect.java`.
- [X] T008 Implement recursive sensitive-value redaction for password, contraseña, token, jwt, apiKey, secret, and authorization keys in `backend/app/src/main/java/com/dappunq/aspect/EndpointAuditAspect.java`.
- [X] T009 Configure console and rolling physical-file appenders with 10 MB segments, daily rotation, UTF-8, and 14-day retention in `backend/app/src/main/resources/logback-spring.xml`.
- [X] T010 Add the existing HTTP and AOP architecture requirements to `backend/app/src/test/java/com/dappunq/architecture/ArchitectureRulesTest.java`.

**Checkpoint**: The aspect, parameter/redaction helpers, and log appenders are ready for all user stories.

---

## Phase 3: User Story 1 - Auditar operaciones autenticadas (Priority: P1) 🎯 MVP

**Goal**: Record authenticated endpoint executions with identity, operation, parameters, timestamp, and duration while preserving successful HTTP responses.

**Independent Test**: Invoke a protected endpoint with valid credentials and verify one log entry containing the authenticated principal, HTTP operation, parameters, ISO-8601 timestamp, and non-negative duration without a response change.

### Tests for User Story 1

- [X] T011 [P] [US1] Add unit coverage for authenticated and anonymous identities, five-field format, ISO-8601 timestamp, and non-negative duration in `backend/app/src/test/java/com/dappunq/aspect/EndpointAuditAspectTest.java`.
- [X] T012 [P] [US1] Add MockMvc coverage for a successful authenticated endpoint response and an audit entry in `backend/app/src/test/java/com/dappunq/e2e/EndpointAuditE2ETest.java`.

### Implementation for User Story 1

- [X] T013 [US1] Resolve the authenticated principal from `SecurityContextHolder` and emit `anonymous` only when no valid principal exists in `backend/app/src/main/java/com/dappunq/aspect/EndpointAuditAspect.java`.
- [X] T014 [US1] Resolve HTTP method and URI from `RequestContextHolder`, with controller class/method fallback, in `backend/app/src/main/java/com/dappunq/aspect/EndpointAuditAspect.java`.
- [X] T015 [US1] Format exactly `<timestamp, user, operación/metodo, parámetros, tiempoDeEjecucion>` for successful and exceptional invocations in `backend/app/src/main/java/com/dappunq/aspect/EndpointAuditAspect.java`.
- [X] T016 [US1] Preserve the original successful return value and HTTP response behavior in `backend/app/src/main/java/com/dappunq/aspect/EndpointAuditAspect.java`.

**Checkpoint**: User Story 1 is functional and testable independently as the MVP.

---

## Phase 4: User Story 2 - Registrar solicitudes públicas sin exponer credenciales (Priority: P1)

**Goal**: Label public operations as anonymous and redact passwords, tokens, Bearer credentials, and API keys at every nested parameter level.

**Independent Test**: Invoke public login and registration requests with sentinel secrets and verify `anonymous`, `***` redaction, no sentinel exposure, and unchanged HTTP responses.

### Tests for User Story 2

- [X] T017 [P] [US2] Add nested-object, list, map, path, query, and direct-argument redaction unit cases in `backend/app/src/test/java/com/dappunq/aspect/EndpointAuditAspectTest.java`.
- [X] T018 [P] [US2] Add MockMvc coverage for public login and registration requests containing sentinel passwords in `backend/app/src/test/java/com/dappunq/e2e/EndpointAuditE2ETest.java`.

### Implementation for User Story 2

- [X] T019 [US2] Represent public unauthenticated invocations explicitly as `anonymous` in `backend/app/src/main/java/com/dappunq/aspect/EndpointAuditAspect.java`.
- [X] T020 [US2] Recursively normalize key names and replace direct and nested sensitive values with `***` before serialization in `backend/app/src/main/java/com/dappunq/aspect/EndpointAuditAspect.java`.
- [X] T021 [US2] Exclude authorization headers and infrastructure arguments while retaining route, query, and body parameter readability in `backend/app/src/main/java/com/dappunq/aspect/EndpointAuditAspect.java`.
- [X] T022 [US2] Add public endpoint and secret non-disclosure assertions to `backend/app/src/test/java/com/dappunq/e2e/EndpointAuditE2ETest.java`.

**Checkpoint**: Public and protected invocations now use the same audit format with complete secret redaction.

---

## Phase 5: User Story 3 - Mantener trazabilidad de ejecuciones fallidas (Priority: P1)

**Goal**: Record failed endpoint executions and isolate serialization or file-writing failures from the original endpoint result.

**Independent Test**: Invoke an endpoint that throws during method execution, verify one audit entry with real elapsed duration and an unchanged HTTP error, then repeat with serialization/file failures and verify the same functional result.

### Tests for User Story 3

- [X] T023 [P] [US3] Add unit coverage for original exceptions, elapsed durations, serialization failures, and non-serializable arguments in `backend/app/src/test/java/com/dappunq/aspect/EndpointAuditAspectTest.java`.
- [X] T024 [P] [US3] Add MockMvc coverage for endpoint exceptions and unchanged error status/body in `backend/app/src/test/java/com/dappunq/e2e/EndpointAuditE2ETest.java`.
- [X] T025 [P] [US3] Add controlled appender and inaccessible-file resilience coverage to `backend/app/src/test/java/com/dappunq/e2e/EndpointAuditE2ETest.java`.

### Implementation for User Story 3

- [X] T026 [US3] Use `finally` audit emission with original `ProceedingJoinPoint` result or exception rethrow in `backend/app/src/main/java/com/dappunq/aspect/EndpointAuditAspect.java`.
- [X] T027 [US3] Catch serialization and logging failures, emit no original sensitive values, and preserve the endpoint result in `backend/app/src/main/java/com/dappunq/aspect/EndpointAuditAspect.java`.

**Checkpoint**: Successful and exceptional invocations are audited without changing the controller response or exception flow.

---

## Phase 6: User Story 4 - Cubrir endpoints presentes y futuros con una regla central (Priority: P1)

**Goal**: Cover every public REST method in the root controller package automatically while leaving subpackage helpers and pre-controller security rejections outside scope.

**Independent Test**: Verify existing root controllers are covered, a temporary root-package REST method is covered without individual configuration, subpackage methods are excluded, and 401/403 rejections produce no audit entry.

### Tests for User Story 4

- [X] T028 [P] [US4] Add unit or ArchUnit coverage for the single root-package `execution(public * com.dappunq.controller.*.*(..))` pointcut in `backend/app/src/test/java/com/dappunq/aspect/EndpointAuditAspectTest.java`.
- [X] T029 [P] [US4] Add MockMvc coverage proving a 401/403 rejection before controller invocation produces no audit entry in `backend/app/src/test/java/com/dappunq/e2e/EndpointAuditE2ETest.java`.
- [X] T030 [P] [US4] Add a temporary or test-only root-package REST controller and verify automatic coverage in `backend/app/src/test/java/com/dappunq/e2e/EndpointAuditE2ETest.java`.
- [X] T031 [P] [US4] Verify handlers and mappers in `com.dappunq.controller.handlers` and `com.dappunq.controller.mapper` remain outside the audit pointcut in `backend/app/src/test/java/com/dappunq/aspect/EndpointAuditAspectTest.java`.
- [X] T032 [US4] Extend `backend/app/src/test/java/com/dappunq/architecture/ArchitectureRulesTest.java` with centralized-AOP package and naming constraints when required by the implementation.

### Implementation for User Story 4

- [X] T033 [US4] Finalize the single global pointcut and exclude subpackage helpers and non-controller invocations in `backend/app/src/main/java/com/dappunq/aspect/EndpointAuditAspect.java`.
- [X] T034 [US4] Confirm the advice does not alter `backend/app/src/main/java/com/dappunq/security/SecurityConfig.java`, JWT filters, or API-key filters.

**Checkpoint**: All current and future root-package REST endpoints are covered by one centralized rule without security or helper-package interference.

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: Validate the complete feature and repository quality gates.

- [X] T035 [P] Add dedicated aspect validation tasks to `backend/specs/020-web-services/quickstart.md` only if manual output differs from the approved scenario.
- [X] T036 [P] Run the focused aspect and E2E tests with `backend/gradlew.bat :app:test --tests com.dappunq.aspect.EndpointAuditAspectTest --tests com.dappunq.e2e.EndpointAuditE2ETest`.
- [X] T037 Run the architecture suite with `backend/gradlew.bat :app:test --tests com.dappunq.architecture.ArchitectureRulesTest`.
- [X] T038 Run the complete backend test suite with `backend/gradlew.bat :app:test` and verify compilation and startup prerequisites.
- [X] T039 Verify `LOG_FILE` override and physical-file creation in `backend/app/src/main/resources/application.properties` and `backend/app/src/main/resources/logback-spring.xml`, including console visibility, daily/size rolling, and unchanged public/protected security behavior.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies; can start immediately.
- **Foundational (Phase 2)**: Depends on Setup completion and blocks every user story.
- **User Stories (Phase 3-6)**: Depend on Foundational completion.
  - All P1 stories can proceed in parallel after foundation if staffed.
  - Recommended delivery order remains US1 → US2 → US3 → US4.
- **Polish (Phase 7)**: Depends on all user stories being implemented.

### User Story Dependencies

- **US1**: Independent after the foundational phase.
- **US2**: Independent after the foundational phase; reuses the aspect and redaction foundation.
- **US3**: Independent after the foundational phase; reuses the aspect `Around`/`finally` foundation.
- **US4**: Independent after the foundational phase; reuses the global pointcut and existing security configuration.

### Within Each User Story

- Tests are written before implementation because the specification requires FR-015 automated coverage.
- Core advice behavior precedes story-specific assertions.
- Each story has a checkpoint and independent test criterion.

---

## Parallel Opportunities

- T002-T004 can run in parallel after T001.
- T005-T010 are mostly independent files or concerns, but T006-T008 should integrate in T005's aspect.
- US1 tests T011-T012 can run in parallel.
- US2 tests T017-T018 can run in parallel.
- US3 tests T023-T025 can run in parallel.
- US4 tests T028-T032 can run in parallel.
- The four P1 story implementation phases can proceed concurrently once Foundational is complete.

---

## Parallel Example: User Story 1

```text
Task: "T011 [US1] Add unit coverage for authenticated and anonymous identities in backend/app/src/test/java/com/dappunq/aspect/EndpointAuditAspectTest.java"
Task: "T012 [US1] Add MockMvc success-response coverage in backend/app/src/test/java/com/dappunq/e2e/EndpointAuditE2ETest.java"
```

---

## Parallel Example: User Story 2

```text
Task: "T017 [US2] Add nested redaction cases in backend/app/src/test/java/com/dappunq/aspect/EndpointAuditAspectTest.java"
Task: "T018 [US2] Add public login/register E2E coverage in backend/app/src/test/java/com/dappunq/e2e/EndpointAuditE2ETest.java"
```

---

## Parallel Example: User Story 3

```text
Task: "T023 [US3] Add exception and serialization unit cases in backend/app/src/test/java/com/dappunq/aspect/EndpointAuditAspectTest.java"
Task: "T024 [US3] Add endpoint-exception MockMvc coverage in backend/app/src/test/java/com/dappunq/e2e/EndpointAuditE2ETest.java"
Task: "T025 [US3] Add appender-failure MockMvc coverage in backend/app/src/test/java/com/dappunq/e2e/EndpointAuditE2ETest.java"
```

---

## Parallel Example: User Story 4

```text
Task: "T028 [US4] Add root-package pointcut coverage in backend/app/src/test/java/com/dappunq/aspect/EndpointAuditAspectTest.java"
Task: "T030 [US4] Add temporary root-controller coverage in backend/app/src/test/java/com/dappunq/e2e/EndpointAuditE2ETest.java"
Task: "T032 [US4] Add centralized-AOP architecture constraints in backend/app/src/test/java/com/dappunq/architecture/ArchitectureRulesTest.java"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup.
2. Complete Phase 2: Foundational.
3. Complete Phase 3: User Story 1.
4. Stop and validate the authenticated audit entry and unchanged successful HTTP response.

### Incremental Delivery

1. Complete Setup and Foundational.
2. Add US1 for authenticated success auditing.
3. Add US2 for public requests and secret redaction.
4. Add US3 for failures and logging resilience.
5. Add US4 for global package coverage and security preservation.
6. Complete Polish and run the full backend suite.

### Parallel Team Strategy

1. The team completes Setup and Foundational together.
2. After Phase 2, assign US1-US4 to separate developers.
3. Merge and run cross-story integration in Phase 7.

---

## Notes

- [P] tasks use different files or independent concerns and can run in parallel.
- [USx] labels map implementation and tests to a specific user story.
- The no-contracts decision means no Postman collection update or OpenAPI contract task is required.
- Rejections at 401/403 before controller dispatch are explicitly excluded from audit coverage.
