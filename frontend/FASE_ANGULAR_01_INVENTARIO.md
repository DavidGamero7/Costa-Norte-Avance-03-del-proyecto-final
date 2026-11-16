# Angular Fase 1 - Inventario y guía visual de Costa Norte

## Decisión de reconstrucción

El frontend entregado es un paquete React/Vite compilado y no contiene su código fuente. Se usa únicamente como referencia de distribución y flujos. Angular se construirá desde cero y no heredará su marca, sus cuentas rápidas, sus correos de demostración ni sus rutas alternativas con datos locales.

## Identidad visual Costa Norte

| Elemento | Decisión |
| --- | --- |
| Marca | **Costa Norte** |
| Personalidad | Restaurante contemporáneo de costa peruana: cálido, limpio, ágil y profesional. |
| Color principal | Azul profundo `#102A43` |
| Acción principal | Azul océano `#167D9A` |
| Éxito y disponibilidad | Verde menta `#2FA68A` |
| Acento gastronómico | Coral `#E76F51` |
| Fondo cálido | Arena `#F7F1E8` |
| Superficie | Blanco `#FFFFFF` |
| Texto | Grafito `#1F2937` |
| Tipografía | `Manrope` para interfaz; `Fraunces` solo para títulos de marca. |
| Iconografía | Trazos simples, 20-24 px, coherentes en toda la aplicación. |
| Espaciado | Escala de 4 px; tarjetas de 16 px de radio; sombras suaves, sin bordes pesados. |

## Login Angular nuevo

El login conservará la composición clara de dos columnas en escritorio, pero con contenido nuevo:

```text
┌─────────────────────┬──────────────────────────────────┐
│ Costa Norte         │ Bienvenido de vuelta              │
│ Imagen gastronómica │ Correo o usuario                  │
│ Mensaje breve       │ Contraseña                        │
│ Beneficios reales   │ [ Ingresar ]                      │
│                     │ Mensaje de error o carga          │
└─────────────────────┴──────────────────────────────────┘
```

- No mostrará usuarios, correos ni contraseñas de ejemplo.
- No tendrá botones para entrar como administrador.
- No ofrecerá registro público hasta que el flujo de alta de personal sea definido; los usuarios se gestionan con permisos administrativos.
- En móvil se mostrará una sola columna, conservando marca, formulario y mensajes accesibles.
- Los mensajes serán concretos: credenciales inválidas, sesión vencida, sin conexión y acceso restringido.

## Pantallas, rutas y permisos

| Ruta Angular propuesta | Pantalla | Rol visible | Estado vacío principal |
| --- | --- | --- | --- |
| `/login` | Acceso Costa Norte | Público | Mensaje de credenciales inválidas o sin conexión |
| `/inicio` | Resumen operativo | Sesión | Sin actividad del turno |
| `/operacion/carta-pedido` | Carta y nueva comanda | Operativo | Carta sin productos disponibles / comanda vacía |
| `/operacion/mesas` | Salón y mesas | Operativo | No hay mesas configuradas |
| `/operacion/pedidos` | Pedidos y cocina | Operativo | No hay pedidos en el estado seleccionado |
| `/operacion/clientes` | Clientes | Operativo | Aún no hay clientes registrados |
| `/administracion/personal` | Mozos y personal | Administrador | No hay personal registrado |
| `/administracion/productos` | Productos y categorías | Administrador | No hay productos o categorías |
| `/administracion/caja` | Caja, movimientos y arqueo | Administrador / Caja | No hay caja abierta |
| `/administracion/usuarios` | Usuarios y actividad | Administrador | No hay registros de actividad |

`Operativo` corresponde a los permisos que actualmente permite la API: administrador, mozo, caja o el `ROLE_USER` heredado. La API sigue siendo la autoridad final.

## Matriz pantalla - API

| Área | Lectura | Acción | Regla de interfaz |
| --- | --- | --- | --- |
| Sesión | `POST /api/users/login` | Cerrar sesión local | Guardar únicamente JWT real y perfil devuelto. |
| Productos | `GET /api/productos`, `GET /api/categorias` | `POST/PUT/DELETE /api/productos` | Administración solo para administrador. |
| Pedidos | `GET /api/pedidos` | `POST /api/pedidos`, `PATCH /api/pedidos/{id}/estado` | Mostrar stock, mesa, mozo, total y transiciones permitidas. |
| Mesas | `GET /api/mesas` | `PATCH /api/mesas/{id}/estado` | No habilitar liberar una mesa con pedido activo. |
| Clientes | `GET /api/clientes` | `POST/PUT /api/clientes` | Búsqueda, formulario y mensajes de validación. |
| Personal | `GET /api/mozos?todos=true` | `POST/PUT/DELETE /api/mozos` | Solo administración. |
| Caja | `GET /api/cierre-caja`, `GET /api/movimientos-caja` | Abrir/cerrar caja, crear movimiento, consultar `/api/cierre-caja/{id}/arqueo` | Mostrar esperado, contado y diferencia. |
| Usuarios | `GET /api/users`, `GET /api/auditoria` | Administración autorizada | Nunca mostrar hash ni permitir elevar rol desde el cliente. |

## Componentes reutilizables para la siguiente fase

- `AppShellComponent`: sidebar, cabecera y perfil.
- `StatusBadgeComponent`: estados de pedido, mesa, caja y stock.
- `EmptyStateComponent`, `LoadingStateComponent` y `ApiErrorComponent`.
- `DataTableComponent`, `SearchFieldComponent`, `ConfirmDialogComponent` y `ToastComponent`.
- `FormFieldComponent`, `PrimaryButtonComponent` y `PageHeaderComponent`.

## Recursos visuales

Se podrán reutilizar las imágenes de platos incluidas en la entrega como referencia temporal. La nueva marca, logo, textos, iconos y fondos se crearán dentro del proyecto Angular; no se conservará ningún texto RestoFlow POS.

## Criterio de salida de Fase 1

La próxima fase puede crear Angular porque ya tiene rutas, módulos, permisos, estados vacíos, guía visual y contrato de consumo definidos. No se inicia código Angular en esta fase.
