# Investigación: caché semanal del ranking

## 1. Spring Cache Abstraction con Spring Boot 4

**Decisión**: usar `spring-boot-starter-cache`, habilitar caching en una clase de configuración dedicada y mantener las anotaciones `@Cacheable`/`@CacheEvict` de Spring.

**Rationale**: Spring Boot documenta `@EnableCaching` como activador de infraestructura de cache y `spring.cache.type=jcache` para seleccionar explícitamente el proveedor JCache. Su auto-configuración detecta JCache cuando hay un `CachingProvider` y acepta `spring.cache.jcache.config` para apuntar al XML. Spring recomienda no mezclar anotaciones Spring Cache y JCache en el mismo flujo.

**Alternativas consideradas**: Ehcache nativo o caché simple ConcurrentMap. Ehcache nativo evitaría la integración JCache solicitada; ConcurrentMap no ofrece la capacidad declarativa, límites y TTL pedidos.

**Fuentes**:
- Spring Boot, “Caching”: https://docs.spring.io/spring-boot/reference/io/caching.html
- Spring Framework, “Declarative Annotation-based Caching”: https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html

## 2. JCache, Ehcache 3 XML y objetos de dominio no serializables

**Decisión**: incorporar `javax.cache:cache-api` y Ehcache 3 con clasificador `jakarta`, usando el descriptor Ehcache XML como configuración JCache. Declarar una región heap-only con alias, clave `String`, valor `Object`, TTL y capacidad requeridos.

**Rationale**: JCache define el API estándar (`javax.cache`) y Ehcache aporta el `CachingProvider`. Ehcache documenta la integración con XML y caches nombradas. En Ehcache, una cache solo heap configurada mediante XML nativo almacena por referencia por defecto; esto evita exigir `Serializable` a `RankingPagina` o `RankingJugador`. No configurar copiers serializadores ni tiers off-heap/disk. El artefacto con clasificador debe declararse desde el catálogo mediante la API `variantOf`, porque Gradle Version Catalogs no admiten clasificadores dentro de TOML.

**Alternativas consideradas**: `MutableConfiguration` JCache por código, que almacena por valor de manera predeterminada y puede exigir `Serializable`; Ehcache por valor con copiers serializadores, que incumple el requisito de modelos libres de serialización.

**Fuentes**:
- Ehcache, “The Ehcache 3.x JSR-107 Provider”: https://www.ehcache.org/documentation/3.10/107.html
- Ehcache, “XML Configuration”: https://www.ehcache.org/documentation/3.10/xml.html
- Gradle, “Version Catalogs — Classifiers, artifact types, and capabilities”: https://docs.gradle.org/current/userguide/version_catalogs.html#sec:classifiers_artifact_types_and_capabilities

## 3. Generación de claves completas y determinísticas

**Decisión**: implementar un `KeyGenerator` dedicado que solo acepte los argumentos efectivos de `RankingServiceImpl.consultar(RankingFiltros)` y serialice explícitamente los componentes `pagina`, `limite`, `liga`, `equipo` y `posicion` en un formato `String` sin ambigüedad.

**Rationale**: Spring permite seleccionar un bean por `keyGenerator` en `@Cacheable`. Una codificación etiquetada/escapada evita colisiones por concatenación, conserva independencia por filtros y respeta que los filtros nulos equivalen a su ausencia. El constructor de `RankingFiltros` ya recorta entradas y rechaza texto vacío; la canonización vacía/nula del generador es defensa ante invocaciones no REST, sin relajar la validación del dominio.

**Alternativas consideradas**: la clave por defecto basada en el objeto `RankingFiltros` o `SimpleKey`; aunque el record ya tiene igualdad por valor, no produce la clave `String` solicitada ni hace explícita la canonicalización y el formato.

**Fuente**:
- Spring Framework, documentación de generación personalizada de claves en `@Cacheable`: https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html#cache-annotations-cacheable-key

## 4. Fallback ante fallos del proveedor

**Decisión**: implementar `CachingConfigurer.errorHandler()` con un `CacheErrorHandler` que registre excepciones de `get`, `put`, `evict` y `clear` sin relanzarlas.

**Rationale**: Spring indica que una excepción de lectura puede tratarse como miss al no propagarla. Para una invocación `@Cacheable` convencional, el handler se llama después del fallo inicial de lectura y la operación de negocio puede seguir; un fallo posterior de escritura llega separadamente al handler de put. Se debe conservar esa configuración no sincronizada si se pretende que el fallo de lectura ejecute el método y luego intente escritura tolerante.

**Alternativas consideradas**: `SimpleCacheErrorHandler`, que relanza por defecto y haría de la caché una dependencia de disponibilidad; omitir logs, lo que escondería fallos operativos.

**Fuentes**:
- Spring Framework Javadoc, `CacheErrorHandler`: https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/cache/interceptor/CacheErrorHandler.html
- Spring Framework Javadoc, `CachingConfigurer`: https://docs.spring.io/spring-framework/docs/7.1.x/javadoc-api/org/springframework/cache/annotation/CachingConfigurer.html

## 5. Scheduler semanal y pruebas

**Decisión**: agregar un componente scheduler con `@CacheEvict(allEntries = true)` y cron `0 0 13 * * TUE`, zona `${app.scheduling.zone:America/Argentina/Buenos_Aires}`. Reutilizar la activación `@EnableScheduling` que ya aporta `ValuationScheduler`; asignar `app.scheduling.zone` al valor operativo actual.

**Rationale**: Spring Cache invalida las entradas con `allEntries=true`; Spring `CronExpression` permite verificar la próxima ejecución de forma determinista. La llamada de prueba debe pasar por el proxy Spring para que actúe la anotación. Tests con un `CacheManager` del contexto verifican el borrado y el aislamiento de estado.

**Alternativas consideradas**: invalidación en cada scraping, que cambia la ventana semanal explícita; TTL sin purga, que no garantiza el evento semanal indicado; cambiar la zona actual del backend, que alteraría la valuación programada existente.

**Fuentes**:
- Spring Framework, operaciones `@CacheEvict`: https://docs.spring.io/spring-framework/reference/integration/cache/annotations.html#cache-annotations-evict
- Spring Framework Javadoc, `CronExpression`: https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/scheduling/support/CronExpression.html

## Decisiones cerradas y compatibilidad

- Se usará el BOM Spring Boot 4.0.0 para las versiones administradas, sin sobrescribirlas en el catálogo. El catálogo agrega alias y versión Ehcache solo si el BOM no gestiona ese artefacto.
- `spring-boot-starter-cache` ya incluye `spring-context-support`; se evitará mantener una declaración directa redundante si no existe otro consumidor.
- La constitución menciona JUnit 5, mientras la solicitud menciona JUnit 6 y el build actual usa starters administrados por Spring Boot 4. Las pruebas conservarán JUnit Jupiter y la versión efectiva se determinará por el BOM; no se forzará una dependencia de JUnit incompatible con él.
- No quedan clarificaciones funcionales abiertas.
