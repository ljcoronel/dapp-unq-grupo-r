# Modelo de datos: Auditoría de invocaciones REST

## Alcance de almacenamiento

El modelo es una representación lógica transitoria de una ejecución; no es una entidad JPA ni agrega tablas a PostgreSQL. Al terminar el advice se representa como una sola línea en el archivo de log físico. Una invocación produce una entrada tanto en éxito como en excepción, salvo que falle el appender de archivo.

## Entidades

### Invocación de endpoint

Representa la ejecución de un método público de un controlador REST en `com.dappunq.controller`.

| Campo | Tipo lógico | Regla |
|---|---|---|
| `inicio` | `OffsetDateTime` | Capturado antes de `proceed()`; se representa como ISO-8601 con offset/zona. |
| `usuario` | Texto | Nombre/identificador del principal autenticado; `anonymous` si no existe o es anónimo. No almacenar credenciales de autenticación. |
| `operacion` | Texto | Método HTTP + URI cuando hay petición, complementado con clase y método del controlador. Sin request disponible, firma del método. |
| `parametros` | JSON seguro | Representa argumentos del método y parámetros de consulta, excluyendo objetos de infraestructura y valores sensibles. |
| `duracionMs` | Entero no negativo | Tiempo desde inicio hasta salida del método, calculado con reloj monotónico y expresado en milisegundos. |

### Entrada de auditoría

Representación serializada de la invocación. Debe contener exactamente los cinco campos lógicos, en este orden:

`<timestamp, user, operación/metodo, parámetros, tiempoDeEjecucion>`

No incorpora cuerpo de respuesta, código HTTP ni una categoría de resultado adicional, para respetar el formato de cinco campos y evitar cambios en la semántica funcional. La excepción original sigue su flujo normal de manejo HTTP.

## Validación y redacción

- Normalizar nombres de claves (sin distinguir mayúsculas/minúsculas ni separadores) para reconocer claves sensibles: `password`, `contrasena`, `token`, `jwt`, `apiKey`, `secret` y `authorization`.
- Aplicar la redacción en todos los niveles de objetos, listas y mapas antes de escribir; cada valor sensible se sustituye por `***`.
- Excluir argumentos de infraestructura como `HttpServletRequest`, `HttpServletResponse`, `BindingResult`, `Authentication` y `Principal`.
- No incluir valores de headers de autorización, ni re-leer el stream del body de la petición, ni invocar `toString()` arbitrario si falla el mapper.
- Ante fallo de serialización, emitir un marcador fijo como valor de `parametros` y no incluir el objeto original.
- Un fallo de serialización/escritura no debe modificar respuesta, estado HTTP ni excepción original.

## Relaciones y ciclo de vida

- Una invocación del aspecto produce como máximo una entrada de auditoría.
- Una invocación puede tener cero o una identidad autenticada; sin identidad válida, el valor de usuario es `anonymous`.
- El aspecto registra en `finally`, por lo que la captura temporal se completa tanto en éxito como en excepción.
- El rechazo de seguridad anterior a la llamada del método del controlador no genera invocación ni entrada.
