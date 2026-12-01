# Modelo de datos: caché del ranking

La caché es una proyección efímera en memoria de resultados existentes. No añade entidades JPA, tablas, migraciones ni campos al modelo de dominio.

## Consulta de ranking

**Representación existente**: `RankingFiltros`.

| Campo | Tipo | Semántica |
|---|---|---|
| `liga` | `String?` | Filtro opcional de liga. Se recorta; `null` significa sin filtro. |
| `equipo` | `String?` | Filtro opcional de equipo. Se recorta; `null` significa sin filtro. |
| `posicion` | `String?` | Filtro opcional de posición de cancha. Se recorta; `null` significa sin filtro. |
| `pagina` | `int` | Página efectiva, desde 1. |
| `limite` | `int` | Cantidad por página, entre 1 y 100. |

Una consulta válida se identifica por los cinco valores efectivos. Los filtros vacíos son inválidos en la construcción del modelo existente; el generador de clave no cambia esa regla.

## Clave de caché

**Representación**: `String`, generada por `rankingCacheKeyGenerator`.

Componentes obligatorios y orden canónico:

1. `pagina`
2. `limite`
3. `liga`
4. `equipo`
5. `posicion`

Los componentes llevan etiquetas y codificación delimitada/escapada para impedir colisiones de concatenación. `null` usa una representación reservada distinta de cualquier valor textual escapado. La normalización no puede hacer equivalentes dos consultas con filtros efectivos distintos.

## Entrada del ranking

**Clave**: la clave `String` arriba descrita.  
**Valor**: `RankingPagina`, almacenado por referencia en heap.

`RankingPagina` contiene:

- `items`: lista inmutable de `RankingJugador`; una lista vacía es un resultado válido.
- `total`: cantidad total no negativa de resultados.
- `pagina`: página solicitada.
- `limite`: tamaño solicitado.

No se conserva un resultado nulo ni una excepción. El dominio permanece sin anotaciones/imports de Spring Cache, `javax.cache` o Ehcache. La respuesta REST se sigue construyendo con el mapper existente.

## Configuración y ciclo de vida

| Propiedad | Valor |
|---|---|
| Región JCache/Ehcache | `playersRankingCache` |
| Tipo de clave Ehcache | `java.lang.String` |
| Tipo de valor Ehcache | `java.lang.Object` |
| Almacenamiento | heap, en memoria, por referencia |
| Capacidad máxima | 500 entradas |
| TTL | 7 días desde la creación |
| Invalidación programada | martes, 13:00 |
| Zona horaria | `app.scheduling.zone`, default `America/Argentina/Buenos_Aires` |

La purga elimina todas las entradas. El TTL limita la antigüedad incluso si una purga programada no ocurre. El vencimiento o la purga produce un miss y reconstrucción desde el repositorio.
