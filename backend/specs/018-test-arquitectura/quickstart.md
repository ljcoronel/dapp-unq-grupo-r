# Guía de validación: suite de arquitectura

## Requisitos previos

- JDK 25 disponible.
- Usar el Gradle Wrapper del backend.
- No se necesita PostgreSQL, Docker, Testcontainers ni levantar la aplicación.

## Ejecutar las pruebas

Desde `backend/`, ejecutar primero la suite de arquitectura:

```powershell
.\gradlew.bat :app:test --tests "com.dappunq.architecture.*"
```

Resultado esperado: las reglas se ejecutan como pruebas JUnit, solo consideran clases productivas y pasan cuando el código cumple las convenciones.

Después, ejecutar la suite estándar local:

```powershell
.\gradlew.bat test
```

Resultado esperado: Gradle termina correctamente; la suite de arquitectura queda incluida en la tarea de test habitual. En Linux/macOS, usar `./gradlew` en lugar de `.\gradlew.bat`.

## Verificación negativa temporal

Durante la implementación, introducir localmente una variante infractora para una regla (por ejemplo, una dependencia prohibida desde el dominio o un sufijo incorrecto), ejecutar la prueba dirigida y confirmar que el informe señala la regla y el tipo afectado. Confirmar también que la variante conforme pasa. Retirar inmediatamente la variante temporal y verificar que no queda en el diff ni en el árbol de trabajo. No conservar clases fixture en `src/main/java` ni en `src/test/java`.

Para comprobar la exclusión de pruebas, asegurar que los tipos que solo aparecen en `src/test/java` no son importados por las reglas productivas.

## CI

El workflow existente `.github/workflows/ci-backend.yml` compila las pruebas y ejecuta `./gradlew test`. Un incumplimiento arquitectónico debe hacer fallar esa tarea y el job `build-and-test`; no se requieren pasos ni servicios adicionales.
