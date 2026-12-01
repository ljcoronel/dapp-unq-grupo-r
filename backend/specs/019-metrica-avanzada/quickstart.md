# Guia de validacion: Metrica de usuarios registrados

## Requisitos

- JDK 25.
- Docker disponible para PostgreSQL Testcontainers durante la suite E2E.
- En ejecucion local de la aplicacion, PostgreSQL conforme a `application.properties` o las propiedades datasource provistas por el entorno.

## Suite automatizada

Desde `backend/`:

```powershell
.\gradlew.bat test
```

Resultado esperado: pasan pruebas unitarias, integracion, E2E con Testcontainers y reglas ArchUnit. La prueba E2E dedicada valida:

1. `/actuator/health` y `/actuator/prometheus` responden `200` sin JWT.
2. Prometheus incluye HELP, TYPE `gauge` y el total inicial persistido.
3. `/actuator/metrics` y `/actuator/metrics/dapp.registered.users.total` exigen JWT y responden `200` con JWT obtenido mediante el login existente.
4. `POST /register` exitoso incrementa el valor en uno; intento duplicado o invalido no lo cambia.
5. El valor se deriva de persistencia y se mantiene despues de reiniciar la aplicacion.

## Verificacion manual

Con la aplicacion disponible y una base PostgreSQL preparada:

```text
GET /actuator/health
GET /actuator/prometheus
GET /actuator/metrics
GET /actuator/metrics/dapp.registered.users.total
```

Esperado: las dos primeras lecturas funcionan sin token; las dos ultimas requieren JWT valido. En el cuerpo Prometheus, buscar `dapp_registered_users_total` y comprobar que el numero coincide con el total de filas de usuarios persistidos. Para consultar JSON en `/actuator/metrics`, enviar el JWT emitido por el flujo de login existente.

## Coleccion Postman

La implementacion debe agregar una coleccion con las cuatro solicitudes anteriores, incluyendo una solicitud de login para obtener el JWT usado al consultar `/actuator/metrics`. La coleccion debe reflejar las rutas reales existentes; el alta de usuario se realiza por `POST /register`.
