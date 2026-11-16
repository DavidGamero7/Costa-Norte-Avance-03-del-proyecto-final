# Gestión de la base de datos

La base de trabajo es MySQL, esquema `ejemplo`, heredado de la versión 3.

## Reglas

1. Antes de cada migración, crear un respaldo en `snapshots`.
2. Aplicar cambios de esquema mediante archivos SQL incrementales en `migrations`.
3. Nunca volver a importar el dump V3 sobre una base en uso, porque contiene sentencias que eliminan tablas.
4. Registrar en cada migración la fecha, el objetivo y la reversión posible.

La primera copia de seguridad creada en la Fase 1 representa el punto inicial verificable del proyecto Costa Norte.
