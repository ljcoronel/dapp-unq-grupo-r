# Guía rápida de validación

## Requisitos

- JDK 25.
- Docker disponible para PostgreSQL/Testcontainers.
- Gradle Wrapper del backend.

## Pruebas automatizadas

Desde `backend`:

```powershell
.\gradlew.bat test --tests "com.dappunq.service.PlayerServiceImplTest"
.\gradlew.bat test --tests "com.dappunq.integration.PlayerRepositoryIntegrationTest"
.\gradlew.bat test --tests "com.dappunq.e2e.PlayerControllerE2ETest"
.\gradlew.bat test --tests "com.dappunq.architecture.ArchitectureRulesTest"
```

El nombre de la prueba de repositorio se ajustará si la implementación cubre esa consulta dentro de una suite de integración ya existente.

## Validación E2E del flujo de ingesta

La suite E2E debe usar MockMvc y PostgreSQL Testcontainers. Reemplazar `PlayerStatisticsSourceService` por una fuente determinista con fixtures; mantener reales `QuoteControllerRest`, `ScrapingServiceImpl`, el procesador y los repositorios.

1. Invocar la ruta HTTP real `POST /quotes/scrape?numberOfPlayers=N`.
2. Consultar `GET /players` y validar los registros guardados.
3. Hacer una segunda ingesta con un jugador nuevo y con cambios de equipo/posición; volver a consultar y verificar que la página refleja los datos actualizados sin duplicados.
4. Confirmar que `GET /players` nunca invoca la fuente de scraping.

No usar WhoScored ni otra fuente de red externa dentro de las pruebas.

## Consultas HTTP de referencia

Con el backend iniciado y un catálogo ya persistido:

```powershell
curl.exe -i "http://localhost:8080/players"
curl.exe -i "http://localhost:8080/players?page=2&limit=10"
curl.exe -i "http://localhost:8080/players?league=2&team=10&position=Forward"
curl.exe -i "http://localhost:8080/players?page=999&limit=20"
```

Resultados esperados:

- La primera consulta equivale a `page=1&limit=20`.
- Cada respuesta 200 usa `{ items, page, limit, totalElements, totalPages }`; cada elemento conserva los campos actuales de `PlayerResponse`.
- La combinación de filtros solo incluye jugadores que satisfacen todos los criterios. `position` se compara ignorando mayúsculas y espacios externos.
- Una página posterior a la última responde 200 con `items: []` y totales filtrados reales. Un catálogo o filtro sin coincidencias da `totalElements: 0` y `totalPages: 0`.

Validar también estos errores:

```powershell
curl.exe -i "http://localhost:8080/players?page=0"
curl.exe -i "http://localhost:8080/players?limit=101"
curl.exe -i "http://localhost:8080/players?league=no-numerico"
curl.exe -i "http://localhost:8080/players?team=0"
```

Todos deben devolver `400` con el formato común `ErrorResponse`. Si el catálogo está indisponible, debe conservarse el `503` vigente. Verificar además que `GET /players/{id}` no cambie.

## Revisión de índices

Sobre una base PostgreSQL con volumen y distribución representativos, comparar planes de consulta con y sin filtros y con filtros combinados, incluyendo el orden `name, id`. Registrar `EXPLAIN (ANALYZE, BUFFERS)` antes de añadir o modificar índices en `backend/app/src/main/resources/schema.sql`.

## Documentación de API

Comparar `contracts/players-api.yaml` con el path `/players` y los esquemas de [docs/openapi.yaml](../../../docs/openapi.yaml). Mantener también la colección Postman en `docs/postman/DappUNQ.postman_collection.json` actualizada al implementar el cambio.
