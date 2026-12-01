# Especificación de Funcionalidad: Caché del Ranking de Jugadores

**Rama de funcionalidad**: `019-ranking-cache`

**Creada**: 2026-12-01

**Estado**: Borrador

**Entrada**: Optimizar el rendimiento y la escalabilidad de la consulta global de ranking mediante una caché en memoria que conserve el contrato, el ordenamiento, los filtros y la paginación existentes.

## Escenarios de usuario y pruebas *(obligatorio)*

### Historia de usuario 1 - Consultar el ranking desde caché (Prioridad: P1)

Como usuario o consumidor del endpoint de ranking, quiero que las consultas repetidas con los mismos parámetros se respondan desde memoria, para obtener una respuesta rápida sin recalcular ni consultar nuevamente el catálogo vigente.

**Por qué esta prioridad**: Es el objetivo principal de la optimización y elimina la carga repetida de una consulta de lectura intensiva y alta frecuencia.

**Prueba independiente**: Realizar una consulta sin entrada cacheada y repetir exactamente la misma consulta con filtros y paginación; verificar que el primer resultado proviene de la fuente persistente y que el segundo conserva el mismo payload sin volver a solicitar datos persistentes.

**Escenarios de aceptación**:

1. **Dado** que no existe una entrada vigente para una combinación de paginación, **cuando** se realiza la consulta de ranking, **entonces** el sistema obtiene el resultado actualizado, devuelve `200 OK` y conserva esa respuesta para consultas equivalentes posteriores.
2. **Dado** que existe una entrada vigente para una combinación exacta de paginación y filtros, **cuando** se repite esa consulta, **entonces** se devuelve el mismo payload `200 OK` sin recalcular ni consultar la persistencia.
3. **Dado** que existen entradas vigentes para otras combinaciones, **cuando** se consulta una combinación nueva, **entonces** el sistema resuelve esa combinación por separado sin modificar ni sustituir las entradas existentes.
4. **Dado** una consulta válida sin coincidencias, **cuando** el ranking no encuentra jugadores, **entonces** devuelve una página vacía con `200 OK` y puede conservar ese resultado vacío mientras siga vigente.

---

### Historia de usuario 2 - Refrescar el ranking semanalmente (Prioridad: P1)

Como administrador del sistema, quiero que el ranking se invalide automáticamente cada martes a las 13:00 horas, para mostrar los datos vigentes tras el ciclo semanal de valuaciones sin conservar resultados obsoletos.

**Por qué esta prioridad**: Garantiza que la optimización no prolongue indefinidamente datos de cotizaciones o jugadores anteriores al ciclo vigente.

**Prueba independiente**: Cargar entradas en caché, disponer de datos nuevos en la persistencia y ejecutar el refresco programado correspondiente; verificar que todas las entradas anteriores dejan de estar disponibles y que la siguiente consulta reconstruye su respuesta desde la fuente persistente.

**Escenarios de aceptación**:

1. **Dado** que existen entradas cacheadas del ranking, **cuando** llega el horario programado de los martes a las 13:00 horas, **entonces** se invalidan todas las entradas de esa región.
2. **Dado** que se produjo una invalidación semanal, **cuando** se realiza una nueva consulta para cualquier combinación de parámetros, **entonces** la entrada se reconstruye con los datos vigentes de la persistencia.
3. **Dado** que el horario programado coincide con el servicio operativo, **cuando** se ejecuta fuera o dentro de la zona horaria configurada, **entonces** el instante efectivo respeta la zona operativa definida por el backend.

---

### Historia de usuario 3 - Mantener disponibilidad ante fallos de caché (Prioridad: P2)

Como usuario de la plataforma, quiero que el ranking siga respondiendo desde la fuente persistente si la caché no está disponible, para evitar interrupciones por una falla auxiliar de rendimiento.

**Por qué esta prioridad**: La caché debe mejorar el rendimiento sin convertirse en una dependencia crítica para la disponibilidad del endpoint.

**Prueba independiente**: Simular la indisponibilidad o el fallo de la caché y realizar una consulta válida; verificar que el ranking conserva el contrato y obtiene los datos desde la persistencia.

**Escenarios de aceptación**:

1. **Dado** que la caché no puede almacenar o recuperar una entrada, **cuando** se solicita el ranking, **entonces** el sistema resuelve la consulta contra la persistencia y devuelve el resultado aplicando los criterios habituales.
2. **Dado** que la caché vuelve a estar disponible después de una falla, **cuando** se realiza una consulta posterior, **entonces** el servicio puede volver a conservar entradas normalmente sin alterar el contrato REST.

---

### Casos borde

- Cada combinación distinta de paginación y filtros debe generar una entrada independiente; una variación de página, tamaño o filtros no puede devolver una página cruzada.
- Los resultados de una consulta válida con lista vacía se conservan como respuestas `200 OK`, pero las respuestas `400 Bad Request` o `5xx` nunca se conservan.
- Los parámetros inválidos deben seguir devolviendo `400 Bad Request` y no modificar entradas existentes.
- La región de caché debe disponer de un límite máximo de entradas y de vencimiento máximo compatible con el ciclo semanal.
- Si ocurre un vencimiento natural antes del martes siguiente, la siguiente consulta debe reconstruir la entrada desde la persistencia.
- Si se incorporan nuevos jugadores mediante el flujo existente de scraping, no se modifica el catálogo ni se crean jugadores manualmente como efecto secundario de la caché.
- La consulta no debe alterar las reglas de cálculo, ordenamiento, desempates ni el comportamiento del endpoint de scraping.

## Requisitos *(obligatorio)*

### Requisitos funcionales

- **FR-001**: El sistema MUST conservar sin cambios el contrato REST existente de `GET /players/ranking`, incluida la forma de los datos de paginación, filtros y respuestas.
- **FR-002**: Ante una combinación nueva o vencida de parámetros, el sistema MUST resolver el ranking contra la persistencia y devolver `200 OK` con la página resultante.
- **FR-003**: Ante una combinación vigente previamente resuelta, el sistema MUST devolver la respuesta conservada sin volver a consultar la persistencia ni recalcular el ranking.
- **FR-004**: La clave lógica de cada entrada MUST identificarse de manera única por todos los parámetros de paginación y filtros aplicados a la consulta.
- **FR-005**: Las consultas con parámetros válidos pero sin coincidencias MUST devolver una página vacía `200 OK` y conservar ese resultado normalmente.
- **FR-006**: Las respuestas `400 Bad Request` derivadas de parámetros inválidos y las respuestas `5xx` MUST nunca conservarse ni reutilizarse desde caché.
- **FR-007**: El sistema MUST preservar exactamente los criterios vigentes de cálculo, orden descendente, desempates, paginación y combinación de filtros existentes para el ranking.
- **FR-008**: Una tarea programada MUST ejecutarse todos los martes a las 13:00 horas en la zona horaria operativa configurada y invalidar todas las entradas de la región del ranking.
- **FR-009**: Inmediatamente después de una invalidación, la siguiente consulta para cada combinación MUST reconstruir su respuesta desde la persistencia.
- **FR-010**: Las entradas del ranking MUST contar con vencimiento máximo compatible con el ciclo semanal y con un límite acotado de entradas conservadas.
- **FR-011**: Ante una indisponibilidad o fallo de la caché, el sistema MUST continuar resolviendo consultas válidas desde la persistencia.
- **FR-012**: La caché MUST restaurarse o quedar disponible para consultas posteriores sin requerir cambios manuales en el contrato REST ni reinicios adicionales del ranking.
- **FR-013**: La incorporación de jugadores MUST continuar realizándose únicamente mediante el flujo existente de scraping; la caché MUST abstenerse de crear o mutar jugadores manualmente.
- **FR-014**: El comportamiento, contrato y seguridad del endpoint existente de scraping MUST permanecer sin modificaciones.

### Entidades clave

- **Consulta de ranking**: Combinación completa de parámetros de paginación y filtros que identifica de manera inequívoca una página solicitada.
- **Entrada de ranking**: Resultado paginado válido conservado en memoria, asociado a una consulta exacta y sujeto a vencimiento e invalidación.
- **Ranking vigente**: Conjunto actual de jugadores, valuaciones y criterios de desempate obtenido desde la persistencia después de un nuevo cálculo o refresco.
- **Registro de invalidación**: Evento programado que elimina todas las entradas vigentes del ranking cada martes a las 13:00 horas.

## Criterios de éxito *(obligatorio)*

### Resultados medibles

- **SC-001**: En pruebas controladas, una primera consulta del ranking obtiene exactamente una resolución desde la fuente persistente y conserva el resultado `200 OK`; una repetición exacta con la caché vigente devuelve idéntico payload sin una segunda resolución persistente.
- **SC-002**: El 100% de las combinaciones nuevas o modificadas de filtros y paginación verificadas se resuelve de manera independiente y no altera entradas de otras combinaciones.
- **SC-003**: El 100% de las páginas vacías válidas se devuelve con `200 OK`; el 100% de las respuestas inválidas verificadas no genera entradas reutilizables.
- **SC-004**: Todas las entradas son eliminadas por el refresco semanal y el conjunto completo de consultas posteriores reconstruye datos vigentes desde la persistencia.
- **SC-005**: Ante una falla simulada de caché, el 100% de las consultas válidas verificadas conserva una respuesta exitosa y no produce interrupción por indisponibilidad de ese componente auxiliar.
- **SC-006**: La suite completa de pruebas pasa sin cambios en el endpoint de scraping, sin endpoints nuevos de creación de jugadores y sin modificaciones al esquema de base de datos.

## Supuestos

- Se mantienen los nombres y reglas actuales de los parámetros de paginación y filtros definidos por el ranking existente.
- Las consultas equivalentes se consideran iguales únicamente cuando coinciden todos los valores efectivos de paginación y filtros.
- La zona horaria operativa se toma de la configuración existente del backend; no se introduce una zona horaria nueva.
- El vencimiento máximo conserva una vigencia compatible con una semana y actúa como respaldo si la tarea programada no pudo ejecutarse.
- El límite máximo de entradas se configura con un tamaño acotado suficiente para las combinaciones habituales sin permitir crecimiento ilimitado.
- Los resultados se conservan solo después de obtener una respuesta válida; no se conserva el estado de una operación fallida.
- La fuente persistente sigue siendo la única responsable de calcular y ordenar el ranking vigente.
