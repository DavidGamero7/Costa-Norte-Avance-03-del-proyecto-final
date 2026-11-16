# Estado de ejecución Costa Norte

## Fase activa

**Fase 2 - Contratos seguros de usuario y API: completada.**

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

Fase 3 - Autenticación JWT basada en datos reales. Iniciarla solo con la señal expresa del usuario.

## Fase 2 completada

- Se crearon contratos tipados para login, creación y actualización de usuarios.
- Las respuestas de usuarios ahora usan un DTO público y no exponen contraseñas ni hashes.
- La respuesta de login ya no contiene el campo `pwd`.
- El login mantiene compatibilidad con el cuerpo actual `{ "user", "password" }`.
- Se añadió manejo uniforme para datos inválidos, recursos no encontrados, cuerpos JSON inválidos y conflictos de datos.
- Se corrigió y ejecutó la prueba afectada de usuarios: 3 pruebas aprobadas.

Los roles del token siguen siendo una corrección pendiente de la Fase 3; no se modificaron en esta fase para respetar el orden del plan.
