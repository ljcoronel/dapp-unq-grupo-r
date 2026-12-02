# Quickstart de validación: Auditoría REST

Esta guía valida los artefactos de diseño y, cuando se implemente la funcionalidad, sus pruebas automatizadas. Los contratos y campos están descritos en [data-model.md](./data-model.md); las decisiones técnicas y referencias están en [research.md](./research.md).

## Requisitos previos

- Java 25 disponible en `PATH`.
- Ejecutar comandos desde `backend`.
- Docker disponible para las pruebas que usen Testcontainers/PostgreSQL.
- Gradle Wrapper del proyecto (`gradlew.bat`).

## Validación automatizada

Ejecutar pruebas unitarias del aspecto y la prueba E2E de auditoría:

```powershell
.\gradlew.bat :app:test --tests com.dappunq.aspect.EndpointAuditAspectTest --tests com.dappunq.e2e.EndpointAuditE2ETest
```

Verificar las reglas de arquitectura:

```powershell
.\gradlew.bat :app:test --tests com.dappunq.architecture.ArchitectureRulesTest
```

Ejecutar la suite completa del módulo:

```powershell
.\gradlew.bat :app:test
```

## Escenarios y resultados esperados

1. **Petición pública con secreto**: enviar login con contraseña centinela. La respuesta conserva estado y payload originales; el archivo contiene `user=anonymous`, los cinco campos y `password=***`; el centinela no aparece.
2. **Petición autenticada**: llamar a un endpoint protegido con credenciales válidas. La línea identifica el principal, método HTTP, URI y método de controlador, parámetros seguros y duración no negativa.
3. **Excepción durante el método**: provocar una excepción desde la ejecución del controller o un servicio llamado por él. MockMvc recibe el estado y cuerpo de error originales y existe una entrada con duración medida.
4. **Rechazo previo al controller**: enviar una petición no autenticada a una ruta protegida. Se recibe 401/403 según la política actual y no se genera entrada del aspecto.
5. **Tolerancia del auditor**: forzar un argumento no serializable o un fallo controlado de serialización. El registro conserva un marcador seguro y la respuesta funcional no cambia.
6. **Archivo físico**: configurar `LOG_FILE` con una ruta de prueba temporal y verificar que se crean automáticamente el directorio padre y el archivo, la consola sigue recibiendo el evento y el archivo contiene el formato esperado. Confirmar configuración de rotación diaria, máximo 10 MB y retención de 14 días.
7. **Cobertura**: añadir un método de controlador REST de prueba directamente en el paquete raíz y verificar que queda interceptado; handlers/mappers en subpaquetes no generan eventos.

## Inicio manual (opcional)

En PowerShell, desde `backend`, se puede sobreescribir la ruta de archivo para una ejecución local:

```powershell
$env:LOG_FILE = 'build/audit-validation/app.log'
.\gradlew.bat :app:bootRun
```

Verificar el archivo configurado y la salida estándar; no usar credenciales reales en solicitudes de prueba. Al terminar, borrar únicamente el archivo temporal creado para esta validación.
