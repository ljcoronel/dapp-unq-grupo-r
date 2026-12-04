# Plan de implementacion: metricas avanzadas

**Branch de trabajo**: `feature/mas-metricas` | **Fecha**: 2026-12-04 | **Spec**: [spec.md](./spec.md)

**Entrada**: `backend/specs/021-metricas-avanzadas/spec.md` y los requisitos de alcance confirmados para esta revision.

## Resumen

Exponer cuatro metricas de negocio sin alterar el flujo de ordenes ni agregar persistencia: tres `Gauge` consultaran agregados de solo lectura sobre las ordenes existentes en estado `EJECUTADA`, filtrando `tipoOperacion = COMPRA` para contar cada cruce una sola vez; un `Counter` por instancia registrara el inicio de `POST /quotes/scrape`. `MetricsConfig` registrara los medidores y `EndpointAuditAspect` incrementara el contador exclusivamente al interceptar la ejecucion de `QuoteControllerRest.scrape`.

No se crearan entidades ni tablas, no se incorporara backfill y no se cambiara codigo de dominio, servicios de ordenes, controladores, `WhoScoredScrapingService` o `SecurityConfig`. El matching y la liquidacion existentes permaneceran intactos.

## Contexto tecnico

**Lenguaje/version**: Java 25
**Dependencias principales**: Spring Boot 4, Spring Data JPA, Micrometer, Actuator, `micrometer-registry-prometheus`, Spring AOP, ArchUnit
**Persistencia**: PostgreSQL; tabla existente `ordenes` y entidad `OrdenEntity`
**Pruebas**: JUnit 5, Mockito, Testcontainers PostgreSQL, MockMvc, pruebas de contrato y `ArchitectureRulesTest`
**Plataforma**: backend Spring Boot del monorepo
**Tipo de proyecto**: servicio web/API
**Metas de rendimiento**: sin SLO especificado; usar agregados SQL y no cargar ordenes para calcular metricas
**Restricciones**: cambios de lectura solamente en persistencia para metricas; sin entidad/tabla adicional; conservar exactitud decimal del agregado de volumen hasta la conversion requerida por Micrometer; contador solo en memoria por instancia; mantener intactos los componentes excluidos y las reglas de seguridad
**Alcance**: tres metricas transaccionales historicas, una metrica de ejecuciones de scraping y sus pruebas/documentacion; sin endpoints nuevos ni infraestructura externa de Prometheus/Grafana

## Verificacion constitucional

| Principio | Resultado | Aplicacion |
|---|---|---|
| Monorepo y capas | PASS | `MetricsConfig` consume el repositorio de ordenes existente, sin llevar calculos a controladores o servicios de negocio. |
| Aislamiento del dominio | PASS | No se modifican clases bajo `model/order`; Micrometer y JPA permanecen fuera del dominio. |
| Persistencia y convenciones | PASS | Se agregan consultas de lectura a los repositorios existentes; no hay entidad ni tabla nueva. |
| Pruebas | PASS | Se cubren unidad, PostgreSQL/Testcontainers, E2E MockMvc, contrato y `ArchitectureRulesTest`. |
| Auditoria centralizada | PASS | El `Counter` se incrementa solo en `EndpointAuditAspect` al comenzar el endpoint indicado. |
| Seguridad | PASS | `SecurityConfig`, JWT, API Key y respuestas/rutas existentes no se alteran. |
| Entregables | PASS | Se actualizan el contrato de observabilidad y la guia de validacion. No hay endpoint nuevo que requiera un cambio de Postman. |

No hay violaciones constitucionales que requieran justificacion.

## Estructura del proyecto

### Documentacion de esta feature

```text
backend/specs/021-metricas-avanzadas/
├── plan.md
├── research.md
├── data-model.md
├── contracts/
│   └── actuator-metrics.md
└── quickstart.md
```

### Codigo y pruebas previstos para implementacion

```text
backend/app/src/main/java/com/dappunq/
├── config/MetricsConfig.java
├── aspect/EndpointAuditAspect.java
└── persistence/order/
    ├── JpaOrdenEntityRepository.java
    ├── OrdenRepository.java
    └── OrdenRepositoryImpl.java

backend/app/src/test/java/com/dappunq/
├── aspect/EndpointAuditAspectTest.java
├── config/MetricsConfigTest.java
├── integration/order/OrderMetricsIntegrationTest.java
├── e2e/ActuatorMetricsE2ETest.java
├── contract/ActuatorMetricsContractTest.java
└── architecture/ArchitectureRulesTest.java
```

**Decision de estructura**: mantener la configuracion de medidores en `config`, la instrumentacion transversal en el aspecto existente, y los agregados en las interfaces/implementacion de persistencia existentes. Las pruebas E2E permanecen en `e2e`; las de base de datos en `integration`.

## Secuencia de implementacion

1. Agregar metodos de consulta de solo lectura a `JpaOrdenEntityRepository` y exponerlos a `MetricsConfig` mediante `OrdenRepository`/`OrdenRepositoryImpl`.
2. Calcular conteo, unidades y volumen exclusivamente sobre filas con `estado = EJECUTADA` y `tipoOperacion = COMPRA`. Usar `COUNT`, `SUM(cantidad)` y `SUM(cantidad * precioLiquidado)`, con resultados vacios equivalentes a cero. Mantener el calculo monetario decimal hasta su conversion a `double` para el Gauge.
3. Registrar los tres Gauge en `MetricsConfig`, siguiendo el patron existente de `dapp.registered.users.total`; consultar de nuevo el agregado al leer el medidor para reflejar el historico persistido y nuevas liquidaciones.
4. Registrar `dapp.scraping.executions.total` como `Counter` en `MetricsConfig` y proveerlo al aspecto. En `EndpointAuditAspect`, incrementarlo una sola vez antes de `proceed()` unicamente cuando se intercepta `POST /quotes/scrape` en `QuoteControllerRest.scrape`.
5. Agregar pruebas unitarias, de integracion PostgreSQL/Testcontainers, E2E MockMvc, de contrato y ejecutar `ArchitectureRulesTest`. En las pruebas de esta feature que necesiten jugadores, obtenerlos invocando el flujo `POST /quotes/scrape` con un sustituto determinista del scraping; no crear jugadores directamente en los fixtures de ordenes ni depender de WhoScored en vivo.
6. Verificar los nombres, unidades, descripciones, valores y permisos desde las respuestas Actuator/Prometheus. No modificar `SecurityConfig` ni los contratos de endpoints existentes.

## Decisiones importantes

- **Un cruce contado una vez**: cada cruce liquidado existente deja una fila compradora y una vendedora ejecutadas. El filtro de compras selecciona un solo lado. Los casos con liquidez del superusuario quedan incluidos si su orden compradora ejecutada pertenece a ese lado.
- **Fuente historica**: las ordenes ejecutadas existentes son la fuente de verdad; los Gauge se recalculan por consulta y no necesitan inicializacion, backfill, marcador ni estado duplicado.
- **Volumen**: se agrega `cantidad * precioLiquidado` en decimal desde la persistencia, una vez por orden compradora ejecutada; se convierte a `double` solamente al publicar el Gauge.
- **Ambito del contador**: solo la entrada efectiva al metodo de `POST /quotes/scrape` se cuenta. El incremento ocurre antes de continuar al scraping, por lo que un fallo posterior no lo revierte; solicitudes rechazadas antes de invocar el metodo no cuentan.
- **Aislamiento de pruebas**: los tests de ordenes que necesitan jugadores pasan por el flujo de scraping con una respuesta/sustituto local determinista; no se cambia `WhoScoredScrapingService` ni se usa la fuente externa en pruebas automatizadas.
- **Compatibilidad HTTP**: no se agregan rutas. Se mantienen los permisos vigentes: health y Prometheus publicos, catalogo/detalle Actuator protegidos y scrape publico.
- **Alcance documental**: `tasks.md` es un artefacto de la fase `/speckit-tasks` y todavia contiene tareas anteriores que proponen entidad, cambios de dominio y servicios. Debe regenerarse con esa fase antes de implementar para que no contradiga este plan.

## Riesgos y mitigaciones

| Riesgo | Mitigacion |
|---|---|
| Contar ambas filas del cruce | Filtrar por `tipoOperacion = COMPRA` y probar cruces normales y con superusuario. |
| Incluir ordenes pendientes o canceladas | Aplicar explicitamente `estado = EJECUTADA` en cada agregado y probar estados excluidos. |
| Agregado vacio o volumen sin precision | Probar cero para historial vacio y comparar un volumen decimal conocido en PostgreSQL antes de conversion a `double`. |
| Contador incrementado por otra ruta o varias veces | Acotar el punto de incremento al metodo y request exactos; probar `recalculate`, requests invalidas, exito y fallo posterior. |
| Cambiar accidentalmente seguridad o resultado HTTP | No editar `SecurityConfig` ni controladores; mantener verificaciones MockMvc de acceso y respuesta. |
| Datos de jugadores inestables o externos en pruebas | Pasar por el endpoint de scraping con sustituto determinista del flujo, sin red externa. |

## Seguimiento de complejidad

No se agregan modulos, entidades, tablas ni servicios de negocio. No se identifican violaciones constitucionales ni complejidad adicional que requiera justificacion.
