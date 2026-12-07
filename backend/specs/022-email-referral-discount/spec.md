# Feature Specification: Programa de invitacion con descuento

**Feature Branch**: `[022-email-referral-discount]`

**Created**: 2026-12-05

**Status**: Draft

**Input**: User description: "Programa de invitación por correo electrónico con descuento del 5% en compras. Un usuario que ya haya realizado al menos una compra invita por correo electrónico a otra persona. El invitado recibe un 5% de descuento en su primera compra ejecutada y, después de esa compra, el invitador recibe un 5% en su próxima compra ejecutada. La plataforma absorbe ambos descuentos y el vendedor recibe el importe total. Los descuentos solo aplican a compras, se consumen según el orden de ejecución y no hay restricciones por quién vende, incluido el superusuario."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Invitar a una persona por correo electrónico (Priority: P1)

Un usuario que ya realizó al menos una compra invita a otra persona ingresando su correo electrónico. La persona recibe un mensaje breve que explica la invitación y un enlace para acceder a la plataforma.

**Why this priority**: La invitación inicia el programa y permite que nuevos usuarios lleguen a la plataforma.

**Independent Test**: Un usuario con una compra previa envía una invitación a una dirección con formato válido y se comprueba que la invitación queda registrada y que se envía el correo.

**Acceptance Scenarios**:

1. **Given** un usuario que ya ejecutó al menos una compra, **When** envía una invitación con una dirección de correo de formato válido, **Then** la plataforma registra la dirección y envía un correo de texto plano con una descripción breve y un enlace de acceso.
2. **Given** un usuario que no ejecutó ninguna compra, **When** intenta enviar una invitación, **Then** la plataforma rechaza la acción y no registra ni envía la invitación.
3. **Given** un usuario elegible, **When** ingresa una dirección con formato inválido, **Then** la plataforma informa el error y no envía la invitación.

### User Story 2 - Registrarse y usar el descuento de invitado (Priority: P1)

Una persona se registra con el mismo correo electrónico que recibió la invitación y obtiene un descuento del 5% en su primera compra ejecutada.

**Why this priority**: El beneficio para el invitado materializa el incentivo principal del programa y permite verificar la atribución de la invitación.

**Independent Test**: Una persona se registra con un correo invitado, crea órdenes de compra y venta, y se verifica que solo la primera compra que se ejecuta obtiene el descuento.

**Acceptance Scenarios**:

1. **Given** una invitación registrada, **When** una persona crea una cuenta con ese correo, **Then** la plataforma reconoce la cuenta como invitada y la vincula con su invitador.
2. **Given** un usuario invitado con una compra pendiente, **When** otra de sus órdenes de compra se ejecuta primero, **Then** esa operación recibe el descuento del 5%, aunque la orden pendiente se haya creado antes.
3. **Given** un usuario invitado, **When** ejecuta una venta antes de ejecutar una compra, **Then** la venta no recibe descuento y el beneficio sigue disponible para su primera compra ejecutada.
4. **Given** una compra con descuento ejecutada por un usuario invitado, **When** se liquida la operación, **Then** el comprador paga un 5% menos del total y el vendedor recibe el importe total sin descuento.

### User Story 3 - Obtener y usar el descuento de invitador (Priority: P2)

Después de que la persona invitada ejecuta su primera compra, el usuario que la invitó obtiene un descuento del 5% en su próxima compra ejecutada.

**Why this priority**: Este beneficio recompensa al usuario que invita y completa el ciclo de recomendación.

**Independent Test**: Se comprueba que el descuento no está disponible antes de la primera compra ejecutada del invitado y que se aplica a la primera compra ejecutada posterior del invitador.

**Acceptance Scenarios**:

1. **Given** un invitado que todavía no ejecutó ninguna compra, **When** el invitador ejecuta una compra, **Then** no recibe todavía el descuento asociado a esa invitación.
2. **Given** un invitado que ejecuta su primera compra, **When** el invitador ejecuta su próxima compra, **Then** el invitador recibe un descuento del 5%, incluso si tenía otra compra pendiente que se ejecuta después.
3. **Given** una compra con descuento ejecutada por el invitador, **When** se liquida la operación, **Then** el comprador paga un 5% menos del total y el vendedor recibe el importe total sin descuento.

### Edge Cases

- Una invitación con correo inválido, un usuario no elegible o un error al enviar el correo no debe generar una invitación utilizable ni habilitar descuentos.
- Las direcciones de correo se comparan sin distinguir mayúsculas y minúsculas y sin espacios externos.
- Una dirección de correo normalizada solo puede tener una invitación. Todo intento posterior se rechaza y no cambia la atribución original.
- Las órdenes pendientes, canceladas o fallidas no consumen el beneficio; solo una compra efectivamente ejecutada lo consume.
- Una venta del invitado o del invitador no consume ni aplica el beneficio, independientemente de quién sea la contraparte.
- No hay restricción por la identidad del vendedor en una compra con descuento: el invitador, el invitado o el superusuario pueden ser la contraparte vendedora.
- Si una persona califica simultáneamente para un descuento como invitada y otro como invitadora, cada compra puede recibir como máximo un descuento del 5%; el beneficio restante continúa disponible para otra compra.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: La plataforma MUST permitir enviar invitaciones únicamente a usuarios que hayan ejecutado al menos una compra antes de realizar la invitación.
- **FR-002**: La plataforma MUST validar que el correo ingresado tenga un formato válido sin exigir comprobar la existencia del buzón.
- **FR-003**: Al enviar una invitación, la plataforma MUST registrar el correo invitado y enviar un correo compuesto únicamente por texto, con una descripción breve del programa y un enlace de acceso a la plataforma.
- **FR-004**: La plataforma MUST reconocer como invitado a quien se registre con un correo que coincida, sin distinguir mayúsculas ni espacios externos, con una invitación registrada y todavía no atribuida a otra cuenta.
- **FR-005**: La plataforma MUST vincular cada cuenta invitada con el invitador de la única invitación registrada para ese correo; cualquier intento de invitar nuevamente el mismo correo normalizado MUST ser rechazado sin crear otra atribución ni beneficios.
- **FR-006**: La primera compra ejecutada de una cuenta invitada MUST recibir un descuento del 5% sobre el total de la compra, sin importar cuándo se creó la orden ni quién vende.
- **FR-007**: La plataforma MUST aplicar el descuento al ejecutarse la compra, no al crearla, y MUST consumirlo únicamente en la primera compra efectivamente ejecutada.
- **FR-008**: Tras la primera compra ejecutada del invitado, la plataforma MUST habilitar un descuento del 5% para la próxima compra ejecutada del invitador vinculado.
- **FR-009**: La compra que consume el beneficio del invitador MUST ser la primera que se ejecute después de que el invitado complete su primera compra, sin importar cuándo se creó la orden.
- **FR-010**: Los descuentos MUST aplicar únicamente al usuario que compra; ninguna venta puede recibirlos ni consumirlos.
- **FR-011**: En toda compra con descuento, la plataforma MUST cubrir el importe descontado y el vendedor MUST recibir el total de la operación antes del descuento.
- **FR-012**: Una orden pendiente, cancelada o fallida MUST NOT consumir un beneficio. La ejecución de una venta MUST NOT consumirlo.
- **FR-013**: La identidad del vendedor, incluido el superusuario, MUST NOT impedir que una compra elegible reciba el descuento.
- **FR-014**: Si una cuenta tiene simultáneamente beneficios disponibles como invitada y como invitadora, cada compra MUST recibir como máximo un descuento del 5%; los demás beneficios permanecen disponibles para compras posteriores.
- **FR-015**: La plataforma MUST informar al usuario cuando no sea elegible para invitar, cuando el correo no tenga formato válido o cuando no se pueda completar el envío de la invitación.

### Key Entities *(include if feature involves data)*

- **Invitacion**: Representa una invitación enviada; contiene el correo invitado, el usuario invitador, la fecha de registro y su estado de envío y aceptación.
- **Vinculo de invitacion**: Relaciona una cuenta invitada con la invitación que la originó y permite identificar a su invitador.
- **Beneficio de compra**: Representa un descuento del 5% disponible para un usuario, el motivo por el que se otorgó (invitado o invitador), su disponibilidad y la compra ejecutada que lo consumió, si corresponde.
- **Compra ejecutada**: Operación de compra que determina cuándo se consume un beneficio, quién compra y quién vende, y los importes antes y después del descuento.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: En todas las pruebas de aceptación, el 100% de los usuarios sin compras ejecutadas previas son impedidos de enviar invitaciones, y el 100% de usuarios elegibles pueden enviar una invitación con formato válido.
- **SC-002**: En todas las pruebas de aceptación, solo la primera compra ejecutada del invitado recibe el 5%; la creación, cancelación, falla o ejecución de ventas no consume el beneficio.
- **SC-003**: En todas las pruebas de aceptación, el beneficio del invitador no está disponible antes de la primera compra ejecutada del invitado y se aplica a la siguiente compra ejecutada del invitador.
- **SC-004**: En todas las compras elegibles de prueba, el comprador paga el total reducido en un 5% y el vendedor recibe el 100% del total anterior al descuento, sin excepciones por identidad de la contraparte.
- **SC-005**: Al menos el 90% de usuarios de prueba puede completar el envío de una invitación válida y entender cuándo se habilita cada descuento sin asistencia.

## Assumptions

- La elegibilidad del invitador se evalúa en el momento del envío y requiere al menos una compra ejecutada previamente.
- Las invitaciones solo atribuyen cuentas nuevas; una cuenta existente no obtiene retroactivamente la condición de invitada.
- Cada correo normalizado admite una sola invitación registrada; un intento posterior se rechaza y conserva la atribución original.
- Los beneficios no vencen mientras no se consuman.
- Si coinciden varios beneficios disponibles para una misma cuenta, se consume primero el que se habilitó antes; una compra consume uno solo.
- Una compra se considera completada cuando su estado pasa a ejecutada; las operaciones revertidas o reembolsadas después de ejecutarse no restauran automáticamente el beneficio.
- El envío de correos se implementará con `spring-boot-starter-mail`; el mensaje será únicamente texto e incluirá el enlace `http://localhost:5173/`.
