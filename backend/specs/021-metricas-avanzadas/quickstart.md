# Validacion rapida: metricas avanzadas

## Requisitos

- JDK 25 y Docker disponibles para los tests con Testcontainers.
- Ejecutar comandos desde `backend/`.
- No se requiere un servidor externo de Prometheus/Grafana ni acceso en vivo a WhoScored.

## Validacion automatizada

1. **Pruebas unitarias**: verificar los tres Gauge con resultados de repositorio conocidos, historico vacio y precision de volumen; comprobar que `EndpointAuditAspect` incrementa el Counter una vez solo para `QuoteControllerRest` en `POST /quotes/scrape`, tambien si `proceed()` falla despues del inicio.
2. **Integracion PostgreSQL/Testcontainers**: consultar datos de ordenes persistidas y comprobar conteo, tokens y volumen usando solo filas `EJECUTADA` de compra. Incluir operaciones con proveedor superusuario y excluir ordenes pendientes/canceladas/rechazadas. Confirmar que el historico se recupera al recrear el contexto sin entidad, tabla ni backfill nuevos.
3. **Datos de jugadores de prueba**: cuando una prueba de esta feature requiera jugadores, invocar `POST /quotes/scrape` con un sustituto local determinista en la frontera de scraping; obtener luego los jugadores persistidos por ese flujo. No insertar jugadores directamente desde fixtures de ordenes ni usar WhoScored en vivo.
4. **E2E MockMvc**: verificar health y Prometheus sin JWT, catalogo/detalle Actuator con y sin JWT, scrape sin credenciales, incremento exacto del Counter ante un inicio efectivo y ausencia de incremento cuando la validacion evita invocar el metodo.
5. **Contrato y arquitectura**: comprobar nombres, tipos, descripciones, unidades y nombres Prometheus normalizados; ejecutar `ArchitectureRulesTest`. Verificar que `SecurityConfig` y el contrato HTTP de negocio no cambian.
6. Ejecutar la suite de backend:

```powershell
.\gradlew test
```

## Inspeccion opcional

Con backend y PostgreSQL activos:

- Leer `/actuator/prometheus` sin JWT y confirmar los tres gauges y el Counter con sus valores.
- Leer `/actuator/metrics/{nombre}` con JWT y verificar descripciones y unidades.
- Confirmar `401` para catalogo/detalle sin JWT, y acceso publico a health, Prometheus y `POST /quotes/scrape`.
- Crear/reiniciar el contexto con ordenes ejecutadas persistidas: los tres Gauge deben reflejar el mismo acumulado; el Counter de scraping debe volver a cero en una instancia nueva.
- Probar una solicitud con parametros invalidos y confirmar que no se incremento el Counter; provocar un fallo posterior al inicio y confirmar que el incremento permanece.

No se deben realizar llamadas a WhoScored en vivo durante las pruebas automatizadas.

## Resultado de la validacion ejecutada

- `.\gradlew test --tests 'com.dappunq.config.MetricsConfigTest' --tests 'com.dappunq.contract.ActuatorMetricsContractTest' --tests 'com.dappunq.aspect.EndpointAuditAspectTest' --tests 'com.dappunq.integration.order.OrderMarketIntegrationTest' --tests 'com.dappunq.e2e.ActuatorMetricsE2ETest' --tests 'com.dappunq.e2e.ScrapingApiKeyE2ETest`: aprobado.
- `.\gradlew test --tests 'com.dappunq.architecture.ArchitectureRulesTest'`: aprobado.
- `.\gradlew test`: suite completa aprobada.
- Las cuatro metricas quedaron registradas con nombre, descripcion y unidad; los tres gauges consultan las compras ejecutadas persistidas y el counter comienza en cero por instancia.
