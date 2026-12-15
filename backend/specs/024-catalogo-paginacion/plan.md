# Implementation Plan: Paginación del catálogo de jugadores

**Branch**: `024-catalogo-paginacion` (branch de trabajo actual: `feature/paginacion-categoria`) | **Date**: 2026-12-14 | **Spec**: [spec.md](./spec.md)

**Input**: Especificación de [paginación del catálogo de jugadores](./spec.md).

## Summary

Evolucionar únicamente `GET /players` para consultar en modo de solo lectura el catálogo persistido en PostgreSQL, con paginación 1-based, filtros combinables por IDs externos de liga/equipo y posición, y respuesta con `items`, `page`, `limit`, `totalElements` y `totalPages`. Spring Data aplicará filtros antes del conteo y del corte de página, con orden estable por `name ASC, id ASC` y carga de relaciones `team` y `league` sin N+1.

El scraping seguirá siendo el único flujo de ingesta/actualización. `POST /quotes/scrape` no se invoca desde el listado; sus ejecuciones posteriores deben verse en la consulta siguiente. Los IDs externos se usan para los filtros `league` y `team`, según confirmación del usuario, ya que las PK internas no se exponen en la respuesta vigente.

## Technical Context

**Language/Version**: Java 25.

**Primary Dependencies**: Spring Boot 4, Spring Data JPA/Hibernate, Springdoc/Swagger.

**Storage**: PostgreSQL; el catálogo se persiste mediante el flujo existente `POST /quotes/scrape`.

**Testing**: JUnit 5, Mockito, MockMvc, Testcontainers para PostgreSQL y ArchUnit.

**Target Platform**: Servicio REST Spring Boot del backend.

**Project Type**: Backend web service dentro del monorepo.

**Performance Goals**: No hay SLO numérico especificado. El tamaño máximo solicitado queda acotado a 100; la consulta debe paginar en PostgreSQL, tener orden estable y evitar N+1. La decisión final de índices se apoyará en planes de consulta sobre datos representativos.

**Constraints**:
- `page` comienza en 1 (default 1); `limit` default 20 y rango 1–100.
- `league` y `team` son IDs externos `Long`, no PK internas.
- `position` se compara por igualdad tras quitar espacios en los extremos y sin distinguir mayúsculas; un filtro vacío no se aplica.
- Los filtros se combinan con AND y se evalúan antes del conteo y la paginación.
- Las páginas válidas fuera del rango devuelven 200, `items: []` y totales reales; cero coincidencias implica `totalPages = 0`.
- Mantener `GET /players/{id}`, acceso y errores de indisponibilidad existentes.
- `docs/openapi.yaml` es la especificación central; la aplicación y las suites están bajo `backend/app`.

**Scale/Scope**: Catálogo de jugadores ya almacenado en PostgreSQL; tamaño total no especificado. El endpoint no crea, actualiza ni descarga jugadores. El cambio de respuesta plana a paginada aplica solo a `GET /players`.

## Constitution Check

*GATE: revisar antes de diseño y volver a revisar después de Phase 1.*

### Gate inicial

- **PASS — capas**: los modelos de dominio propuestos serán POJOs/registros Java sin dependencias Spring/JPA; el servicio expondrá modelos y el controlador/mapeador será responsable de DTOs HTTP.
- **PASS — validación por capas**: la capa web controla formato y conversión HTTP; el servicio valida límites y normaliza filtros; no se trasladará lógica de negocio al repositorio.
- **PASS — persistencia**: entidades JPA permanecen en `com.dappunq.persistence`; la implementación de consulta reside en repositorios existentes y mantiene sus sufijos requeridos.
- **PASS — pruebas**: unitarias/de servicio, persistencia PostgreSQL con Testcontainers, E2E MockMvc en `com.dappunq.e2e` y ArchUnit sobre producción.
- **PASS — calidad/documentación**: OpenAPI central y colección Postman se actualizan para el nuevo contrato; documentación y mensajes nuevos en español.
- **PASS — alcance**: scraping, ranking y rutas de jugador individual conservan su comportamiento.
- **Complejidad**: no se anticipan violaciones que requieran justificación.

### Revisión posterior al diseño

PASS sujeto a mantener el modelo puro, el mapeo de DTO en web, la paginación y el fetch compatibles en pruebas de PostgreSQL, y la semántica de IDs externos reflejada consistentemente en el contrato.

## Project Structure

### Documentación de esta funcionalidad

```text
backend/specs/024-catalogo-paginacion/
├── plan.md
├── research.md
├── data-model.md
├── contracts/
│   └── players-api.yaml
└── quickstart.md
```

### Componentes de código previstos

```text
backend/app/src/main/java/com/dappunq/
├── controller/PlayerControllerRest.java
├── controller/mapper/                 # conversión del modelo de dominio al DTO
├── dto/                               # respuesta paginada HTTP
├── exception/GlobalExceptionHandler.java
├── model/                             # filtros, jugador de catálogo y página puros
├── persistence/PlayerRepository.java
├── persistence/entities/              # entidades existentes, sin nuevas entidades
└── service/PlayerService{,Impl}.java

backend/app/src/main/resources/schema.sql
backend/app/src/test/java/com/dappunq/
├── service/PlayerServiceImplTest.java
├── integration/                       # consulta JPA/PostgreSQL si procede
├── e2e/PlayerControllerE2ETest.java
└── architecture/ArchitectureRulesTest.java

docs/openapi.yaml
docs/postman/DappUNQ.postman_collection.json
```

**Structure Decision**: mantener el servicio web y las capas actuales bajo `backend/app`; los documentos de diseño del feature viven en `backend/specs/024-catalogo-paginacion`. No se agrega otro proyecto ni se activa scraping desde el controlador de consulta.

## Complexity Tracking

No hay violaciones de la constitución previstas que requieran excepciones.
