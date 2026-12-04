# Modelo de datos y métricas

## Ejecución liquidada

Nuevo registro persistido que representa una operación completamente liquidada entre una orden de compra y una de venta.

| Campo | Tipo lógico | Regla |
|---|---|---|
| `id` | identificador | Clave primaria generada. |
| `ordenCompra` | FK a orden | Referencia a la orden compradora participante. |
| `ordenVenta` | FK a orden | Referencia a la orden vendedora participante. |
| `jugador` | FK a jugador | Activo intercambiado. |
| `cantidad` | entero positivo | Cantidad total ejecutada, igual a la cantidad completa acordada para la operación. |
| `precioLiquidado` | `NUMERIC(15,2)` / `BigDecimal` | Precio efectivo por unidad. |
| `fechaEjecucion` | `Instant` | Instante de la liquidación confirmada. |

Cada registro enlaza dos órdenes distintas del mismo jugador; comprador y vendedor pueden incluir al superusuario. Solo se registra una operación cuando se liquida la cantidad completa. Una operación sin contraparte suficiente permanece pendiente y no se transfieren cantidades menores.

### Ejecución todo o nada

El matching solo liquida cuando la contraparte cubre la cantidad total de la orden. Si no alcanza, la orden permanece pendiente, no se realiza ninguna transferencia y los acumulados no cambian. El registro de ejecución es inmutable y constituye la fuente de precio y cantidad liquidada. Cambios de órdenes, activos y registro de ejecución se confirman atómicamente bajo los bloqueos existentes.

## Métricas

| Nombre Micrometer | Exportación Prometheus | Tipo | Agregación | Unidad |
|---|---|---|---|---|
| `dapp.market.transactions.total` | `dapp_market_transactions_total` | Gauge | Conteo de ejecuciones | `transactions` |
| `dapp.market.tokens.traded.total` | `dapp_market_tokens_traded_total` | Gauge | Suma de `cantidad` | `tokens` |
| `dapp.market.volume.traded.total` | `dapp_market_volume_traded_total` | Gauge | Suma decimal de `cantidad * precioLiquidado` | `credits` |
| `dapp.scraping.executions.total` | `dapp_scraping_executions_total` | Counter | Inicios válidos de `POST /quotes/scrape` en esta instancia | `executions` |

Los gauges consultan el agregado persistido y exponen cero cuando no hay ejecuciones. La conversión de volumen a `double` ocurre únicamente al publicar el gauge. El Counter no persiste y cada instancia nueva inicia en cero.

## Backfill del histórico existente

La base actual conserva cada cruce como dos órdenes ejecutadas. Extender la inicialización SQL existente, que corre luego del DDL JPA, con un marcador de versión para ejecutar una sola vez el backfill de cada pareja. Emparejar las filas por jugador, comprador, vendedor, instante de ejecución, precio y cantidad; no importar órdenes no ejecutadas ni repetir la operación en reinicios. Probar contra una base histórica y una vacía.

## Reglas

- Una fila por operación completa: no duplicar por la perspectiva de compra/venta.
- Una operación solo se cuenta cuando la cantidad total de la orden se liquida.
- Una orden pendiente por falta de liquidez completa no genera registro ni altera agregados.
- Pendientes, cancelaciones previas al cruce y rechazos no alteran agregados.
- Consultas de agregación devuelven `COUNT`, `SUM(cantidad)` y `SUM(cantidad * precioLiquidado)`, con `COALESCE` para acumulados vacíos.
