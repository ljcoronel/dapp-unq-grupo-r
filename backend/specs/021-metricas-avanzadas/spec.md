# Especificación de funcionalidad: Métricas de negocio ampliadas

**Feature Branch**: No creada (no hay hook de rama registrado)

**Creada**: 2026-12-03

**Estado**: Borrador

**Entrada**: Incorporar cuatro métricas de negocio para las transacciones liquidadas del mercado de tokens y las ejecuciones del scraping, con exposición consultable, consistencia histórica y preservación de las reglas de seguridad vigentes.

## Escenarios de usuario y pruebas

### Historia de usuario 1 - Supervisar la actividad liquidada del mercado (Prioridad: P1)

Como responsable de negocio, quiero consultar el total de cruces liquidados, las unidades de tokens intercambiadas y el volumen monetario movilizado, para conocer la actividad efectiva del mercado sin confundirla con órdenes que no se concretaron.

**Por qué tiene esta prioridad**: Las operaciones liquidadas son el resultado central del mercado y las tres métricas deben describir exactamente la misma actividad económica.

**Prueba independiente**: Conocer los totales históricos, crear órdenes pendientes, ejecutar operaciones por su cantidad completa y comparar las tres métricas con cada liquidación.

**Escenarios de aceptación**:

1. **Dado** un mercado con totales conocidos, **cuando** se crea una orden sin contraparte, **entonces** ninguno de los tres totales transaccionales cambia.
2. **Dado** que una operación liquida N tokens a precio P, **cuando** se consulta el total, **entonces** las transacciones aumentan en 1, los tokens en N y el volumen en N × P.
3. **Dado** que la liquidez disponible no cubre la cantidad completa de una orden, **cuando** se intenta ejecutar, **entonces** no se realiza ninguna transferencia, la orden permanece pendiente y las tres métricas no cambian.
4. **Dado** que el superusuario participa como proveedor de liquidez en un cruce liquidado, **cuando** se actualizan los totales, **entonces** dicho cruce también está incluido.
5. **Dado** que hay liquidaciones anteriores persistidas, **cuando** la aplicación se inicia o reinicia, **entonces** los tres totales reflejan el acumulado histórico y las nuevas liquidaciones se reflejan en tiempo real.

### Historia de usuario 2 - Observar las ejecuciones del scraping (Prioridad: P1)

Como responsable de operación, quiero conocer cuántas veces se inició el scraping de estadísticas, incluso cuando la fuente externa falla, para distinguir la falta de ejecuciones de los problemas al obtener o procesar datos.

**Por qué tiene esta prioridad**: El número de ejecuciones es una métrica de negocio operacional que debe contabilizar el inicio del proceso, no solamente sus resultados exitosos.

**Prueba independiente**: Consultar el contador al iniciar la aplicación, invocar el endpoint sin credenciales con una fuente disponible y con una falla externa, y verificar el aumento.

**Escenarios de aceptación**:

1. **Dado** que una instancia acaba de iniciar, **cuando** se consulta el contador de scraping, **entonces** informa cero.
2. **Dado** que la solicitud a `POST /quotes/scrape` no requiere credenciales, **cuando** inicia el servicio de scraping, **entonces** el contador aumenta exactamente en 1.
3. **Dado** que el servicio de scraping se inició, **cuando** falla posteriormente la comunicación externa o el procesamiento de datos, **entonces** el contador conserva el incremento.
4. **Dado** que la aplicación se reinicia, **cuando** se consulta el contador de la nueva instancia, **entonces** comienza nuevamente en cero.

### Historia de usuario 3 - Consultar métricas sin alterar la seguridad (Prioridad: P1)

Como responsable de monitoreo, quiero consultar las métricas por los canales habilitados con descripciones y unidades comprensibles, mientras se mantienen las protecciones de acceso configuradas, para recolectar información sin exponer funciones protegidas.

**Por qué tiene esta prioridad**: Los totales solo aportan valor si pueden interpretarse y obtenerse por los canales previstos sin debilitar la seguridad existente.

**Prueba independiente**: Consultar la exportación y salud sin JWT, consultar el catálogo y detalle de métricas con y sin JWT, e invocar el endpoint público de scraping sin credenciales.

**Escenarios de aceptación**:

1. **Dado** un consumidor sin JWT, **cuando** consulta `/actuator/prometheus` o `/actuator/health`, **entonces** obtiene acceso de lectura.
2. **Dado** un consumidor sin JWT, **cuando** consulta `/actuator/metrics` o `/actuator/metrics/{nombre}`, **entonces** se mantiene la autenticación JWT exigida por las reglas vigentes.
3. **Dado** un consumidor sin credenciales, **cuando** invoca `POST /quotes/scrape`, **entonces** puede iniciar el servicio de scraping conforme al comportamiento vigente del endpoint.
4. **Dado** que se consultan las cuatro métricas, **cuando** se usa cualquiera de los canales de métricas habilitados, **entonces** se identifican con nombres de la convención `dapp.*` o `dapp_*`, descripción y unidad coherentes.

### Casos borde

- Si todavía no hay liquidaciones históricas, los totales de transacciones, tokens y volumen informan cero.
- Una orden pendiente, cancelada antes de cruzarse o rechazada por saldo o tenencia insuficiente no modifica ningún total transaccional.
- Una transferencia ejecutada se cuenta una sola vez, sin sumar por separado la perspectiva compradora y vendedora.
- Si la liquidez disponible no permite ejecutar la cantidad completa, la orden permanece pendiente y no se liquida ninguna parte.
- Cada operación que se liquide debe completar la cantidad total acordada; no se permiten transferencias por una fracción de la orden.
- El volumen acumulado conserva la precisión decimal financiera de cada importe liquidado, sin redondeo adicional en el cálculo o acumulación.
- Una falla externa ocurrida después de iniciar el scraping no revierte el incremento del contador.
- Una solicitud que no llegue a iniciar efectivamente el servicio de scraping no cuenta como ejecución.
- Un reinicio restaura los tres totales transaccionales desde el histórico disponible, pero reinicia a cero el contador de scraping de la nueva instancia.
- Las solicitudes simultáneas no deben perder ni duplicar liquidaciones al actualizar los acumulados.
- Los recursos de monitoreo no cambian las reglas de autenticación de las rutas de negocio.

## Requisitos

### Requisitos funcionales

- **FR-001**: El sistema DEBE ofrecer cuatro métricas de negocio: cruces liquidados, unidades de tokens intercambiadas, volumen monetario liquidado y ejecuciones iniciadas de scraping.
- **FR-002**: Cada métrica DEBE usar un nombre bajo la convención `dapp.*` en el catálogo de métricas y `dapp_*` en la exportación Prometheus, e incluir descripción clara y unidad coherente con el valor informado.
- **FR-003**: El total de cruces liquidados DEBE aumentar exactamente en uno por cada cruce que se liquide efectivamente, incluidos los cruces donde el superusuario actúe como contraparte proveedora de liquidez.
- **FR-004**: El sistema DEBE liquidar una operación únicamente por la cantidad total de la orden; NO DEBE permitir cruces ni compras parciales. Si no hay liquidez suficiente para ejecutar la cantidad completa, la orden DEBE permanecer pendiente y no debe liquidarse ninguna parte.
- **FR-005**: El total de tokens intercambiados DEBE aumentar por la cantidad transferida en cada cruce liquidado, una sola vez por transferencia y sin duplicarla por las dos partes de la operación.
- **FR-006**: El volumen monetario DEBE aumentar una sola vez por cruce liquidado por el importe de tokens intercambiados multiplicado por el precio de ejecución, preservando la precisión decimal financiera del dominio.
- **FR-007**: La creación de órdenes pendientes, su cancelación antes del cruce y los intentos rechazados, incluidos los rechazos por saldo o tenencia insuficiente, NO DEBEN modificar las tres métricas transaccionales.
- **FR-008**: Al iniciar o reiniciar la aplicación, las métricas de cruces, tokens y volumen DEBEN informar los acumulados históricos reales de las operaciones liquidadas persistidas; cada nueva liquidación DEBE reflejarse en las consultas posteriores.
- **FR-009**: El contador de ejecuciones de scraping DEBE comenzar en cero al iniciar cada instancia y aumentar exactamente en uno cuando una invocación de `POST /quotes/scrape` inicie efectivamente el servicio.
- **FR-010**: Una vez iniciado el servicio de scraping, el incremento DEBE mantenerse aunque la extracción falle posteriormente durante la comunicación con la fuente externa o el procesamiento de datos. Una invocación que no inicie el servicio NO DEBE incrementar el contador.
- **FR-011**: Las cuatro métricas DEBEN ser consultables tanto en `/actuator/prometheus` como en `/actuator/metrics` y `/actuator/metrics/{nombre}`.
- **FR-012**: `/actuator/prometheus` y `/actuator/health` DEBEN conservar el acceso de lectura sin JWT establecido para la recolección; `/actuator/metrics` y `/actuator/metrics/{nombre}` DEBEN mantener la autenticación JWT vigente.
- **FR-013**: `POST /quotes/scrape` DEBE seguir disponible sin autenticación ni API Key y la instrumentación NO DEBE cambiar su resultado HTTP ni sus demás reglas de acceso.
- **FR-014**: Las reglas vigentes de JWT y API Key para las demás rutas DEBEN permanecer sin cambios.
- **FR-015**: La funcionalidad NO DEBE incorporar métricas técnicas de latencia, tráfico HTTP, saturación o errores de infraestructura, ni requerir desplegar servidores externos de Prometheus o Grafana.

### Entidades clave

- **Cruce liquidado**: Operación de compraventa de tokens que transfiere la cantidad total acordada entre una oferta y una demanda; es la unidad para contar transacciones.
- **Tokens intercambiados**: Cantidad de unidades transferidas en un cruce liquidado, contabilizada una sola vez.
- **Volumen monetario liquidado**: Importe total asociado a los tokens transferidos en un cruce liquidado, expresado en créditos de la plataforma.
- **Ejecución de scraping**: Inicio efectivo del proceso solicitado mediante `POST /quotes/scrape`; se contabiliza por instancia, con independencia del resultado posterior de la extracción.

## Criterios de éxito

### Resultados medibles

- **SC-001**: En el 100% de los cruces liquidados de las pruebas, el total de transacciones aumenta en exactamente uno, el total de tokens en la cantidad transferida y el volumen en el importe exacto liquidado.
- **SC-002**: En el 100% de las órdenes pendientes, canceladas antes de cruzarse o rechazadas, las tres métricas transaccionales permanecen sin cambios.
- **SC-003**: En el 100% de los intentos sin liquidez suficiente para ejecutar la cantidad completa, no se realiza transferencia, la orden permanece pendiente y las tres métricas transaccionales no cambian.
- **SC-004**: En el 100% de las verificaciones posteriores a un reinicio con historial conocido, los tres totales transaccionales coinciden con el acumulado histórico persistido.
- **SC-005**: En el 100% de las invocaciones que inician el scraping, el contador aumenta en uno tanto si la extracción finaliza correctamente como si falla después de iniciarse; cada instancia nueva comienza en cero.
- **SC-006**: Las cuatro métricas se pueden identificar y consultar en los formatos de observabilidad previstos, con descripción y unidad coherentes, y las consultas públicas o protegidas mantienen las reglas de acceso definidas.

## Supuestos

- El histórico persistido de cruces liquidados es la fuente de verdad para los acumulados transaccionales.
- El precio de ejecución y la cantidad liquidada son los valores efectivos del dominio para cada operación completa; el importe es la cantidad total de la orden multiplicada por dicho precio, sin redondeo adicional.
- Una orden que aún no puede ejecutarse por su cantidad total permanece pendiente; no se divide para liquidar cantidades menores.
- El contador de scraping representa inicios efectivos durante la vida de una instancia, no el total histórico de solicitudes ni solamente las ejecuciones exitosas.
- La respuesta y el resto del comportamiento de `POST /quotes/scrape` permanecen como están; solo se requiere contar un inicio efectivo aunque su resultado posterior sea fallido.
- La exposición de las cuatro métricas no cambia la disponibilidad existente de salud, exportación Prometheus, catálogo protegido ni rutas de negocio.
- La generación de métricas técnicas y la provisión de servicios externos de monitoreo quedan fuera del alcance.
