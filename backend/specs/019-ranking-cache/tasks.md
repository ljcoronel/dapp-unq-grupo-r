# Tasks: Caché semanal del ranking

**Input**: Documentos de diseño de `/specs/019-ranking-cache/`

**Prerequisites**: plan.md (obligatorio), spec.md (obligatorio para historias de usuario), research.md, data-model.md, contracts/, quickstart.md

**Organization**: Las tareas están agrupadas por historia de usuario para permitir implementación y validación independientes.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Puede ejecutarse en paralelo (archivos distintos y sin dependencias pendientes)
- **[Story]**: Historia de usuario asociada: US1, US2 o US3
- Cada tarea incluye una ruta de archivo exacta

## Path Conventions

- Backend: `backend/app/src/main/java/com/dappunq/`, `backend/app/src/test/java/com/dappunq/`
- Recursos: `backend/app/src/main/resources/`
- Gradle: `backend/gradle/libs.versions.toml`, `backend/app/build.gradle`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Preparar las dependencias y configuración compartidas necesarias para JCache/Ehcache.

- [x] T001 Agregar aliases de Spring Cache, JCache y Ehcache al catálogo `backend/gradle/libs.versions.toml` y declarar las dependencias administradas en `backend/app/build.gradle`
- [x] T002 [P] Declarar Ehcache con clasificador `jakarta` mediante `variantOf(libs.ehcache) { classifier('jakarta') }` en `backend/app/build.gradle`
- [x] T003 Configurar `spring.cache.type=jcache` y `spring.cache.jcache.config=classpath:ehcache.xml` en `backend/app/src/main/resources/application.properties`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Crear la infraestructura reutilizable que bloquea la implementación de todas las historias.

**⚠️ CRITICAL**: Ninguna historia de usuario puede comenzar hasta completar esta fase.

- [x] T004 Crear la región `playersRankingCache` con clave `String`, valor `Object`, heap de 500 entradas y TTL de siete días en `backend/app/src/main/resources/ehcache.xml`
- [x] T005 [P] Crear `RankingCacheKeyGenerator` en `backend/app/src/main/java/com/dappunq/config/RankingCacheKeyGenerator.java` con componentes etiquetados y escape determinista para `pagina`, `limite`, `liga`, `equipo` y `posicion`
- [x] T006 [P] Crear `RankingCacheErrorHandler` en `backend/app/src/main/java/com/dappunq/config/RankingCacheErrorHandler.java` que registre fallos de get, put, evict y clear sin relanzarlos
- [x] T007 Crear `CacheConfig` en `backend/app/src/main/java/com/dappunq/config/CacheConfig.java` para habilitar caching, registrar el generador `rankingCacheKeyGenerator` y conectar `CachingConfigurer` con el error handler
- [x] T008 [P] Registrar `app.scheduling.zone` con el valor operativo vigente en `backend/app/src/main/resources/application.properties`
- [x] T009 Actualizar la política de prueba de caché para limpiar `playersRankingCache` antes y después de los casos con contexto Spring en `backend/app/src/test/java/com/dappunq/`
- [x] T010 Crear una nueva prueba de aislamiento y claves de caché en `backend/app/src/test/java/com/dappunq/integration/RankingCacheFoundationTest.java` sin modificar pruebas existentes

**Checkpoint**: Foundation ready - la caché JCache/Ehcache, las claves y el fallback compartido están disponibles.

---

## Phase 3: User Story 1 - Consultar el ranking desde caché (Priority: P1) 🎯 MVP

**Goal**: Responder consultas repetidas válidas desde memoria sin modificar el contrato REST ni recalcular desde persistencia.

**Independent Test**: Desde un contexto Spring con PostgreSQL o repositorio controlado, repetir una consulta idéntica y verificar un único acceso persistente; cambiar una combinación de filtros/paginación debe producir una entrada independiente y una página vacía válida debe conservarse.

### Tests for User Story 1

- [x] T011 [P] [US1] Crear pruebas de hit, miss, combinación independiente y lista vacía mediante proxy Spring en `backend/app/src/test/java/com/dappunq/service/RankingCacheServiceTest.java`
- [x] T012 [P] [US1] Crear pruebas de clave distinta ante cambios de página, límite, liga, equipo y posición en `backend/app/src/test/java/com/dappunq/service/RankingCacheKeyGeneratorTest.java`
- [x] T013 [P] [US1] Crear prueba E2E MockMvc de parámetros válidos, página vacía y parámetros inválidos en `backend/app/src/test/java/com/dappunq/e2e/RankingCacheControllerE2ETest.java`

### Implementation for User Story 1

- [x] T014 [US1] Anotar `RankingServiceImpl.consultar` con `@Cacheable`, región `playersRankingCache`, clave `rankingCacheKeyGenerator` y `unless="#result == null"` en `backend/app/src/main/java/com/dappunq/service/RankingServiceImpl.java`
- [x] T015 [US1] Mantener la validación previa de `RankingFiltros` y el acceso persistente únicamente en miss dentro de `backend/app/src/main/java/com/dappunq/service/RankingServiceImpl.java`
- [x] T016 [P] [US1] Verificar que `RankingDtoMapper` y `PlayerControllerRest.getRanking` continúan construyendo el mismo contrato sin cambios en `backend/app/src/main/java/com/dappunq/controller/`
- [x] T017 [US1] Ejecutar las pruebas dirigidas de US1 y registrar que respuestas vacías válidas se conservan mientras `400` y `5xx` no generan entradas

**Checkpoint**: US1 completa - consultas equivalentes responden desde caché y combinaciones nuevas son independientes.

---

## Phase 4: User Story 2 - Refrescar el ranking semanalmente (Priority: P1)

**Goal**: Eliminar todas las entradas del ranking cada martes a las 13:00 en la zona operativa y reconstruirlas desde persistencia después del refresco.

**Independent Test**: Cargar varias entradas, ejecutar el método evaporado del bean Spring o verificar el cron, y comprobar que todas quedan ausentes y que la siguiente consulta vuelve al repositorio con datos vigentes.

### Tests for User Story 2

- [x] T018 [P] [US2] Crear pruebas del cron y de su próxima ejecución martes 13:00 en `backend/app/src/test/java/com/dappunq/integration/RankingCacheSchedulerTest.java`
- [x] T019 [P] [US2] Crear pruebas de limpieza de todas las entradas a través del proxy Spring en `backend/app/src/test/java/com/dappunq/integration/RankingCacheSchedulerTest.java`

### Implementation for User Story 2

- [x] T020 [US2] Crear `RankingCacheScheduler` con método `@CacheEvict(allEntries=true)` para la región `playersRankingCache` en `backend/app/src/main/java/com/dappunq/config/RankingCacheScheduler.java`
- [x] T021 [US2] Configurar el cron `0 0 13 * * TUE` con zona `${app.scheduling.zone:America/Argentina/Buenos_Aires}` en `backend/app/src/main/java/com/dappunq/config/RankingCacheScheduler.java`
- [x] T022 [US2] Conservar la activación `@EnableScheduling` existente en `ValuationScheduler` y verificar que el nuevo scheduler no introduce una segunda activación incompatible en `backend/app/src/main/java/com/dappunq/config/ValuationScheduler.java`
- [x] T023 [US2] Ejecutar pruebas dirigidas de scheduler y verificar TTL, límite de 500 entradas y reconstrucción posterior desde persistencia

**Checkpoint**: US2 completa - la región se purga semanalmente y la siguiente consulta reconstruye datos vigentes.

---

## Phase 5: User Story 3 - Mantener disponibilidad ante fallos de caché (Priority: P2)

**Goal**: Mantener respuestas válidas desde persistencia cuando get, put, evict o clear fallen, y restaurar el uso normal cuando la caché vuelva.

**Independent Test**: Inyectar fallos simulados de caché en un contexto Spring, ejecutar una consulta válida y verificar que el repositorio resuelve el resultado exitoso y que ningún estado HTTP o payload REST cambia.

### Tests for User Story 3

- [x] T024 [P] [US3] Crear pruebas de get miss fallido y put fallido con repositorio exitoso en `backend/app/src/test/java/com/dappunq/service/RankingCacheFallbackTest.java`
- [x] T025 [P] [US3] Crear pruebas de evict y clear fallidos sin propagación de excepciones en `backend/app/src/test/java/com/dappunq/integration/RankingCacheFallbackTest.java`

### Implementation for User Story 3

- [x] T026 [US3] Implementar en `backend/app/src/main/java/com/dappunq/config/RankingCacheErrorHandler.java` mensajes de log observables y tratamiento no propagante de los cuatro tipos de error
- [x] T027 [US3] Registrar `RankingCacheErrorHandler` como handler activo de caché sin cambiar el contrato de `RankingServiceImpl` en `backend/app/src/main/java/com/dappunq/config/CacheConfig.java`
- [x] T028 [US3] Ejecutar las pruebas dirigidas de fallback y confirmar que una recuperación posterior vuelve a registrar entradas normalmente

**Checkpoint**: US3 completa - fallos auxiliares de caché no interrumpen consultas válidas ni restauración posterior.

---

## Phase N: Polish & Cross-Cutting Concerns

**Purpose**: Completar aislamiento arquitectónico, cobertura E2E y validación reproducible.

- [x] T029 [P] Agregar `CacheArchitectureRulesTest` en `backend/app/src/test/java/com/dappunq/architecture/CacheArchitectureRulesTest.java` para prohibir caché de Spring/JCache/Ehcache en `com.dappunq.model..` y verificar las clases nuevas sin modificar `ArchitectureRulesTest.java`
- [x] T030 [P] Crear el escenario E2E con PostgreSQL Testcontainers y fixtures controlados del scraper en `backend/app/src/test/java/com/dappunq/e2e/RankingCacheE2ETest.java`
- [x] T031 Verificar en `backend/app/src/test/java/com/dappunq/e2e/RankingCacheE2ETest.java` que datos incorporados por scraping permanecen ocultos por caché hasta la purga y luego se reflejan desde PostgreSQL
- [x] T032 Validar el archivo rápido y ejecutar las pruebas dirigidas según `backend/specs/019-ranking-cache/quickstart.md`
- [x] T033 Ejecutar `.\gradlew.bat test` desde `backend` y confirmar compilación, arranque local y ausencia de cambios en endpoint de scraping, endpoints nuevos y esquema de base de datos

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Sin dependencias; puede comenzar de inmediato
- **Foundational (Phase 2)**: Depende de Setup y bloquea todas las historias
- **User Stories (Phase 3+)**: Todas dependen de Foundational
  - En un equipo pequeño pueden ejecutarse secuencialmente P1 → P1 → P2
  - US1 y US2 pueden avanzar en paralelo después de Foundational por tener infraestructura compartida ya cerrada
- **Polish (Final Phase)**: Depende de completar las tres historias

### User Story Dependencies

- **US1 (P1)**: Independiente; usa Foundational y no requiere US2 ni US3
- **US2 (P1)**: Independiente de US1; comparte CacheConfig y region Ehcache
- **US3 (P2)**: Depende de CacheConfig/ErrorHandler fundacional y debe validar la interacción con US1

### Within Each User Story

- Las pruebas se crean antes de la implementación correspondiente
- Configuración antes de anotaciones y scheduler
- Implementación de caché antes de pruebas E2E
- Prueba dirigida antes de pasar al checkpoint

---

## Parallel Opportunities

- T002, T005 y T006 pueden ejecutarse en paralelo después de T001
- T008 puede ejecutarse en paralelo con el generador y el handler
- Las pruebas US1 T011-T013 pueden desarrollarse en paralelo
- Las pruebas US2 T018-T019 pueden desarrollarse en paralelo
- Las pruebas US3 T024-T025 pueden desarrollarse en paralelo
- T029 y T030 pueden ejecutarse en paralelo durante Polish
- US1 y US2 pueden avanzar en paralelo una vez completada Foundational

---

## Parallel Example: User Story 1

```text
T011: Pruebas de hit/miss y páginas vacías en RankingCacheServiceTest
T012: Pruebas de identidad de clave en RankingCacheKeyGeneratorTest
T013: Prueba MockMvc del contrato en RankingCacheControllerE2ETest
```

---

## Parallel Example: User Story 2

```text
T018: Próxima ejecución del cron martes 13:00
T019: Purga completa mediante proxy Spring
```

---

## Parallel Example: User Story 3

```text
T024: Fallos get/put con fallback persistente
T025: Fallos evict/clear sin propagación
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Completar Phase 1: Setup
2. Completar Phase 2: Foundational
3. Completar Phase 3: User Story 1
4. **STOP and VALIDATE**: probar hit/miss, claves independientes y páginas vacías sin implementar aún US2 ni US3

### Incremental Delivery

1. Setup + Foundational → caché JCache/Ehcache disponible
2. Add US1 → validar consultas repetidas y combinación independiente
3. Add US2 → validar purga semanal
4. Add US3 → validar tolerancia a fallos
5. Polish → arquitectura, E2E y suite completa

### Parallel Team Strategy

1. Equipo completo: Setup y Foundational
2. Tras Foundational:
   - Developer A: US1
   - Developer B: US2
   - Developer C: US3
3. Integrar en Polish y ejecutar la suite completa

---

## Notes

- Las tareas marcadas [P] usan archivos distintos o trabajo independiente
- Las tareas de historia solo usan labels [US1], [US2] o [US3]
- Se crean pruebas nuevas; no se modifican ni eliminan pruebas existentes sin permiso explícito
- El MVP sugerido es US1
- Commit después de cada tarea o grupo lógico
