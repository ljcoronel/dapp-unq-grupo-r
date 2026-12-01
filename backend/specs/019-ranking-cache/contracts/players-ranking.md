# Contrato existente: `GET /players/ranking`

La caché no modifica este contrato ni introduce rutas nuevas.

## Solicitud

`GET /players/ranking`

| Parámetro | Ubicación | Requerido | Default | Validación |
|---|---|---:|---|---|
| `page` | query | No | `1` | Entero mayor o igual a 1. |
| `limit` | query | No | `20` | Entero entre 1 y 100. |
| `league` | query | No | — | Filtro opcional; trim, no vacío, máximo 100 caracteres y sin caracteres de control. |
| `team` | query | No | — | Filtro opcional; trim, no vacío, máximo 100 caracteres y sin caracteres de control. |
| `position` | query | No | — | Filtro opcional; trim, no vacío, máximo 100 caracteres y sin caracteres de control. |

Los criterios de orden, desempate, cálculo y combinación de filtros son los vigentes del ranking.

## Respuestas

### `200 OK`

```json
{
  "items": [
    {
      "position": 1,
      "playerId": 123,
      "name": "Jugador",
      "team": "Equipo",
      "league": "Liga",
      "positionInField": "Forward",
      "representativeValue": 12.5,
      "origin": "ESTRATEGIA_A"
    }
  ],
  "total": 1,
  "page": 1,
  "limit": 20
}
```

`items` puede ser una lista vacía para una consulta válida sin coincidencias. Una respuesta exitosa vacía es cacheable como cualquier otra página no nula.

### `400 Bad Request`

Se devuelve cuando los parámetros no se pueden convertir o no cumplen las validaciones del ranking. La validación ocurre antes de la invocación del servicio cacheado; la respuesta no se almacena.

### `5xx`

Los fallos del repositorio conservan el comportamiento actual del controlador/handler de excepciones y no se almacenan. Los fallos de la caché no deben cambiar el estado HTTP de una consulta que el repositorio resuelva correctamente.

## Semántica de caché observable

- Consultas con idénticos parámetros efectivos pueden responder desde memoria.
- Un cambio en página, tamaño o cualquier filtro constituye una clave independiente.
- Una purga semanal o vencimiento produce reconstrucción desde persistencia en la próxima solicitud.
- La incorporación de datos continúa ocurriendo por el endpoint existente `POST /quotes/scrape`; la caché no muta jugadores.
