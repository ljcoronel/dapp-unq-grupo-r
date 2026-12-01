# Data Model: Ranking global de jugadores

## RankingPlayer

Fila de jugador que devuelve `GET /players/ranking`.

| Campo | Tipo frontend | Origen | Uso |
|---|---|---|---|
| `playerId` | `number` | int64 del DTO Java | Identidad estable de fila |
| `name` | `string` | `name` | Nombre completo |
| `team` | `string` | `team` | Equipo |
| `league` | `string` | `league` | Liga |
| `positionInField` | `string` | `positionInField` | Posición en cancha |
| `representativeValue` | `number` | `BigDecimal` serializado como número | Cotización a formatear para la interfaz |
| `position` | `number` | `position` | Ordinal calculado por el backend; conservar en el tipo de contrato |
| `origin` | `string` | `origin` | Origen de la cotización (`ESTRATEGIA_A`, `ESTRATEGIA_B` o `Cotizacion base`) |

El ordinal que se presenta se calcula en cliente usando la página visible y el índice de elemento: `((page - 1) * 20) + itemIndex + 1`. El orden de las filas lo define el backend.

## RankingPage

Respuesta paginada del endpoint.

| Campo | Tipo frontend | Validación/uso |
|---|---|---|
| `items` | `RankingPlayer[]` | Filas de la página actual |
| `total` | `number` | Total de resultados tras filtros; no negativo |
| `page` | `number` | Página actual base 1 |
| `limit` | `number` | Límite recibido; valor por defecto de la vista: 20 |

Total de páginas: `Math.ceil(total / limit)`. Los controles se deshabilitan en página 1 y en la última página.

## RankingQuery

Estado compartible representado por la URL:

| Campo | Tipo | Regla |
|---|---|---|
| `page` | `number` | Entero positivo; si falta o es inválido, usar 1 |
| `league` | `string \| undefined` | Omitir cuando vacío o compuesto solo de espacios |
| `team` | `string \| undefined` | Omitir cuando vacío o compuesto solo de espacios |
| `position` | `string \| undefined` | Omitir cuando vacío o compuesto solo de espacios |
| `limit` | `20` | Fijo para esta vista; se transmite al backend como `limit` |

Al cambiar un filtro, `page` vuelve a 1. La URL conserva filtros al paginar y representa la fuente de verdad; la normalización de una página inválida usa reemplazo de historial.

## FilterCatalogs

Opciones únicas ordenadas para controles, derivadas de `GET /players`:

- `leagues`: valores no vacíos de `PlayerResponse.league.nombre`.
- `teams`: valores no vacíos de `PlayerResponse.team.name`.
- `positions`: valores no vacíos de `PlayerResponse.position`.

La selección de filtros se envía al endpoint de ranking, no se aplica solo sobre la página cargada en cliente.

## Estados de consulta

La consulta de ranking transita entre:

- `loading`: respuesta pendiente; controles que duplicarían la consulta se deshabilitan y se mantiene el aviso semanal.
- `success`: mostrar tabla en escritorio o tarjetas adaptables en móvil.
- `empty-filtered`: sin resultados con algún filtro activo; ofrecer limpiar filtros.
- `empty-global`: sin resultados y sin filtros; recordar la actualización de los martes a las 13:00 hs.
- `error`: falla de red o respuesta HTTP; mensaje amigable y reintento.

El banner de actualización permanece visible en todos los estados.
