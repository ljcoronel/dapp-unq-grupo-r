# Research: Programa de invitacion con descuento

## Decisiones

### Unicidad y normalizacion del correo

- **Decision**: Normalizar con `trim()` y minúsculas mediante `Locale.ROOT` para comparar invitaciones y vincular registros. Persistir la clave normalizada con una restriccion unica global. Rechazar cualquier solicitud sobre una clave ya registrada con `409 Conflict`.
- **Rationale**: Una consulta previa por correo no evita duplicados concurrentes. La restriccion de base de datos es la garantia atomica; el servicio traduce su violacion al error de negocio. La especificacion vigente requiere una sola invitacion por correo y el requerimiento confirmado rechaza los reenvios.
- **Alternatives considered**: Unicidad solo por invitador (no cumple unicidad global); consultar antes de insertar sin restriccion (permite carreras); aceptar reenvios con atribucion anterior (contradice el requerimiento aclarado).

### Entrega de correo

- **Decision**: Incorporar `spring-boot-starter-mail` e introducir un adaptador de salida configurable con Spring `JavaMailSender`. Enviar un mensaje compuesto unicamente por texto. Reservar la direccion con una invitacion no utilizable, enviar el mensaje y cambiarla a estado enviado solo tras el retorno exitoso del adaptador. Si falla, conservar un estado no canjeable y devolver un error explicito.
- **Decision de contenido**: Incluir en el cuerpo de texto el enlace exacto `http://localhost:5173/`.
- **Rationale**: La operacion de red no debe mantener abierta una transaccion de base de datos. El estado pendiente evita que el registro consuma una invitacion antes de enviar el correo; la restriccion unica bloquea envios concurrentes para el mismo correo. Configurar timeouts SMTP y propiedades externas.
- **Alternatives considered**: Activar la invitacion antes de enviar (deja beneficios utilizables aunque falle el correo); enviar dentro de la transaccion (mantiene recursos DB durante I/O y no elimina el caso de correo enviado con commit fallido); aceptar el envio como garantizado sin estado (no permite cumplir el requisito de no usar invitaciones cuyo envio fallo).
- **Nota operacional**: Una excepcion del proveedor no siempre permite saber si el mensaje fue aceptado remotamente. La garantia verificable es que solo se habilita la invitacion cuando la llamada al sender retorna correctamente. El estado pendiente/fallido debe permitir observabilidad y recuperacion operativa sin crear otra atribucion.

### Asociacion durante el registro

- **Decision**: Reutilizar el `email` requerido que ya se encuentra en `RegistrationRequestDTO`; buscar invitaciones enviadas usando la misma clave normalizada y asociar al usuario dentro de la operacion de registro. Un correo sin invitacion continua registrandose sin vinculo.
- **Rationale**: El DTO, modelo `User`, entidad `UserEntity`, contrato OpenAPI y ejemplo Postman ya incluyen email. No se debe duplicar el campo ni cambiar el request existente. La busqueda normalizada satisface la regla de coincidencia sin distinguir mayusculas ni espacios externos.
- **Alternatives considered**: Agregar otro campo para el email de invitacion (duplica datos); enlazar con coincidencia literal (incumple la regla de normalizacion).

### Beneficios y liquidacion

- **Decision**: Persistir beneficios separados de las ordenes, con usuario beneficiario, origen (invitado/invitador), estado, disponibilidad y orden de compra consumidora. Consultar y consumir el beneficio disponible dentro de la liquidacion de la orden, que ya es transaccional.
- **Rationale**: El beneficio debe consumirse solo cuando se ejecuta una compra; crear, cancelar, fallar o vender no lo consume. La liquidacion actual identifica compra y venta y actualiza ambos saldos en una transaccion, lo que permite preservar la atomicidad. Un bloqueo de los beneficios previene que dos compras concurrentes consuman el mismo descuento.
- **Alternatives considered**: Aplicarlo al crear la orden (consume en ordenes que pueden no ejecutarse); registrar solo un contador en usuario (pierde el origen y la trazabilidad de cada beneficio); descontar del importe acreditado al vendedor (contradice que recibe el total).

### Seguridad y errores REST

- **Decision**: Requerir el JWT existente y validar que el usuario autenticado coincide con `invitadorId`. Publicar errores en español: formato invalido `400`, falta de autenticacion `401`, no elegible/ID no propio `403`, invitador inexistente `404`, correo duplicado `409` y fallo del proveedor de correo `502`.
- **Rationale**: `SecurityConfig` protege por defecto las rutas que no estan explicitamente publicadas; incluir la ruta de invitacion bajo esa regla. El endpoint no debe permitir atribuir invitaciones a otro usuario solo cambiando el ID.
- **Alternatives considered**: Permitir el endpoint publicamente o confiar solo en el ID del path (permite suplantar al invitador); devolver `400` para todos los errores (pierde distincion entre datos invalidos, autorizacion y conflicto).

## Evidencia del repositorio

- `backend/app/src/main/java/com/dappunq/dto/RegistrationRequestDTO.java`: email requerido, validacion `@Email` y trim.
- `backend/app/src/main/java/com/dappunq/controller/AuthControllerRest.java` y `service/AuthServiceImpl.java`: flujo HTTP de registro y servicio transaccional.
- `backend/app/src/main/java/com/dappunq/persistence/UserEntity.java`: email persistido con unicidad; `JpaUserEntityRepository` no ofrece actualmente busqueda por email.
- `backend/app/src/main/java/com/dappunq/security/SecurityConfig.java`: `anyRequest().authenticated()` y reglas publicas existentes.
- `backend/app/src/main/java/com/dappunq/service/order/OrderSettlementService.java` y `OrderAssetService.java`: ejecucion y actualizacion de saldos dentro de liquidacion transaccional.
- `backend/app/build.gradle`: Spring Boot 4, Spring Data JPA, Validation y pruebas JUnit/Testcontainers; se agregara `spring-boot-starter-mail` para el envio requerido.
- `backend/app/src/main/resources/application.properties`: Hibernate usa `ddl-auto=update`; no se encontraron migraciones.

## Referencias tecnicas

- Java `String.toLowerCase(Locale)`: https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/String.html#toLowerCase(java.util.Locale)
- Restricciones PostgreSQL: https://www.postgresql.org/docs/current/ddl-constraints.html
- Chequeo de unicidad PostgreSQL: https://www.postgresql.org/docs/current/index-unique-checks.html
- Correo en Spring Boot: https://docs.spring.io/spring-boot/reference/io/email.html
- Manejo de excepciones de acceso a datos Spring: https://docs.spring.io/spring-framework/reference/data-access/dao.html
- Transacciones declarativas y rollback Spring: https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/rolling-back.html
