# Quickstart: Validar el programa de invitacion

## Requisitos

- Java 25 y Docker disponibles.
- PostgreSQL de pruebas iniciado por Testcontainers.
- Para ejecucion manual: propiedades SMTP externas configuradas para `spring-boot-starter-mail` (`spring.mail.*`). No guardar credenciales en el repositorio.
- Un usuario autenticado que tenga al menos una compra ejecutada para probar el envio.

## Pruebas automatizadas

Desde `backend`:

```powershell
.\gradlew.bat :app:test --tests "com.dappunq.e2e.InvitationControllerE2ETest"
.\gradlew.bat :app:test --tests "com.dappunq.integration.InvitationRepositoryIntegrationTest"
```

Los nombres anteriores son los casos previstos para implementar. Las pruebas deben usar MockMvc para HTTP, PostgreSQL real via Testcontainers para restricciones y persistencia, y un sender falso/inyectable para evitar depender de SMTP en CI. Verificar que el mensaje capturado sea texto plano, no incluya contenido HTML y contenga el enlace `http://localhost:5173/`.

## Escenarios de aceptacion

1. Registrar un usuario invitador y ejecutar una compra; enviar `POST /users/{invitadorId}/invite` con un email valido y token JWT. Esperado: `201`, invitacion `ENVIADA` y correo de texto plano capturado por el sender que contiene exactamente `http://localhost:5173/`.
2. Repetir la invitacion con el mismo correo en distintas mayusculas o espacios externos, desde cualquier invitador. Esperado: `409`; existe una sola invitacion y su atribucion no cambia.
3. Intentar invitar sin compra ejecutada previa o con otro `invitadorId` que el del token. Esperado: `403`; no se envia ni se activa una invitacion.
4. Enviar un email invalido. Esperado: `400`; no se envia correo.
5. Simular error del sender. Esperado: error `502` y la invitacion permanece no canjeable. Una posterior llamada de registro no debe vincularse con ella.
6. Registrar con el mismo correo de una invitacion enviada, cambiando mayusculas y agregando espacios externos. Esperado: registro exitoso y vinculo al invitador original.
7. Crear, cancelar o vender antes de una compra ejecutada del invitado. Esperado: el beneficio de invitado permanece disponible. En su primera compra ejecutada, el comprador paga 95% y el vendedor recibe 100%.
8. Tras esa primera compra, ejecutar la proxima compra del invitador. Esperado: descuento del 5% solo en esa compra. Si concurren varios beneficios, consumir uno y conservar los otros.
9. Ejecutar dos compras concurrentes con un solo beneficio disponible. Esperado: solo una liquidacion consume el beneficio y aplica el descuento.

## Verificacion manual de API

```http
POST {{baseUrl}}/users/{{userId}}/invite
Authorization: Bearer {{token}}
Content-Type: application/json

{
  "email": "invitado@ejemplo.com"
}
```

El registro conserva su request existente e incluye `email` como campo requerido:

```http
POST {{baseUrl}}/register
Content-Type: application/json

{
  "nombre": "invitado",
  "email": "invitado@ejemplo.com",
  "password": "secreto123"
}
```

Confirmar que las rutas y estados documentados coinciden en `docs/openapi.yaml`, `backend/app/src/main/resources/static/openapi.yaml` y `docs/postman/DappUNQ.postman_collection.json`.
