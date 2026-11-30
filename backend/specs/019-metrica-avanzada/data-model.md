# Modelo de datos: Metrica de usuarios registrados

La funcionalidad no agrega entidades persistidas ni migraciones. El modelo medido se deriva del almacenamiento existente.

## Usuario persistido

- **Representacion de persistencia**: `com.dappunq.persistence.UserEntity`, tabla `usuarios`.
- **Campos relevantes**: `id` (identificador generado), `nombre` (obligatorio y unico), `passwordHash` y campos existentes de creditos y fecha de creacion.
- **Relaciones**: No se requiere relacion adicional para el conteo.
- **Regla de conteo**: Contar todas las filas persistidas de usuario. La entidad no contiene una marca de cuenta tecnica; por tanto, no se aplica filtro de exclusion.
- **Validacion / transiciones**: Las reglas de creacion y duplicidad existentes permanecen a cargo del flujo de registro. Un registro solo forma parte del conteo tras persistirse exitosamente.

## Metrica de usuarios registrados

- **Representacion**: Gauge Micrometer; no es una entidad ni se persiste.
- **Nombre Micrometer**: `dapp.registered.users.total`.
- **Nombre exportado Prometheus**: `dapp_registered_users_total`.
- **Valor**: Resultado actual del conteo de `UserRepository`; cero cuando no hay filas.
- **Relacion**: Derivado uno-a-uno del total de usuarios persistidos; no se actualiza manualmente al registrar ni se reinicia a cero al reiniciar el proceso.
- **Lectura**: `/actuator/metrics/dapp.registered.users.total` (autenticada) y `/actuator/prometheus` (publica).
