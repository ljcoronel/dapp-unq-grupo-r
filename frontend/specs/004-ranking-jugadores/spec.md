# Feature Specification: Ranking global de jugadores

**Feature Branch**: Not created

**Created**: 2026-12-01

**Status**: Draft

**Input**: User description: Vista pública y adaptable para consultar el ranking global de jugadores, aplicar filtros combinables y navegar resultados paginados, con aviso permanente de actualización semanal.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Consultar el ranking global (Priority: P1)

Como usuario de la plataforma, autenticado o no, quiero ver los jugadores ordenados por la cotización vigente de sus tokens para reconocer rápidamente los activos más valorados y cuándo se renueva la información.

**Why this priority**: La consulta del ranking y la comprensión de la vigencia de sus datos son el valor principal de la vista.

**Independent Test**: Abrir la vista con y sin sesión iniciada y comprobar el aviso, el orden, los datos de cada jugador y los estados de catálogo vacío.

**Acceptance Scenarios**:

1. **Given** que hay jugadores en el ranking, **When** un usuario abre la vista, **Then** se muestran en orden descendente por cotización vigente, con puesto, nombre completo, liga, equipo, posición y cotización formateada.
2. **Given** que la vista está abierta, **When** el usuario observa la cabecera sin desplazarse, **Then** ve el mensaje exacto: “La información del ranking se actualiza todos los martes a las 13:00 hs.”, con la hora referida a Argentina.
3. **Given** que los primeros puestos están disponibles, **When** el usuario inspecciona el listado, **Then** los puestos #1, #2 y #3 tienen una distinción visual sutil.
4. **Given** que no hay jugadores y no hay filtros activos, **When** termina la consulta, **Then** se informa que aún no hay jugadores disponibles y se recuerda la actualización de los martes a las 13:00 hs.
5. **Given** un usuario autenticado o no autenticado, **When** solicita la vista, **Then** puede consultar el ranking sin que se le exija iniciar sesión.

---

### User Story 2 - Filtrar jugadores (Priority: P2)

Como usuario, quiero combinar criterios de liga, equipo y posición para acotar el ranking a los jugadores que me interesan y compartir la consulta.

**Why this priority**: Los filtros convierten el listado general en una herramienta útil para comparar segmentos de interés sin quitar acceso al ranking completo.

**Independent Test**: Aplicar cada filtro por separado y en combinación; verificar resultados, URL, limpieza, historial del navegador y el estado sin coincidencias.

**Acceptance Scenarios**:

1. **Given** que se muestran resultados, **When** el usuario cambia uno o más filtros de liga, equipo o posición, **Then** se consulta el ranking con los criterios activos, se vuelve a la primera página y la URL refleja los filtros.
2. **Given** que hay filtros activos, **When** el usuario elige “Limpiar filtros”, **Then** se eliminan todos los criterios, se vuelve a la primera página y se presenta el ranking global.
3. **Given** que una combinación de filtros no tiene coincidencias, **When** se reciben los resultados, **Then** se informa que no hay jugadores para esos criterios y se ofrece una acción visible para restablecerlos.
4. **Given** que la URL contiene filtros o una página válida, **When** el usuario abre el enlace o vuelve atrás/adelante, **Then** la vista recupera los criterios y página indicados.
5. **Given** que la URL contiene un número de página negativo o no numérico, **When** se abre la vista, **Then** la página se normaliza a la primera página válida antes de consultar el ranking.

---

### User Story 3 - Recorrer páginas del ranking (Priority: P2)

Como usuario, quiero avanzar y retroceder por el ranking sin perder mis filtros, para explorar los resultados completos de forma ordenada.

**Why this priority**: La navegación paginada permite explorar catálogos grandes sin presentar todos los resultados a la vez.

**Independent Test**: Recorrer al menos dos páginas con y sin filtros, comprobar continuidad de puestos, información de página y límites de navegación.

**Acceptance Scenarios**:

1. **Given** que hay más resultados que los que caben en una página, **When** el usuario avanza o retrocede, **Then** se solicita la página correspondiente conservando los filtros y se actualiza la URL.
2. **Given** que cada página contiene 20 resultados, **When** el usuario llega a la segunda página, **Then** los puestos continúan desde #21, sin reiniciarse en #1; con filtros, el puesto corresponde al orden del conjunto filtrado.
3. **Given** que el usuario está en la primera o última página, **When** observa los controles, **Then** “Anterior” o “Siguiente”, respectivamente, está deshabilitado.
4. **Given** que el usuario cambia de página, **When** termina la navegación, **Then** se muestra la página actual y el total de páginas o registros, y el foco visual se desplaza al inicio del listado.

---

### User Story 4 - Entender los estados de la consulta (Priority: P1)

Como usuario, quiero recibir información clara mientras se carga el ranking o si la consulta falla, para entender qué ocurre y poder recuperarme.

**Why this priority**: Los estados comprensibles evitan confundir una carga o una falla con la ausencia de jugadores.

**Independent Test**: Simular una consulta en curso, una respuesta vacía y un error de red o del servicio; comprobar los mensajes y acciones disponibles en escritorio y móvil.

**Acceptance Scenarios**:

1. **Given** que una consulta está en curso, **When** el usuario espera los resultados, **Then** ve un indicador de carga y no puede duplicar la misma solicitud mediante la interfaz.
2. **Given** que una consulta falla, **When** la vista recibe el error, **Then** muestra un mensaje comprensible sin detalles técnicos y ofrece “Reintentar”.
3. **Given** que se consulta la vista en escritorio o desde una pantalla de 320 px o más, **When** se muestran datos o estados, **Then** se usa una tabla estructurada en escritorio y tarjetas o una tabla adaptativa en móvil, con acciones legibles y sin desbordamiento horizontal que impida la navegación.

### Edge Cases

- El ranking puede estar vacío tanto con filtros activos como sin ellos; estos estados deben explicar la diferencia y ofrecer una recuperación apropiada.
- Un número de página inválido en la URL debe normalizarse a la primera página antes de solicitar datos.
- La primera y última página deben impedir avanzar más allá de los resultados disponibles.
- La consulta puede fallar por conectividad o por un error del servicio; el mensaje no debe exponer detalles técnicos y el usuario debe poder reintentar.
- La vista y el aviso semanal deben seguir disponibles aunque no haya sesión iniciada.
- En pantallas móviles estrechas, la tabla o presentación adaptada debe conservar toda la información necesaria sin exigir desplazamiento horizontal roto.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: La vista MUST permitir la consulta del ranking a usuarios autenticados y no autenticados.
- **FR-002**: La vista MUST obtener los jugadores exclusivamente de la fuente pública existente del ranking, y MUST aplicar allí los criterios de página, cantidad por página, liga, equipo y posición vigentes.
- **FR-003**: El listado MUST presentar los resultados de mayor a menor cotización vigente.
- **FR-004**: Cada jugador MUST mostrar su puesto ordinal, nombre completo, liga, equipo, posición en el campo y cotización vigente con formato legible.
- **FR-005**: El aviso “La información del ranking se actualiza todos los martes a las 13:00 hs.” MUST permanecer claramente visible en la cabecera o banner al entrar a la vista, sin desplazamiento ni apertura de menús; la hora corresponde a Argentina.
- **FR-006**: Los puestos #1, #2 y #3 MUST distinguirse visualmente de manera sutil.
- **FR-007**: La vista MUST permitir aplicar individualmente o combinar filtros de liga, equipo y posición, y MUST reiniciar la página a la primera al cambiar los filtros.
- **FR-008**: La vista MUST ofrecer una acción visible que limpie todos los filtros activos y muestre el ranking global desde la primera página.
- **FR-009**: La URL MUST representar los filtros activos y la página actual; al abrir una URL compartida o navegar atrás/adelante, la vista MUST restaurar ese estado.
- **FR-010**: Un número de página negativo o no numérico presente en la URL MUST normalizarse a la primera página válida antes de consultar el ranking.
- **FR-011**: La vista MUST paginar los resultados con 20 jugadores por página de forma predeterminada, conservar filtros al navegar y mostrar la página actual junto con el total de páginas o de registros.
- **FR-012**: El puesto ordinal MUST continuar entre páginas. En una consulta filtrada, el ordinal se calcula dentro del conjunto filtrado; por ejemplo, con 20 jugadores por página, la segunda página comienza en #21.
- **FR-013**: Los controles MUST deshabilitar “Anterior” en la primera página y “Siguiente” en la última; al cambiar de página, MUST desplazar el foco visual al inicio del listado.
- **FR-014**: Durante una consulta, la vista MUST mostrar un indicador de carga y evitar solicitudes duplicadas iniciadas desde sus controles.
- **FR-015**: Ante una falla de consulta, la vista MUST mostrar un mensaje comprensible, sin detalles técnicos, y ofrecer una acción “Reintentar”.
- **FR-016**: Si no hay resultados con filtros activos, la vista MUST explicar que no hay jugadores para los criterios elegidos y ofrecer restablecer los filtros.
- **FR-017**: Si el ranking está vacío sin filtros, la vista MUST informar que aún no hay jugadores disponibles y recordar la frecuencia de actualización semanal.
- **FR-018**: La vista MUST mostrar una tabla estructurada en escritorio y tarjetas o una tabla adaptativa en móvil desde 320 px de ancho; en ambos formatos, los datos y controles deben seguir legibles y utilizables sin desbordamiento horizontal que impida su uso.

### Key Entities *(include if feature involves data)*

- **Jugador rankeado**: Persona que participa en el ranking; se identifica por nombre completo y se describe mediante liga, equipo, posición y cotización vigente.
- **Puesto del ranking**: Orden ordinal asignado a cada jugador según la cotización; continúa entre páginas y, tras filtrar, se cuenta dentro del conjunto filtrado.
- **Criterios de consulta**: Combinación opcional de liga, equipo y posición junto con la página solicitada; se conserva en la URL para compartir y restaurar la vista.
- **Actualización del ranking**: Renovación periódica de los datos cada martes a las 13:00 hs, hora de Argentina.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: El 100% de las visitas muestran el aviso semanal completo en la primera vista de la cabecera, sin desplazamiento ni interacción adicional.
- **SC-002**: En todos los casos de aceptación con datos, el orden es descendente y cada jugador presenta los seis datos requeridos; el top tres se distingue visualmente.
- **SC-003**: En el conjunto de pruebas de paginación, los puestos son correlativos en todas las páginas y combinaciones de filtros, y los controles respetan los límites de la primera y última página.
- **SC-004**: Aplicar o limpiar filtros requiere como máximo dos interacciones del usuario y restaura la primera página.
- **SC-005**: En las pruebas de URL, filtros y página se restauran al abrir un enlace y al navegar atrás/adelante; valores de página negativos o no numéricos se normalizan antes de consultar.
- **SC-006**: En el 100% de las pruebas de carga, error y vacío, la vista muestra el mensaje apropiado y la acción de recuperación aplicable, tanto en escritorio como en móvil.
- **SC-007**: A 320 px de ancho, las acciones principales y la información requerida pueden consultarse y utilizarse sin que un desbordamiento horizontal bloquee la tarea.

## Assumptions

- La fuente pública existente del ranking ya admite paginación y los criterios de liga, equipo y posición descritos; esta funcionalidad no modifica el backend, sus reglas de caché ni su programación.
- El tamaño predeterminado será de 20 resultados por página, conforme al ejemplo de aceptación del requerimiento.
- Cuando se apliquen filtros, el ordinal representa el puesto dentro del conjunto filtrado; el conteo continúa entre páginas.
- El aviso horario y la hora del servicio se expresan conforme a la hora de Argentina y el mensaje debe mantenerse visible en estados de carga, datos, vacío y error.
- La cotización se presenta según el formato y unidad monetaria disponibles para el token, sin inferir una moneda que no esté incluida en los datos.
- La vista no ejecuta recálculos ni scraping y no presenta gráficos históricos.
