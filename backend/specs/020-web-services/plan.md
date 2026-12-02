# Plan de implementación: Auditoría transversal de endpoints REST

**Branch**: `feature/auditoria` (directorio Speckit: `020-web-services`) | **Date**: 2026-12-02 | **Spec**: [spec.md](./spec.md)

**Input**: Requisitos de auditoría REST centralizada en [spec.md](./spec.md).

## Summary

Agregar un aspecto Spring AOP dedicado que cubra los métodos públicos de controladores REST en el paquete raíz `com.dappunq.controller`. El aspecto registrará en cada invocación los cinco campos requeridos —marca temporal, usuario, operación, parámetros redactados y duración— incluso cuando el método arroje una excepción. La salida usará la API SLF4J y la configuración administrada de Logback, conservando consola y un archivo rotativo configurable. La serialización y el registro no alterarán respuestas ni políticas de seguridad.

Para Spring Boot 4.0.0 se recomienda `org.springframework.boot:spring-boot-starter-aspectj`: es el starter publicado para AOP, que incorpora `spring-aop` y `aspectjweaver`. `spring-boot-starter-aop` no está publicado en la versión 4.0.0; por tanto, el nombre sugerido en la entrada debe ajustarse para que el build sea resoluble. El starter web actual proporciona la pila de logging predeterminada SLF4J/Logback, sin migrar a Log4j2.

## Technical Context

**Language/Version**: Java 25  
**Primary Dependencies**: Spring Boot 4.0.0, Gradle, `spring-boot-starter-web`, `spring-boot-starter-security`; añadir `spring-boot-starter-aspectj` (administrado por Boot). Usar SLF4J y el Logback ya provistos por starters; no agregar una implementación de logging alternativa.  
**Storage**: Archivo local configurable mediante `logging.file.name=${LOG_FILE:logs/app.log}`; no se agrega persistencia a PostgreSQL.  
**Testing**: JUnit 5, Spring Boot Test, MockMvc, Testcontainers existentes y ArchUnit. Tests unitarios del aspecto y pruebas E2E en `com.dappunq.e2e`.  
**Target Platform**: Servicio web Spring MVC/Servlet ejecutado en Java 25.  
**Project Type**: Backend web service del monorepo.  
**Performance Goals**: Medir duración monótona desde la entrada hasta la finalización del método; cumplir SC-003 de la especificación, con duración no negativa y error máximo de 50 ms frente a medición independiente en prueba.  
**Constraints**: Una única expresión pointcut central para el paquete raíz de controladores; cinco campos lógicos por entrada; redacción previa a la escritura; serialización/escritura best-effort sin modificar la respuesta; los rechazos anteriores al controlador quedan excluidos. Rotación diaria, segmentos de hasta 10 MB y retención máxima de 14 días.  
**Scale/Scope**: `AuthControllerRest`, `HoldingControllerRest`, `OrderControllerRest`, `PlayerControllerRest`, `QuoteControllerRest`, `StrategyControllerRest` y `UserControllerRest`, además de los futuros controladores colocados directamente en `com.dappunq.controller`; sin subpaquetes `handlers` o `mapper`, ni cambios de endpoints.

## Constitution Check

*Gate inicial: aprobado antes de investigación. Revalidado después del diseño.*

- **Monorepo y capas**: PASS. Solo se añade un componente transversal al backend; no se trasladan responsabilidades entre Controller, Service, Model y Persistence.
- **Aislamiento de dominio**: PASS. El aspecto vive en `com.dappunq.aspect`; `com.dappunq.model` permanece POJO y sin dependencias de Spring.
- **Nomenclatura/arquitectura**: PASS. El paquete dedicado no cae bajo reglas de sufijo de controllers/services/entities/repositories. `ArchitectureRulesTest` se ejecutará; se ampliará solo si su resultado demuestra una regla faltante.
- **Auditoría centralizada**: PASS. Un único aspecto y un único pointcut global; no se agregan llamadas ni anotaciones de auditoría a controladores.
- **Seguridad/no interferencia**: PASS. No se modifican `SecurityConfig`, `JwtAuthenticationFilter` ni `ApiKeyAuthenticationFilter`; se excluyen argumentos de infraestructura y se redactan credenciales antes del log.
- **Pruebas/calidad**: PASS. Unit tests, MockMvc con archivo temporal, casos con y sin autenticación, y suite de arquitectura. No se agregan endpoints, por lo que no se requiere actualizar la colección Postman.
- **Contratos externos**: PASS. Las interfaces HTTP existentes permanecen iguales; no se genera directorio `contracts/`.
- **Dependencia AOP**: PASS con ajuste justificado. En Boot 4.0.0 el starter disponible es `spring-boot-starter-aspectj`, no `spring-boot-starter-aop`; ver [research.md](./research.md).

**Resultado post-diseño**: PASS. Los artefactos conservan las fronteras de dominio, el alcance y las garantías funcionales de la constitución; no quedan aclaraciones abiertas.

## Diseño técnico

1. **Interceptor y selección de métodos**
   - Ubicar `EndpointAuditAspect` en `com.dappunq.aspect`.
   - Declarar una sola expresión `@Pointcut` central, limitada al paquete raíz y métodos públicos: `execution(public * com.dappunq.controller.*.*(..))`. Así se excluyen los subpaquetes auxiliares.
   - Usar `@Around`; capturar `OffsetDateTime` y `System.nanoTime()` al inicio; ejecutar `proceed()`; en `finally`, crear el registro con duración monotónica convertida a milisegundos.
   - Dejar pasar el resultado y la excepción originales. Aislar el formato y la llamada de logging para que sus fallos no sustituyan el resultado funcional.

2. **Datos y protección**
   - Resolver identidad desde `SecurityContextHolder`; si no hay principal autenticado o es `AnonymousAuthenticationToken`, escribir `anonymous`; en otro caso usar el nombre identificador del principal.
   - Obtener método HTTP y URI desde `RequestContextHolder` cuando haya petición; sumar la firma del método controlador como identificador estable.
   - Representar argumentos y parámetros de consulta de forma legible. Excluir request/response servlet, `BindingResult`, `Authentication` y `Principal`. No leer de nuevo el body desde el stream HTTP.
   - Antes de serializar/escribir, normalizar nombres de claves y enmascarar recursivamente contraseñas, `contrasena`, `token`, `jwt`, `apiKey`, `secret` y `authorization` con `***`. Evitar registrar headers de credenciales o invocar `toString()` arbitrario como fallback.
   - Si falla la serialización, conservar la entrada de cinco campos con un marcador explícito de parámetros no disponibles, sin incluir valores originales. Si falla el appender, el endpoint mantiene su respuesta; las incidencias de Logback deben permanecer diagnosticables por su mecanismo de estado.

3. **Logging físico**
   - Configurar `logging.file.name=${LOG_FILE:logs/app.log}` en `application.properties` y resolverlo con `<springProperty>` en `logback-spring.xml`.
   - Mantener `CONSOLE` y añadir `FILE` con `RollingFileAppender`, `SizeAndTimeBasedRollingPolicy`, patrón de archivo diario `%d{yyyy-MM-dd}.%i.log`, máximo de 10 MB, 14 días de histórico y encoder UTF-8.
   - Usar el patrón legible `%d{ISO8601} %-5level [%thread] %logger{36} - %msg%n`; comprobar que se crean el directorio padre y el archivo configurados.
   - Registrar el mensaje con nivel INFO mediante un logger SLF4J dedicado al aspecto, conectado a ambos appenders y sin duplicados; no acoplar clases Java de producción a APIs Logback.

4. **Pruebas**
   - Unitarias: campos/orden/formato, ISO-8601 con offset, usuario autenticado/anónimo, redacción anidada, exclusión de infraestructura, medición en éxito/excepción, excepción original y fallo de serialización.
   - E2E MockMvc: login público con secreto centinela; petición autenticada con identidad; fallo lanzado durante la ejecución del método con estado/cuerpo intactos; rechazo 401/403 previo al controller sin registro del aspecto.
   - Para comprobar persistencia, configurar un archivo temporal aislado por prueba; revisar el contenido completo del log después de cada invocación.
   - Confirmar el alcance global con un método REST de prueba bajo el paquete raíz y que clases auxiliares en subpaquetes no quedan interceptadas.

## Estructura del proyecto

### Documentación de esta funcionalidad

```text
backend/specs/020-web-services/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
└── spec.md
```

No se crea `contracts/`: la API externa no cambia. `tasks.md` pertenece a la fase Speckit posterior.

### Código y pruebas planificados

```text
backend/app/
├── build.gradle
└── src/
    ├── main/
    │   ├── java/com/dappunq/aspect/EndpointAuditAspect.java
    │   └── resources/
    │       ├── application.properties
    │       └── logback-spring.xml
    └── test/
        └── java/com/dappunq/
            ├── aspect/EndpointAuditAspectTest.java
            ├── e2e/EndpointAuditE2ETest.java
            └── architecture/ArchitectureRulesTest.java
```

**Structure Decision**: El cambio se limita al módulo `backend/app` y a artefactos de diseño de `backend/specs/020-web-services`. La ruta de pruebas respeta los paquetes existentes (`aspect`, `e2e`, `architecture`).

## Complejidad

No hay violaciones de constitución ni nuevas capas/servicios de persistencia que justificar. El componente se mantiene en un solo aspecto; la configuración de appenders permanece en XML.
