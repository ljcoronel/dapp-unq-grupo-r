# Contrato de metricas de negocio

## Endpoints existentes

No se agregan rutas HTTP ni se modifica el contrato OpenAPI de negocio.

| Endpoint | Acceso vigente | Uso |
|---|---|---|
| `GET /actuator/prometheus` | Publico | Exporta las cuatro metricas para recoleccion. |
| `GET /actuator/health` | Publico | Estado de salud existente. |
| `GET /actuator/metrics` | JWT | Catalogo de medidores. |
| `GET /actuator/metrics/{nombre}` | JWT | Detalle de una metrica. |
| `POST /quotes/scrape` | Publico, sin JWT ni API Key | Inicio del scraping contado por instancia. |

`SecurityConfig` permanece intacto. No se cambian permisos de rutas de negocio, JWT, API Key ni el resultado HTTP del endpoint de scraping.

## Metricas

| Identificador Actuator | Identificador Prometheus esperado | Tipo | Unidad | Semantica |
|---|---|---|---|---|
| `dapp.market.transactions.total` | `dapp_market_transactions_total` | Gauge | `transactions` | Cruces completamente ejecutados contados una vez mediante la fila de compra. |
| `dapp.market.tokens.traded.total` | `dapp_market_tokens_traded_total` | Gauge | `tokens` | Suma de unidades de las filas compradoras ejecutadas. |
| `dapp.market.volume.traded.total` | `dapp_market_volume_traded_total` | Gauge | `credits` | Suma decimal de cantidad por precio liquidado de las compras ejecutadas. |
| `dapp.scraping.executions.total` | `dapp_scraping_executions_total` | Counter | `executions` | Inicios de `POST /quotes/scrape` desde que inicio la instancia. |

Cada metrica debe tener descripcion clara y unidad. Las tres metricas de mercado consultan `ordenes` con `estado = EJECUTADA` y `tipoOperacion = COMPRA`; los agregados vacios se informan como cero. El Counter se registra en `MetricsConfig` y solo `EndpointAuditAspect` lo incrementa al interceptar el request/metodo exacto, antes de continuar al scraping.

## Criterios de contrato

- Confirmar nombres Actuator, normalizacion Prometheus, `HELP`, `TYPE`, descripcion, unidad y valores desde el registry real.
- Confirmar que `/actuator/prometheus` y `/actuator/health` se leen sin JWT y que catalogo/detalle de metricas conservan autenticacion.
- Confirmar que `POST /quotes/scrape` continua disponible sin credenciales y que un fallo posterior al inicio conserva el incremento.
- Confirmar que solicitudes que no invocan el metodo (por ejemplo, parametros invalidos) no incrementan el Counter.
- No crear rutas nuevas, modificar OpenAPI de negocio, ni alterar `SecurityConfig`.
