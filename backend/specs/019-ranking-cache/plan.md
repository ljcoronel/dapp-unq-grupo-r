# Plan de implementación: caché semanal del ranking

**Rama de feature**: `019-ranking-cache`  
**Fecha**: 2026-12-01  
**Especificación**: [spec.md](./spec.md)

## Resumen

Agregar una caché local en memoria para respuestas válidas de `GET /players/ranking`, conservando el servicio de persistencia como fuente de verdad. Spring Cache Abstraction gestionará las consultas con JCache (JSR-107) y Ehcache 3; una clave `String` incluirá todos los filtros y valores efectivos de paginación. La región tendrá TTL de siete días, límite de 500 entradas y una invalidación total cada martes a las 13:00 en la zona horaria operativa. Los fallos del proveedor se registrarán y no impedirán la consulta PostgreSQL.

No se agregan endpoints ni servicios para crear jugadores, no se modifica el scraping, el cálculo del ranking, su contrato REST ni el esquema de base de datos.

## Contexto técnico

**Lenguaje/versión**: Java 25.  
**Dependencias principales**: Spring Boot 4.0.0; `spring-boot-starter-cache`; `javax.cache:cache-api`; Ehcache 3 con clasificador `jakarta`. Las versiones administradas por el BOM de Spring Boot no se fijan en el módulo.  
**Persistencia**: PostgreSQL existente, sin cambios de esquema; la caché es heap en memoria por instancia.  
**Pruebas**: Gradle, JUnit Jupiter gestionado por el stack Spring Boot, Mockito, Testcontainers para PostgreSQL y ArchUnit para arquitectura. La versión efectiva de JUnit se verifica con el BOM; no se añade una versión autónoma.  
**Plataforma**: servicio web Spring MVC.  
**Tipo de proyecto**: aplicación backend dentro del monorepo.  
**Objetivo de rendimiento**: una consulta repetida con la misma clave no ejecuta otra consulta de ranking en el repositorio mientras la entrada siga vigente. No se especifica un objetivo de latencia numérico.  
**Restricciones**: clave y resultado por combinación de parámetros; TTL máximo de siete días; 500 entradas; fallback transparente ante fallos de caché; validación antes del método cacheado; respuestas válidas vacías se cachean y respuestas fallidas no.  
**Alcance**: endpoint existente `GET /players/ranking`, servicio, configuración JCache/Ehcache, purga semanal, pruebas de caché y prueba de integración E2E sobre PostgreSQL.

### Decisiones de diseño

- Declarar alias de dependencias en `backend/gradle/libs.versions.toml`; aplicar el clasificador Ehcache `jakarta` con `variantOf(libs.ehcache) { classifier('jakarta') }` en Gradle, dado que los catálogos no codifican clasificadores directamente.
- Definir `playersRankingCache` en `ehcache.xml`, con clave `String`, valor `Object`, TTL de siete días y heap de 500 entradas. La configuración heap-only de Ehcache XML mantiene los resultados por referencia; no se agregan `Serializable` ni serializadores de dominio.
- Exponer un `KeyGenerator` denominado `rankingCacheKeyGenerator`, con componentes etiquetados y codificados sin ambigüedad: `pagina`, `limite`, `liga`, `equipo` y `posicion`. El valor nulo/vacío se canoniza según las reglas de filtros válidos; el separador/escape evita colisiones entre valores con delimitadores.
- Anotar `RankingServiceImpl.consultar` con `@Cacheable`, clave generada y exclusión de resultado nulo. Las excepciones de consulta no se conservan; una página vacía no nula sí.
- Implementar `CacheErrorHandler` para lectura, escritura, evicción y limpieza. Se registra cada error; `handleCacheGetError` no relanza y permite que Spring invoque el método de negocio como un miss.
- Agregar `RankingCacheScheduler` como componente. El contexto ya activa scheduling por `ValuationScheduler`; se conserva esa activación existente. El cron será `0 0 13 * * TUE`, con zona `${app.scheduling.zone:America/Argentina/Buenos_Aires}`. `app.scheduling.zone` se configura con el mismo valor operativo vigente de `spring.task.scheduling.time-zone`.
- Las pruebas con contexto Spring limpian explícitamente `playersRankingCache` antes/después de cada caso. El test unitario simple conserva su alcance, y los casos de interacción con anotaciones se ejecutan con proxy/contexto Spring.
- La validación arquitectónica se extiende para impedir dependencias del dominio a `javax.cache..` y `org.ehcache..`, además de Spring/JPA.

## Revisión de constitución

| Principio | Evaluación | Evidencia/mitigación |
|---|---|---|
| Monorepo y separación backend/frontend | Cumple | Cambios de diseño limitados al backend. |
| Arquitectura por capas y dominio puro | Cumple | Caché en `config` y `service`; sin imports de framework/caché en `com.dappunq.model`. |
| Modelo enriquecido y validación por capas | Cumple | No se trasladan reglas de negocio al controlador ni a la caché; `RankingFiltros` y el controlador validan antes del servicio. |
| Pruebas y calidad | Cumple | Pruebas JUnit/Mockito, integración PostgreSQL con Testcontainers, E2E en su paquete y ArchUnit sobre `src/main/java`. |
| Dependencias/versiones | Cumple | Dependencias gestionadas por el BOM y el catálogo, con el clasificador Ehcache aplicado en Gradle. |
| API/Postman | Cumple | No se agrega ni cambia un endpoint; el contrato `GET /players/ranking` se documenta como referencia sin alterar la colección por endpoints nuevos. |

No se identifican violaciones que requieran excepciones ni cambios al dominio o persistencia.

## Estructura del proyecto

### Artefactos de esta feature

```text
backend/specs/019-ranking-cache/
├── plan.md
├── research.md
├── data-model.md
├── contracts/
│   └── players-ranking.md
└── quickstart.md
```

### Código y pruebas previstos para la implementación posterior

```text
backend/
├── gradle/libs.versions.toml
└── app/
    ├── build.gradle
    └── src/
        ├── main/
        │   ├── java/com/dappunq/config/
        │   │   ├── CacheConfig.java
        │   │   └── RankingCacheScheduler.java
        │   ├── java/com/dappunq/service/RankingServiceImpl.java
        │   └── resources/
        │       ├── application.properties
        │       └── ehcache.xml
        └── test/java/com/dappunq/
            ├── architecture/ArchitectureRulesTest.java
            ├── service/RankingServiceImplTest.java
            ├── integration/RankingCacheSchedulerTest.java
            └── e2e/RankingControllerE2ETest.java
```

**Decisión de estructura**: reutilizar módulos y paquetes actuales del backend. La infraestructura de caché se mantiene en `com.dappunq.config`; la consulta cacheada permanece en el servicio existente; no se crean modelos de dominio ni entidades de persistencia para la caché.

## Estrategia de verificación

1. Verificar claves independientes ante cambios de cada campo efectivo de filtros/paginación y hits para una misma combinación.
2. Verificar cacheo de páginas vacías, validación `400` antes del servicio y ausencia de cacheo de excepciones.
3. Simular error de `get`/`put` del proveedor con el handler activo y comprobar la consulta de repositorio y respuesta exitosa; verificar también que evicción y limpieza reportan el error sin propagarlo.
4. Parsear la expresión con `CronExpression`, comprobar próxima ejecución martes 13:00 en la zona indicada y comprobar que el método invocado a través del proxy limpia la región.
5. Ejecutar el escenario E2E con PostgreSQL Testcontainers: obtener y cachear ranking, ingresar datos mediante el endpoint existente de scraping, observar la respuesta aún cacheada y luego de la purga comprobar que la siguiente respuesta refleja persistencia actualizada.
6. Ejecutar pruebas específicas y `.\gradlew.bat test` desde `backend`; Docker debe estar disponible para Testcontainers.
7. Confirmar que ArchitectureRulesTest analiza solo producción y que los modelos de ranking no importan Spring Cache, JCache ni Ehcache.

## Riesgos y mitigaciones

- La caché es local a la instancia y no coordina invalidez entre varias réplicas; el alcance solicitado es memoria por proceso. Si se despliega más de una instancia, cada una ejecutará su purga semanal independiente.
- Una falla de caché puede degradar latencia/carga de PostgreSQL, pero no la disponibilidad funcional del endpoint; los errores quedan observables en logs.
- El E2E de scraping no debe depender de una web externa inestable. Se debe controlar la frontera externa del scraper con fixtures/dobles y comprobar que el flujo existente de `POST /quotes/scrape` persiste datos en PostgreSQL.
- Las anotaciones Spring Cache requieren invocación por proxy; las pruebas de cache-hit y evicción deben usar el bean gestionado por el contexto, no instanciar manualmente el servicio/scheduler.

## Seguimiento

Los detalles de compatibilidad y las fuentes consultadas están en [research.md](./research.md); las entidades y estado de caché en [data-model.md](./data-model.md); el contrato REST actual en [contracts/players-ranking.md](./contracts/players-ranking.md); y los pasos reproducibles en [quickstart.md](./quickstart.md).
