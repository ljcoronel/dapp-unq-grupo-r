# Investigación: suite automatizada de pruebas de arquitectura

## Decisiones

### Integración de ArchUnit con JUnit 6

- **Decisión**: Usar `com.tngtech.archunit:archunit-junit6` como dependencia de prueba. La documentación oficial consultada publica la coordenada y muestra la versión 1.5.1.
- **Fundamento**: El artefacto específico de JUnit 6 ofrece la integración del motor y API de prueba. Permite declarar reglas como campos/métodos ArchUnit y ejecutarlas en el ciclo JUnit sin iniciar el contexto de la aplicación.
- **Alternativas consideradas**: `archunit-junit5` (no corresponde al JUnit 6 solicitado); `archunit` más importación manual (más código de infraestructura y sin la integración de JUnit seleccionada).
- **Fuente**: [ArchUnit User Guide — Installation, JUnit Integration y ejemplos](https://www.archunit.org/userguide/html/000_Index.html).

### Catálogo de versiones de Gradle

- **Decisión**: Declarar la versión y el alias de ArchUnit en `backend/gradle/libs.versions.toml` y consumirlo como `testImplementation` desde `backend/app/build.gradle`.
- **Fundamento**: El repositorio ya tiene un catálogo de versiones. El usuario confirmó que el alcance debe limitarse a ArchUnit; no se migran las demás dependencias, que actualmente se declaran de forma directa.
- **Alternativas consideradas**: Añadir la coordenada directamente con versión en `app/build.gradle` (no respeta la decisión de centralizar esta nueva dependencia); migrar todas las dependencias (fuera de alcance).
- **Versión investigada**: 1.5.1, mostrada por la documentación de ArchUnit consultada. Confirmar resolución efectiva durante la implementación.

### Alcance de importación y reutilización

- **Decisión**: Declarar `@AnalyzeClasses(packages = "com.dappunq", importOptions = ImportOption.DoNotIncludeTests.class)` en la suite.
- **Fundamento**: La guía explica que `@AnalyzeClasses` importa las clases objetivo y que la integración JUnit de ArchUnit reutiliza las clases importadas entre reglas/tests compatibles. También describe la exclusión de clases de prueba mediante `ImportOption`.
- **Alternativas consideradas**: Crear y mantener un `ClassFileImporter` por regla (duplicaría el manejo de importación y perdería la integración/caché declarativa); incluir fuentes de prueba (contradice el requisito de evaluar solo producción).
- **Nota**: El filtro de pruebas excluye las ubicaciones de test convencionales; la ejecución debe comprobarse con la configuración compilada real del proyecto.

### Expresión de las reglas

- **Decisión**: Usar selectores y condiciones de ArchUnit para restricciones de dependencia (`noClasses()` / `dependOnClassesThat()`), sufijos de nombre y ubicación (`classes()` / `haveSimpleNameEndingWith()` / `resideInAPackage()`), tipos anotados y subtipos/implementadores.
- **Fundamento**: La guía oficial presenta estas formas de regla para dependencias, nombres, paquetes, anotaciones y relaciones de herencia. Esto produce informes de incumplimiento por tipo en lugar de validaciones opacas.
- **Alternativas consideradas**: Inspección manual/reflection con aserciones ad hoc; no ofrece el mismo DSL arquitectónico ni sus diagnósticos.
- **Fuente**: [ArchUnit User Guide — What to Check](https://www.archunit.org/userguide/html/000_Index.html#_what_to_check).

### Integración de CI y validación negativa

- **Decisión**: Mantener `.github/workflows/ci-backend.yml` sin cambios; esa workflow ya ejecuta `./gradlew test`. Validar el rechazo con una variante temporal solo local y retirarla al terminar.
- **Fundamento**: Al pertenecer a la tarea estándar de tests, la regla falla tanto localmente como en el job existente. No hacen falta servicios de base de datos o contenedores.
- **Alternativas consideradas**: Añadir un job/paso independiente o arrancar Spring/PostgreSQL (redundante y contrario a las restricciones).

## Desconocidos

No quedan decisiones funcionales pendientes. La resolución efectiva de la versión y el comportamiento exacto del filtro de importación se verifican al implementar y ejecutar Gradle.
