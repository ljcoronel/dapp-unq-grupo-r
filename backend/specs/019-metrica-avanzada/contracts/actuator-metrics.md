# Contrato HTTP: Endpoints Actuator

Base: `/actuator`. Todos los recursos de esta funcionalidad son de solo lectura y usan `GET`.

| Ruta | Acceso | Respuesta esperada |
|---|---|---|
| `/actuator/health` | Sin JWT | `200 OK`, estado de salud Actuator. |
| `/actuator/prometheus` | Sin JWT | `200 OK`, texto compatible con Prometheus; incluye `# HELP dapp_registered_users_total`, `# TYPE dapp_registered_users_total gauge` y el valor actual. |
| `/actuator/metrics` | JWT valido | `200 OK`, catalogo de metricas. Sin JWT, `401 Unauthorized` conforme al entry point de seguridad actual. |
| `/actuator/metrics/dapp.registered.users.total` | JWT valido | `200 OK`, respuesta JSON de Micrometer con el valor actual del Gauge. Sin JWT, `401 Unauthorized`. |

El catalogo web de Actuator debe exponer unicamente `health`, `metrics` y `prometheus`. No se incorporan rutas nuevas de negocio ni se modifica el esquema OpenAPI de negocio.
