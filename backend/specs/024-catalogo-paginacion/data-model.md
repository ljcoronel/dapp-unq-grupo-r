# Modelo de datos: catálogo paginado de jugadores

## Entidades persistidas existentes

El endpoint es de solo lectura y consulta los registros que el flujo `POST /quotes/scrape` guarda en PostgreSQL. No incorpora altas CRUD, entidades nuevas ni scraping durante un `GET`.

| Entidad | Campos relevantes | Relaciones y semántica |
|---|---|---|
| `PlayerEntity` (`players`) | `id`, `externalId`, `name`, `position` y estadísticas existentes | `team` y `league` son relaciones `ManyToOne`; el `id` interno del jugador es desempate del orden. |
| `TeamEntity` (`teams`) | `id`, `externalId`, `name` | `externalId` es el identificador público del equipo; el filtro `team` opera sobre ese valor. |
| `LeagueEntity` (`leagues`) | `id`, `externalId`, `name`, `country` | `externalId` es el identificador público de la liga; el filtro `league` opera sobre ese valor. |

`TeamEntity.id` y `LeagueEntity.id` son PK internas generadas y no se exponen actualmente en `PlayerResponse`. Por confirmación del usuario, los parámetros `league` y `team` usan los IDs externos numéricos. El contrato de `PlayerResponse` mantiene sus campos actuales.

## Modelos de aplicación propuestos

Son modelos puros de Java y no dependen de Spring, JPA ni DTOs web. Los nombres concretos se ajustarán a la convención existente al implementar.

### Filtros de catálogo

Representan los criterios y la paginación solicitados:

| Campo lógico | Tipo | Regla |
|---|---|---|
| `pagina` | entero | 1-based; por defecto 1; debe ser `>= 1`. |
| `limite` | entero | Por defecto 20; rango inclusivo 1–100. |
| `league` | `Long` opcional | ID externo positivo de liga; omitido o vacío significa sin filtro. |
| `team` | `Long` opcional | ID externo positivo de equipo; omitido o vacío significa sin filtro. |
| `position` | texto opcional | Trim; blanco significa sin filtro; igualdad case-insensitive. |

Los filtros que no son nulos se combinan por conjunción lógica (`AND`). Un ID numérico mal formado o no positivo es entrada inválida (`400`), no un filtro ausente.

### Elemento de catálogo

Un modelo de lectura contiene los datos de jugador que ya expone `PlayerResponse`: identidad, nombre, posición, estadísticas, equipo y liga. La relación puede ser opcional en el modelo de respuesta según los nulos admitidos por el DTO existente; las entidades actuales declaran las asociaciones como obligatorias.

El controlador/mapeador convierte este modelo en el `PlayerResponse` vigente. No se altera el contrato de un elemento individual.

### Página de catálogo

| Campo JSON | Tipo lógico | Regla |
|---|---|---|
| `items` | lista de `PlayerResponse` | Puede estar vacía; no supera `limit`. |
| `page` | entero | Página solicitada, 1-based; se conserva aunque exceda el total. |
| `limit` | entero | Límite solicitado ya validado. |
| `totalElements` | entero largo | Cantidad total después de aplicar filtros y antes de paginar. |
| `totalPages` | entero | `ceil(totalElements / limit)`; cero si `totalElements` es cero. |

El servicio calcula la página de persistencia como `page - 1`. Una página válida posterior a la última conserva los totales filtrados reales y entrega `items: []`.

## Reglas de consulta

1. Aplicar los predicados de liga, equipo y posición antes de obtener la página y el total.
2. Comparar IDs externos de las relaciones, no sus PK internas.
3. Para `position`, ignorar filtro nulo/vacío; comparar `lower(trim(position_persistida))` con la posición de entrada recortada y normalizada para case-insensitive.
4. Ordenar por `PlayerEntity.name ASC, PlayerEntity.id ASC`.
5. Cargar `team` y `league` con la consulta paginada para que el mapeo a `PlayerResponse` no produzca consultas N+1.

## Índices y esquema

`backend/app/src/main/resources/schema.sql` ya declara:

- `idx_players_league_team_position` sobre `(league_id, team_id, position)`.
- `idx_players_name_external_id` sobre `(name, external_id)`.

Las entidades declaran `external_id` único en jugadores, equipos y ligas. Los dos índices de `players` no equivalen necesariamente a la consulta nueva: la posición se compara normalizada y el orden desempata por `id`; los IDs externos de liga/equipo se resuelven mediante joins. Antes de cambiar `schema.sql`, medir con PostgreSQL y `EXPLAIN (ANALYZE, BUFFERS)` los casos con filtros individuales/combinados y el orden final.

Evaluar particularmente un índice funcional de `lower(btrim(position))` y/o uno de `(name, id)` frente a los índices actuales. Añadir solo lo que mejore los planes representativos sin penalizar de forma desproporcionada el flujo de ingesta. `schema.sql` es un archivo de índices/configuración y no una definición completa de las tablas.
