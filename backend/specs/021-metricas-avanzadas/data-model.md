# Modelo de datos y metricas

## Fuente de datos transaccional

No se agrega entidad, tabla ni modelo de dominio. Las metricas transaccionales se calculan sobre la entidad persistente existente `OrdenEntity`, que mapea la tabla `ordenes`.

Cada cruce actualiza una orden compradora y una vendedora a `EJECUTADA`. Ambas filas tienen cantidad, precio liquidado y referencias de las contrapartes. El agregado usa solo la fila compradora (`tipoOperacion = COMPRA`) para representar cada cruce una vez, incluso cuando la contraparte proveedora es el superusuario.

| Dato | Campo existente | Regla de inclusion |
|---|---|---|
| Tipo de operacion | `tipoOperacion` | Solo `COMPRA`. |
| Estado | `estado` | Solo `EJECUTADA`. |
| Unidades | `cantidad` (`Integer`) | Suma una vez por fila compradora ejecutada. |
| Precio efectivo | `precioLiquidado` (`BigDecimal`) | Precio aplicado al cruce completo. |
| Volumen | `cantidad * precioLiquidado` | Suma decimal por fila compradora; no redondear adicionalmente. |

Las consultas son de solo lectura en `JpaOrdenEntityRepository`, se exponen por `OrdenRepository` y se delegan desde `OrdenRepositoryImpl`. El historial vacio debe producir cero. No hay backfill: los registros existentes son la fuente historica y se consultan en cada lectura del Gauge.

## Metricas expuestas

| Nombre Micrometer | Exportacion Prometheus esperada | Tipo | Agregado/semantica | Unidad |
|---|---|---|---|---|
| `dapp.market.transactions.total` | `dapp_market_transactions_total` | Gauge | Conteo de ordenes de compra ejecutadas | `transactions` |
| `dapp.market.tokens.traded.total` | `dapp_market_tokens_traded_total` | Gauge | Suma de cantidad de ordenes de compra ejecutadas | `tokens` |
| `dapp.market.volume.traded.total` | `dapp_market_volume_traded_total` | Gauge | Suma decimal de cantidad por precio liquidado | `credits` |
| `dapp.scraping.executions.total` | `dapp_scraping_executions_total` | Counter | Inicios efectivos de `POST /quotes/scrape` en la instancia actual | `executions` |

Los tres Gauge consultan agregados persistidos. El volumen se conserva en tipo decimal durante la consulta y se transforma a `double` solo al exponer el medidor. El Counter de scraping es volátil, incrementa una vez antes de continuar la invocacion interceptada y comienza en cero por instancia.

La exportacion Prometheus debe validarse con el registry real para confirmar nombre normalizado, HELP/TYPE y valor. No se agregan contadores transaccionales en memoria, eventos, marcadores de backfill ni metricas tecnicas.

## Reglas

- Contar solo filas `EJECUTADA` de tipo `COMPRA`; no sumar la orden vendedora del mismo cruce.
- Excluir filas pendientes, canceladas o rechazadas.
- Incluir las compras ejecutadas cuyo vendedor sea el superusuario.
- Usar `COALESCE` o equivalente para que los agregados vacios sean cero.
- Calcular el volumen a partir de `cantidad` y `precioLiquidado`, sin redondeo extra antes de Micrometer.
- Incrementar el Counter unicamente al interceptar el metodo de `QuoteControllerRest` correspondiente a `POST /quotes/scrape`.
- No modificar modelo, servicios de ordenes, controladores, scraper ni seguridad para materializar las metricas.
