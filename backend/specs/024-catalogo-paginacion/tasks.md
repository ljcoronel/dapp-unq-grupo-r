# Tasks: Paginacion del catalogo de jugadores

**Input**: Design documents from `/specs/024-catalogo-paginacion/`

**Prerequisites**: plan.md (required), spec.md (required), research.md, data-model.md, contracts/, quickstart.md

**Tests**: Incluye pruebas unitarias, MockMvc, JPA/PostgreSQL y arquitectura porque la constitucion exige validar caminos correctos y casos limite.

**Organization**: Las tareas se agrupan por historia de usuario para permitir implementacion y entrega independiente.

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Verificar el estado base y preparar el feature para implementacion.

- [X] T001 Ejecutar la suite base del backend con `backend/gradlew.bat test` y registrar fallos preexistentes.
- [X] T002 Revisar las clases existentes de jugador en `backend/app/src/main/java/com/dappunq/controller/PlayerControllerRest.java`, `backend/app/src/main/java/com/dappunq/service/PlayerServiceImpl.java` y `backend/app/src/main/java/com/dappunq/persistence/PlayerRepository.java`.
- [X] T003 [P] Revisar el contrato vigente y la coleccion existente en `docs/openapi.yaml` y `docs/postman/DappUNQ.postman_collection.json`.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Crear los tipos puros y compartidos necesarios antes de implementar cada historia.

**CRITICAL**: Ninguna historia de usuario puede comenzar hasta completar esta fase.

- [X] T004 Crear el modelo puro de filtros y validacion en `backend/app/src/main/java/com/dappunq/model/catalogo/FiltrosCatalogo.java`, con pagina mayor o igual a 1, limite entre 1 y 100, IDs positivos opcionales y posicion normalizada.
- [X] T005 Crear los modelos puros de pagina y elemento en `backend/app/src/main/java/com/dappunq/model/catalogo/PaginaCatalogo.java` y `backend/app/src/main/java/com/dappunq/model/catalogo/JugadorCatalogo.java`, preservando los atributos publicos actuales.
- [X] T006 [P] Crear el DTO HTTP `backend/app/src/main/java/com/dappunq/dto/PlayerPageResponse.java` con `items`, `page`, `limit`, `totalElements` y `totalPages`.
- [X] T007 [P] Crear el mapper HTTP `backend/app/src/main/java/com/dappunq/controller/mapper/PlayerDtoMapper.java` para convertir `PaginaCatalogo` en `PlayerPageResponse`.
- [X] T008 Extender `backend/app/src/main/java/com/dappunq/persistence/PlayerRepository.java` con soporte JPA para especificaciones, joins a liga/equipo y paginacion con conteo.
- [X] T009 Actualizar `backend/app/src/main/java/com/dappunq/exception/GlobalExceptionHandler.java` para distinguir errores de paginacion y IDs externos con HTTP 400 y preservar indisponibilidad del catalogo con HTTP 503.

**Checkpoint**: Fundacion lista; los modelos, el contrato del repositorio y el mapeo HTTP estan disponibles.

---

## Phase 3: User Story 1 - Recorrer el catalogo por paginas (Priority: P1) 🎯 MVP

**Goal**: Consultar `GET /players` por paginas 1-based con limite configurable y metadatos exactos.

**Independent Test**: Consultar sin parametros y con distintas paginas, comprobar defaults, totales, limite por pagina y recorrido sin omisiones ni duplicados con orden estable.

### Tests for User Story 1

- [X] T010 [P] [US1] Agregar pruebas unitarias de paginacion y orden estable en `backend/app/src/test/java/com/dappunq/service/PlayerServiceImplTest.java`.
- [X] T011 [P] [US1] Agregar pruebas MockMvc para defaults, pagina solicitada, catalogo vacio y pagina posterior a la ultima en `backend/app/src/test/java/com/dappunq/e2e/PlayerControllerE2ETest.java`.
- [X] T012 [P] [US1] Agregar una prueba JPA/PostgreSQL para conteo, corte de pagina y desempate por ID en `backend/app/src/test/java/com/dappunq/integration/PlayerRepositoryIntegrationTest.java`.

### Implementation for User Story 1

- [X] T013 [US1] Implementar la especificacion JPA sin filtros, el conteo, el corte paginado y el orden `name ASC, id ASC` en `backend/app/src/main/java/com/dappunq/persistence/PlayerRepository.java`.
- [X] T014 [US1] Agregar `consultar(FiltrosCatalogo)` al contrato `backend/app/src/main/java/com/dappunq/service/PlayerService.java` y devolver `PaginaCatalogo`.
- [X] T015 [US1] Implementar la consulta paginada y el calculo de `totalPages` en `backend/app/src/main/java/com/dappunq/service/PlayerServiceImpl.java`, conservando `findPlayer`.
- [X] T016 [US1] Reemplazar la respuesta plana de `GET /players` por parametros opcionales y `PlayerPageResponse` en `backend/app/src/main/java/com/dappunq/controller/PlayerControllerRest.java`.

**Checkpoint**: User Story 1 es funcional y puede validarse independientemente.

---

## Phase 4: User Story 2 - Filtrar el catalogo (Priority: P1)

**Goal**: Aplicar filtros opcionales por liga, equipo y posicion, individualmente o combinados con AND.

**Independent Test**: Consultar cada filtro y combinaciones, comprobar que todos los items cumplen todos los criterios y que el total corresponde al subconjunto antes de paginar.

### Tests for User Story 2

- [X] T017 [P] [US2] Agregar pruebas unitarias para IDs externos, posicion normalizada, filtros vacios y combinacion AND en `backend/app/src/test/java/com/dappunq/service/PlayerServiceImplTest.java`.
- [X] T018 [P] [US2] Agregar pruebas JPA/PostgreSQL para filtros individuales, combinados y sin interseccion en `backend/app/src/test/java/com/dappunq/integration/PlayerRepositoryIntegrationTest.java`.
- [X] T019 [P] [US2] Agregar pruebas MockMvc para league, team, position y filtros combinados en `backend/app/src/test/java/com/dappunq/e2e/PlayerControllerE2ETest.java`.

### Implementation for User Story 2

- [X] T020 [US2] Implementar filtros JPA por `LeagueEntity.externalId` y `TeamEntity.externalId`, y por posicion normalizada case-insensitive, en `backend/app/src/main/java/com/dappunq/persistence/PlayerRepository.java`.
- [X] T021 [US2] Integrar filtros normalizados y IDs externos en `backend/app/src/main/java/com/dappunq/service/PlayerServiceImpl.java` antes de obtener el conteo y la pagina.
- [X] T022 [US2] Vincular los parametros `league`, `team` y `position` al modelo `FiltrosCatalogo` en `backend/app/src/main/java/com/dappunq/controller/PlayerControllerRest.java`.
- [X] T023 [US2] Cargar `team` y `league` sin N+1 en la consulta paginada mediante EntityGraph o joins compatibles en `backend/app/src/main/java/com/dappunq/persistence/PlayerRepository.java`.

**Checkpoint**: User Stories 1 y 2 son funcionales independientemente y combinables.

---

## Phase 5: User Story 3 - Recibir resultados vacios o errores claros (Priority: P2)

**Goal**: Mantener respuestas vacias exitosas y rechazar entradas invalidas con mensajes claros sin cambiar rutas individuales ni el error de catalogo.

**Independent Test**: Consultar pagina posterior al total, catalogo vacio e inputs invalidos; comprobar 200 vacio o 400 descriptivo, mas comportamiento vigente de `GET /players/{id}`.

### Tests for User Story 3

- [X] T024 [P] [US3] Agregar pruebas unitarias para limites fuera de rango, pagina invalida e IDs no positivos o no numericos en `backend/app/src/test/java/com/dappunq/service/PlayerServiceImplTest.java`.
- [X] T025 [P] [US3] Agregar pruebas MockMvc para HTTP 400 de page, limit, league, team y formato de ErrorResponse en `backend/app/src/test/java/com/dappunq/e2e/PlayerControllerE2ETest.java`.
- [X] T026 [P] [US3] Agregar pruebas MockMvc para catalogo vacio, HTTP 503 de indisponibilidad y comportamiento intacto de `GET /players/{id}` en `backend/app/src/test/java/com/dappunq/e2e/PlayerControllerE2ETest.java`.
- [X] T027 [P] [US3] Agregar o ajustar una regla de arquitectura para verificar que los nuevos modelos catalogo no dependan de Spring/JPA ni DTOs en `backend/app/src/test/java/com/dappunq/architecture/ArchitectureRulesTest.java`.

### Implementation for User Story 3

- [X] T028 [US3] Normalizar valores vacios de filtros y rechazar tipos/rangos invalidos antes de consultar el repositorio en `backend/app/src/main/java/com/dappunq/model/catalogo/FiltrosCatalogo.java`.
- [X] T029 [US3] Manejar `MethodArgumentTypeMismatchException` y mensajes descriptivos de league/team/page/limit en `backend/app/src/main/java/com/dappunq/exception/GlobalExceptionHandler.java`.
- [X] T030 [US3] Mantener `getPlayer` e `InvalidPlayerIdException` sin modificaciones semanticas en `backend/app/src/main/java/com/dappunq/controller/PlayerControllerRest.java` y `backend/app/src/main/java/com/dappunq/service/PlayerServiceImpl.java`.
- [X] T031 [US3] Verificar que las respuestas sin coincidencias devuelvan `items=[]`, `totalElements=0` y `totalPages=0`, conservando page/limit solicitados en `backend/app/src/main/java/com/dappunq/service/PlayerServiceImpl.java`.

**Checkpoint**: Las tres historias estan implementadas y pueden validarse por separado.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Completar contrato, documentacion, rendimiento medible y quality gates.

- [X] T032 [P] Actualizar el path `/players`, sus parametros y el esquema paginado en `docs/openapi.yaml`, incluyendo HTTP 400 y HTTP 503.
- [X] T033 [P] Sincronizar el extracto de diseno `backend/specs/024-catalogo-paginacion/contracts/players-api.yaml` con el contrato central actualizado en `docs/openapi.yaml`.
- [X] T034 [P] Actualizar la solicitud `GET /players` y sus variables de paginacion/filtros en `docs/postman/DappUNQ.postman_collection.json`.
- [X] T035 Medir `EXPLAIN (ANALYZE, BUFFERS)` con datos representativos y modificar `backend/app/src/main/resources/schema.sql` solo si los planes justifican un indice funcional o de orden.
- [X] T036 Ejecutar las pruebas indicadas en `backend/specs/024-catalogo-paginacion/quickstart.md`, incluyendo las suites de service, integracion, e2e y arquitectura.
- [X] T037 [P] Verificar con Gradle que la compilacion y el arranque local del backend siguen funcionando desde `backend/`.
- [X] T038 Revisar el diff final para confirmar que scraping, ranking y `GET /players/{id}` conservan su comportamiento vigente.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Sin dependencias; puede comenzar inmediatamente.
- **Foundational (Phase 2)**: Depende de Setup y bloquea todas las historias.
- **User Stories (Phase 3+)**: Dependen de Foundational.
  - US1 (P1) puede entregarse como MVP.
  - US2 (P1) integra la consulta paginada de US1.
  - US3 (P2) aplica validacion y casos limite sobre los incrementos anteriores.
- **Polish (Phase 6)**: Depende de todas las historias seleccionadas.

### User Story Dependencies

- **US1**: Sin dependencias entre historias; requiere Foundational.
- **US2**: Requiere Foundational y reutiliza la consulta paginada de US1.
- **US3**: Requiere Foundational y puede comenzar despues de que existan los parametros de US1/US2.

### Within Each User Story

- Las pruebas se agregan antes de la implementacion correspondiente.
- Modelos puros antes de servicios.
- Servicios antes de endpoints.
- Repositorio y consulta antes de validacion end-to-end.
- Cada historia debe completar su checkpoint antes de pasar a la siguiente.

---

## Parallel Opportunities

- T003 puede ejecutarse en paralelo con la revision inicial.
- T006 y T007 pueden ejecutarse en paralelo dentro de Foundational.
- Las pruebas T010-T012 pueden ejecutarse en paralelo.
- Las pruebas T017-T019 pueden ejecutarse en paralelo.
- Las pruebas T024-T027 pueden ejecutarse en paralelo.
- T032-T034 pueden ejecutarse en paralelo para actualizar contratos.

---

## Parallel Example: User Story 1

```text
T010 [P] [US1] Pruebas unitarias de pagina y orden
T011 [P] [US1] Pruebas MockMvc de defaults y recorrido
T012 [P] [US1] Pruebas JPA/PostgreSQL de conteo y desempate
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Completar Phase 1: Setup.
2. Completar Phase 2: Foundational.
3. Completar Phase 3: US1.
4. **STOP y VALIDAR**: ejecutar las pruebas US1 y recorrer paginas reales.
5. Entregar/demo el MVP si la validacion pasa.

### Incremental Delivery

1. Completar Setup + Foundational.
2. Agregar US1 y validar paginacion.
3. Agregar US2 y validar filtros combinados.
4. Agregar US3 y validar vacios, errores y preservacion de rutas existentes.
5. Completar Polish y ejecutar la suite completa.

### Parallel Team Strategy

1. El equipo comparte Setup y Foundational.
2. Tras Foundational, un desarrollador implementa US1, otro prepara las pruebas US2 y otro prepara US3.
3. Integrar las historias respetando el orden P1 -> P1 -> P2 y ejecutar checkpoints.

---

## Notes

- [P] identifica tareas que pueden ejecutarse en archivos distintos sin dependencias abiertas.
- [US1], [US2] y [US3] aparecen solo en tareas de sus respectivas historias.
- Todos los paths son exactos y ejecutables desde la raiz del monorepo.
