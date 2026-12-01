# Plan de implementacion: Metrica de usuarios registrados

**Rama**: `feature/metrica-avanzada` | **Fecha**: 2026-11-30 | **Especificacion**: [spec.md](./spec.md)

## Resumen

Agregar Spring Boot Actuator y el registry Prometheus mediante el catalogo Gradle, exponiendo solo `health`, `metrics` y `prometheus`. Registrar `dapp.registered.users.total` como un Gauge cuyo proveedor consulta el conteo persistido de usuarios a traves de `UserRepository`; permitir sin JWT unicamente GET de health y Prometheus, dejando metrics autenticado. Las rutas de negocio permanecen intactas; las pruebas cubren la ruta de registro existente `POST /register` (no se agrega `/auth/register`).

## Contexto tecnico

**Lenguaje/version**: Java 25.
**Dependencias principales**: Spring Boot 4.0.0, Spring Data JPA, Spring Security, Micrometer Actuator y registry Prometheus; versiones administradas por el BOM de Spring Boot.
**Persistencia**: PostgreSQL; el conteo debe representar las filas persistidas de `usuarios`.
**Pruebas**: JUnit 5, Spring Boot Test, MockMvc, Spring Security Test, Testcontainers para PostgreSQL y ArchUnit.
**Plataforma destino**: Servicio web Spring Boot.
**Tipo de proyecto**: Backend REST dentro del monorepo.
**Objetivos de rendimiento**: No hay umbrales de latencia especificados. El Gauge consultara el conteo de persistencia al recolectarse, evitando valores obsoletos y manteniendo el reflejo inmediato solicitado.
**Restricciones**: No cambiar rutas ni protecciones de negocio; no incorporar Micrometer ni Actuator al dominio; mantener `springdoc.show-actuator=false`; no provisionar infraestructura externa de monitoreo. La entidad actual no identifica cuentas tecnicas, por lo que el conteo considera todas las filas existentes.
**Alcance**: Tres endpoints Actuator y un Gauge de negocio. Sin nuevas tablas ni otros indicadores de negocio.

## Comprobacion de constitucion

### Antes del diseno

- **Aprobado — arquitectura por capas**: El enlace del Gauge se ubica en `com.dappunq.config`; el dominio permanece Java puro. La consulta se agrega a la abstraccion de persistencia y se implementa en su adaptador JPA.
- **Aprobado — convenciones de nombres y paquetes**: `MetricsConfig` queda en `com.dappunq.config`; no se agregan servicios, controladores, entidades ni repositorios fuera de sus paquetes/sufijos establecidos.
- **Aprobado — pruebas**: Pruebas E2E con MockMvc en `com.dappunq.e2e`, persistencia PostgreSQL con Testcontainers y ejecucion de las reglas ArchUnit.
- **Aprobado — entregables**: Se documentan los endpoints de monitoreo y escenarios de validacion; la implementacion debe agregar sus solicitudes a una coleccion Postman (no se encontro una coleccion existente).
- **Violaciones**: Ninguna.

### Despues del diseno

- **Aprobado**: Las decisiones de diseno mantienen la fuente de verdad en PostgreSQL, no cruzan dependencias hacia `com.dappunq.model..` y dejan las politicas de autenticacion de negocio sin cambios.
- **Aprobado**: La suite existente y las pruebas E2E nuevas verificaran arquitectura, seguridad y el ciclo persistido de la metrica.
- **Violaciones**: Ninguna; no se requiere seguimiento en Complexity Tracking.

## Estructura del proyecto

### Documentacion de esta funcionalidad

```text
backend/specs/019-metrica-avanzada/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
└── contracts/
    └── actuator-metrics.md
```

### Codigo y pruebas previstos

```text
backend/
├── gradle/libs.versions.toml
├── app/
│   ├── build.gradle
│   └── src/
│       ├── main/
│       │   ├── java/com/dappunq/
│       │   │   ├── config/MetricsConfig.java
│       │   │   ├── persistence/UserRepository.java
│       │   │   ├── persistence/UserRepositoryImpl.java
│       │   │   ├── persistence/JpaUserEntityRepository.java
│       │   │   └── security/SecurityConfig.java
│       │   └── resources/application.properties
│       └── test/java/com/dappunq/e2e/ActuatorMetricsE2ETest.java
└── postman/observability.postman_collection.json
```

**Decision de estructura**: Se conserva el modulo Gradle `backend/app` y la arquitectura actual. La configuracion Micrometer se agrega a `com.dappunq.config`; el conteo se expone mediante `UserRepository` y su implementacion JPA. Las verificaciones integrales van en el paquete E2E exclusivo. Como no existe coleccion Postman en el repositorio, se agrega una coleccion acotada a los nuevos endpoints Actuator.

## Complejidad

Sin desviaciones de la constitucion. No se agregan capas, almacenamiento, servicios de monitoreo externos ni dependencias de framework al dominio.
