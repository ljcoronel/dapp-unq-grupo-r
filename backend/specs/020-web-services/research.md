# Investigación: Auditoría transversal de endpoints REST

## Decisiones

### 1. Starter AOP para Spring Boot 4.0.0

- **Decisión**: Incorporar `org.springframework.boot:spring-boot-starter-aspectj` sin versión explícita y usar Spring AOP con `@Aspect`, `@Around` y `@Pointcut`.
- **Rationale**: El artefacto `spring-boot-starter-aspectj:4.0.0` existe en Maven Central y declara `spring-aop` junto con `aspectjweaver`. La documentación de Spring Boot 4 indica que el proxy AOP se configura automáticamente y no requiere `@EnableAspectJAutoProxy` cuando AspectJ está en el classpath. `spring-boot-starter-aop:4.0.0` no se publica (404); usar literalmente el nombre propuesto en el input rompería la resolución de Gradle.
- **Alternativas consideradas**: Agregar `spring-aop` y `aspectjweaver` por separado; se prefiere el starter administrado por Boot. Migrar a weaving de AspectJ; no es necesario para advice sobre beans Spring y añade configuración no solicitada.
- **Fuentes**: [Spring Boot 4.0 AOP](https://docs.spring.io/spring-boot/4.0/reference/features/aop.html), [starter-aspectj 4.0.0 en Maven Central](https://repo.maven.apache.org/maven2/org/springframework/boot/spring-boot-starter-aspectj/4.0.0/spring-boot-starter-aspectj-4.0.0.pom), [starter-aop 4.0.0 no publicado](https://repo.maven.apache.org/maven2/org/springframework/boot/spring-boot-starter-aop/4.0.0/).

### 2. Stack de logging

- **Decisión**: Usar SLF4J desde Java y conservar Logback como implementación del starter de Spring Boot; personalizar con `logback-spring.xml`.
- **Rationale**: La guía de Boot confirma que los starters usan Logback por defecto, que la salida de consola es predeterminada y que `logging.file.name` configura salida a archivo. El código de producción no debe depender de tipos internos de Logback; su configuración de appender vive en XML.
- **Alternativas consideradas**: `java.util.logging` o Log4j2; se descartan para mantener la pila del proyecto y evitar migraciones o acoplamientos.
- **Fuente**: [Spring Boot 4.0 logging](https://docs.spring.io/spring-boot/4.0/reference/features/logging.html).

### 3. Archivo, rotación y retención

- **Decisión**: Ruta `logging.file.name=${LOG_FILE:logs/app.log}`, obtenida por `springProperty`; appenders de consola y archivo; política de tamaño/tiempo con archivos de hasta 10 MB, rotación diaria y `maxHistory=14`. El encoder de archivo será UTF-8 con patrón `%d{ISO8601} %-5level [%thread] %logger{36} - %msg%n`.
- **Rationale**: La propiedad da configuración por entorno sin fijar una ubicación de despliegue. El límite de 14 días responde a la decisión del usuario. La configuración XML permite mantener juntos el patrón, charset y appenders dedicados.
- **Alternativas consideradas**: Configuración exclusivamente por propiedades predeterminadas de Boot; no expresa por sí sola el encoder y los dos appenders con el patrón requerido. Retenciones de 30/90 días o sin límite temporal; se eligieron 14 días.
- **Fuentes**: [Spring Boot 4.0 logging y propiedades de archivo/rotación](https://docs.spring.io/spring-boot/4.0/reference/features/logging.html), [manual de Logback: appenders y políticas de rolling](https://logback.qos.ch/manual/appenders.html).

### 4. Cobertura AOP y no interferencia

- **Decisión**: Mantener un pointcut central para métodos públicos de clases en el paquete raíz de controladores; el advice registra en `finally`, deja intacta la excepción original y separa el fallo de logging del resultado de `proceed()`.
- **Rationale**: La aplicación usa Spring MVC y controladores Spring administrados como beans; los proxies de Spring AOP interceptan llamadas externas al bean. El ámbito de paquete impide cubrir handlers y mappers de subpaquetes y evita instrumentación manual de cada controller.
- **Alternativas consideradas**: Filtros Servlet o interceptores MVC; no cubren la ejecución del método controlador con el mismo alcance de excepción y trazabilidad, y la especificación requiere AOP. Anotaciones en cada endpoint; se descartan por duplicar configuración y no cubrir automáticamente endpoints futuros.
- **Fuente**: [Spring Framework AOP API](https://docs.spring.io/spring-framework/reference/7.0/core/aop-api.html).

### 5. Serialización y redacción

- **Decisión**: Construir una representación segura de argumentos y parámetros de consulta, eliminar objetos de infraestructura, aplicar redacción recursiva por nombre de clave normalizado antes de emitir JSON y nunca usar un `toString()` genérico como recuperación.
- **Rationale**: Se evita exponer valores de DTOs o credenciales aunque estén anidados. El marcador de serialización no disponible conserva la forma de cinco campos sin revelar el argumento original. La excepción de negocio se propaga exactamente; un fallo del mecanismo de auditoría no debe afectar al cliente.
- **Alternativas consideradas**: Registrar directamente `JoinPoint.getArgs()` o serializar sin redactar; ambos pueden imprimir credenciales. Redactar el texto JSON con expresiones regulares; se descarta porque es frágil frente a estructuras anidadas y escape de strings.
- **Fuente**: Requisitos FR-007, FR-008, FR-011 y FR-012 de [spec.md](./spec.md); se deben preferir estructuras JSON tipadas y el mapper administrado por la aplicación para mantener compatibilidad con la versión de Jackson presente.

### 6. Pruebas y contratos

- **Decisión**: Separar pruebas unitarias del aspecto y pruebas E2E MockMvc en `com.dappunq.e2e`; verificar un archivo físico temporal, además de casos de fallo y seguridad previa al controlador. No generar contratos externos.
- **Rationale**: El repositorio ya separa tests unitarios, integración, E2E y arquitectura, y usa MockMvc en E2E. No hay cambios en rutas, esquemas, estados funcionales o payloads.
- **Alternativas consideradas**: Reescribir la suite E2E existente o modificar controladores; innecesario. Un contrato HTTP nuevo sería duplicativo mientras la interfaz permanece igual.
- **Fuente**: [Constitución del backend](../../.specify/memory/constitution.md), reglas y estructura existentes en `backend/app/src/test/java/com/dappunq`.
