# Investigación: paginación del catálogo de jugadores

## Decisiones

### 1. IDs de filtros de liga y equipo

**Decisión**: `league` y `team` serán IDs externos numéricos (`LeagueEntity.externalId` y `TeamEntity.externalId`), aunque las entidades también tengan PK internas generadas.

**Razón**: fue la semántica seleccionada por el usuario durante la aclaración. Las respuestas existentes exponen el ID externo del equipo y el código externo de la liga; las PK internas no son parte del contrato público. Los IDs externos de estas entidades son únicos en el modelo.

**Alternativas consideradas**: filtrar por las PK internas, como en la primera formulación del requisito. Se descarta porque un consumidor no puede descubrir esos valores usando la respuesta pública actual.

### 2. Paginación y consulta

**Decisión**: extender el repositorio JPA de jugadores para admitir `Pageable` y una especificación/consulta combinable por asociación y posición. El servicio traduce el número de página HTTP 1-based a índice 0-based; la paginación, el conteo filtrado y el orden se ejecutan en PostgreSQL.

**Razón**: `PlayerRepository` ya extiende `JpaRepository`, y el caso requiere ordenar y contar el mismo conjunto filtrado. La consulta puede usar las relaciones existentes para filtrar por `team.externalId` y `league.externalId`; todos los criterios informados deben componerse con AND.

**Alternativas consideradas**: cargar todos los jugadores con `findAll()` y filtrar/paginar en memoria, lo que no acota lectura ni memoria; reusar el SQL del ranking, que filtra por nombres y tiene otra respuesta/semántica; una consulta nativa dedicada, que queda como alternativa si la especificación dinámica no permite aplicar el fetch y el count correctamente.

### 3. Orden y carga de relaciones

**Decisión**: ordenar por `name ASC, id ASC` y cargar `team` y `league` con un EntityGraph en la consulta paginada, o un mecanismo equivalente de joins to-one compatible con `Page`.

**Razón**: la clave `id` resuelve empates de nombre para la navegación estable. Las relaciones JPA son `ManyToOne` lazy; los DTO actuales necesitan ambos objetos, así que deben cargarse en la misma consulta de página y verificarse junto con la consulta de conteo.

**Alternativas consideradas**: sort solo por nombre (no determinístico ante empates); `JOIN FETCH` indiscriminado sin consulta count (puede interferir con paginación); mapear fuera de una transacción con relaciones lazy y provocar N+1 o fallos de inicialización.

### 4. Normalización y errores

**Decisión**: normalizar `position` en la entrada con trim; `null`, cadena vacía o solo espacios desactiva el filtro. La comparación de persistencia será exacta e insensible a mayúsculas y aplicará trim también al valor almacenado. Parámetros numéricos no interpretables o fuera de rango responderán `400` con `ErrorResponse` (`mensaje`).

**Razón**: concuerda con la especificación funcional y mantiene el formato del `GlobalExceptionHandler`. El handler actual para `MethodArgumentTypeMismatchException` menciona IDs de jugador; el diseño debe distinguir mensajes para errores de parámetros del listado sin alterar la ruta individual.

**Alternativas consideradas**: búsqueda parcial de posición, que no está solicitada; tratar un ID no positivo como filtro vacío, que ocultaría una entrada inválida; retornar 404 ante cero resultados, que contradice los casos de aceptación.

### 5. Límites entre capas

**Decisión**: representar filtros y página en modelos Java puros de dominio, y mapear esos modelos a un DTO paginado desde `controller` o `controller.mapper`. Reutilizar un modelo de dominio existente si uno equivalente aparece en el diseño detallado; de lo contrario, definir un modelo de lectura acotado al catálogo.

**Razón**: la implementación actual de `PlayerServiceImpl` devuelve `PlayerResponse`, pero la constitución vigente exige que el servicio devuelva modelos y que el controlador sea responsable del DTO. Este cambio es el punto adecuado para aplicar esa regla sin ampliar el alcance a las demás rutas.

**Alternativas consideradas**: añadir la respuesta HTTP paginada directamente al servicio, que perpetuaría la mezcla de capas prohibida por la constitución; introducir anotaciones Spring/JPA en el modelo, también prohibido.

### 6. Índices PostgreSQL

**Decisión**: revisar los índices existentes y no añadir índices especulativos sin un plan de consulta representativo. Medir con `EXPLAIN (ANALYZE, BUFFERS)` los casos sin filtro, por liga/equipo y por posición normalizada, y documentar en `data-model.md` si se justifica una modificación a `schema.sql`.

**Hallazgos**:
- `schema.sql` ya define `idx_players_league_team_position (league_id, team_id, position)` y `idx_players_name_external_id (name, external_id)`.
- El índice compuesto existente no coincide exactamente con comparación normalizada de posición ni garantiza el desempate por `id`.
- Las búsquedas por ID externo requieren joins a `teams`/`leagues`; sus `external_id` son únicos por las entidades.
- Una alternativa a evaluar es un índice funcional para `lower(btrim(position))` y/o un índice de orden `name, id`; su utilidad depende de volumen, selectividad y plan real.

**Razón**: el archivo de esquema mantiene índices y no define aquí tablas. Añadir varios índices antes de conocer cardinalidad podría aumentar coste de escritura del scraping sin beneficio medido.

**Alternativas consideradas**: declarar índices nuevos por cada filtro de manera automática; cambiar el índice de nombre existente sin comprobar otros consumidores.

### 7. Validación E2E de la ingesta

**Decisión**: usar MockMvc, PostgreSQL Testcontainers y el controlador real de scraping/listado; reemplazar solo `PlayerStatisticsSourceService` con datos deterministas, manteniendo el procesador y repositorios reales.

**Razón**: `ScrapingServiceImpl` solicita datos a esa interfaz y entrega la lista al procesador. El test puede verificar que `POST /quotes/scrape` crea/actualiza el catálogo y que una consulta `GET /players` posterior refleja cambios sin volver a invocar la fuente.

**Alternativas consideradas**: mockear `ScrapingService` o `PlayerService`, lo que no probaría la persistencia ni el flujo real; ejecutar WhoScored durante E2E, lo que añade red externa y resultados no deterministas.

## Decisiones aún abiertas

No quedan decisiones funcionales pendientes. La elección final de índices depende de medir planes con datos representativos durante la implementación; no bloquea el contrato ni el diseño de consulta.
