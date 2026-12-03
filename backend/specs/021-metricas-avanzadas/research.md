# Investigación y decisiones

## Persistencia y liquidaciones

- **Decisión**: registrar una entidad de ejecución por fill completado y agregar las métricas desde ese registro.
- **Rationale**: cada cruce actual actualiza ambas órdenes; agregar las filas de órdenes duplicaría el conteo, los tokens y el volumen. Además, el matching actual requiere cantidades iguales y no tiene un identificador de fill que permita reconstruir parcialidades.
- **Alternativas consideradas**: dividir órdenes ejecutadas entre dos o deduplicarlas por comprador, vendedor, jugador, fecha, precio y cantidad. Se descartan porque no distinguen de forma robusta varios fills de una misma orden ni ejecuciones parciales concurrentes.
- **Atomicidad**: la fila de ejecución y los cambios de órdenes, saldos y tenencias se confirman en la transacción de liquidación.
- **Histórico**: usar la inicialización SQL ya configurada y diferida hasta después del DDL JPA; un marcador de versión ejecuta el backfill de pares históricos una sola vez y previene su repetición en reinicios.

## Agregación Micrometer/PostgreSQL

- **Decisión**: extender `MetricsConfig` con tres gauges respaldados por consultas de persistencia sobre las ejecuciones.
- **Rationale**: PostgreSQL es fuente de verdad durable; el recálculo por agregación restaura automáticamente los acumulados tras un reinicio.
- **Agregados**: `COUNT(*)`, `COALESCE(SUM(cantidad), 0)` y `COALESCE(SUM(cantidad * precio_liquidado), 0)`.
- **Precisión**: conservar el volumen como `BigDecimal` en consulta/acumulación y convertirlo a `double` solo al exponer el gauge.
- **Alternativa descartada**: counters de memoria incrementados al liquidar, porque se perdería el histórico tras reinicios.

## Instrumentación de scraping

- **Decisión**: registrar el Counter Micrometer en `MetricsConfig` e incrementarlo en `EndpointAuditAspect` al entrar al método REST de `POST /quotes/scrape`, antes de continuar hacia el servicio y la comunicación externa.
- **Rationale**: la instrumentación transversal se centraliza en AOP, cuenta éxitos y fallos posteriores de integración, y no incluye otros callers del servicio.
- **Alcance**: solo ese endpoint, como confirmó el usuario. El binding/validación HTTP precede a la ejecución del método, por lo que las solicitudes que no llegan a iniciarlo no cuentan. El counter reinicia en cero por instancia.
- **Alternativas descartadas**: instrumentar el controlador mezcla la preocupación transversal con el endpoint; instrumentar `WhoScoredScrapingService` incluiría otros llamadores como recálculos.

## Scraping en pruebas y contratos

- **Decisión**: las pruebas que necesiten jugadores invocan `/quotes/scrape` o simulan su flujo con el servicio mockeado y persistencia de datos de prueba. La suite no depende de la fuente WhoScored en vivo.
- **Rationale**: scraping es la vía exclusiva para obtener jugadores; los fixtures no deben crear jugadores por fuera de ese flujo.
- **OpenAPI**: no se agregan rutas, parámetros o respuestas; verificar que el OpenAPI existente no tenga regresiones. El contrato de nombres, tipos, unidades y permisos de Actuator queda en `contracts/actuator-metrics.md` y en Postman.
