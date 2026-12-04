# Investigacion y decisiones

## Agregados transaccionales desde ordenes existentes

- **Decision**: consultar las filas de `OrdenEntity` cuyo estado sea `EJECUTADA` y cuyo tipo sea `COMPRA`, exponiendo los agregados a traves de `JpaOrdenEntityRepository` y `OrdenRepository`.
- **Evidencia**: `MetricsConfig` ya crea el Gauge `dapp.registered.users.total` usando un metodo de repositorio. `OrdenEntity` contiene `tipoOperacion`, `cantidad` (`Integer`), `precioLiquidado` (`BigDecimal`) y `estado`. El flujo de ordenes persiste ambas partes de un cruce como ejecutadas.
- **Rationale**: seleccionar solo compras cuenta cada cruce una vez sin persistir otra representacion ni tocar la liquidacion.
- **Agregados**: `COUNT` para cruces, `SUM(cantidad)` para tokens y `SUM(cantidad * precioLiquidado)` para volumen; resolver el historial vacio como cero.
- **Alternativas descartadas**: sumar ambos lados de `ordenes` duplicaria todas las metricas. Crear entidad, tabla o backfill duplicaria informacion y no es necesario para reconstruir el total desde el estado persistido.

## Registro de Gauge con Micrometer

- **Decision**: registrar tres Gauge en `MetricsConfig`, enlazados a consultas del repositorio. Mantener el volumen en `BigDecimal` en persistencia y convertirlo a `double` solo en la funcion de lectura del Gauge.
- **Rationale**: las consultas a la base son el patron existente para valores historicos; la lectura devuelve inmediatamente los acumulados actuales y sobrevive reinicios sin counters en memoria para transacciones.
- **Alternativa descartada**: actualizar counters al liquidar acoplaria la metrica al servicio de negocio prohibido y perderia historico al reiniciar.

## Conteo AOP de scraping

- **Decision**: registrar `dapp.scraping.executions.total` como `Counter` en `MetricsConfig` e inyectarlo a `EndpointAuditAspect`. Incrementar antes de `proceed()` solo si la invocacion interceptada corresponde al metodo `scrape` de `QuoteControllerRest` y al request `POST /quotes/scrape`.
- **Rationale**: el metodo del controlador es el limite observable del inicio efectivo. El incremento previo a la continuacion permanece si el scraping falla posteriormente. Binding/validacion que impide invocar el metodo no incrementa el contador.
- **Alternativas descartadas**: modificar el controlador duplica instrumentacion transversal; instrumentar `WhoScoredScrapingService` incluiria llamadores ajenos al endpoint publico. No se modifica esa clase.
- **Ciclo de vida**: el `Counter` es local al registry de la instancia y arranca en cero al iniciar una instancia nueva.

## Pruebas, scraping y seguridad

- **Decision**: las pruebas que requieren jugadores invocan `POST /quotes/scrape` con un sustituto local determinista para producir/persistir el catalogo de prueba; no construyen jugadores manualmente en las pruebas de ordenes ni usan la fuente WhoScored en vivo.
- **Rationale**: mantiene el flujo de provision de jugadores alineado con el requisito, a la vez que evita red externa e inestabilidad. No requiere cambiar `WhoScoredScrapingService`.
- **Pruebas**: cubrir consulta de agregados con PostgreSQL/Testcontainers, lectura de gauges y filtro AOP con pruebas unitarias, canales Actuator/Prometheus mediante MockMvc, contrato de nombres/tipos/descripciones/unidades y `ArchitectureRulesTest`.
- **Seguridad**: no hay endpoints nuevos. Se conservan sin cambios `SecurityConfig`, el acceso publico a health/Prometheus y scrape, y el acceso JWT a `/actuator/metrics` y su detalle.
- **Contrato HTTP**: no se modifican rutas ni OpenAPI de negocio; el contrato de observabilidad documenta las cuatro metricas y sus permisos.
