# Implementation Plan: Métricas de negocio ampliadas

**Branch**: `021-metricas-avanzadas` | **Date**: 2026-12-03 | **Spec**: [spec.md](./spec.md)

**Input**: `backend/specs/021-metricas-avanzadas/spec.md`

## Summary

Incorporar tres acumulados durables de operaciones liquidadas y un counter por instancia para inicios de `POST /quotes/scrape`, preservando las capas y reglas de acceso. El mercado liquida cada orden solo por su cantidad completa; si no hay liquidez suficiente, la orden permanece pendiente sin transferencia. Para evitar duplicar las métricas por las dos órdenes participantes, el diseño agrega un registro por operación completa y reconstruye una sola vez el histórico. `MetricsConfig` expone gauges mediante agregaciones PostgreSQL, mientras el aspecto REST centralizado cuenta el inicio del endpoint de scraping.

## Technical Context

**Language/Version**: Java 25  
**Primary Dependencies**: Spring Boot 4, Spring Data JPA, Micrometer, `micrometer-registry-prometheus`, Actuator, Spring AOP/AspectJ  
**Storage**: PostgreSQL; Hibernate `ddl-auto=update`; `schema.sql` se ejecuta después de JPA mediante `spring.jpa.defer-datasource-initialization=true`  
**Testing**: JUnit 5, Mockito, Testcontainers PostgreSQL, MockMvc, ArchUnit  
**Target Platform**: Servicio backend Spring Boot en el monorepo  
**Project Type**: Backend web/API  
**Performance Goals**: No se especifica un SLO; mantener agregaciones en PostgreSQL y evitar lógica de métricas en controladores  
**Constraints**: Persistir solo operaciones liquidadas por su cantidad completa; precisión decimal en PostgreSQL hasta la conversión a `double` requerida por Micrometer; counter de scraping en memoria por instancia; no cambiar `SecurityConfig`, rutas ni respuestas existentes

**Scale/Scope**: Cuatro métricas de negocio y ejecución estricta de órdenes completas todo o nada; no se incorporan golden metrics técnicas ni Prometheus/Grafana externos

## Constitution Check

*GATE: Checked before research and after design.*

| Principio / gate | Resultado | Aplicación |
|---|---|---|
| Monorepo y capas | PASS | La configuración consume agregaciones de persistencia; el controlador no consulta repositorios ni calcula métricas. |
| Dominio aislado | PASS | El modelo de ejecución sigue siendo Java puro; JPA/Micrometer permanecen en persistencia/configuración. |
| Paquetes y sufijos | PASS | Entidades en `persistence` con sufijo `Entity`; repositorios terminados en `Repository`; servicios con sufijo `Service`. |
| Calidad de pruebas | PASS | Pruebas unitarias, integración con PostgreSQL real, E2E MockMvc separado y `ArchitectureRulesTest`. |
| Auditoría/salvaguardas AOP | PASS | El contador se incrementa en el aspecto centralizado, sin instrumentación duplicada en el controlador. |
| Seguridad | PASS | No modificar `SecurityConfig`; conservar acceso público/protegido actual y `/quotes/scrape` sin autenticación/API Key. |
| Entregables | PASS | Actualizar Postman; verificar OpenAPI y contratos de observabilidad. |

No hay violaciones constitucionales que requieran justificación.

## Project Structure

### Documentation (this feature)

```text
backend/specs/021-metricas-avanzadas/
├── plan.md
├── research.md
├── data-model.md
├── contracts/
│   └── actuator-metrics.md
└── quickstart.md
```

### Source Code

```text
backend/app/src/main/java/com/dappunq/
├── aspect/EndpointAuditAspect.java
├── config/MetricsConfig.java
├── persistence/order/
│   ├── OrdenEntity.java
│   ├── JpaOrdenEntityRepository.java
│   ├── OrdenRepository.java
│   └── nueva entidad/repositorio de ejecuciones
└── service/order/
    ├── OrderMatchingService.java
    ├── OrderSettlementService.java
    └── OrderAssetService.java

backend/app/src/test/java/com/dappunq/
├── unit/
├── integration/order/
└── e2e/
```

**Structure Decision**: Backend web existente en `backend/app`; documentación de feature en `backend/specs/021-metricas-avanzadas`. Las pruebas MockMvc permanecen en `e2e`; las de repositorio/servicios en `integration`.

## Implementation Sequence

1. Persistir una ejecución por operación completa y preparar un backfill único del histórico de pares de órdenes ejecutadas.
2. Mantener el matching y la liquidación bajo la regla todo o nada: ejecutar la cantidad completa o conservar la orden pendiente, con reservas y escrituras atómicas.
3. Agregar consultas de agregación en persistencia y gauges de `MetricsConfig`.
4. Registrar el Counter e incrementarlo desde `EndpointAuditAspect` exclusivamente al entrar en `POST /quotes/scrape`.
5. Añadir pruebas focalizadas; cargar jugadores de prueba invocando o simulando el scraping, nunca desde un fixture manual de órdenes.
6. Actualizar Postman, verificar contrato OpenAPI y ejecutar `./gradlew test`, incluido ArchUnit.

## Important Decisions

- **Ejecución completa**: registrar una operación solo cuando las órdenes contrapuestas cubren la cantidad total; si no, no transferir activos ni cambiar los acumulados y mantener la orden pendiente.
- **Legacy totals**: ejecutar el backfill después del DDL JPA mediante el mecanismo SQL existente, con marcador de versión que impida reimportar en cada reinicio.
- **Scraping counter scope**: contar solo inicios válidos del endpoint `POST /quotes/scrape`, no llamadores de scraping por recalculo o planificación.
- **OpenAPI**: no hay rutas nuevas; mantener el OpenAPI existente y documentar Actuator en el contrato de observabilidad y Postman.
- **Tests needing players**: obtener jugadores por el flujo real o simulado de scraping, sin depender de WhoScored en vivo.

## Risks and Mitigations

| Riesgo | Mitigación |
|---|---|
| Contar por duplicado las órdenes compradora/vendedora históricas | Emparejar cada ejecución una vez en backfill; verificar importación única y reinicios. |
| Desajuste entre órdenes, activos y acumulados durante una liquidación completa | Actualizar las órdenes, activos y registro de ejecución dentro de la misma transacción; probar concurrencia y cancelaciones. |
| Nombres Prometheus normalizados de forma inesperada | Verificar nombres, HELP/TYPE, unidad y valor exactos desde el registry real. |
| Flakiness por integración externa | Mockear/simular scraping en E2E y cargar fixtures mediante esa vía. |

## Complexity Tracking

No se identifican violaciones constitucionales ni complejidad adicional que requiera justificación.

**Branch**: Spec Kit resolvió `021-metricas-avanzadas`. El checkout al momento de planificar es `feature/mas-metricas`; no se cambió la rama.
