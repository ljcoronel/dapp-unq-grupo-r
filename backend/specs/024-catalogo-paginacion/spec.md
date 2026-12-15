# Especificación de la funcionalidad: Paginación del catálogo de jugadores

**Rama de funcionalidad**: `024-catalogo-paginacion`

**Creada**: 2026-12-14

**Estado**: Borrador

**Entrada**: Evolucionar `GET /players` con paginación y filtros combinables por liga, equipo y posición.

## Escenarios de usuario y pruebas

### Historia de usuario 1 - Recorrer el catálogo por páginas (Prioridad: P1)

Como consumidor de la plataforma, quiero solicitar una página del catálogo de jugadores para recorrer los resultados en grupos acotados y conocer el tamaño total del conjunto.

**Por qué esta prioridad**: La paginación es necesaria para consultar el catálogo de forma controlada a medida que crece.

**Prueba independiente**: Consultar el catálogo sin parámetros y con distintas páginas; comprobar los valores predeterminados, los metadatos exactos y que al recorrer todas las páginas cada jugador aparece una sola vez.

**Escenarios de aceptación**:

1. **Dado** un catálogo con jugadores, **cuando** se consulta sin parámetros, **entonces** se devuelve la primera página de 20 elementos como máximo con metadatos de paginación del conjunto completo.
2. **Dado** un catálogo que ocupa varias páginas, **cuando** se recorren las páginas válidas, **entonces** se obtienen todos los jugadores sin omisiones ni duplicados y en un orden estable.
3. **Dado** una solicitud con valores válidos de `page` y `limit`, **cuando** se consulta el catálogo, **entonces** se entrega la página solicitada y se informa el tamaño y los totales correspondientes.
4. **Dado** jugadores con nombres iguales, **cuando** se ordena el catálogo, **entonces** el identificador estable determina el orden de desempate y cada jugador conserva todos sus atributos actuales.

---

### Historia de usuario 2 - Filtrar el catálogo (Prioridad: P1)

Como consumidor de la plataforma, quiero filtrar jugadores por liga, equipo o posición, individualmente o en combinación, para consultar únicamente los registros que me interesan.

**Por qué esta prioridad**: Los filtros permiten localizar subconjuntos precisos sin descargar jugadores que no cumplen los criterios.

**Prueba independiente**: Consultar con cada filtro por separado y con combinaciones; verificar que cada elemento satisface todos los criterios informados y que el total corresponde al conjunto filtrado antes de paginar.

**Escenarios de aceptación**:

1. **Dado** un identificador de liga o equipo válido, **cuando** se aplica ese filtro, **entonces** solo se incluyen jugadores asociados al identificador solicitado.
2. **Dado** una posición escrita con diferencias de mayúsculas o espacios en los extremos, **cuando** se aplica el filtro, **entonces** se encuentran los jugadores con esa misma posición normalizada.
3. **Dado** varios filtros válidos, **cuando** se consultan juntos, **entonces** se incluyen únicamente los jugadores que cumplen todos los filtros.
4. **Dado** filtros válidos sin intersección, **cuando** se consulta el catálogo, **entonces** se obtiene una respuesta exitosa con una colección vacía y metadatos de cero coincidencias.

---

### Historia de usuario 3 - Recibir resultados vacíos o errores claros (Prioridad: P2)

Como consumidor de la plataforma, quiero que las páginas sin resultados sean respuestas válidas y que los parámetros inválidos se expliquen claramente, para distinguir una consulta vacía de una solicitud incorrecta.

**Por qué esta prioridad**: La navegación y los filtros deben ser predecibles tanto en los límites del conjunto como ante entradas inválidas.

**Prueba independiente**: Consultar una página válida posterior a la última, un catálogo vacío y parámetros de paginación o identificadores inválidos; verificar el resultado vacío o el error correspondiente.

**Escenarios de aceptación**:

1. **Dado** un número de página válido superior al total de páginas, **cuando** se consulta el catálogo, **entonces** se responde exitosamente con una colección vacía y los totales reales del conjunto.
2. **Dado** un valor de página o tamaño fuera de rango o con formato inválido, **cuando** se consulta el catálogo, **entonces** se responde con HTTP 400 y el formato estándar de error de la plataforma.
3. **Dado** un identificador de liga o equipo con formato inválido, **cuando** se consulta el catálogo, **entonces** se responde con HTTP 400 y un mensaje descriptivo.
4. **Dado** que el catálogo no está disponible, **cuando** se consulta el endpoint, **entonces** se conserva el comportamiento de error vigente de la plataforma.
5. **Dado** que se consulta un jugador individual, **cuando** se implementa este cambio de listado, **entonces** `GET /players/{id}` conserva su comportamiento vigente.
6. **Dado** el contrato actualizado, **cuando** un consumidor consulta la documentación, **entonces** encuentra los parámetros, la estructura paginada y las respuestas de `GET /players` descritos correctamente.

### Casos límite

- Si el catálogo está vacío, la respuesta exitosa contiene `items` vacío, `totalElements` igual a cero y `totalPages` igual a cero.
- Si la página solicitada supera `totalPages`, la respuesta es exitosa, conserva el número de página solicitado y no altera los totales reales.
- Si los filtros no encuentran coincidencias, no se agregan jugadores para completar la página.
- Si liga, equipo o posición se omiten o se envían en blanco, el filtro correspondiente no se aplica.
- Si se combinan un equipo y una liga sin jugadores en común, el resultado es vacío y exitoso.
- Si dos jugadores tienen el mismo nombre, el identificador estable del jugador determina su orden relativo.
- Valores no numéricos, no enteros o no positivos para identificadores de liga/equipo se consideran inválidos.
- Una página menor que 1, un límite menor que 1 o mayor que 100, y valores de paginación no interpretables se rechazan con HTTP 400.

## Requisitos

### Requisitos funcionales

- **FR-001**: `GET /players` DEBE devolver una respuesta paginada con `items`, `page`, `limit`, `totalElements` y `totalPages`.
- **FR-002**: Cada elemento de `items` DEBE conservar todos los atributos actuales del jugador, incluida su identidad, posición, liga y equipo.
- **FR-003**: El endpoint DEBE aceptar los parámetros opcionales `page` y `limit`, usando los mismos nombres y convención de paginación que el ranking.
- **FR-004**: La paginación DEBE ser 1-based; `page` DEBE usar 1 por defecto y ser mayor o igual a 1.
- **FR-005**: `limit` DEBE usar 20 por defecto y aceptar únicamente valores entre 1 y 100, inclusive.
- **FR-006**: `totalElements` DEBE indicar la cantidad de jugadores que cumplen los filtros antes de paginar; `totalPages` DEBE ser el techo de `totalElements / limit` y ser cero cuando no hay coincidencias.
- **FR-007**: El listado DEBE tener un orden determinístico ascendente por nombre de jugador y usar el identificador estable del jugador como desempate ascendente.
- **FR-008**: El endpoint DEBE aceptar los filtros opcionales `league`, `team` y `position`; `league` y `team` DEBEN identificar liga y equipo por sus IDs externos numéricos (`LeagueEntity.externalId` y `TeamEntity.externalId`), no por sus claves primarias internas.
- **FR-009**: El filtro por posición DEBE comparar la posición después de quitar espacios en los extremos y sin distinguir mayúsculas de minúsculas.
- **FR-010**: Cuando se proporcionen varios filtros, el resultado DEBE contener solo jugadores que satisfagan todos los criterios.
- **FR-011**: Los filtros omitidos o cuyo valor esté en blanco DEBEN tratarse como no aplicados.
- **FR-012**: Los filtros DEBEN aplicarse antes de calcular `totalElements`, `totalPages` y los elementos de la página.
- **FR-013**: Una página válida posterior a la última página DEBE responder HTTP 200 con `items` vacío y los totales reales del conjunto filtrado.
- **FR-014**: Si no hay coincidencias, el endpoint DEBE responder HTTP 200 con `items` vacío, `totalElements` igual a cero y `totalPages` igual a cero.
- **FR-015**: Parámetros de página o límite fuera de rango o con formato inválido, e identificadores de liga/equipo con formato inválido, DEBEN responder HTTP 400 con el formato estándar de error de la plataforma y un mensaje claro.
- **FR-016**: La indisponibilidad del catálogo DEBE conservar el comportamiento de error existente de la plataforma.
- **FR-017**: El cambio DEBE limitarse al listado `GET /players`; las consultas de jugador individual deben conservar su comportamiento vigente.
- **FR-018**: El contrato OpenAPI en `docs/openapi.yaml` DEBE documentar los parámetros, valores permitidos, estructura paginada y respuestas de `GET /players`.

### Entidades clave

- **Jugador**: Registro del catálogo con identificador estable, nombre, posición y asociaciones a liga y equipo, además de los demás atributos públicos vigentes.
- **Liga**: Competencia identificada por su ID externo numérico, persistido en `LeagueEntity.externalId`, a la que pertenecen jugadores del catálogo.
- **Equipo**: Equipo identificado por su ID externo numérico, persistido en `TeamEntity.externalId`, asociado a una liga y a sus jugadores.
- **Página de jugadores**: Resultado de una consulta que contiene una colección de jugadores, los valores de página y límite solicitados y los totales del conjunto filtrado.
- **Filtros del catálogo**: Criterios opcionales de liga, equipo y posición que se combinan para seleccionar jugadores.

## Criterios de éxito

### Resultados medibles

- **SC-001**: El 100% de las consultas sin parámetros devuelve la primera página con límite 20 y metadatos iguales al catálogo disponible.
- **SC-002**: Al recorrer todas las páginas de cualquier conjunto consultado, el 100% de sus coincidencias aparece exactamente una vez, sin omisiones ni duplicados.
- **SC-003**: El 100% de los resultados filtrados contiene exclusivamente jugadores que satisfacen simultáneamente todos los filtros aplicados, y los totales corresponden a ese subconjunto.
- **SC-004**: El 100% de las consultas válidas fuera del rango de páginas disponible o sin coincidencias devuelve una colección vacía y metadatos exactos, sin error.
- **SC-005**: El 100% de las solicitudes con parámetros de paginación fuera de rango o formatos inválidos de identificadores recibe HTTP 400 con un mensaje claro.
- **SC-006**: Cada respuesta con resultados contiene como máximo el número de elementos solicitado mediante `limit`.
- **SC-007**: La documentación permite a los consumidores identificar correctamente cómo paginar, combinar filtros e interpretar una página vacía en todos los escenarios definidos.

## Supuestos

- La paginación conserva el convenio vigente del ranking: `page` comienza en 1, `limit` predeterminado 20 y límite máximo 100.
- La respuesta conserva el nombre de colección `items` y los campos de paginación `page` y `limit` del ranking, y añade los totales explícitos `totalElements` y `totalPages`.
- Los IDs externos de liga y equipo se expresan como enteros positivos; un valor en blanco equivale a no aplicar el filtro. Las claves primarias internas no forman parte del contrato de estos filtros.
- La posición se compara por igualdad después de normalizar mayúsculas y espacios externos; no se solicita búsqueda parcial.
- `totalPages` es cero cuando `totalElements` es cero; una página posterior a la última conserva el número solicitado en `page`.
- El endpoint mantiene sus reglas actuales de acceso y el formato de error común de la plataforma.
- La consulta no modifica jugadores ni sus asociaciones; únicamente selecciona y devuelve datos del catálogo existente.
