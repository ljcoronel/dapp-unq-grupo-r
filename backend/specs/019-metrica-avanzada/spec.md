# Especificación de funcionalidad: Métrica de usuarios registrados

**Rama de funcionalidad**: `019-metrica-avanzada`

**Creada**: 2026-11-30

**Estado**: Borrador

**Entrada**: Incorporar observabilidad operativa y exponer el total persistido de usuarios registrados en un formato que permita recolectar métricas, sin alterar la seguridad ni el comportamiento de las funciones existentes.

## Escenarios de usuario y pruebas

### Historia de usuario 1 - Consultar el estado operativo y las métricas (Prioridad: P1)

Como responsable de operación, quiero consultar el estado del servicio y obtener sus métricas en un formato recolectable, para supervisar el funcionamiento durante tareas de mantenimiento.

**Por qué tiene esta prioridad**: La visibilidad operativa es el propósito central de la funcionalidad y permite detectar el estado del servicio y observar sus datos vigentes.

**Prueba independiente**: Consultar los recursos de monitoreo habilitados y comprobar que el estado de salud es legible y que la exportación de métricas contiene metadatos y valores numéricos.

**Escenarios de aceptación**:

1. **Dado** que el servicio está disponible, **cuando** un consumidor consulta `GET /actuator/health`, **entonces** recibe una respuesta exitosa con el estado de salud.
2. **Dado** que el servicio está disponible, **cuando** un consumidor autorizado consulta `GET /actuator/metrics`, **entonces** puede acceder al catálogo de métricas.
3. **Dado** que el servicio está disponible, **cuando** un consumidor consulta `GET /actuator/prometheus`, **entonces** recibe una respuesta exitosa en formato de texto compatible con Prometheus, con declaraciones `# HELP`, `# TYPE` y valores numéricos vigentes.

---

### Historia de usuario 2 - Supervisar el total de usuarios registrados (Prioridad: P1)

Como responsable de operación, quiero que la métrica de usuarios registrados refleje los registros persistidos, para observar el crecimiento efectivo de la plataforma, incluso después de reiniciar el servicio.

**Por qué tiene esta prioridad**: El total de usuarios es la métrica de negocio solicitada y solo resulta útil si coincide con los registros reales y no con el tiempo transcurrido desde el último inicio.

**Prueba independiente**: Preparar un total conocido de usuarios, iniciar el servicio, consultar la métrica, realizar un alta aceptada y luego un alta rechazada, comprobando el valor después de cada operación.

**Escenarios de aceptación**:

1. **Dado** que hay exactamente N usuarios persistidos al iniciar el servicio, **cuando** se consulta la métrica por primera vez, **entonces** informa N.
2. **Dado** que la métrica informa N y se registra correctamente un usuario nuevo, **cuando** se consulta de nuevo, **entonces** informa N + 1.
3. **Dado** que la métrica informa N y un alta se rechaza por datos inválidos o por un usuario ya existente, **cuando** se consulta de nuevo, **entonces** continúa informando N.
4. **Dado** que se han registrado usuarios antes de un reinicio, **cuando** el servicio vuelve a estar disponible y se consulta la métrica, **entonces** informa el total persistido y no un valor reiniciado.

---

### Historia de usuario 3 - Recolectar métricas sin debilitar la seguridad (Prioridad: P1)

Como responsable de monitoreo, quiero consultar salud y exportación de métricas sin autenticarme como usuario final, mientras las rutas de negocio mantienen su protección, para habilitar la recolección automática sin exponer operaciones de la aplicación.

**Por qué tiene esta prioridad**: El monitoreo debe ser accesible para herramientas recolectoras sin cambiar las protecciones existentes para usuarios y clientes.

**Prueba independiente**: Consultar sin token las rutas de salud y exportación, intentar acceso no autenticado a una ruta de negocio y verificar que las reglas vigentes de protección siguen aplicándose.

**Escenarios de aceptación**:

1. **Dado** un consumidor sin token de usuario final, **cuando** consulta `/actuator/health` o `/actuator/prometheus`, **entonces** recibe acceso de lectura exitoso.
2. **Dado** un consumidor sin autorización para `/actuator/metrics`, **cuando** intenta consultarlo, **entonces** se aplican las reglas de seguridad vigentes para esa ruta.
3. **Dado** un consumidor sin las credenciales requeridas por una ruta de negocio, **cuando** intenta usarla, **entonces** se mantienen las reglas de JWT y API Key existentes.

### Casos borde

- Si aún no hay usuarios registrados, la métrica informa cero.
- Los datos inválidos, las credenciales inválidas y los registros duplicados no incrementan el valor.
- Una falla durante un registro que impida completarlo exitosamente no modifica el total informado.
- Un reinicio o despliegue no debe hacer que el valor observado diverja del total persistido.
- El total incluye todos los usuarios persistidos; solo se excluyen cuentas técnicas internas si existen y están identificadas como tales.
- Una consulta no autenticada a `/actuator/metrics` continúa sujeta a las reglas de seguridad actuales; habilitar el recurso no implica hacerlo público.
- Las funciones existentes de autenticación, jugadores, ranking, valuación, órdenes y scraping no deben cambiar su comportamiento ni su protección.

## Requisitos

### Requisitos funcionales

- **FR-001**: El sistema MUST habilitar los recursos de salud, catálogo de métricas y exportación bajo la ruta base `/actuator`, incluidos `/actuator/health`, `/actuator/metrics` y `/actuator/prometheus`.
- **FR-002**: La exportación de métricas MUST responder con texto compatible con Prometheus e incluir para cada métrica expuesta sus metadatos `# HELP` y `# TYPE`, junto con su valor numérico vigente.
- **FR-003**: El sistema MUST exponer `dapp_registered_users_total` como una métrica de estado actual de tipo *Gauge*, que represente el total de usuarios registrados persistidos.
- **FR-004**: Al estar disponible después del inicio, el valor de la métrica MUST coincidir con el total de usuarios registrados que ya están persistidos, sin reiniciarse en cero por despliegue o reinicio.
- **FR-005**: Cada alta de usuario completada exitosamente MUST reflejarse en consultas posteriores con un incremento exacto de uno respecto del total anterior.
- **FR-006**: Un alta rechazada por validación, datos o duplicidad, o que no se complete exitosamente, MUST dejar intacto el valor de la métrica.
- **FR-007**: El criterio de conteo MUST incluir la totalidad de usuarios persistidos y excluir cuentas técnicas internas únicamente si existen como tales.
- **FR-008**: Las solicitudes GET a `/actuator/health` y `/actuator/prometheus` MUST permitir lectura sin autenticación JWT de usuario final.
- **FR-009**: `/actuator/metrics` MUST permanecer sujeto a las reglas de acceso vigentes y no se hará público por el solo hecho de habilitarlo.
- **FR-010**: El acceso a las rutas de negocio MUST conservar las protecciones actuales de JWT y API Key, y esta funcionalidad MUST NOT cambiar el comportamiento de autenticación, jugadores, ranking, valuación, órdenes ni scraping.
- **FR-011**: Esta funcionalidad MUST NOT requerir desplegar o aprovisionar servicios externos de monitoreo, añadir otras métricas de negocio ni modificar el contrato público de las rutas de negocio.

### Entidades clave

- **Usuario registrado**: Persona con un registro persistido en la aplicación. Forma parte del total contabilizado, salvo que corresponda a una cuenta técnica interna identificada como tal.
- **Métrica de usuarios registrados**: Valor numérico de estado actual que resume el total de usuarios registrados persistidos y que puede consultarse durante el monitoreo.

## Criterios de éxito

### Resultados medibles

- **SC-001**: En el 100% de las verificaciones de inicio con un total conocido N, la primera lectura disponible informa exactamente N, incluso tras reinicios.
- **SC-002**: En el 100% de las altas completadas correctamente, la siguiente lectura aumenta exactamente en uno; en el 100% de las altas rechazadas, el valor no cambia.
- **SC-003**: En el 100% de las consultas sin token a salud y exportación de métricas, el consumidor obtiene acceso de lectura exitoso; las rutas de negocio conservan sus respuestas de autorización actuales.
- **SC-004**: El 100% de las exportaciones válidas puede interpretarse como texto de métricas e incluye la métrica de usuarios con descripción, tipo y valor numérico.
- **SC-005**: El 100% de las verificaciones de regresión confirma que las funciones existentes de autenticación, jugadores, ranking, valuación, órdenes y scraping conservan su comportamiento y seguridad.

## Supuestos

- Los registros persistidos son la fuente de verdad para el total, tanto al inicio como después de altas exitosas.
- La métrica refleja el total efectivo de usuarios y no un contador de eventos históricos.
- Las cuentas técnicas internas no forman parte del total salvo que el sistema las identifique expresamente como usuarios registrados de negocio.
- La regla de acceso público se limita a lectura de salud y exportación de métricas; las demás rutas conservan sus reglas vigentes.
- La provisión de Prometheus, Grafana, Alertmanager u otra infraestructura externa está fuera del alcance.
- No se incorporan métricas de órdenes, tokens, cotizaciones u otros datos de negocio.
- No se cambian las rutas de negocio ni la documentación pública de sus contratos.
