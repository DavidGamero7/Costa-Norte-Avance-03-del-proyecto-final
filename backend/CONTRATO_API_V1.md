# Contrato de API temporal · Costa Norte

Este contrato es la referencia para la interfaz temporal y para Angular. La interfaz usa siempre la API real de Costa Norte; no se permiten cuentas, tokens ni datos de respaldo generados en el navegador.

## Autenticación

`POST /user` o `POST /api/users/login`

```json
{ "user": "correo o nombre", "password": "contraseña" }
```

Respuesta exitosa:

```json
{ "user": "correo@dominio", "token": "Bearer <jwt>", "roles": ["ROLE_USER"] }
```

Las demás rutas reciben `Authorization: Bearer <jwt>`. El encabezado legado `X-Usuario` se ignora y no identifica al actor.

## Permisos vigentes

| Área | Acceso |
| --- | --- |
| Productos, categorías, usuarios, mozos y auditoría | `ROLE_ADMIN` |
| Caja y movimientos | `ROLE_ADMIN` o `ROLE_CAJA` |
| Pedidos, clientes y operación de mesas | `ROLE_ADMIN`, `ROLE_MOZO`, `ROLE_CAJA` o el `ROLE_USER` heredado |
| Consultas operativas | Sesión autenticada |

## Operación

- `POST /api/pedidos`: requiere tipo, mozo activo, detalles válidos y mesa libre si es de salón. Descuenta stock.
- `PATCH /api/pedidos/{id}/estado?estado=...&metodoPago=...`: solo permite las transiciones definidas. El paso a `COBRADO` requiere caja abierta y método de pago.
- `POST /api/cierre-caja/abrir`: requiere `montoInicial` no negativo.
- `POST /api/cierre-caja/{id}/cerrar`: requiere `montoFinal` no negativo.
- `GET /api/cierre-caja/{id}/arqueo`: devuelve el monto esperado, contado y diferencia.
- `POST /api/movimientos-caja`: se asigna a la caja abierta actual; no se acepta una caja cerrada.

## Errores

Los errores de validación, reglas de negocio, recursos inexistentes y conflictos devuelven un cuerpo `ApiErrorDTO` con `status`, `message` y, cuando corresponde, `fields`.

## Regla para Angular

Angular consumirá estos cuerpos y rutas. No debe crear JWT, asignar roles, usar `X-Usuario` ni mantener datos simulados como alternativa a la API.
