# Especificación de funcionalidad: Auditoría transversal de endpoints REST

**Rama de funcionalidad**: `020-web-services`

**Creada**: 2026-12-02

**Estado**: Borrador

**Entrada**: Implementar un mecanismo transversal y centralizado para registrar las invocaciones a los endpoints REST en un archivo de log, protegiendo los datos sensibles y preservando las respuestas y reglas de seguridad vigentes.

## Escenarios de usuario y pruebas

### Historia de usuario 1 - Auditar operaciones autenticadas (Prioridad: P1)

Como administrador/auditor, quiero identificar qué usuario ejecutó cada operación REST, qué parámetros recibió y cuánto tardó, para contar con trazabilidad de las operaciones protegidas.

**Por qué tiene esta prioridad**: La atribución de operaciones a usuarios autenticados es el objetivo central de auditoría.

**Prueba independiente**: Invocar un endpoint protegido con credenciales válidas y comprobar que el archivo contiene una entrada con la identidad autenticada, la operación, los parámetros, la fecha y duración.

**Escenarios de aceptación**:

1. **Dado** un usuario autenticado y autorizado, **cuando** invoca un endpoint REST, **entonces** se registra su identidad y los cinco campos requeridos.
2. **Dado** que el endpoint responde correctamente, **cuando** se completa la invocación, **entonces** el cliente recibe la respuesta HTTP original sin alteraciones.

---

### Historia de usuario 2 - Registrar solicitudes públicas sin exponer credenciales (Prioridad: P1)

Como administrador/auditor, quiero que las operaciones públicas sean visibles como anónimas y que los secretos se oculten, para mantener la trazabilidad sin revelar credenciales.

**Por qué tiene esta prioridad**: El registro de endpoints públicos, como el inicio de sesión y el registro, debe ser útil para auditoría sin convertir el log en una fuente de secretos.

**Prueba independiente**: Invocar `POST /auth/login` y `POST /auth/register` con valores centinela de contraseña y verificar que la identidad sea `anonymous` y que ningún valor secreto aparezca sin enmascarar.

**Escenarios de aceptación**:

1. **Dado** un endpoint público sin usuario autenticado, **cuando** se invoca, **entonces** la entrada indica `anonymous`.
2. **Dado** un cuerpo que contiene una contraseña, **cuando** se registra la operación, **entonces** el valor se sustituye por `***` y la respuesta del endpoint se conserva.
3. **Dado** que los parámetros contienen tokens o claves API, incluso en objetos anidados, **cuando** se registra la operación, **entonces** sus valores se enmascaran antes de persistirlos.

---

### Historia de usuario 3 - Mantener trazabilidad de ejecuciones fallidas (Prioridad: P1)

Como administrador/auditor, quiero que las invocaciones que fallan durante la ejecución de un método de endpoint también queden registradas, para investigar errores y tiempos de respuesta sin cambiar el resultado para el cliente.

**Por qué tiene esta prioridad**: Las operaciones rechazadas por validaciones de negocio o errores internos son esenciales para entender fallos y cuellos de botella.

**Prueba independiente**: Invocar un endpoint que arroje una excepción durante su ejecución y comprobar tanto la entrada de auditoría como la conservación del estado y cuerpo HTTP de error originales.

**Escenarios de aceptación**:

1. **Dado** que un endpoint arroja una excepción durante su ejecución, **cuando** termina la invocación, **entonces** se registra la operación y su duración real sin alterar la respuesta de error.
2. **Dado** un fallo al serializar parámetros o escribir el archivo, **cuando** el endpoint finaliza, **entonces** la respuesta funcional no cambia por causa del registro.

---

### Historia de usuario 4 - Cubrir endpoints presentes y futuros con una regla central (Prioridad: P1)

Como equipo de desarrollo, quiero que una regla transversal cubra todos los endpoints REST actuales y futuros del paquete de controladores, para evitar duplicar auditoría en cada controlador.

**Por qué tiene esta prioridad**: La cobertura automática mantiene la consistencia y evita que nuevas operaciones queden fuera del registro.

**Prueba independiente**: Verificar por pruebas automatizadas la cobertura de los endpoints REST existentes y agregar un endpoint de prueba al paquete para confirmar que queda cubierto sin configuración individual.

**Escenarios de aceptación**:

1. **Dado** cualquier método expuesto como endpoint REST en `com.dappunq.controller`, **cuando** recibe una invocación, **entonces** la regla central registra su ejecución sin anotaciones ni llamadas de auditoría individuales.
2. **Dado** un endpoint REST nuevo en ese paquete, **cuando** se agrega, **entonces** queda cubierto por la misma regla global.
3. **Dado** que existen políticas de JWT, API Key y acceso público, **cuando** se habilita la auditoría, **entonces** esas políticas permanecen sin cambios.

### Casos borde

- Si una invocación no tiene usuario autenticado, el valor de usuario es `anonymous`.
- Los secretos deben enmascararse también cuando aparecen en parámetros de ruta, consulta o estructuras anidadas del cuerpo.
- Si la serialización de un parámetro falla, el problema no debe interrumpir la operación ni exponer el valor sensible.
- Si el archivo no está disponible para escritura, el endpoint conserva su resultado funcional; no se garantiza la persistencia de esa entrada durante la contingencia.
- La duración registrada debe ser no negativa y representar el tiempo transcurrido desde el inicio hasta la finalización de la invocación al endpoint.
- Los rechazos que ocurren antes de invocar el método del controlador —incluidos los 401/403 de autenticación o autorización— quedan fuera del alcance de auditoría acordado.
- Métodos de controlador que no estén expuestos como endpoints REST no generan entradas de auditoría.

## Requisitos

### Requisitos funcionales

- **FR-001**: El sistema MUST centralizar la captura y el registro de auditoría en un único aspecto con una única regla global que cubra todos los métodos expuestos como endpoints REST en `com.dappunq.controller`, incluidos los que se agreguen en el futuro.
- **FR-002**: El sistema MUST registrar una entrada por cada invocación que alcance el método del endpoint, tanto si finaliza correctamente como si falla durante su ejecución.
- **FR-003**: Cada entrada MUST contener exactamente los cinco campos lógicos `<timestamp, user, operación/metodo, parámetros, tiempoDeEjecucion>`.
- **FR-004**: El campo `timestamp` MUST indicar la fecha y hora de inicio de la invocación con formato ISO-8601 y zona horaria.
- **FR-005**: El campo `user` MUST identificar al principal autenticado según el contexto de seguridad vigente y MUST registrar explícitamente `anonymous` cuando no exista un usuario autenticado.
- **FR-006**: El campo `operación/metodo` MUST identificar claramente el método HTTP y la ruta del endpoint o, cuando no estén disponibles, la operación del controlador invocada.
- **FR-007**: El campo `parámetros` MUST representar de forma legible los parámetros de ruta, consulta y cuerpo recibidos por el endpoint.
- **FR-008**: Antes de escribir una entrada, el sistema MUST enmascarar los valores sensibles, incluidos contraseñas, tokens de acceso o JWT, credenciales Bearer y claves API, tanto en parámetros directos como anidados. Los valores enmascarados MUST aparecer como `***`.
- **FR-009**: El campo `tiempoDeEjecucion` MUST indicar en milisegundos la duración transcurrida desde el inicio hasta la finalización de la invocación al método del endpoint.
- **FR-010**: El registro MUST escribirse en un archivo físico cuya ubicación pueda configurarse mediante propiedades del entorno y MUST conservar la visibilidad estándar de los logs en consola.
- **FR-011**: La auditoría MUST preservar sin alteraciones la respuesta HTTP original del endpoint en las ejecuciones exitosas y fallidas, incluidos estado, cuerpo y estructura de error.
- **FR-012**: Un fallo de serialización o escritura del registro MUST NOT interrumpir la ejecución ni cambiar la respuesta HTTP del endpoint.
- **FR-013**: La auditoría MUST NOT modificar las reglas vigentes de autenticación o autorización con JWT, API Key o acceso público.
- **FR-014**: Las invocaciones rechazadas antes de ejecutar el método del controlador, incluidos los rechazos 401/403, MUST NOT considerarse invocaciones auditables dentro del alcance de esta funcionalidad.
- **FR-015**: Las pruebas automatizadas MUST comprobar la cobertura global, el formato de los campos, el anonimato, el enmascaramiento, el registro de éxitos y excepciones, la resiliencia ante fallos del registro y la conservación de las respuestas.

### Entidades clave

- **Invocación de endpoint**: Ejecución de un método expuesto como endpoint REST, con su identidad de usuario, operación, parámetros y resultado temporal.
- **Entrada de auditoría**: Registro asociado a una invocación que contiene los cinco campos requeridos y una representación de parámetros con secretos enmascarados.

## Criterios de éxito

### Resultados medibles

- **SC-001**: El 100% de los endpoints REST actuales y de prueba añadidos en `com.dappunq.controller` queda cubierto por una única regla global, sin configuración individual.
- **SC-002**: Con el archivo disponible, el 100% de las invocaciones que alcanzan un método de endpoint produce exactamente una entrada con los cinco campos requeridos, tanto en éxito como en excepción.
- **SC-003**: En el 100% de las entradas de prueba, el timestamp tiene formato ISO-8601 con zona horaria y la duración es un valor no negativo en milisegundos, con una diferencia no mayor a 50 ms frente a una medición independiente de la duración de la invocación.
- **SC-004**: En el 100% de las pruebas con credenciales centinela, ningún valor de contraseña, token, credencial Bearer o clave API aparece sin enmascarar; las solicitudes sin usuario autenticado se identifican como `anonymous`.
- **SC-005**: En el 100% de las pruebas de éxito y error, la activación de la auditoría no cambia el estado ni el cuerpo HTTP que recibe el cliente.
- **SC-006**: En el 100% de las pruebas de fallo de serialización o escritura, el endpoint conserva su resultado funcional original.
- **SC-007**: La ubicación del archivo puede cambiarse mediante configuración del entorno y las entradas se mantienen visibles en la consola estándar.

## Supuestos

- La unidad de auditoría es la invocación a un método de endpoint que ya ha sido despachado al controlador; no se auditan rechazos anteriores a esa invocación, incluidos 401/403.
- La identidad se toma del principal autenticado disponible en el contexto de seguridad; las solicitudes públicas o sin principal se registran como `anonymous`.
- La ubicación del archivo de log se define por la configuración del entorno; no se fija una ruta predeterminada en esta especificación.
- La resiliencia exige preservar la respuesta funcional cuando falla el registro, pero no garantiza persistir entradas mientras el archivo de log sea inaccesible.
- La protección cubre los campos de credenciales indicados por el sistema y los secretos reconocibles en datos anidados; el resto de parámetros de negocio se registra de forma legible.
- Las políticas de acceso, los contratos de endpoints y las operaciones de servicios o repositorios que no sean endpoints quedan fuera de cambios funcionales.
