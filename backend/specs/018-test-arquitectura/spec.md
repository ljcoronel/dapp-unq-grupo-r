# Especificación de funcionalidad: Suite automatizada de pruebas de arquitectura

**Rama de funcionalidad**: `018-test-arquitectura`

**Creada**: 2026-11-30

**Estado**: Borrador

**Entrada**: Implementar verificaciones automatizadas para proteger el aislamiento del dominio y las convenciones de paquetes y nomenclatura del código productivo del backend.

## Escenarios de usuario y pruebas

### Historia de usuario 1 - Detectar acoplamientos indebidos en el dominio (Prioridad: P1)

Como desarrollador, quiero que la suite detecte si el modelo de dominio depende de otras capas o de frameworks de persistencia e inyección, para corregir la violación antes de integrar el cambio.

**Por qué tiene esta prioridad**: El aislamiento del dominio es una regla central de la arquitectura; una dependencia externa puede propagar acoplamiento a cada funcionalidad que use el modelo.

**Prueba independiente**: Ejecutar la suite sobre código productivo conforme y sobre variantes que introduzcan, por separado, referencias del dominio a clases de las capas prohibidas y a APIs o anotaciones de persistencia o inyección. La variante conforme pasa y cada variante infractora falla con un diagnóstico que identifica la regla, la clase y la dependencia.

**Escenarios de aceptación**:

1. **Dado** un modelo productivo sin dependencias prohibidas, **cuando** se ejecuta la suite, **entonces** la verificación de aislamiento pasa.
2. **Dado** un tipo de `com.dappunq.model` que referencia una clase de `..controller..`, `..dto..`, `..service..`, `..persistence..`, `..adapter..`, `..security..` o `..config..`, **cuando** se ejecuta la suite, **entonces** falla e identifica el tipo del dominio y la dependencia encontrada.
3. **Dado** un tipo de `com.dappunq.model` que usa una API o anotación de `jakarta.persistence..` u `org.springframework..`, **cuando** se ejecuta la suite, **entonces** falla e identifica el tipo y el acoplamiento de framework.
4. **Dada** una excepción propia del dominio ubicada en `com.dappunq.model..` y sin dependencias prohibidas, **cuando** se ejecuta la suite, **entonces** no se marca como infractora por ser una excepción.

---

### Historia de usuario 2 - Verificar la ubicación y nomenclatura de componentes (Prioridad: P1)

Como integrante del equipo, quiero recibir un fallo claro cuando un servicio, entidad, controlador o repositorio se ubica o nombra fuera de la convención, para mantener una estructura coherente al añadir funcionalidades.

**Por qué tiene esta prioridad**: Las convenciones hacen reconocibles las responsabilidades de los componentes y facilitan la evolución y revisión del backend.

**Prueba independiente**: Comprobar componentes productivos conformes y variantes que infrinjan cada regla de paquete o sufijo; cada variante infractora debe fallar señalando el componente y la convención esperada.

**Escenarios de aceptación**:

1. **Dada** una clase o interfaz en `com.dappunq.service` o sus subpaquetes cuyo nombre simple no termina en `Service` o `ServiceImpl`, **cuando** se ejecuta la suite, **entonces** falla e informa el sufijo requerido.
2. **Dada** una clase anotada como entidad JPA que no reside en `com.dappunq.persistence` o sus subpaquetes, o cuyo nombre simple no termina en `Entity`, **cuando** se ejecuta la suite, **entonces** falla e informa la ubicación o el sufijo incumplido.
3. **Dada** una clase ubicada directamente en `com.dappunq.controller` cuyo nombre simple no termina en `ControllerRest`, **cuando** se ejecuta la suite, **entonces** falla e informa la convención requerida. Las clases de `com.dappunq.controller.handlers..` y `com.dappunq.controller.mapper..` no se evalúan bajo esta regla.
4. **Dada** una interfaz de repositorio en `com.dappunq.repository` o `com.dappunq.persistence` y sus subpaquetes, o una implementación concreta en `..persistence..`, cuyo sufijo no sea respectivamente `Repository` o `RepositoryImpl`, **cuando** se ejecuta la suite, **entonces** falla e informa el tipo de componente y el sufijo requerido.

---

### Historia de usuario 3 - Aplicar las reglas en desarrollo local y CI (Prioridad: P1)

Como desarrollador y responsable de integración, quiero que las mismas reglas se ejecuten junto con la suite habitual y en CI, y que solo evalúen código productivo, para recibir resultados consistentes sin falsos positivos por utilidades de pruebas.

**Por qué tiene esta prioridad**: Las reglas solo previenen regresiones si se aplican de manera rutinaria y bloquean cambios infractores antes de integrarlos.

**Prueba independiente**: Ejecutar la suite local y el pipeline con una infracción en código productivo y confirmar el fallo; repetir colocando el tipo infractor únicamente en código de pruebas y confirmar que las reglas arquitectónicas no lo reportan.

**Escenarios de aceptación**:

1. **Dado** una infracción en código productivo, **cuando** se ejecuta la suite habitual local o en CI, **entonces** la verificación falla y en CI impide integrar el cambio.
2. **Dado** que una clase, configuración o utilidad de prueba incumple una convención, pero el código productivo la cumple, **cuando** se ejecuta el análisis arquitectónico, **entonces** esa clase de prueba no genera una infracción.
3. **Dado** un fallo de arquitectura, **cuando** se presenta el resultado de la suite, **entonces** indica de forma legible la regla incumplida, la clase responsable y la dependencia o convención concreta.

### Casos borde

- Los subpaquetes `handlers` y `mapper` bajo `com.dappunq.controller` quedan fuera exclusivamente de la regla de sufijo de controladores.
- Una clase dentro de `com.dappunq.controller` sí se evalúa; las clases en otros subpaquetes no se clasifican como controladores raíz por esta regla.
- Las excepciones del dominio pueden permanecer en `com.dappunq.model..`; siguen sujetas a la prohibición de dependencias externas como cualquier otro tipo del dominio.
- Una entidad JPA ubicada fuera de `com.dappunq.persistence..` infringe la regla aunque su nombre termine en `Entity`; una entidad dentro de ese paquete con otro sufijo también la infringe.
- Las interfaces de repositorio y las implementaciones concretas tienen sufijos distintos; la implementación concreta se valida bajo `..persistence..`.
- Los tipos presentes solo en `src/test/java`, incluidas configuraciones y utilidades de prueba, no deben alterar el resultado de las reglas productivas.
- Cada infracción debe poder identificarse aunque haya varias en una misma ejecución; el diagnóstico debe distinguir el tipo afectado y cada dependencia o convención que falla.

## Requisitos

### Requisitos funcionales

- **FR-001**: La suite MUST verificar todas las clases, interfaces y enumeraciones de `com.dappunq.model` y sus subpaquetes en código productivo, y MUST fallar si dependen de tipos de `..controller..`, `..dto..`, `..service..`, `..persistence..`, `..adapter..`, `..security..` o `..config..`.
- **FR-002**: La suite MUST fallar si un tipo de `com.dappunq.model` o sus subpaquetes depende de APIs o anotaciones de `jakarta.persistence..` u `org.springframework..`.
- **FR-003**: La suite MUST exigir que toda clase o interfaz productiva de `com.dappunq.service` y sus subpaquetes termine en `Service` o `ServiceImpl`.
- **FR-004**: La suite MUST exigir que cada clase productiva anotada como entidad JPA esté en `com.dappunq.persistence` o sus subpaquetes y que su nombre simple termine en `Entity`.
- **FR-005**: La suite MUST exigir que toda clase productiva ubicada directamente en `com.dappunq.controller`, salvo los subpaquetes auxiliares `handlers` y `mapper`, termine en `ControllerRest`.
- **FR-006**: La suite MUST exigir que las interfaces de repositorio productivas ubicadas en `com.dappunq.repository` o `com.dappunq.persistence` y sus subpaquetes terminen en `Repository`.
- **FR-007**: La suite MUST exigir que las implementaciones concretas productivas de repositorios dentro de `..persistence..` terminen en `RepositoryImpl`.
- **FR-008**: Las reglas de arquitectura MUST analizar únicamente el código productivo ubicado bajo `src/main/java` y MUST excluir el código de pruebas bajo `src/test/java`, incluidas sus configuraciones y utilidades.
- **FR-009**: Las verificaciones MUST ejecutarse junto con la suite habitual de pruebas tanto en el entorno local como en CI; un incumplimiento productivo MUST provocar un fallo y bloquear la integración en CI.
- **FR-010**: Cada incumplimiento MUST producir un diagnóstico legible que identifique la regla infringida, la clase afectada y la dependencia encontrada o la convención esperada.

## Criterios de éxito

### Resultados medibles

- **SC-001**: El 100% de los casos de prueba que introducen una dependencia prohibida en el dominio es rechazado, y cada resultado identifica el tipo del dominio y la dependencia detectada.
- **SC-002**: El 100% de los casos que infringen una regla de ubicación o sufijo para servicios, entidades, controladores o repositorios es rechazado con la convención esperada y el componente afectado identificados.
- **SC-003**: El 100% de las variantes que solo modifican código de pruebas queda fuera de los resultados de las reglas de arquitectura.
- **SC-004**: El 100% de las ejecuciones habituales locales y de CI incluye las verificaciones, y cualquier incumplimiento productivo causa un resultado fallido que bloquea la integración en CI.
- **SC-005**: El 100% de los escenarios conformes definidos para excepciones del dominio y subpaquetes auxiliares de controladores pasa sin ser clasificado como infracción por esas excepciones.

## Supuestos

- El árbol de fuentes productivas y de pruebas se identifica respectivamente como `src/main/java` y `src/test/java`.
- El alcance de los paquetes y sufijos es el descrito en los requisitos; las convenciones de DTO quedan fuera.
- Las excepciones propias del dominio están permitidas por su tipo y ubicación, pero no quedan exentas de la regla de aislamiento.
- El código productivo existente cumple las reglas; no se renombrarán ni modificarán componentes productivos como parte de esta funcionalidad.
- El diagnóstico puede agrupar varias infracciones en una ejecución, siempre que informe cada regla, componente y dependencia o convención incumplida.
