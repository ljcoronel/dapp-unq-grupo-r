---

description: "Lista de tareas para implementar la metrica avanzada de usuarios registrados"
---

# Tasks: Métrica de usuarios registrados

**Input**: Design documents from `/backend/specs/019-metrica-avanzada/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/, quickstart.md

**Organization**: Las tareas están agrupadas por historia de usuario para permitir implementación y validación independientes.

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Agregar las dependencias y configuración compartida de observabilidad.

- [X] T001 Agregar los aliases de Actuator y Prometheus al catálogo Gradle en `backend/gradle/libs.versions.toml`.
- [X] T002 Incorporar las dependencias compartidas de Actuator y Micrometer Prometheus al módulo backend en `backend/app/build.gradle`.
- [X] T003 Limitar la exposición web a `health,metrics,prometheus` y conservar `springdoc.show-actuator=false` en `backend/app/src/main/resources/application.properties`.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Crear el contrato de conteo persistido que usarán todas las lecturas de la métrica.

**CRITICAL**: No se puede iniciar la implementación de las historias hasta completar esta fase.

- [X] T004 Agregar `countRegisteredUsers()` a `backend/app/src/main/java/com/dappunq/persistence/UserRepository.java`.
- [X] T005 Implementar `countRegisteredUsers()` delegando en el método heredado `count()` de JPA en `backend/app/src/main/java/com/dappunq/persistence/UserRepositoryImpl.java`.
- [X] T006 Agregar la verificación de conteo persistido con PostgreSQL a `backend/app/src/test/java/com/dappunq/integration/UserRepositoryIntegrationTest.java`.

**Checkpoint**: La fuente de verdad persistida está disponible para la métrica.

---

## Phase 3: User Story 1 - Consultar estado operativo y métricas (Priority: P1) 🎯 MVP

**Goal**: Exponer el estado de salud, el catálogo de métricas y la exportación compatible con Prometheus.

**Independent Test**: Consultar `/actuator/health`, `/actuator/metrics` y `/actuator/prometheus` y comprobar estado HTTP, metadatos Prometheus y valores vigentes.

- [X] T007 [P] [US1] Crear pruebas MockMvc E2E para los recursos Actuator y el formato Prometheus en `backend/app/src/test/java/com/dappunq/e2e/ActuatorMetricsE2ETest.java`.
- [X] T008 [US1] Verificar la exposición de `/actuator/health`, `/actuator/metrics` y `/actuator/prometheus` contra `backend/specs/019-metrica-avanzada/contracts/actuator-metrics.md`.
- [X] T009 [US1] Agregar a `backend/postman/observability.postman_collection.json` las solicitudes de salud, catálogo y exportación Prometheus.

**Checkpoint**: US1 entrega observabilidad HTTP independiente y valida el formato recolectable.

---

## Phase 4: User Story 2 - Supervisar el total persistido de usuarios (Priority: P1)

**Goal**: Exponer `dapp_registered_users_total` como Gauge reconstruible desde las filas persistidas.

**Independent Test**: Con un total conocido, consultar la métrica al iniciar; registrar uno válido y verificar un incremento exacto; rechazar duplicados o datos inválidos y verificar que el valor no cambia.

- [X] T010 [P] [US2] Extender `backend/app/src/test/java/com/dappunq/integration/UserRepositoryIntegrationTest.java` con casos de cero filas y conteo posterior a altas persistidas.
- [X] T011 [P] [US2] Añadir al E2E `backend/app/src/test/java/com/dappunq/e2e/ActuatorMetricsE2ETest.java` la validación inicial, éxito de `POST /register`, rechazo duplicado y rechazo por datos inválidos.
- [X] T012 [US2] Crear `backend/app/src/main/java/com/dappunq/config/MetricsConfig.java` con un Gauge Micrometer de nombre `dapp.registered.users.total` conectado a `UserRepository.countRegisteredUsers()`.
- [X] T013 [US2] Completar en `backend/app/src/test/java/com/dappunq/e2e/ActuatorMetricsE2ETest.java` la comprobación de `# HELP`, `# TYPE dapp_registered_users_total gauge` y el valor persistido en `/actuator/prometheus`.
- [X] T014 [US2] Añadir a `backend/postman/observability.postman_collection.json` la consulta de `/actuator/metrics/dapp.registered.users.total`.

**Checkpoint**: US2 refleja el total persistido y no modifica su valor ante altas rechazadas.

---

## Phase 5: User Story 3 - Recolectar métricas sin debilitar la seguridad (Priority: P1)

**Goal**: Permitir lectura pública de health y Prometheus sin hacer públicos metrics ni las rutas de negocio.

**Independent Test**: Consultar sin token health y Prometheus y obtener `200`; consultar metrics sin token y obtener `401`; verificar que las rutas de negocio conservan JWT y API Key.

- [X] T015 [P] [US3] Crear pruebas E2E de autorización pública y protegida en `backend/app/src/test/java/com/dappunq/e2e/ActuatorMetricsE2ETest.java`.
- [X] T016 [US3] Permitir únicamente GET de `/actuator/health` y `/actuator/prometheus` en `backend/app/src/main/java/com/dappunq/security/SecurityConfig.java`; mantener metrics y `/actuator/metrics/**` bajo la autenticación general.
- [X] T017 [US3] Agregar pruebas de regresión de autorización para una ruta de negocio y la protección JWT existente a `backend/app/src/test/java/com/dappunq/e2e/ActuatorMetricsE2ETest.java`.
- [X] T018 [US3] Incluir en `backend/postman/observability.postman_collection.json` el login existente y las solicitudes protegidas con JWT.

**Checkpoint**: US3 habilita recolección automática sin exponer el catálogo ni reducir la protección de negocio.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Completar documentación, arquitectura y validación integral.

- [X] T019 [P] Añadir o completar reglas de arquitectura para el nuevo `MetricsConfig` en `backend/app/src/test/java/com/dappunq/architecture/ArchitectureRulesTest.java`, verificando producción y exclusión de test sources.
- [X] T020 [P] Verificar que la colección `backend/postman/observability.postman_collection.json` documenta las cuatro rutas Actuator y el flujo de login existente.
- [X] T021 Ejecutar la guía de validación de `backend/specs/019-metrica-avanzada/quickstart.md` desde `backend/`.
- [X] T022 Ejecutar `backend/gradlew.bat test` y resolver cualquier falla de unitarias, integración, E2E, Testcontainers o ArchUnit.
- [X] T023 Revisar que no cambió ninguna ruta ni protección de autenticación, jugadores, ranking, valuación, órdenes o scraping fuera del alcance de observabilidad.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Sin dependencias y puede comenzar inmediatamente.
- **Foundational (Phase 2)**: Depende de T001-T003 y bloquea todas las historias.
- **User Story 1 (Phase 3)**: Depende de la configuración Actuator compartida y puede ejecutarse después de Phase 2.
- **User Story 2 (Phase 4)**: Depende de Phase 2 y del contrato persistido; integra US1 para validar la exportación.
- **User Story 3 (Phase 5)**: Depende de Phase 2 y se integra con los recursos creados en US1.
- **Polish (Phase 6)**: Depende de las tres historias deseadas.

### User Story Dependencies

- **US1 (P1)**: Independiente; usa la exposición Actuator habilitada en Setup.
- **US2 (P1)**: Puede implementarse después de Foundation; depende de US1 solo para validar el formato Prometheus.
- **US3 (P1)**: Independiente en su configuración de seguridad, pero valida los recursos de US1.

### Within Each User Story

- Los tests marcados se deben crear antes de la implementación funcional correspondiente.
- `UserRepository` antes de `MetricsConfig`.
- Configuración de seguridad antes de validar rutas protegidas.
- Cada historia debe conservar un checkpoint funcional antes de continuar.

### Parallel Opportunities

- T006 puede avanzar con T004-T005 una vez definido el contrato de conteo.
- T007, T010 y T015 pueden implementarse en paralelo porque usan archivos de prueba distintos o secciones independientes.
- T012 depende de T004-T005 pero no bloquea el trabajo de seguridad T016.
- Las tareas marcadas `[P]` no comparten archivos ni pendientes anteriores.

---

## Parallel Example: User Story 1

```text
T007 [P] [US1] Pruebas MockMvc de health y Prometheus
T008 [US1] Verificación del contrato HTTP
T009 [US1] Solicitudes Actuator en la colección Postman
```

## Parallel Example: User Story 2

```text
T010 [P] [US2] Conteo persistido con PostgreSQL
T011 [P] [US2] Ciclo de registro y métrica en E2E
T012 [US2] Gauge Micrometer conectado al repositorio
T013 [US2] Metadatos y valor Prometheus
```

## Parallel Example: User Story 3

```text
T015 [P] [US3] Pruebas E2E de autorización
T016 [US3] Reglas públicas y autenticadas en SecurityConfig
T017 [US3] Regresión de rutas de negocio
T018 [US3] Solicitudes protegidas en Postman
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Completar Phase 1: Setup.
2. Completar Phase 2: Foundational.
3. Completar Phase 3: User Story 1.
4. Detenerse y validar health, catálogo y exportación Prometheus independientemente.
5. Desplegar solo si el checkpoint US1 cumple el contrato.

### Incremental Delivery

1. Completar Setup y Foundational.
2. Entregar US1 y validar observabilidad básica.
3. Entregar US2 y validar el conteo persistido y reinicios.
4. Entregar US3 y validar seguridad pública/protegida.
5. Completar Polish y ejecutar la suite completa.

### Parallel Team Strategy

1. El equipo completa Setup y Foundational.
2. Después:
   - Desarrollador A: US1.
   - Desarrollador B: US2.
   - Desarrollador C: US3.
3. Integrar y ejecutar el checkpoint final con Testcontainers y ArchUnit.

---

## Notes

- [P] indica tareas en archivos distintos que no dependen de trabajo incompleto.
- [US1], [US2] y [US3] identifican tareas pertenecientes a cada historia.
- La implementación debe mantener el dominio aislado de Micrometer y Spring.
- La métrica se deriva de PostgreSQL y no usa contador volátil ni actualización manual.
- Todas las tareas incluyen una ruta de archivo o una ruta operativa exacta.
