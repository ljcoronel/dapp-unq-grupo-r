# Contract: Vista pública de ranking

## Ruta y URL

- Ruta pública: `/ranking`, fuera de `ProtectedRoute`.
- Query params: `page`, `league`, `team`, `position`.
- `page` se expresa en base 1; la ausencia equivale a `1`. Página cero, negativa, fraccionaria o no numérica se normaliza a `1` antes de la consulta.
- Los filtros vacíos/nulos no se conservan como criterios activos. Los cambios de filtro reinician `page` a `1`; la navegación de página conserva los filtros.
- Atrás/adelante y enlaces compartidos restauran los criterios y página de la URL.

## Contenido

El texto **“La información del ranking se actualiza todos los martes a las 13:00 hs.”** debe estar visible desde la primera vista, con hora de Argentina, en carga, resultados, vacío y error.

Cada resultado muestra ordinal, nombre, equipo, liga, posición y cotización formateada. El ordinal mostrado se calcula así:

```text
((page - 1) * 20) + itemIndex + 1
```

Los puestos #1, #2 y #3 tienen una distinción sutil. La tabla de escritorio y tarjetas/listado adaptado en móvil deben exponer los mismos datos, sin desbordamiento horizontal que bloquee el uso desde 320 px.

## Interacción y feedback

- Mientras se carga, mostrar skeleton o indicador y deshabilitar controles que inicien solicitudes duplicadas.
- Al cambiar página, conservar filtros y mover suavemente el foco visual al inicio del listado.
- Si no hay resultados con filtros, explicar que no hay coincidencias y ofrecer “Limpiar filtros”.
- Si no hay resultados globales, indicar que aún no hay jugadores y recordar la actualización semanal.
- Si la consulta falla, mostrar un mensaje comprensible y “Reintentar”.
- La acción para limpiar filtros elimina `league`, `team` y `position` y vuelve a página 1.
