# Estado de ejecución Costa Norte

## Fase activa

**Migración Angular - Fase 9: entrega integrada completada.**

## Completado

- Se creó el espacio de trabajo `New Rest`, la rama `codex/fase-01-configuracion-segura` y el primer commit de línea base.
- Se trasladaron el plan maestro y su PDF al espacio de trabajo.
- Se generó el respaldo inicial verificable de MySQL `ejemplo` en `database/snapshots/ejemplo_fase1_inicial_20261116.sql`.
- Se creó una copia de trabajo del backend, sin alterar el Avance 03 original.
- Se reemplazaron credenciales y clave JWT escritas en el archivo de configuración por variables de entorno.
- Se dejó Hibernate en modo `validate` para evitar modificaciones automáticas del esquema existente.
- La copia de trabajo compiló y validó conexión con la base `ejemplo` en una única ejecución de verificación.
- La revisión de configuración no encontró secretos conocidos en archivos versionables.
- Se documentaron las reglas de respaldo, migraciones y configuración local en los README del espacio de trabajo.

## Próxima fase

Las ocho fases de corrección de backend y las nueve fases de migración Angular están completadas.

## Fase 2 completada

- Se crearon contratos tipados para login, creación y actualización de usuarios.
- Las respuestas de usuarios ahora usan un DTO público y no exponen contraseñas ni hashes.
- La respuesta de login ya no contiene el campo `pwd`.
- El login mantiene compatibilidad con el cuerpo actual `{ "user", "password" }`.
- Se añadió manejo uniforme para datos inválidos, recursos no encontrados, cuerpos JSON inválidos y conflictos de datos.
- Se corrigió y ejecutó la prueba afectada de usuarios: 3 pruebas aprobadas.

## Fase 3 completada

- Se confirmó que el esquema existente ya cuenta con los roles persistidos en `user_roles`; no fue necesaria una migración ni una modificación de datos.
- El login dejó de asignar roles según el nombre escrito por la persona.
- El JWT ahora se genera con el correo del usuario autenticado y con los roles reales recuperados de la base de datos.
- Se bloquea el acceso si el usuario no posee un rol asignado.
- Los tokens inválidos o vencidos se responden como no autorizados, sin revelar detalles internos.
- Se ejecutó una única prueba focalizada de usuarios: 3 pruebas aprobadas.

## Fase 4 completada

- Se restringieron administración, usuarios, mozos y auditoría a `ROLE_ADMIN`.
- Se protegieron caja y movimientos para `ROLE_ADMIN` o el futuro rol explícito `ROLE_CAJA`.
- Se limitó la operación de pedidos, clientes y mesas a roles operativos; `ROLE_USER` se conserva como compatibilidad temporal con las cuentas V3 existentes.
- Se eliminó `X-Usuario` y el campo de usuario enviado en solicitudes de caja.
- La auditoría obtiene el actor desde el JWT validado por Spring Security, por lo que ya no acepta una identidad falsificada desde el navegador.
- Se confirmó la compilación del backend sin ejecutar pruebas extensas ni modificar datos.

## Fase 5 completada

- La creación de pedidos valida tipo, mozo activo, mesa de salón, detalles, productos, disponibilidad y stock.
- El stock se descuenta dentro de la misma transacción que registra el pedido, con bloqueo de producto para evitar sobreventa concurrente básica.
- La cancelación y la eliminación permitida restituyen el stock; las mesas de salón se liberan al cancelar, cobrar o eliminar un pedido pendiente.
- Se definieron transiciones válidas: pendiente → preparación/cancelado, preparación → servido/cancelado y servido → cobrado.
- No se puede liberar manualmente una mesa mientras tenga pedidos activos.
- Se validaron los flujos críticos de creación y cancelación: 2 pruebas aprobadas.

## Fase 6 completada

- Se aplicó la migración incremental `V006__asociar_pedidos_a_caja.sql`: los pedidos nuevos cobrados se vinculan con su caja, sin modificar pedidos históricos.
- Un cobro requiere caja abierta, método de pago válido y actualiza ventas totales por efectivo, tarjeta u otros medios.
- Los movimientos requieren la caja abierta actual; no pueden enviarse a una caja cerrada ni a otro turno.
- Se añadió el arqueo consultable con monto esperado, contado y diferencia; considera efectivo inicial, ventas en efectivo e ingresos/egresos en efectivo.
- La apertura y el cierre validan montos, impiden duplicar una caja abierta y registran la diferencia en auditoría.
- Se validaron asociación de cobro y cálculo de arqueo: 2 pruebas aprobadas.

## Fase 7 completada

- La interfaz temporal queda forzada a usar la API real en lugar de datos y tokens simulados cuando se ejecute fuera de `localhost`.
- Se eliminó el envío del encabezado legado `X-Usuario`; la identidad continúa proviniendo exclusivamente del JWT.
- El login ahora devuelve los roles reales junto al token, preservando el acceso administrador de la interfaz.
- Se actualizó el título HTML a Costa Norte y se documentó el contrato estable en `backend/CONTRATO_API_V1.md`.
- Se validó el contrato de login y roles: 3 pruebas aprobadas.

## Fase 8 completada

- Se ejecutó la suite existente completa: 9 pruebas aprobadas, sin errores ni omisiones.
- Se confirmó Swagger operativo en `http://localhost:8081/v3/api-docs`.
- Se creó `GUIA_ENTREGA_BACKEND.md` con arranque seguro, base de datos, migración y validación esencial.
- El contrato de API, las migraciones y la guía de inicio quedan preparados para el nuevo frontend Angular.
- No se realizaron más cambios de diseño sobre el paquete React/Vite heredado: será reemplazado durante las nueve fases de Angular.

## Migración Angular - Fase 1 completada

- Se inventariaron rutas, módulos, permisos, estados vacíos y acciones del POS de referencia.
- Se definió la identidad Costa Norte: azul profundo, océano, menta, coral y arena; tipografía, espaciado e iconografía consistentes.
- Se aprobó un login Angular nuevo sin cuentas rápidas, correos demo, tokens falsos ni marca RestoFlow POS.
- Se documentó la matriz pantalla-API y los componentes reutilizables que se construirán a partir de la Fase 2.

## Migración Angular - Fase 2 completada

- Se creó `frontend/costa-norte-web` con Angular 22, SCSS, rutas standalone y dependencias locales.
- Se configuraron rutas por dominio: autenticación, operación y administración.
- Se añadieron `core`, `shared`, `features` y entornos para centralizar la URL del backend (`http://localhost:8081` en desarrollo).
- Se dejó `HttpClient`, control de formato con Prettier y scripts de inicio, build, test y lint.
- El build de producción finalizó correctamente; todavía no hay layout final ni conexión funcional de login, conforme al orden de las fases.

## Migración Angular - Fase 3 completada

- Se creó el sistema visual Costa Norte: azul profundo, océano, menta, coral, arena y tipografía editorial para marca.
- Se implementaron botones, etiquetas de estado y encabezados de página reutilizables.
- Se construyeron sidebar, cabecera y contenedor principal responsivos para operación y administración.
- Se reemplazó el placeholder de Angular por un nuevo login visual Costa Norte sin RestoFlow POS, cuentas rápidas ni correos demo.
- El login es intencionalmente visual en esta fase; su formulario, JWT, guards e interceptor se activarán en la Fase 4.
- El build de producción de Angular finalizó correctamente.

## Migración Angular - Fase 5 completada

- Carta y nueva comanda consumen productos, mesas, mozos y clientes reales de la API.
- La comanda permite agregar productos, ajustar cantidades, calcular total y enviarla a cocina.
- Salón y mesas muestra disponibilidad y solicita los cambios de estado al backend.
- Pedidos y cocina muestra comandas reales y permite avanzar solo por las transiciones controladas del servidor.
- Clientes permite listar y registrar desde la interfaz con el usuario autenticado.
- Se añadieron tipos y un servicio operativo único para centralizar las llamadas HTTP.
- El build de producción de Angular finalizó correctamente.

## Migración Angular - Fase 4 completada

- El login Costa Norte consume `POST /api/users/login` y ya no utiliza cuentas, tokens ni datos locales simulados.
- La sesión se mantiene en `sessionStorage` durante la ventana activa; cerrar sesión la elimina.
- Se añadió interceptor para enviar el JWT real en todas las solicitudes protegidas.
- Se crearon guards de autenticación, perfil operativo, administrador, visitante y una pantalla de acceso restringido.
- Sidebar y cabecera muestran la identidad de la sesión y ocultan administración para roles no administradores.
- El formulario muestra validaciones, credenciales inválidas, falta de conexión y redirección segura tras login.
- El build de producción de Angular finalizó correctamente.

## Migración Angular - Fase 6 completada

- Se conectaron las vistas administrativas de Angular con las rutas reales de mozos, productos, categorías, caja, movimientos, usuarios y auditoría.
- Personal permite registrar integrantes y consultar su disponibilidad; Carta permite crear productos usando categorías existentes.
- Caja permite abrir turno, registrar ingresos o egresos, consultar el arqueo y cerrar turno sin enviar una identidad desde el navegador.
- Usuarios y actividad expone únicamente consulta de perfiles y auditoría; los permisos sensibles continúan siendo responsabilidad del backend.
- Se extendió el botón reutilizable para mostrar correctamente operaciones en proceso.
- El build de producción de Angular finalizó correctamente.

## Migración Angular - Fase 7 completada

- Se revisaron las rutas consumidas y se confirmó que Angular no utiliza cuentas demo, datos de respaldo ni tokens generados localmente.
- Los cuerpos de creación de personal, productos, apertura/cierre y movimientos de caja ahora están definidos mediante contratos TypeScript explícitos.
- Se centralizó la lectura de errores de API para los flujos de operación y administración.
- Una respuesta no autorizada fuera del login elimina la sesión y dirige de forma segura al acceso de Costa Norte.
- La URL del backend continúa definida por ambiente, sin rutas dispersas en las pantallas.
- El build de producción de Angular finalizó correctamente.

## Migración Angular - Fase 8 completada

- Se ejecutaron las pruebas unitarias de Angular sin modo de observación: 3 archivos y 5 pruebas aprobadas.
- Se validaron los permisos declarados para operación y administración, además del manejo controlado de mensajes de error de la API.
- La compilación de producción fue aprobada durante la Fase 7 y se mantiene como validación técnica vigente.
- La revisión visual automatizada no pudo ejecutarse porque el navegador local está deshabilitado en este entorno; queda como comprobación manual breve antes de la entrega, sin afectar la base de datos ni el código.

## Migración Angular - Fase 9 completada

- Se eligió la entrega integrada: Angular se compila en archivos estáticos y Spring Boot los sirve desde el mismo origen.
- Se creó `build-integrated.ps1`, que compila Angular y copia solo su resultado a los recursos estáticos del backend; no ejecuta migraciones ni toca MySQL.
- Spring Boot reconoce las rutas internas de Angular al recargarlas y mantiene a la API como autoridad real de autenticación y permisos.
- Se documentó el arranque, desarrollo y entrega en `GUIA_DESPLIEGUE_COSTA_NORTE.md`.
- La compilación de Angular fue aprobada y el JAR de Spring Boot contiene `index.html` y el controlador SPA.

## Ajuste posterior de interfaz y conexión

- El entorno Angular de desarrollo quedó alineado con Spring Boot en `http://localhost:8080`, eliminando la discrepancia que provocaba errores de carga al usar el puerto 4200.
- Se añadieron imágenes de carta propias para lomo saltado, ceviche mixto, pisco sour y suspiro limeño; se integran en la compilación final.
- La marca lateral usa ahora un pez, se simplificaron los elementos visuales y los mensajes de conexión muestran una causa más clara.
