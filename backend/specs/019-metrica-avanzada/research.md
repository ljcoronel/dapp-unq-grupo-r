# Investigacion: Metrica de usuarios registrados

## Conteo durable para el Gauge

- **Decision**: Agregar una operacion de conteo a `UserRepository`, implementada por `UserRepositoryImpl` delegando a `JpaUserEntityRepository.count()`. El Gauge lee el conteo mediante un proveedor conectado a esa abstraccion de persistencia.
- **Razonamiento**: PostgreSQL es la fuente de verdad al inicio y despues de cada alta confirmada; no se mantiene un contador volatil que diverja tras reinicios o altas fallidas. El contrato de `UserRepository` mantiene el acoplamiento a Micrometer fuera de servicio y dominio.
- **Alternativas consideradas**: Incrementar un `AtomicLong` en el registro (se reinicia y no representa filas previas); actualizar una metrica dentro de `AuthServiceImpl` (acopla el flujo de negocio a observabilidad); mantener cache sincronizada (anade estados y casos de invalidacion sin requerimiento de rendimiento).

## Gauge y nombre exportado

- **Decision**: Registrar el nombre Micrometer `dapp.registered.users.total` como Gauge de valor actual, enlazado al conteo de persistencia.
- **Razonamiento**: Micrometer convierte puntos a guiones bajos al exportar Prometheus, produciendo `dapp_registered_users_total`; el tipo Gauge expresa una cantidad actual y no un acumulado de eventos.
- **Alternativas consideradas**: Counter (monotonico y no reconstruible con semantica de total actual); nombre Prometheus con guiones bajos registrado directamente (menos consistente con el nombre Micrometer pedido).

## Dependencias y administracion de endpoints

- **Decision**: Declarar aliases de Actuator y `micrometer-registry-prometheus` en el catalogo Gradle, agregar dependencias del catalogo al modulo y dejar las versiones gestionadas por el BOM Spring Boot ya aplicado. Configurar explicitamente la exposicion web `health,metrics,prometheus`.
- **Razonamiento**: Reutiliza el mecanismo de dependencias del proyecto y limita endpoints web a los tres requeridos. Se mantiene la documentacion Actuator fuera de Springdoc.
- **Alternativas consideradas**: Versionar los modulos Micrometer individualmente (innecesario y puede desalinearlos del BOM); exponer todos los endpoints (amplia la superficie operativa).

## Autorizacion

- **Decision**: En `SecurityConfig`, permitir GET de `/actuator/health` y `/actuator/prometheus`; dejar `/actuator/metrics` y `/actuator/metrics/**` bajo la regla general autenticada.
- **Razonamiento**: Habilitar exposicion HTTP no vuelve publicos los endpoints. Las rutas publicas requeridas son solo salud y recoleccion Prometheus; el resto conserva el requisito de JWT de la cadena existente y el tratamiento actual de errores no autorizados.
- **Alternativas consideradas**: Permitir todos los endpoints Actuator (contradice el minimo privilegio); publicar `/actuator/metrics` (expone catalogo/detalles y contradice la especificacion).

## Validacion integral

- **Decision**: Usar MockMvc y PostgreSQL Testcontainers en una clase E2E dentro de `com.dappunq.e2e`; obtener JWT a traves del flujo de login ya existente y probar el ciclo de conteo con `POST /register`.
- **Razonamiento**: Reutiliza el estilo de las pruebas E2E actuales, verifica seguridad HTTP y lecturas reales de persistencia, y evita modificar las rutas de negocio.
- **Alternativas consideradas**: Solo pruebas unitarias con mocks (no prueban la exportacion real, seguridad ni persistencia); anadir `/auth/register` (se descarta: no existe actualmente y la especificacion excluye cambios a rutas publicas de negocio).
