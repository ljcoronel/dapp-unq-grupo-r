# Quickstart: Validar ranking global de jugadores

## Prerrequisitos

- Node.js y dependencias del frontend instaladas desde `frontend/package-lock.json`.
- Backend disponible en `http://localhost:8080`, o configurar `VITE_API_BASE_URL` para apuntar a la instancia activa.
- Catálogo y ranking de jugadores disponibles en el backend.

## Validación estática

Desde `frontend/`:

```powershell
npm run lint
npm run typecheck
npm run build
```

La regeneración de contratos frontend se hace con `npm run generate:api` cuando cambie `docs/openapi.yaml`. No existe un script `npm test` ni runner UI configurado en el proyecto; no instalar dependencias para ejecutar esta feature.

## Escenarios de interfaz

1. **Acceso público y aviso semanal**: abrir `/ranking` en una ventana sin sesión y verificar que no redirige a `/login`; confirmar el texto exacto del aviso, incluida la referencia a Argentina, antes de desplazarse. Repetir con sesión iniciada.
2. **Datos y ordinales**: con al menos 40 registros disponibles, verificar orden descendente y todos los campos; confirmar ordinales #1–#20 en la primera página y #21–#40 en la segunda, además del estilo del podio.
3. **Filtros e historial**: combinar Liga, Equipo y Posición; comprobar que la URL refleja los criterios, la consulta vuelve a página 1 y el endpoint recibe únicamente filtros no vacíos junto con `page` y `limit=20`. Usar atrás/adelante para restaurar el estado.
4. **Limpiar filtros**: desde una URL filtrada y página posterior, usar “Limpiar filtros”; confirmar que se eliminan los filtros y vuelve a página 1.
5. **Normalización de URL**: abrir rutas con `?page=0`, una página negativa, texto no numérico o fracción; verificar que la página se reemplaza por 1 antes de consultar. Probar también una URL con `page=2` válida.
6. **Carga y evitar duplicados**: con respuesta de red demorada, comprobar el indicador/skeleton y que los controles de paginación no inicien solicitudes duplicadas.
7. **Vacíos**: con ranking vacío global, verificar el mensaje de que aún no hay jugadores y el aviso semanal; con filtros sin coincidencias, comprobar el mensaje específico y el botón para limpiarlos.
8. **Error y recuperación**: simular desconexión y una respuesta HTTP de error; comprobar mensaje amigable sin detalles técnicos y acción “Reintentar”.
9. **Responsividad**: repetir resultados, filtros, carga, vacío y error en un viewport de 320 px; confirmar lectura de los datos y uso de controles sin scroll horizontal roto.

## Resultado esperado

La compilación, lint y verificación de tipos terminan correctamente; la ruta pública, URL, interacción con API y estados cumplen los escenarios anteriores. Los escenarios visuales son manuales porque el proyecto no tiene utilidades de testing de componentes y el alcance acordado no agrega dependencias.
