# Data Model: Programa de invitacion con descuento

## Entidades

### Invitacion

Representa el unico intento de invitacion asociado a un correo normalizado.

| Campo | Tipo conceptual | Reglas |
|---|---|---|
| `id` | Identificador | Generado por persistencia. |
| `invitadorId` | Referencia a `User` | Obligatorio; el usuario debe existir y haber ejecutado al menos una compra antes de invitar. |
| `emailOriginal` | Texto | Correo validado; se conserva solo si hace falta presentar el destino original. |
| `emailNormalizado` | Texto | `trim` y minusculas con `Locale.ROOT`; obligatorio y unico globalmente. |
| `estado` | Enumeracion | `PENDIENTE_ENVIO`, `ENVIADA`, `FALLIDA` o `ACEPTADA`. Solo `ENVIADA` puede atribuir un registro. |
| `fechaCreacion` | Fecha/hora | Obligatoria. |
| `fechaEnvio` | Fecha/hora nullable | Se establece al confirmar el envio. |
| `invitadoId` | Referencia a `User`, nullable | Se establece una sola vez cuando se registra el correo invitado. |

**Transiciones**: `PENDIENTE_ENVIO -> ENVIADA` si el sender acepta el envio; `PENDIENTE_ENVIO -> FALLIDA` si falla; `ENVIADA -> ACEPTADA` al vincular la cuenta. Ningun otro estado habilita el registro de beneficios. Un email en estado fallido no se puede canjear; un reintento operativo debe reutilizar esta invitacion sin cambiar el invitador.

### Vinculo de invitacion

Relacion logica uno-a-uno entre una invitacion enviada y la cuenta creada con su correo.

- Un usuario invitado se vincula como maximo a una invitacion.
- Una invitacion se atribuye como maximo a una cuenta.
- La comparacion del email de registro usa la misma normalizacion que la invitacion.
- Un registro sin coincidencia conserva el flujo existente y no genera beneficios.

### Beneficio de compra

Representa un descuento del programa asignado a un usuario.

| Campo | Tipo conceptual | Reglas |
|---|---|---|
| `id` | Identificador | Generado por persistencia. |
| `invitacionId` | Referencia a `Invitacion` | Obligatoria; permite rastrear el origen. |
| `usuarioId` | Referencia a `User` | Titular del beneficio. |
| `tipo` | Enumeracion | `INVITADO` o `INVITADOR`. |
| `porcentaje` | Decimal | 5%; no se configura por solicitud. |
| `estado` | Enumeracion | Disponible o consumido. |
| `fechaDisponible` | Fecha/hora | Inmediata tras aceptar el registro para el invitado; posterior a la primera compra ejecutada para el invitador. |
| `ordenConsumoId` | Referencia a `Orden`, nullable | Se asigna una sola vez al liquidar la compra que consume el beneficio. |

Una compra puede consumir como maximo un beneficio. Si hay varios disponibles, se consume el mas antiguo; los restantes permanecen disponibles.

### Compra ejecutada

Se reutiliza `Orden` con `tipoOperacion=COMPRA` y `estado=EJECUTADA`.

- La elegibilidad se determina al liquidar, no al crear la orden.
- La venta de contraparte no consume beneficios.
- El comprador paga el total reducido un 5%; el vendedor recibe el total previo al descuento.
- La plataforma cubre la diferencia.
- La primera compra ejecutada del invitado habilita el beneficio del invitador despues de liquidar esa compra.

## Relaciones

```text
User (invitador) 1 ── N Invitacion (emailNormalizado unico global)
Invitacion 1 ── 0..1 User (invitado)
Invitacion 1 ── N BeneficioCompra
User 1 ── N BeneficioCompra
BeneficioCompra 0..1 ── 1 Orden (compra ejecutada consumidora)
```

## Invariantes y validaciones

- La unicidad del correo normalizado se refuerza en PostgreSQL, ademas de la validacion de servicio.
- La invitacion debe pertenecer al usuario autenticado indicado en la ruta y el invitador debe tener una compra ejecutada previa.
- El email debe cumplir el formato validado por el DTO y se normaliza de forma consistente en envio y registro.
- Un beneficio solo se consume dentro de una liquidacion de compra exitosa; toda operacion fallida conserva su disponibilidad.
- La lectura/consumo concurrente de beneficios requiere bloqueo o actualizacion condicional atomica.
- Los objetos de dominio no incluyen anotaciones JPA ni dependencias Spring; las entidades de persistencia y sus mappers quedan en `com.dappunq.persistence`.
