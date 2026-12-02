# Plan de implementación: suite automatizada de pruebas de arquitectura

**Rama**: `018-test-arquitectura` (identificador resuelto por setup; rama Git actual: `feature/test-arquitectura`)  
**Fecha**: 2026-11-30  
**Especificación**: [spec.md](./spec.md)

## Resumen

Incorporar verificaciones automatizadas de aislamiento del dominio y convenciones de paquetes/sufijos para el bytecode productivo de `com.dappunq`. Se usará ArchUnit para JUnit 6 y `@AnalyzeClasses` con `ImportOption.DoNotIncludeTests`; Gradle `test` ejecutará las reglas junto a la suite existente. El análisis no iniciará Spring ni requerirá PostgreSQL, Docker o Testcontainers.

## Contexto técnico

**Lenguaje/versión**: Java 25.  
**Dependencias principales**: Spring Boot 4.0.0; ArchUnit para JUnit 6 (coordenada `com.tngtech.archunit:archunit-junit6`; versión investigada 1.5.1).  
**Persistencia**: No aplica a las reglas; no se accede a PostgreSQL.  
**Pruebas**: JUnit Jupiter 6 y ArchUnit JUnit 6 mediante Gradle. La suite se ejecuta con `./gradlew test`.  
**Plataforma objetivo**: JVM; desarrollo local y GitHub Actions en Ubuntu con Java 25.  
**Tipo de proyecto**: Backend Java/Spring Boot, módulo Gradle `backend/app`.  
**Objetivo de rendimiento**: Pruebas estáticas acotadas a las clases productivas compiladas del paquete `com.dappunq`; no hay un umbral de latencia adicional.  
**Restricciones**: Excluir bytecode de pruebas; no iniciar contexto de Spring ni servicios externos; no alterar `src/main/java`, OpenAPI ni dependencias no relacionadas. Agregar ArchUnit al catálogo de versiones, sin migrar otras dependencias.  
**Alcance**: Reglas de aislamiento del modelo y convenciones de servicios, entidades, controladores raíz e interfaces/implementaciones de repositorio.

## Revisión de constitución

### Gate previo a investigación

- **Principio II — Arquitectura en capas**: Alineado. Las reglas hacen verificable el aislamiento y las convenciones ya exigidas por la constitución.
- **Principio V — Pruebas y calidad**: Alineado. La prueba arquitectónica entra en la suite local y CI, analiza producción y bloquea incumplimientos.
- **Integridad de capas y límites de alcance**: Alineado. No se cambian clases productivas ni contratos OpenAPI.
- **Resultado**: Pasa; no se requieren excepciones ni justificaciones de complejidad.

### Gate posterior al diseño

- La solución conserva el alcance de análisis exclusivamente productivo con `ImportOption.DoNotIncludeTests`.
- El test queda bajo `src/test/java` y forma parte de `./gradlew test`; CI ya ejecuta esa tarea.
- Las comprobaciones negativas serán temporales y locales; no se conservarán fixtures.
- **Resultado**: Pasa; sin cambios a la constitución ni excepciones.

## Estructura del proyecto

### Documentación de esta funcionalidad

```text
backend/specs/018-test-arquitectura/
├── spec.md
├── plan.md
├── research.md
├── data-model.md
└── quickstart.md
```

No se crea `contracts/`: esta funcionalidad no expone ni modifica interfaces externas. `tasks.md` corresponde a la fase de generación de tareas y queda fuera de este plan.

### Código y configuración relevantes

```text
backend/
├── gradle/libs.versions.toml
├── app/build.gradle
└── app/src/test/java/com/dappunq/architecture/
    └── [pruebas de arquitectura]
```

`.github/workflows/ci-backend.yml` ya ejecuta `./gradlew test`, por lo que la suite nueva se incorpora sin pasos ni servicios de CI adicionales.

**Decisión de estructura**: Concentrar las reglas en el paquete de pruebas `com.dappunq.architecture` y cargar una sola vez el alcance productivo declarado por `@AnalyzeClasses`. Añadir solo el alias de ArchUnit al catálogo y referenciarlo como `testImplementation`; mantener las declaraciones existentes sin migración.

## Enfoque de las reglas

1. Seleccionar todos los tipos de `com.dappunq.model` y subpaquetes; prohibir dependencias a `..controller..`, `..dto..`, `..service..`, `..persistence..`, `..adapter..`, `..security..`, `..config..`, `jakarta.persistence..` y `org.springframework..`. Las excepciones de dominio siguen sometidas a esta misma regla.
2. Seleccionar tipos top-level en `..service..` y exigir sufijo `Service` o `ServiceImpl`.
3. Para cada clase anotada con `jakarta.persistence.Entity`, exigir ubicación en `..persistence..` y sufijo `Entity`.
4. Seleccionar únicamente el paquete exacto `com.dappunq.controller` y exigir `ControllerRest`; los subpaquetes no quedan sujetos a esta regla.
5. Validar por separado interfaces ubicadas en `com.dappunq.repository`/`com.dappunq.persistence` y subpaquetes (`Repository`), y clases concretas de `..persistence..` que implementen una interfaz de repositorio (`RepositoryImpl`). Las clases mapper no son implementaciones de repositorio y deben quedar fuera.
6. Usar reglas con diagnósticos de ArchUnit para que el resultado identifique la clase y la dependencia o convención incumplida.

## Verificación prevista

- Ejecutar primero la tarea de test del módulo y luego la tarea estándar `./gradlew test`.
- Revisar que solo se importen clases productivas, que no se cargue Spring ni se requieran servicios, y que los mensajes identifiquen incumplimientos.
- Hacer una comprobación negativa temporal local, ejecutar la regla afectada y retirar la variante temporal antes de cerrar el cambio; no versionar fixtures ni dejar modificaciones a producción.

## Seguimiento de complejidad

No hay violaciones de constitución ni complejidad adicional que justificar.
