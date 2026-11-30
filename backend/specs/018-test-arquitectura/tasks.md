# Tasks: Suite automatizada de pruebas de arquitectura

**Input**: Documentos de diseño de `backend/specs/018-test-arquitectura/`

**Prerequisites**: `backend/specs/018-test-arquitectura/plan.md`, `spec.md`, `research.md`, `data-model.md` y `quickstart.md`

**Tests**: La especificación exige verificar variantes conformes e infractoras, exclusión de código de pruebas y ejecución local/CI.

**Organization**: Las tareas se organizan por historia de usuario para permitir implementación y validación independientes.

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Integrar ArchUnit sin migrar dependencias existentes.

- [X] T001 Agregar la versión y el alias de ArchUnit en `backend/gradle/libs.versions.toml`
- [X] T002 Agregar `archunit-junit6` como `testImplementation` mediante el catálogo en `backend/app/build.gradle`
- [X] T003 Crear el paquete base `backend/app/src/test/java/com/dappunq/architecture/`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Establecer el alcance común y reutilizable para todas las reglas arquitectónicas.

**CRITICAL**: Ninguna historia de usuario puede completarse hasta finalizar esta fase.

- [X] T004 Crear la clase base `ArchitectureRulesTest` en `backend/app/src/test/java/com/dappunq/architecture/ArchitectureRulesTest.java` con `@AnalyzeClasses(packages = "com.dappunq", importOptions = ImportOption.DoNotIncludeTests.class)`
- [X] T005 Configurar campos compartidos de `ArchRule` con diagnósticos legibles y sin inicializar Spring, PostgreSQL, Docker ni Testcontainers en `backend/app/src/test/java/com/dappunq/architecture/`
- [X] T006 Confirmar localmente que la clase base importa bytecode productivo y que una comprobación dirigida puede ejecutarse con `backend/gradlew :app:test --tests "com.dappunq.architecture.*"`

**Checkpoint**: El alcance compartido está listo y excluye el código de `src/test/java`.

---

## Phase 3: User Story 1 - Detectar acoplamientos indebidos en el dominio (Priority: P1) MVP

**Goal**: Proteger la pureza de todo tipo ubicado en `com.dappunq.model` y sus subpaquetes.

**Independent Test**: Ejecutar las reglas sobre el bytecode conforme y sobre variantes temporales que agreguen dependencias a capas prohibidas o a Jakarta Persistence/Spring; cada variante infractora debe fallar e identificar el tipo y la dependencia.

- [X] T007 [P] [US1] Agregar en `backend/app/src/test/java/com/dappunq/architecture/ArchitectureRulesTest.java` una regla que seleccione todos los tipos de `com.dappunq.model..` y rechace dependencias a `..controller..`, `..dto..`, `..service..`, `..persistence..`, `..adapter..`, `..security..` y `..config..`
- [X] T008 [P] [US1] Agregar en `backend/app/src/test/java/com/dappunq/architecture/ArchitectureRulesTest.java` una regla que rechace dependencias de tipos de `com.dappunq.model..` hacia `jakarta.persistence..` y `org.springframework..`
- [X] T009 [US1] Agregar el test JUnit de aislamiento de dominio en `backend/app/src/test/java/com/dappunq/architecture/ArchitectureRulesTest.java`, incluyendo un diagnóstico legible que identifique regla, clase y dependencia
- [X] T010 [US1] Ejecutar una variante negativa temporal con una referencia prohibida desde una clase bajo `com.dappunq.model` y retirar el cambio antes de cerrar la tarea
- [X] T011 [US1] Verificar localmente que una excepción propia bajo `com.dappunq.model..` sin dependencias externas permanece conforme

**Checkpoint**: La historia 1 falla ante acoplamientos indebidos y conserva como conformes las excepciones propias del dominio sin dependencias externas.

---

## Phase 4: User Story 2 - Verificar ubicación y nomenclatura de componentes (Priority: P1)

**Goal**: Bloquear servicios, entidades, controladores y repositorios mal ubicados o mal nombrados.

**Independent Test**: Ejecutar variantes temporales separadas para cada regla de paquete/sufijo y confirmar que el diagnóstico informa componente, ubicación o sufijo esperado.

- [X] T012 [P] [US2] Agregar en `backend/app/src/test/java/com/dappunq/architecture/ArchitectureRulesTest.java` la regla de clases e interfaces top-level de `com.dappunq.service..` cuyo nombre termine en `Service` o `ServiceImpl`
- [X] T013 [P] [US2] Agregar en `backend/app/src/test/java/com/dappunq/architecture/ArchitectureRulesTest.java` la regla de clases anotadas con `jakarta.persistence.Entity`, exigiendo ubicación en `com.dappunq.persistence..` y sufijo `Entity`
- [X] T014 [P] [US2] Agregar en `backend/app/src/test/java/com/dappunq/architecture/ArchitectureRulesTest.java` la regla del paquete exacto `com.dappunq.controller`, exigiendo sufijo `ControllerRest` sin evaluar `com.dappunq.controller.handlers..` ni `com.dappunq.controller.mapper..`
- [X] T015 [P] [US2] Agregar en `backend/app/src/test/java/com/dappunq/architecture/ArchitectureRulesTest.java` la regla de interfaces de repositorio ubicadas en `com.dappunq.repository..` o `com.dappunq.persistence..`, exigiendo sufijo `Repository`
- [X] T016 [P] [US2] Agregar en `backend/app/src/test/java/com/dappunq/architecture/ArchitectureRulesTest.java` la regla de implementaciones concretas de repositorio en `..persistence..`, excluyendo mappers y exigiendo sufijo `RepositoryImpl`
- [X] T017 [US2] Agregar tests JUnit separados por convención en `backend/app/src/test/java/com/dappunq/architecture/ArchitectureRulesTest.java`
- [X] T018 [US2] Ejecutar variantes negativas temporales para servicio, entidad, controlador y repositorio y retirar todas las variantes antes de validar el diff
- [X] T019 [US2] Verificar localmente que los controladores en `handlers` y `mapper` quedan fuera de la regla del controlador raíz

**Checkpoint**: Cada convención tiene una regla independiente y diagnóstica; el código productivo conforme pasa sin clasificar subpaquetes auxiliares como infracciones.

---

## Phase 5: User Story 3 - Aplicar las reglas en desarrollo local y CI (Priority: P1)

**Goal**: Integrar las verificaciones en la suite habitual sin incluir código de pruebas ni servicios externos.

**Independent Test**: Ejecutar una infracción productiva en local y confirmar fallo; colocar un tipo infractor solo en `src/test/java` y confirmar que no afecta las reglas; confirmar que el workflow existente ejecuta `./gradlew test`.

- [X] T020 [P] [US3] Verificar en `backend/app/build.gradle` que la tarea `test` usa JUnit Platform y ejecuta automáticamente la clase `com.dappunq.architecture.*`
- [X] T021 [P] [US3] Ejecutar `backend/gradlew :app:test --tests "com.dappunq.architecture.*"` y revisar que solo se analicen clases compiladas bajo `backend/app/src/main/java`
- [X] T022 [US3] Ejecutar una variante temporal solo en `backend/app/src/test/java` y confirmar que `ImportOption.DoNotIncludeTests` evita que genere una infracción arquitectónica
- [X] T023 [US3] Retirar la variante temporal de pruebas y ejecutar `backend/gradlew test` para confirmar que la suite habitual incluye las reglas
- [X] T024 [US3] Revisar `.github/workflows/ci-backend.yml` y confirmar que su tarea `./gradlew test` bloquea integraciones con una infracción productiva sin agregar servicios ni pasos redundantes
- [X] T025 [US3] Ejecutar una variante negativa temporal en `backend/app/src/main/java`, confirmar fallo legible y retirar la variante antes del commit

**Checkpoint**: Las reglas forman parte del test local y CI, excluyen test sources y producen fallos legibles ante código productivo infractor.

---

## Phase N: Polish & Cross-Cutting Concerns

**Purpose**: Completar validación y asegurar que no quedan artefactos temporales.

- [X] T026 Revisar el diff completo y eliminar variantes negativas, fixtures o cambios temporales de `backend/app/src/main/java` y `backend/app/src/test/java`
- [X] T027 Ejecutar `backend/gradlew test` como validación estándar final
- [X] T028 Ejecutar `backend/gradlew :app:test --tests "com.dappunq.architecture.*"` como validación dirigida final
- [X] T029 Actualizar `backend/specs/018-test-arquitectura/quickstart.md` si las rutas o comandos reales difieren de los validados
- [X] T030 [P] Revisar que toda tarea tenga checkbox, ID secuencial, etiqueta de historia cuando corresponde, marcador `[P]` solo en trabajo paralelo y ruta exacta

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Sin dependencias; puede comenzar inmediatamente.
- **Foundational (Phase 2)**: Depende de Phase 1 y bloquea todas las historias.
- **User Stories (Phase 3+)**: Dependen de Phase 2.
  - US1, US2 y US3 pueden ejecutarse en paralelo después de finalizar Foundational.
  - Para entrega incremental, ejecutar P1 en orden US1 -> US2 -> US3.
- **Polish (Final Phase)**: Depende de completar las historias deseadas.

### User Story Dependencies

- **US1 (P1)**: Sin dependencias de US2 o US3; solo requiere Foundational.
- **US2 (P1)**: Sin dependencias funcionales de US1; solo requiere Foundational.
- **US3 (P1)**: Integra US1 y US2, pero requiere sus reglas antes de validar CI/local.

### Within Each User Story

- Las comprobaciones negativas temporales deben ejecutarse antes de retirar las variantes.
- Las reglas base deben completarse antes de sus tests JUnit.
- Los diagnósticos se verifican por clase dependiente o convención incumplida.
- Una historia se considera completa cuando pasa independientemente y deja el árbol limpio.

---

## Parallel Execution Examples

### User Story 1

```text
T007: Dependencias hacia capas prohibidas
T008: Dependencias hacia Jakarta Persistence y Spring
T010/T011: Validaciones negativas y excepciones de dominio
```

Las reglas de dependencias pueden desarrollarse en paralelo porque modifican campos distintos de `ArchitectureRulesTest.java`; la ejecución negativa debe esperar a que ambas reglas estén disponibles.

### User Story 2

```text
T012: Convención de servicios
T013: Convención de entidades
T014: Convención de controladores raíz
T015: Convención de interfaces de repositorio
T016: Convención de implementaciones de repositorio
```

Cada regla puede implementarse en el mismo archivo de manera coordinada, pero se marca como `[P]` solo si se divide el trabajo sin solapar la edición del mismo archivo. T017-T019 verifican el conjunto completo.

### User Story 3

```text
T020: Configuración de la tarea test
T021: Ejecución dirigida
T022: Exclusión de test sources
T024: Confirmación del workflow existente
```

T023 y T025 dependen de las validaciones negativas y deben ejecutarse después de retirar o instalar temporalmente las variantes correspondientes.

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Completar Phase 1: Setup.
2. Completar Phase 2: Foundational.
3. Completar Phase 3: US1.
4. Ejecutar la suite de arquitectura y una variante negativa temporal.
5. Retirar la variante y confirmar que el MVP pasa sin infraestructura externa.

### Incremental Delivery

1. Entregar Setup + Foundational.
2. Agregar US1 y validar el aislamiento del dominio.
3. Agregar US2 y validar todas las convenciones.
4. Agregar US3 y validar integración local/CI.
5. Completar Polish y confirmar el diff limpio.

### Parallel Team Strategy

1. Un integrante completa Setup y Foundational.
2. Después de Foundational:
   - Integrante A: US1.
   - Integrante B: US2.
   - Integrante C: US3 una vez disponibles las reglas a integrar.
3. Todos participan en la validación final y limpieza de variantes temporales.

---

## Notes

- [P] indica tareas que pueden ejecutarse en paralelo; en este repositorio, evitar ediciones simultáneas del mismo archivo.
- [US1], [US2] y [US3] aparecen exclusivamente en tareas de sus respectivas fases.
- Todas las tareas de implementación incluyen rutas exactas.
- Las variantes negativas son temporales y no deben conservarse en el diff.
