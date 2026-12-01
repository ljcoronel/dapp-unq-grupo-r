# Implementation Plan: Ranking global de jugadores

**Branch**: `feature/frontend-ranking` | **Date**: 2026-12-01 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `frontend/specs/004-ranking-jugadores/spec.md`

## Summary

Crear una vista pública y responsiva del ranking global de jugadores, con filtros combinables, navegación paginada y estado compartible en la URL. La solución reutiliza React, TypeScript, React Router, `openapi-fetch` y TailwindCSS. Consume `GET /players/ranking` mediante un módulo API, solicita páginas de 20 usando el contrato real `page` (base 1) y `limit`, y obtiene las opciones de Liga, Equipo y Posición del catálogo público `GET /players`. El ordinal visible se calcula con `((page - 1) * 20) + itemIndex + 1`.

El endpoint ya es público en el backend. Se alineará su contrato OpenAPI estático con el controlador y el contrato de `docs/openapi.yaml`, y se regenerarán los tipos API frontend desde el documento que ya incluye la operación.

## Technical Context

**Language/Version**: TypeScript 5.9.3

**Primary Dependencies**: React 19.2, React Router 8.4, `openapi-fetch` 0.17, TailwindCSS 3.4, Vite 8.3

**Storage**: N/A; el estado de navegación se conserva en query params.

**Testing**: Scripts existentes `npm run lint`, `npm run typecheck` y `npm run build`. No hay runner de tests frontend; por decisión del usuario no se añadirán dependencias. Se automatizará lógica pura con herramientas nativas cuando sea viable y los flujos de UI se documentan como validación manual.

**Target Platform**: Navegadores web; layout utilizable desde 320 px.

**Project Type**: Aplicación frontend web React + Vite.

**Performance Goals**: Evitar solicitudes duplicadas iniciadas desde controles y limitar cada respuesta de ranking a 20 elementos por defecto.

**Constraints**: Endpoint público sin JWT obligatorio; `page` del backend es base 1; `limit` admite de 1 a 100 y su default es 20; filtros vacíos deben omitirse; URL como fuente de verdad; sin nuevas dependencias de testing.

**Scale/Scope**: Una vista pública, sus módulos API/servicio y componentes, el contrato de la operación y la regeneración de los tipos frontend. No se modifican la consulta SQL, la lógica de negocio del ranking ni su caché semanal.

## Constitution Check

**Pre-research gate: PASS**

- **Stack y lenguaje**: se mantienen React + Vite y TypeScript.
- **Rutas**: React Router; la ruta pública se ubicará fuera del árbol protegido existente.
- **API**: las solicitudes se encapsulan en módulos API/servicio y usan `openapi-fetch`; se manejan respuesta fallida, error de red y datos nulos.
- **Componentes**: separar consulta/estado de presentación y controles.
- **Responsive y estilos**: TailwindCSS, con tabla de escritorio y presentación móvil utilizable a 320 px.
- **Feedback**: carga, error, vacíos con y sin filtros tendrán mensajes y acciones acordes.
- **Testing**: no hay herramienta configurada; mantener el alcance sin nuevas dependencias fue confirmado por el usuario. Se documenta la limitación de automatización UI.

**Post-design gate: PASS**. El diseño mantiene las mismas decisiones de stack y estructura; no añade librerías ni persistencia. No quedan aclaraciones abiertas.

## Project Structure

### Documentation (this feature)

```text
frontend/specs/004-ranking-jugadores/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
└── contracts/
    ├── ranking-api.md
    └── ranking-view.md
```

### Source Code (repository root)

```text
frontend/
├── src/
│   ├── api/
│   │   ├── ranking.ts                 # Operación tipada openapi-fetch
│   │   └── schema.d.ts                # Regenerado desde docs/openapi.yaml
│   ├── components/
│   │   └── Ranking*.tsx               # Filtros, resultados y paginación
│   ├── pages/
│   │   └── RankingPage.tsx            # URL, carga y estados de la vista
│   ├── services/
│   │   └── rankingService.ts          # Acceso a ranking y catálogo de filtros
│   └── App.tsx                        # Ruta pública /ranking
└── package.json

docs/openapi.yaml
backend/app/src/main/resources/static/openapi.yaml
```

**Structure Decision**: extender la estructura frontend existente (`api`, `services`, `components`, `pages`) y agregar `/ranking` como ruta pública, sin crear una arquitectura paralela por feature. `docs/openapi.yaml` es la fuente usada por `npm run generate:api`; su endpoint existe, pero el OpenAPI servido por backend y el esquema frontend generado están desactualizados.

## Design and Validation Sequence

1. Alinear documentación del contrato del endpoint y regenerar tipos API.
2. Definir tipos/modelos de ranking y opciones de filtros derivadas de `/players`.
3. Implementar una consulta dedicada, y una vista pública que sincronice página/filtros con la URL.
4. Presentar feedback persistente y diseño adaptable; validar los escenarios manuales de [quickstart.md](./quickstart.md).
5. Ejecutar lint, typecheck y build; no se presupone que exista `npm test`.

## Complexity Tracking

No hay violaciones de la constitución ni dependencias/abstracciones adicionales que justificar.
