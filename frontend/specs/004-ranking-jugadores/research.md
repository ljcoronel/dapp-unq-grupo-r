# Research: Ranking global de jugadores

## Contrato de consulta y acceso

**Decision**: consumir `GET /players/ranking` con `page` base 1 y `limit=20`. Enviar `league`, `team` y `position` solo cuando tengan valores no vacíos; enviar los valores activos de página y límite con los nombres que acepta el controlador.

**Rationale**: `PlayerControllerRest.getRanking` declara `page` default `1`, `limit` default `20` y filtros opcionales `league`, `team` y `position`. `RankingFiltros` rechaza página menor que 1, límite fuera de 1–100 y filtros vacíos. `docs/openapi.yaml` contiene los mismos nombres y límites. No existe un parámetro `size` en el controlador.

**Alternatives considered**: enviar `size=20` no coincide con el contrato real y sería ignorado por Spring; modificar el backend para aceptar `size` ampliaría el alcance y duplicaría el concepto de `limit`.

`SecurityConfig` permite `GET /players/**`, y la operación en `docs/openapi.yaml` declara `security: []`. La vista tendrá una ruta React Router pública fuera de `ProtectedRoute`; la solicitud no depende de un token. El interceptor compartido puede adjuntar un JWT si ya existe, sin convertirlo en requisito.

## Respuesta, orden y ordinal

**Decision**: representar el ranking con la forma de respuesta existente y mostrar el ordinal de cliente `((page - 1) * 20) + itemIndex + 1`.

**Rationale**: la respuesta es `{ items, total, page, limit }`. Cada elemento expone `position`, `playerId`, `name`, `team`, `league`, `positionInField`, `representativeValue` y `origin`; `representativeValue` es numérico JSON aunque el DTO Java use `BigDecimal`. El SQL aplica filtros antes de numerar y ordena por valor descendente, luego desempates de base, tenencias, nombre e id. La numeración del backend continúa dentro del conjunto filtrado. La fórmula solicitada en cliente da la misma continuidad cuando el límite es 20 y el orden/página del servidor se conserva.

**Alternatives considered**: usar exclusivamente `position` del servidor evitaría duplicar el cálculo, pero no cumpliría el requisito explícito de calcularlo en cliente. El campo de respuesta se conserva en el modelo contractual; la presentación usa la fórmula definida por la feature.

## Opciones de filtros

**Decision**: derivar listas únicas de liga, equipo y posición a partir de `GET /players`, usando `league.nombre`, `team.name` y `position`.

**Rationale**: ese endpoint y sus tipos ya existen en el API frontend, y corresponde al catálogo que alimenta el ranking. Las opciones no deben derivarse de la página visible del ranking, que solo contiene una fracción del conjunto.

**Alternatives considered**: filtrar únicamente la página actual produciría selectores incompletos; crear un nuevo endpoint de catálogos no es necesario para esta vista.

## URL y navegación

**Decision**: React Router gestionará los query params `page`, `league`, `team` y `position`; la página del navegador se expresa en base 1, igual que el backend. Valores inválidos o no positivos se normalizan a 1 antes de pedir datos. Cambiar cualquier filtro restablece la página a 1 y cada cambio de página conserva los filtros.

**Rationale**: la aplicación ya utiliza React Router, y la URL debe permitir compartir búsquedas y restaurar el estado con atrás/adelante. Los filtros vacíos se eliminan del query string y de la petición. Al paginar, la vista desplaza el foco visual al comienzo del listado.

**Alternatives considered**: duplicar filtros/página en estado local crearía dos fuentes de verdad y complicaría la restauración del historial.

## Especificación OpenAPI y tipos

**Decision**: tomar `docs/openapi.yaml` como contrato vigente para la generación del cliente; alinear en la documentación de implementación la sección equivalente de `backend/app/src/main/resources/static/openapi.yaml` con controlador y DTO, y regenerar `frontend/src/api/schema.d.ts` mediante `npm run generate:api`.

**Rationale**: el documento `docs/openapi.yaml` ya contiene la operación pública y los esquemas, mientras que el OpenAPI servido por backend no incluye la ruta y el tipo frontend generado tampoco. La sincronización evita que documentación servida, tipos y runtime diverjan.

**Alternatives considered**: escribir tipos manualmente o ignorar el OpenAPI estático mantendría la discrepancia y eludiría el flujo de generación ya configurado.

## Errores y estados

**Decision**: gestionar errores con los helpers existentes de `src/api/client.ts`, pero presentar un mensaje fijo y comprensible para la vista de ranking y una acción “Reintentar”; no mostrar directamente mensajes técnicos de servidor. Mantener el banner semanal visible en todos los estados.

**Rationale**: el cliente compartido distingue fallas HTTP, datos nulos y error de red. El backend usa respuestas de error con `message`/`mensaje`; la interfaz no debe exponer detalles del servidor. El diseño requiere distinguir carga, error, vacío global y vacío filtrado.

**Alternatives considered**: reutilizar texto de error crudo puede revelar detalles técnicos o inconsistentes; interpretar un error como una lista vacía ocultaría fallas.

## Pruebas y herramientas disponibles

**Decision**: no incorporar dependencias de test en esta feature. Ejecutar lint, typecheck y build; validar rutas, URL, filtros, paginación, estados y acceso anónimo con los escenarios manuales de `quickstart.md`. Se puede usar `node:test` para funciones puras si su ejecución no requiere instalar o incorporar un runner.

**Rationale**: `frontend/package.json` no define script de test ni dependencias de Vitest, Jest o Testing Library; el usuario confirmó que se eviten dependencias nuevas.

**Alternatives considered**: añadir Vitest y React Testing Library permitiría automatizar estados/componentes, pero el usuario eligió mantener la feature sin nuevas dependencias. La limitación de cobertura UI queda explícita.
