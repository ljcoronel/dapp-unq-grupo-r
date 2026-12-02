# Contract: API del ranking

## Endpoint

`GET /players/ranking`

La operación es pública: backend `SecurityConfig` permite `GET /players/**` y `docs/openapi.yaml` declara `security: []`. No se requiere JWT para consultar, aunque el cliente compartido puede adjuntar un token disponible.

## Query parameters

| Nombre | Tipo | Requerido | Regla |
|---|---|---:|---|
| `page` | integer | No | Base 1; default `1`; normalizar entradas inválidas de URL a `1` antes de llamar |
| `limit` | integer | No | Default `20`, rango API `1–100`; esta vista siempre solicita `20` |
| `league` | string | No | Omitir si vacío/nulo; longitud máxima 100 |
| `team` | string | No | Omitir si vacío/nulo; longitud máxima 100 |
| `position` | string | No | Omitir si vacío/nulo; longitud máxima 100 |

No enviar `size`: el nombre admitido por el controlador es `limit`. Los filtros se aplican en backend; sus comparaciones son insensibles a mayúsculas y buscan coincidencias parciales.

## Respuesta `200`

```json
{
  "items": [
    {
      "position": 1,
      "playerId": 123,
      "name": "Nombre del jugador",
      "team": "Equipo",
      "league": "Liga",
      "positionInField": "Delantero",
      "representativeValue": 123.45,
      "origin": "Cotizacion base"
    }
  ],
  "total": 1,
  "page": 1,
  "limit": 20
}
```

El ejemplo ilustra la forma, no datos existentes. `items` puede estar vacío; `total` no es negativo. Los campos del jugador son definidos por `RankingPlayerResponse`. `position` es el ordinal que genera el backend; la vista presenta el ordinal calculado según el contrato de pantalla en [ranking-view.md](./ranking-view.md).

## Errores

- `400`: parámetro inválido; cuerpo de error con `message` o `mensaje`.
- `500`: error de consulta del ranking; cuerpo de error con `message`.
- Falla de conectividad: no hay respuesta HTTP.

La interfaz traduce estos casos a un mensaje amigable y ofrece reintentar. No presenta el detalle técnico del servidor.

## Fuentes a mantener alineadas

- Implementación y campos: `backend/app/src/main/java/com/dappunq/controller/PlayerControllerRest.java`, `backend/app/src/main/java/com/dappunq/dto/ranking/RankingPageResponse.java` y `RankingPlayerResponse.java`.
- Contrato existente usado por el generador frontend: `docs/openapi.yaml`.
- Documento servido que debe reflejar también la operación: `backend/app/src/main/resources/static/openapi.yaml`.
- Tipos de cliente: `frontend/src/api/schema.d.ts`, regenerado con `npm run generate:api`.
