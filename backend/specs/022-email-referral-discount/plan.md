# Implementation Plan: Programa de invitacion con descuento

**Branch**: `[022-email-referral-discount]` (identificador de Spec Kit; checkout actual: `feature/invitacion-mail`) | **Date**: 2026-12-05 | **Spec**: [spec.md](spec.md)

**Input**: Nuevo `POST /users/{invitadorId}/invite` con `email`; asociar la invitacion durante `POST /register`; rechazar invitaciones duplicadas y mantener sincronizados OpenAPI y Postman.

## Summary

Implementar el ciclo de invitacion por correo y sus beneficios en el backend Java/Spring existente. El correo se normaliza para comparar y aplicar una restriccion de unicidad global; el endpoint autenticado registra la invitacion solo para usuarios con compras ejecutadas previas, envía el mensaje y rechaza duplicados con `409`. El registro usa el email que ya forma parte de `RegistrationRequestDTO` para atribuir la cuenta invitada. Los beneficios se aplican y consumen al liquidar compras, manteniendo el importe completo para el vendedor. Actualizar ambas copias de OpenAPI y la coleccion Postman.

## Technical Context

**Language/Version**: Java 25.

**Primary Dependencies**: Spring Boot 4, Spring MVC, Spring Security/JWT, Spring Data JPA, Jakarta Validation y `spring-boot-starter-mail` para enviar mensajes de texto plano mediante `JavaMailSender`.

**Storage**: PostgreSQL mediante JPA/Hibernate; el proyecto usa `spring.jpa.hibernate.ddl-auto=update` y no se encontraron migraciones.

**Testing**: JUnit 5, Mockito, Testcontainers para PostgreSQL y MockMvc para pruebas E2E; validar tambien los contratos OpenAPI y la coleccion Postman.

**Target Platform**: API REST Spring Boot del backend dentro del monorepo.

**Project Type**: Servicio web en el backend de un monorepo con frontend React/Vite.

**Performance Goals**: No hay objetivo de rendimiento especifico para la funcionalidad; conservar el comportamiento y las transacciones actuales.

**Constraints**: Correos normalizados de forma uniforme (trim y minúsculas con `Locale.ROOT`); unicidad garantizada en base de datos; invitaciones no utilizables hasta que el envío se confirme; beneficios consumidos atomicamente con la liquidación de una compra ejecutada; documentacion en español y nombres de dominio sin acentos ni `ñ`.

**Scale/Scope**: Endpoint de invitacion, asociacion en registro, persistencia de invitaciones/beneficios, liquidacion de compra, dos contratos OpenAPI y una coleccion Postman.

## Constitution Check

### Antes del diseño

- **Monorepo y limites por capa**: PASS. Cambios del dominio en modelos Java puros; coordinacion en servicios; DTO y validacion HTTP en controller; entidades JPA y mapeos en persistencia.
- **Validacion por capa**: PASS. DTO valida email y sanitiza; servicio valida existencia, elegibilidad, autenticacion/propiedad y duplicados; modelo protege invariantes del ciclo de invitacion y beneficio.
- **Pruebas y calidad**: PASS. Se planifican pruebas de dominio, integracion PostgreSQL y E2E MockMvc sin modificar pruebas existentes innecesariamente.
- **Auditoria centralizada**: PASS condicionado a mantener el endpoint bajo el pointcut del aspecto existente; enmascarar el email en parametros auditados y no agregar auditoria local al controller.
- **Documentacion y Postman**: PASS. Se actualizan `docs/openapi.yaml`, `backend/app/src/main/resources/static/openapi.yaml` y `docs/postman/DappUNQ.postman_collection.json`.

### Revalidacion despues del diseño

PASS. El adaptador de correo permanece fuera del dominio; estado y beneficios se coordinan por servicios y repositorios existentes; la liquidacion conserva una unica transaccion y las convenciones de paquetes/sufijos de la constitucion. El endpoint queda protegido por JWT y verifica que el `invitadorId` pertenezca al usuario autenticado.

## Project Structure

### Documentacion de esta funcionalidad

```text
backend/specs/022-email-referral-discount/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
└── contracts/
    └── invitations.openapi.yaml
```

### Codigo fuente

```text
backend/app/src/main/java/com/dappunq/
├── adapter/                 # adaptador de envio de correo
├── controller/              # endpoint de invitacion
├── dto/                     # request de invitacion y registro
├── model/                    # invitacion, vinculo y beneficio
├── persistence/              # entidades, repositorios y mappers
├── service/                  # invitaciones, registro y beneficios
└── service/order/            # consumo del beneficio en liquidacion

backend/app/src/test/java/com/dappunq/
├── unit/
├── integration/
└── e2e/
```

**Structure Decision**: Mantener la arquitectura existente del backend Spring en `backend/app`; no crear un servicio ni un modulo independiente. Las dos especificaciones OpenAPI deben describir el mismo contrato.

## Design Decisions

- El endpoint usa `POST /users/{invitadorId}/invite`, requiere JWT y solo opera sobre el usuario autenticado de ese ID.
- El correo de invitacion es de texto plano e incluye exactamente el enlace `http://localhost:5173/`.
- La unicidad se aplica sobre el email normalizado globalmente, no por invitador. La restriccion unica de PostgreSQL es la autoridad frente a solicitudes concurrentes; su violacion se traduce a `409 Conflict`.
- `POST /register` ya recibe `email` en el DTO, lo valida y lo incluye en ambas especificaciones OpenAPI y en Postman. El trabajo consiste en preservar ese contrato y asociar la invitacion coincidente, de forma insensible a mayusculas y espacios externos.
- El envio se maneja mediante un adaptador configurable con `spring-boot-starter-mail`; el mensaje contiene solo texto. La invitacion pasa a estado utilizable solamente tras confirmar el envio; el fallo devuelve error y deja la invitacion no canjeable.
- La seleccion y consumo de un solo beneficio se realiza al ejecutar la compra dentro de la liquidacion transaccional, usando bloqueos/operaciones de repositorio que eviten dobles consumos. El vendedor sigue recibiendo el importe total; el descuento reduce el cargo del comprador y queda a cargo de la plataforma.
- El aspecto de auditoria centralizado debe ocultar el email en los argumentos registrados; no agregar logs duplicados en controladores o servicios.

## Complexity Tracking

Sin desviaciones de la constitucion ni componentes arquitectonicos adicionales.
