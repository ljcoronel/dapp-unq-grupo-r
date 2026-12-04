# Contrato de métricas de negocio

## Endpoints existentes

No se agregan rutas HTTP.

- `GET /actuator/prometheus`: público; exporta nombre, tipo, descripción y valor.
- `GET /actuator/metrics/{nombre}`: requiere JWT.
- `GET /actuator/metrics`: catálogo protegido con JWT.
- `GET /actuator/health`: público.
- `POST /quotes/scrape`: continúa público, sin JWT ni API Key.

No modificar `SecurityConfig`.

## Métricas

| Identificador Actuator | Identificador Prometheus | Tipo | Unidad | Semántica |
|---|---|---|---|---|
| `dapp.market.transactions.total` | `dapp_market_transactions_total` | Gauge | `transactions` | Operaciones de mercado completamente liquidadas, cada una contada una vez. |
| `dapp.market.tokens.traded.total` | `dapp_market_tokens_traded_total` | Gauge | `tokens` | Unidades transferidas acumuladas en operaciones completamente liquidadas. |
| `dapp.market.volume.traded.total` | `dapp_market_volume_traded_total` | Gauge | `credits` | Suma de cantidad por precio liquidado, calculada en decimal y expuesta como `double`. |
| `dapp.scraping.executions.total` | `dapp_scraping_executions_total` | Counter | `executions` | Inicios válidos desde `POST /quotes/scrape` durante la vida de la instancia. |

Las descripciones y nombres normalizados deben verificarse contra la salida real del registry, especialmente la normalización del Counter.

## Errores y compatibilidad

Los fallos externos posteriores al inicio del scraping no revierten el incremento del Counter. La instrumentación no altera la respuesta HTTP ni otras reglas de acceso. El contrato OpenAPI existente debe seguir validando; estas métricas se documentan aquí y en la colección Postman porque no requieren nuevas rutas de negocio.
