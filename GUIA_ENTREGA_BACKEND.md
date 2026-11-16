# Guía de entrega del backend - Costa Norte

## Estado

Las ocho fases de corrección del backend están completadas. La interfaz incluida en `resources/static` es temporal y solo sirve como referencia visual hasta la reconstrucción Angular. No debe ampliarse ni usarse como fuente de código.

## Arranque local

Desde `backend/restaurante-backend`:

```powershell
$env:SPRING_DATASOURCE_PASSWORD="<contraseña MySQL>"
$env:JWT_SECRET="<clave privada de 64 o más caracteres>"
mvn "-Dmaven.test.skip=true" spring-boot:run
```

Si el puerto 8080 está ocupado, añade antes:

```powershell
$env:SERVER_PORT="8081"
```

La aplicación temporal quedará en `http://localhost:<puerto>` y Swagger en `/swagger-ui/index.html`.

## Base de datos

- Esquema de continuidad: `ejemplo`.
- Respaldo inicial: `database/snapshots/ejemplo_fase1_inicial_20261116.sql`.
- Migración aplicada: `database/migrations/V006__asociar_pedidos_a_caja.sql`.
- No volver a importar el dump V3 sobre esta base, porque reemplazaría el trabajo actual.

## Validación esencial

Ejecutar desde `backend/restaurante-backend`:

```powershell
mvn test
```

Las pruebas cubren contrato de usuarios/login, descuento y reposición de stock, y cobro/arqueo de caja.

## Referencias para Angular

- Contrato estable: `backend/CONTRATO_API_V1.md`.
- Plan de las nueve fases: `PLAN_MAESTRO_COSTA_NORTE.md` y su PDF.
- El nuevo frontend debe crear una marca Costa Norte completa, incluido un login nuevo; no debe reutilizar los textos, usuarios demo ni tokens falsos del paquete heredado.
