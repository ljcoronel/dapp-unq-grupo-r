# Validación rápida: caché semanal del ranking

## Requisitos

- JDK 25 disponible para el toolchain de Gradle.
- Docker disponible y activo para las pruebas que usan Testcontainers/PostgreSQL.
- El wrapper de Gradle del backend; la resolución de dependencias requiere acceso al repositorio configurado.

## Pruebas de servicio y caché

Desde `backend`:

```powershell
.\gradlew.bat :app:test --tests "com.dappunq.service.RankingServiceImplTest"
```

Resultado esperado:

- Primera consulta: una invocación al repositorio.
- Repetición con iguales filtros/paginación: hit, sin invocación adicional.
- Cambiar `page`, `limit`, `league`, `team` o `position`: miss independiente.
- Resultado vacío válido: conserva y devuelve la página vacía.
- Fallo del proveedor: se registra y se consulta el repositorio sin propagar el error de caché.

## Pruebas del scheduler

```powershell
.\gradlew.bat :app:test --tests "com.dappunq.integration.RankingCacheSchedulerTest"
```

Resultado esperado: el cron se interpreta como martes a las 13:00 en `app.scheduling.zone`; la invocación del bean Spring elimina toda entrada de `playersRankingCache`.

## Escenario E2E

```powershell
.\gradlew.bat :app:test --tests "com.dappunq.e2e.RankingControllerE2ETest"
```

Con PostgreSQL Testcontainers y fixtures en la frontera externa del scraper, verificar:

1. `GET /players/ranking` consulta PostgreSQL y popula la caché.
2. `POST /quotes/scrape` ejecuta el flujo de ingreso existente y deja datos nuevos persistidos.
3. Antes de la purga, la consulta repetida conserva el payload cacheado.
4. Invocar la purga programada y consultar de nuevo refleja los datos actuales de PostgreSQL.

El test limpia la caché antes/después de cada caso para aislar estado.

## Suite y reglas de arquitectura

```powershell
.\gradlew.bat test
```

Resultado esperado: todas las pruebas existentes pasan, incluido `ArchitectureRulesTest`; los modelos `com.dappunq.model.ranking.*` no dependen de Spring Cache, JCache ni Ehcache. No se requieren cambios al esquema o al contrato del scraping.
