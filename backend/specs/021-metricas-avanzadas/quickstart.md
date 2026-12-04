# Validación rápida: métricas avanzadas

## Requisitos

- JDK 25 y Docker disponibles para los tests con Testcontainers.
- Ejecutar comandos desde `backend/`.

## Suite automatizada

1. Pruebas unitarias de métricas/aspecto: Counter inicial en cero, incremento único en scraping exitoso y fallido después del inicio, y ausencia de duplicados en agregados.
2. Pruebas de integración PostgreSQL/Testcontainers:
   - una operación con cantidades coincidentes se liquida completamente y crea un registro de ejecución;
   - si la liquidez no cubre toda la cantidad de la orden, esta permanece pendiente sin transferencia ni cambio en las métricas;
   - órdenes pendientes, canceladas o rechazadas quedan excluidas;
   - una contraparte superusuario se incluye;
   - conteo, tokens y volumen coinciden con la agregación decimal;
   - el reinicio del contexto restaura los tres acumulados y reinicia el Counter.
3. Pruebas E2E MockMvc: obtener jugadores mediante `POST /quotes/scrape` simulado, ejecutar órdenes, consultar Prometheus sin JWT y consultar métricas Actuator con JWT. Confirmar que seguridad no cambia.
4. Verificar los contratos OpenAPI y Postman.
5. Ejecutar toda la suite, incluyendo `ArchitectureRulesTest`:

```powershell
.\gradlew test
```

## Inspección manual opcional

Con el backend y PostgreSQL activos:

- Consultar `/actuator/prometheus` sin JWT y confirmar los cuatro nombres, HELP/TYPE y valores.
- Consultar cada `/actuator/metrics/{nombre}` con JWT y confirmar nombre, descripción, unidad y valor.
- Comprobar `401` para detalles sin JWT; confirmar acceso público a `/actuator/health` y `POST /quotes/scrape` sin credenciales.
- Reiniciar la aplicación: los tres gauges conservan el acumulado y el Counter vuelve a cero.

No utilizar WhoScored en vivo durante las pruebas automatizadas.
