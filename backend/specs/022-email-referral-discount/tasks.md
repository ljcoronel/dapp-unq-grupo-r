# Tasks: Programa de invitacion con descuento

**Input**: Design documents from `backend/specs/022-email-referral-discount/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/invitations.openapi.yaml

**Tests**: The test tasks below cover domain rules, PostgreSQL persistence, HTTP behavior and settlement concurrency as required by the feature plan and quickstart.

**Organization**: Tasks are grouped by user story so each story can be implemented and validated independently.

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Prepare dependencies and configuration for invitations and email delivery.

- [X] T001 Add `spring-boot-starter-mail` and verify Java 25/Spring Boot dependencies in `backend/app/build.gradle`
- [X] T002 [P] Add SMTP host, port, credentials placeholders and timeout properties to `backend/app/src/main/resources/application.properties`
- [X] T003 [P] Add a sender abstraction and plain-text JavaMail adapter package under `backend/app/src/main/java/com/dappunq/adapter/`
- [X] T004 [P] Confirm the existing registration, order, repository and security conventions in `backend/app/src/main/java/com/dappunq/`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Create shared domain, persistence and validation primitives required by every user story.

**CRITICAL**: No user story work can begin until this phase is complete.

- [X] T005 Create invitation and benefit domain types in `backend/app/src/main/java/com/dappunq/model/invitacion/`
- [X] T006 [P] Create invitation and benefit exceptions in `backend/app/src/main/java/com/dappunq/model/invitacion/exception/`
- [X] T007 Create normalized email utility and duplicate-conflict handling in `backend/app/src/main/java/com/dappunq/model/invitacion/` and `backend/app/src/main/java/com/dappunq/exception/`
- [X] T008 [P] Create JPA invitation and benefit entities in `backend/app/src/main/java/com/dappunq/persistence/invitacion/`
- [X] T009 [P] Create invitation and benefit repositories plus pessimistic or conditional update queries in `backend/app/src/main/java/com/dappunq/persistence/invitacion/`
- [X] T010 [P] Create invitation and benefit persistence mappers in `backend/app/src/main/java/com/dappunq/persistence/invitacion/`
- [X] T011 [P] Extend `backend/app/src/main/java/com/dappunq/persistence/JpaUserEntityRepository.java` and `backend/app/src/main/java/com/dappunq/persistence/UserRepositoryImpl.java` with normalized email lookup support
- [X] T012 Create the invitation request DTO with trim and `@Email` validation in `backend/app/src/main/java/com/dappunq/dto/`
- [X] T013 [P] Add Spanish REST error handling for invalid input, forbidden access, not found, duplicate invitation and mail failure in `backend/app/src/main/java/com/dappunq/exception/`
- [X] T014 [P] Update centralized auditing coverage or masking conventions in `backend/app/src/main/java/com/dappunq/aspect/` so invitation email parameters are masked

**Checkpoint**: Shared domain and persistence primitives are ready for independent story implementation.

---

## Phase 3: User Story 1 - Invitar a una persona por correo electronico (Priority: P1) MVP

**Goal**: Allow an eligible authenticated inviter to send and persist a plain-text invitation without duplicate attribution.

**Independent Test**: A user with an executed purchase sends a valid email and receives `201` with one sent invitation and captured plain-text mail; invalid, ineligible, unauthorized and duplicate requests receive their specified errors.

### Tests for User Story 1

- [X] T015 [P] [US1] Add domain unit tests for invitation eligibility, normalization and state transitions in `backend/app/src/test/java/com/dappunq/unit/`
- [X] T016 [P] [US1] Add PostgreSQL Testcontainers repository tests for global email uniqueness and invitation state persistence in `backend/app/src/test/java/com/dappunq/integration/InvitationRepositoryIntegrationTest.java`
- [X] T017 [P] [US1] Add MockMvc end-to-end tests for success, invalid email, no executed purchase, wrong JWT user, duplicate email and sender failure in `backend/app/src/test/java/com/dappunq/e2e/InvitationControllerE2ETest.java`

### Implementation for User Story 1

- [X] T018 [P] [US1] Implement the rich invitation model and eligibility/state invariants in `backend/app/src/main/java/com/dappunq/model/invitacion/`
- [X] T019 [US1] Implement invitation persistence coordination in `backend/app/src/main/java/com/dappunq/service/InvitacionServiceImpl.java`
- [X] T020 [US1] Implement `POST /users/{invitadorId}/invite` and output mappings in `backend/app/src/main/java/com/dappunq/controller/InvitacionControllerRest.java`
- [X] T021 [US1] Implement a configurable plain-text mail sender that includes `http://localhost:5173/` in `backend/app/src/main/java/com/dappunq/adapter/`
- [X] T022 [US1] Add executed-purchase lookup and JWT owner validation to `backend/app/src/main/java/com/dappunq/service/InvitacionServiceImpl.java`
- [X] T023 [US1] Translate duplicate database constraints and mail sender failures to `409` and `502` in `backend/app/src/main/java/com/dappunq/service/InvitacionServiceImpl.java`

**Checkpoint**: User Story 1 works independently and the invitation remains non-canonical unless mail sending succeeds.

---

## Phase 4: User Story 2 - Registrarse y usar el descuento de invitado (Priority: P1)

**Goal**: Attribute a sent invitation to a newly registered account and consume the guest 5% benefit on the first executed purchase.

**Independent Test**: Registration with a normalized matching sent email creates exactly one link and guest benefit; sales or pending/cancelled orders do not consume it, and the first executed purchase pays 95% while the seller receives 100%.

### Tests for User Story 2

- [X] T024 [P] [US2] Add registration-attribution domain tests in `backend/app/src/test/java/com/dappunq/unit/`
- [X] T025 [P] [US2] Add MockMvc registration tests for normalized matching and unmatched email flows in `backend/app/src/test/java/com/dappunq/e2e/InvitationControllerE2ETest.java`
- [X] T026 [P] [US2] Add settlement integration tests for guest discount, pending and cancelled orders, sale-only activity and concurrent use in `backend/app/src/test/java/com/dappunq/integration/order/InvitationBenefitSettlementIntegrationTest.java`

### Implementation for User Story 2

- [X] T027 [P] [US2] Implement the invitation link and guest benefit creation rules in `backend/app/src/main/java/com/dappunq/model/invitacion/`
- [X] T028 [US2] Extend `backend/app/src/main/java/com/dappunq/service/AuthServiceImpl.java` to find sent invitations and link the new account transactionally during registration
- [X] T029 [US2] Extend `backend/app/src/main/java/com/dappunq/persistence/invitacion/` with sent-invitation lookup and one-time attribution updates
- [X] T030 [US2] Add an atomic oldest-available benefit lookup and consume operation in `backend/app/src/main/java/com/dappunq/persistence/invitacion/`
- [X] T031 [US2] Integrate guest discount consumption into `backend/app/src/main/java/com/dappunq/service/order/OrderSettlementService.java` and `backend/app/src/main/java/com/dappunq/service/order/OrderAssetService.java`
- [X] T032 [US2] Update settlement accounting so the buyer is charged 95% and the seller is credited 100% of the pre-discount amount in `backend/app/src/main/java/com/dappunq/service/order/OrderAssetService.java`
- [X] T033 [US2] Enable the inviter benefit after successful guest-purchase settlement in `backend/app/src/main/java/com/dappunq/service/order/OrderSettlementService.java`

**Checkpoint**: An invited account receives exactly one discount on its first executed purchase, and only after that settlement can the inviter benefit become available.

---

## Phase 5: User Story 3 - Obtener y usar el descuento de invitador (Priority: P2)

**Goal**: Grant and consume the inviter 5% benefit on the first executed purchase after the invited account's first executed purchase.

**Independent Test**: The inviter receives no benefit before the guest's first executed purchase and pays 95% on the next purchase that executes, even if another older pending purchase executes later.

### Tests for User Story 3

- [X] T034 [P] [US3] Add domain tests for inviter benefit availability and one-benefit-per-purchase ordering in `backend/app/src/test/java/com/dappunq/unit/`
- [X] T035 [P] [US3] Add MockMvc or service integration tests proving the inviter benefit is unavailable before the guest purchase and available afterward in `backend/app/src/test/java/com/dappunq/integration/InvitationBenefitSettlementIntegrationTest.java`
- [X] T036 [P] [US3] Add concurrent settlement tests proving one of two purchases consumes a single inviter benefit in `backend/app/src/test/java/com/dappunq/integration/InvitationBenefitSettlementIntegrationTest.java`

### Implementation for User Story 3

- [X] T037 [P] [US3] Implement inviter benefit creation and oldest-benefit selection in `backend/app/src/main/java/com/dappunq/model/invitacion/` and `backend/app/src/main/java/com/dappunq/persistence/invitacion/`
- [X] T038 [US3] Extend settlement to consume at most one available benefit per executed purchase in `backend/app/src/main/java/com/dappunq/service/order/OrderSettlementService.java`
- [X] T039 [US3] Preserve all remaining benefits for later purchases and record the consuming order atomically in `backend/app/src/main/java/com/dappunq/persistence/invitacion/`
- [X] T040 [US3] Verify seller identity and superuser seller do not prevent or alter discount settlement in `backend/app/src/main/java/com/dappunq/service/order/OrderAssetService.java`

**Checkpoint**: Both invitation benefits are independently enforceable and a simultaneous guest/inviter entitlement consumes at most one 5% discount.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Synchronize contracts, preserve quality gates and run feature-wide validation.

- [X] T041 [P] Merge the invitation contract into `docs/openapi.yaml` and `backend/app/src/main/resources/static/openapi.yaml`
- [X] T042 [P] Add invitation and registration examples to `docs/postman/DappUNQ.postman_collection.json`
- [X] T043 [P] Add SMTP environment documentation without credentials in `backend/app/src/main/resources/application.properties` and `backend/specs/022-email-referral-discount/quickstart.md`
- [X] T044 [P] Add architecture coverage for new domain, service, controller, repository and adapter naming conventions in `backend/app/src/test/java/com/dappunq/architecture/ArchitectureRulesTest.java`
- [X] T045 Run the invitation E2E and integration test selectors plus the local architecture suite in `backend/app/src/test/java/com/dappunq/`
- [X] T046 Run backend compilation and application startup validation from `backend/`
- [X] T047 Validate all three API documentation surfaces and Postman examples in `docs/openapi.yaml`, `backend/app/src/main/resources/static/openapi.yaml`, `backend/specs/022-email-referral-discount/contracts/invitations.openapi.yaml` and `docs/postman/DappUNQ.postman_collection.json`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies; starts immediately.
- **Foundational (Phase 2)**: Depends on Setup completion and blocks all user stories.
- **User Story 1 (Phase 3)**: Depends on Foundational; delivers the MVP.
- **User Story 2 (Phase 4)**: Depends on Foundational and should reuse the invitation model from US1.
- **User Story 3 (Phase 5)**: Depends on US2 settlement integration because it creates inviter benefits after guest purchase settlement.
- **Polish (Phase 6)**: Depends on all completed user stories.

### User Story Dependencies

- **US1**: Independent after Foundational.
- **US2**: Depends on US1 persistence/service primitives and uses US2 settlement integration.
- **US3**: Depends on US2 to trigger the inviter benefit after guest settlement.

### Within Each User Story

- Tests are written before implementation and must be observed failing.
- Domain models precede services and persistence coordination.
- Persistence repositories precede service and settlement integration.
- HTTP/controller work follows service behavior.
- One story checkpoint must pass before the next phase begins.

## Parallel Opportunities

- T002-T004 can run in parallel during Setup.
- T006-T014 can run in parallel after their base domain types are created.
- The US1 unit, integration and E2E test tasks T015-T017 can run in parallel.
- The US2 unit, registration E2E and settlement integration test tasks T024-T026 can run in parallel.
- The US3 domain and integration test tasks T034-T036 can run in parallel.
- The documentation tasks T041-T044 can run in parallel.

## Parallel Example: User Story 1

```text
T015 Unit tests for invitation model
T016 PostgreSQL repository integration tests
T017 MockMvc invitation endpoint E2E tests
T018 Invitation domain model
T021 Plain-text mail adapter
```

## Parallel Example: User Story 2

```text
T024 Registration attribution unit tests
T025 Registration E2E tests
T026 Settlement integration tests
T027 Invitation-link and guest-benefit domain rules
T029 Sent-invitation persistence lookup
```

## Parallel Example: User Story 3

```text
T034 Inviter benefit domain tests
T035 Inviter availability integration tests
T036 Concurrent settlement integration tests
T037 Inviter benefit domain/persistence implementation
T040 Superuser/seller settlement verification
```

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup.
2. Complete Phase 2: Foundational.
3. Complete Phase 3: User Story 1.
4. Stop and validate invitation eligibility, mail capture and duplicate behavior independently.
5. Deploy/demo US1 only if ready.

### Incremental Delivery

1. Complete Setup and Foundational.
2. Deliver User Story 1 as the invitation MVP.
3. Add User Story 2 for attribution and guest discount settlement.
4. Add User Story 3 for inviter reward settlement.
5. Complete contract synchronization and final quality gates.

### Team Parallel Strategy

1. One developer completes Setup and shared domain/persistence foundations.
2. After Foundation, Developer A implements US1, Developer B prepares US2 registration/settlement tests, and Developer C prepares US3 concurrency tests.
3. Integrate US2 after US1 primitives are stable, then integrate US3 through the shared settlement transaction.

## Notes

- [P] tasks use different files or have no dependency on incomplete tasks.
- [Story] labels appear only in user story phases.
- Every task includes an exact repository path.
- Commit after each task or logical group.
- Stop at each checkpoint and run the relevant independent test set.

## Phase 7: Convergence

- [X] T048 Add PostgreSQL repository and MockMvc E2E tests for invitation eligibility, normalization, duplicate handling, mail failure, JWT ownership and sent-invitation persistence per FR-001–FR-003 and US1/AC1–US1/AC3 (partial)
- [X] T049 Add registration-attribution and settlement integration tests for normalized email matching, guest benefit consumption, pending/cancelled orders, sale-only activity and concurrent use per FR-004–FR-007 and FR-011–FR-012 (partial)
- [X] T050 Add inviter-benefit availability, oldest-benefit ordering and concurrent settlement tests for next executed purchase behavior per FR-008–FR-010 and FR-014 (partial)
- [X] T051 Add and run feature-specific invitation repository, E2E and settlement test selectors as the T045 validation gate per US1, US2 and US3 (partial)
