# Plan maestro Costa Norte

## Propósito del documento

Este documento organiza la corrección del backend entregado en Avance 03 y la reconstrucción del frontend en Angular para el sistema de gestión de restaurante **Costa Norte**. Es la fuente de verdad del proyecto: reúne el estado actual, el alcance, las decisiones tomadas, las fases de corrección, la migración a Angular, los criterios de aceptación y la estructura inicial recomendada.

Estado de autorización: planificación aprobada. No iniciar cambios de producto, refactorizaciones ni migración de frontend hasta recibir una señal explícita para iniciar la fase correspondiente.

## Decisiones ya tomadas

| Decisión | Acuerdo |
| --- | --- |
| Nombre comercial | Costa Norte |
| Backend base | Spring Boot del Avance 03 |
| Base de datos | Se conserva MySQL y el esquema `ejemplo` de la versión 3 |
| Frontend objetivo | Angular, reconstruido desde cero |
| Referencia visual | La interfaz actual entregada, de estilo POS moderno, claro y orientado a restaurante |
| Regla de migración | Conservar navegación, estructura, flujos y experiencia visual; cambiar React/Vite por Angular |
| Prioridad inmediata | Fases 1 a 4 del backend: seguridad, usuarios, JWT, roles y auditoría confiable |

## Estado actual verificado

### Aplicación

El backend es una aplicación Spring Boot 3 con JPA, Spring Security, JWT, Swagger y MySQL. Ofrece módulos de productos, categorías, clientes, mozos, mesas, pedidos, caja, movimientos, auditoría y usuarios. El servidor responde en `http://localhost:8080` y Swagger está disponible en `/swagger-ui/index.html`.

La interfaz entregada está empaquetada dentro de `src/main/resources/static`. Técnicamente fue construida con React/Vite y se distribuyó solo compilada: hay HTML, JavaScript, CSS e imágenes, pero no existe `package.json`, proyecto Angular ni código React fuente editable. Por esta razón, el camino correcto es una reconstrucción Angular controlada, no una conversión automática del JavaScript minificado.

### Base de datos

Se importó el dump V3 en MySQL bajo el esquema `ejemplo`. El esquema contiene 13 tablas: auditorías, categorías, cierres de caja, clientes, detalles de pedido, mesas, movimientos de caja, mozos, pedidos, productos, roles, user roles y users. Incluye datos iniciales como seis usuarios, cuatro productos y un pedido.

La misma base continuará usándose durante el proyecto. No se debe reemplazar ni borrar de forma rutinaria. A partir de la primera corrección se usarán respaldos y scripts de migración incrementales; el dump original solo queda como punto de recuperación y ambiente inicial.

### Interfaz existente que se preservará como referencia

La interfaz actual posee una base visual valiosa: pantalla de login, navegación lateral, cabecera, perfil de sesión, carta de restaurante, panel de nueva comanda, módulo de salón y mesas, pedidos y cocina, clientes, personal, productos, caja, usuarios y actividad. El frontend Angular conservará estos conceptos y la experiencia de POS, pero cambiará la marca a **Costa Norte** y eliminará datos de demostración, cuentas simuladas y textos genéricos como `Category 1`.

## Hallazgos que deben corregirse

1. La interfaz muestra la cuenta `admin`, pero esa cuenta no existe en la base importada.
2. El login determina roles por el texto ingresado y no por los roles reales del usuario en la base de datos.
3. El registro público permite enviar roles desde el cliente; no debe ser posible crear administradores sin autorización.
4. La respuesta de usuarios expone entidades que incluyen el hash de contraseña. Se deben usar DTOs seguros.
5. La clave JWT, la contraseña de MySQL y otros valores sensibles están escritos en `application.properties`.
6. La auditoría toma el usuario desde el encabezado `X-Usuario`, que puede falsificarse. Debe provenir de la sesión JWT.
7. Los módulos de negocio comprueban autenticación, pero no aplican permisos finos por rol.
8. Al crear un pedido no se descuenta stock; cancelar o eliminar tampoco restituye stock.
9. Los estados del pedido no tienen transiciones controladas y la liberación de mesa no cubre todos los casos necesarios.
10. Los cobros y movimientos no actualizan los totales del cierre de caja; el arqueo no se calcula de forma confiable.
11. La prueba de login está rota por un contrato de tipo inconsistente y por una preparación incompleta de sus dependencias.
12. La tabla `roles` y la colección `user_roles` representan dos modelos de roles distintos; debe quedar una única fuente de verdad.

## Arquitectura objetivo

```text
Angular Costa Norte
  - Login, layout, rutas protegidas, componentes y servicios
  - Interceptor JWT y guards por rol
             |
             | HTTPS o HTTP local, API REST documentada
             v
Spring Boot Costa Norte
  - DTOs, validaciones, reglas de negocio y auditoría
  - Seguridad JWT y autorización por rol
             |
             v
MySQL ejemplo
  - Misma base V3 preservada
  - Migraciones incrementales y respaldos
```

## Estructura inicial recomendada

```text
costa-norte/
  backend/
    src/
    database/
      migrations/
      snapshots/
    .env.example
    README.md
  frontend/
    src/
      app/
        core/          # autenticación, interceptor, guards y configuración
        shared/        # componentes visuales, modelos y utilidades
        features/      # módulos de negocio
      assets/          # imágenes y recursos de Costa Norte
      environments/
    README.md
  docs/
    PLAN_MAESTRO_COSTA_NORTE.md
    contratos-api.md
    criterios-aceptacion.md
  README.md
```

Reglas de esta estructura:

- `backend` conserva el proyecto Spring Boot y no almacena secretos en Git.
- `frontend` contiene el nuevo Angular y nunca recibe archivos compilados como fuente.
- `database/migrations` reúne cambios SQL numerados, reversibles cuando sea posible y aplicados después de un respaldo.
- `docs` centraliza contratos, decisiones y criterios de validación.
- Los archivos `.env` reales no se suben al repositorio; solo se entrega `.env.example` sin contraseñas.

## Fases de corrección del backend

Las ocho fases son obligatorias. Las fases 1 a 4 son esenciales y deben terminar antes de conectar completamente Angular a la API.

### Fase 1 Preparación segura y continuidad de datos

**Objetivo.** Convertir el Avance 03 en una base de trabajo segura sin perder la base `ejemplo`.

**Acciones.** Crear rama de trabajo y respaldo inicial. Mover credenciales de MySQL y clave JWT a variables de entorno o perfiles locales. Definir perfiles de desarrollo y producción. Mantener la conexión con la base existente y reemplazar el uso de dumps destructivos por migraciones incrementales.

**Salida.** La aplicación inicia con configuración local no versionada, existe respaldo verificable de `ejemplo` y el repositorio no contiene secretos reales.

### Fase 2 Contratos seguros de usuario y API

**Objetivo.** Estabilizar lo que entra y sale de los endpoints antes de extender funcionalidades.

**Acciones.** Crear DTOs de registro, actualización, login, respuesta de autenticación y usuario público. Eliminar el campo `pwd` de la respuesta. Evitar la serialización de contraseñas, hashes y relaciones no requeridas. Añadir validaciones y manejo global de errores con códigos HTTP coherentes.

**Salida.** Ningún endpoint público devuelve contraseñas o hashes; el frontend consume respuestas documentadas y consistentes.

### Fase 3 Autenticación JWT basada en datos reales

**Objetivo.** Asegurar que solo usuarios existentes con credenciales válidas reciban tokens correctos.

**Acciones.** Validar login por correo y contraseña usando BCrypt. Tomar los roles directamente de la fuente de datos elegida. Incluir identidad, roles y expiración en el token. Definir respuestas para credenciales inválidas, token vencido y token malformado.

**Salida.** Una misma cuenta recibe siempre el rol que tiene en la base; el token es el único mecanismo de sesión para la API.

### Fase 4 Autorización por rol y auditoría confiable

**Objetivo.** Proteger cada operación según la responsabilidad de administrador, caja y mozo.

**Acciones.** Definir una matriz de permisos. Proteger rutas con autorización de Spring Security. Impedir registro público de administradores y cambios arbitrarios de rol. Reemplazar `X-Usuario` por el usuario autenticado del contexto de seguridad. Registrar auditorías con usuario, acción, módulo, fecha e información útil de la solicitud.

**Salida.** Las operaciones sensibles están restringidas y la auditoría no puede ser falsificada desde el navegador.

### Fase 5 Pedidos, mesas e inventario

**Objetivo.** Hacer que la operación diaria represente correctamente el estado del restaurante.

**Acciones.** Validar productos, cantidades, mozo, mesa y stock. Descontar stock al confirmar un pedido y definir restitución ante cancelación. Implementar transiciones válidas de pedido. Ocupar y liberar mesas según modalidad y estado. Controlar concurrencia básica para evitar vender stock inexistente.

**Salida.** Un pedido modifica inventario y mesa de forma consistente; no existen transiciones arbitrarias ni stock negativo.

### Fase 6 Caja, cobros y arqueo

**Objetivo.** Garantizar que la caja refleje ventas y movimientos reales.

**Acciones.** Asociar pedidos cobrados y movimientos a la caja abierta. Actualizar totales por efectivo, tarjeta y otros medios. Impedir más de una caja abierta y movimientos sobre cajas cerradas. Calcular arqueo y diferencia de cierre con reglas explícitas.

**Salida.** El cierre de caja concilia los importes registrados y deja trazabilidad auditable.

### Fase 7 Integración transitoria de interfaz y API

**Objetivo.** Mantener la interfaz existente operativa mientras se construye Angular y fijar el contrato que utilizará el nuevo frontend.

**Acciones.** Eliminar datos simulados, cuentas falsas y tokens generados solo en el navegador. Alinear nombres visibles a Costa Norte cuando no interfiera con la migración. Documentar endpoints, permisos y cuerpos de solicitud definitivos.

**Salida.** La interfaz temporal funciona solo con datos y seguridad reales; Angular recibe un contrato de API estable.

### Fase 8 Pruebas, documentación y preparación de entrega

**Objetivo.** Convertir las correcciones en una versión verificable y mantenible.

**Acciones.** Reparar pruebas existentes y agregar cobertura de login, roles, pedidos, stock, caja y errores. Validar Swagger y colección de pruebas. Actualizar README, configuración, migraciones y guía de inicio.

**Salida.** Backend estable, documentado, probado y preparado para ser consumido por Angular.

## Fases de migración a Angular

La migración no convierte archivos minificados. Reconstruye el frontend con Angular manteniendo la experiencia visual de referencia y consumiendo el backend ya estabilizado.

### Fase Angular 1 Inventario funcional y visual

Documentar pantallas, rutas, acciones, datos, permisos y estados vacíos de la interfaz actual. Definir la guía visual de Costa Norte: marca, nombre, paleta, tipografía, iconografía, espaciado y recursos gráficos. Elaborar una matriz pantalla a endpoint.

### Fase Angular 2 Creación del proyecto y base técnica

Crear el proyecto Angular separado. Configurar rutas, entornos, linting, pruebas, estilos globales y estructura `core`, `shared` y `features`. Añadir los recursos gráficos que puedan reutilizarse legalmente desde la entrega actual.

### Fase Angular 3 Sistema de diseño y layout principal

Construir componentes reutilizables: sidebar, cabecera, perfil de sesión, botones, tarjetas, formularios, tablas, indicadores, diálogos, alertas y estados de carga. Replicar la composición visual del POS y aplicar la marca Costa Norte.

### Fase Angular 4 Autenticación y navegación protegida

Implementar login, cierre de sesión, almacenamiento seguro de sesión, interceptor JWT y guards por rol. Crear pantallas y mensajes coherentes para acceso denegado, sesión vencida y errores de red.

### Fase Angular 5 Operación diaria

Implementar carta y nueva comanda, salón y mesas, pedidos y cocina, y clientes. La pantalla de nueva comanda conservará el panel lateral de selección, modalidad, mesa, mozo, cliente, items y total; todos sus datos provendrán de la API.

### Fase Angular 6 Administración

Construir módulos para mozos y personal, productos y categorías, caja y movimientos, usuarios y actividad. Restringir visualmente cada módulo según permisos sin confiar solo en el frontend: la API seguirá validando cada acción.

### Fase Angular 7 Integración completa con la API

Crear servicios TypeScript tipados por dominio. Conectar formularios y listados con DTOs definitivos. Eliminar completamente cuentas de demo, respuestas locales y tokens falsos. Centralizar la URL de backend por ambiente.

### Fase Angular 8 Pruebas y validación visual

Crear pruebas de componentes, servicios, rutas y flujos críticos. Comparar cada pantalla con la referencia visual aprobada. Probar resoluciones de escritorio, tablet y móvil; verificar accesibilidad, carga, errores y permisos.

### Fase Angular 9 Build e integración de despliegue

Generar el build de Angular. Elegir y documentar el modo de entrega: archivos estáticos dentro de Spring Boot o despliegue frontend separado. Configurar ambientes, guía de arranque y una verificación final con la misma base `ejemplo`.

## Secuencia recomendada

1. Respaldar y preparar la base de datos mediante la Fase 1.
2. Completar las Fases 2, 3 y 4 antes de conectar formularios Angular a la API.
3. En paralelo con las Fases 1 a 4, avanzar únicamente Angular 1, 2 y 3: inventario, estructura y diseño sin depender todavía de datos finales.
4. Completar backend de operaciones y caja en las Fases 5 y 6.
5. Ejecutar Angular 4 a 7 sobre contratos de API ya congelados.
6. Cerrar con backend Fase 8 y Angular 8 a 9 en una validación integral.

## Matriz inicial de permisos

| Módulo | Administrador | Caja | Mozo |
| --- | --- | --- | --- |
| Carta y productos | Administrar | Consultar | Consultar |
| Pedidos | Consultar y administrar | Cobrar y consultar | Crear y actualizar operación |
| Mesas | Administrar | Consultar | Operar |
| Clientes | Administrar | Consultar y registrar | Registrar y actualizar |
| Mozos y usuarios | Administrar | No | No |
| Caja y movimientos | Administrar | Operar | No |
| Auditoría | Consultar | No | No |

Esta matriz se validará con el equipo antes de codificar la Fase 4.

## Criterios de aceptación globales

- La marca visible es Costa Norte en el nuevo Angular.
- La base MySQL `ejemplo` se conserva y cambia solo mediante migraciones respaldadas.
- Ninguna respuesta de API expone hashes de contraseña o secretos.
- El rol del token coincide con el rol almacenado en la base.
- Un usuario no puede elevar privilegios desde el navegador.
- Las operaciones de pedido afectan correctamente stock, mesa, estado y auditoría.
- Caja refleja cobros y movimientos, y no permite cierres inconsistentes.
- El frontend Angular no depende de datos falsos ni genera JWT localmente.
- La interfaz final mantiene la claridad visual de la referencia POS: sidebar, cabecera, carta, nueva comanda, módulos administrativos y mensajes de estado.
- Backend y frontend cuentan con pruebas de los flujos críticos y una guía reproducible de inicio.

## Riesgos y decisiones a resolver antes de la implementación

1. Solicitar, si existe, el proyecto React/Vite original. No es necesario para usar Angular, pero puede aportar imágenes, textos, reglas visuales y flujos no visibles en las capturas.
2. Acordar la política exacta de cancelación: cuándo se devuelve stock y quién puede autorizarla.
3. Acordar el tratamiento de pagos mixtos, anulaciones y diferencias de caja.
4. Confirmar si se requerirá facturación, delivery con dirección, impresión de comandas o manejo de múltiples locales. Estas funciones no se asumen en la primera versión.
5. Definir el despliegue final: Angular servido por Spring Boot o como aplicación independiente detrás de un servidor web.

## Contexto de traspaso para Codex

Proyecto: Costa Norte, sistema POS de restaurante. Base de partida: Avance 03 de Spring Boot con MySQL `ejemplo`; base ya importada y aplicación verificada localmente. La interfaz actual es React/Vite compilado, visualmente valiosa pero no editable ni compatible con el requisito Angular. Debe construirse un frontend Angular desde cero conservando el diseño, navegación, sidebar, etiquetas y flujos de la interfaz actual, sustituyendo RestoFlow POS por Costa Norte.

Prioridad técnica: terminar primero las Fases 1 a 4 del backend. No modificar ni reemplazar el esquema `ejemplo` mediante dumps destructivos; usar respaldos y migraciones. No conservar secretos en código. No exponer datos de contraseña. No implementar permisos solo en el frontend. No comenzar implementación hasta recibir una señal explícita del usuario para la fase indicada.

## Uso operativo del plan

Antes de iniciar cualquier fase, revisar su objetivo, acciones, salida y dependencias. Al terminarla, validar la salida definida y registrar las decisiones o variaciones en la documentación del proyecto. No se considera una fase concluida por haber escrito código: debe cumplir sus criterios de aceptación, mantener la base `ejemplo` íntegra y no introducir regresiones en los módulos ya verificados.

La primera señal de inicio esperada es la autorización explícita para la Fase 1. Una vez concluida, las Fases 2, 3 y 4 se ejecutarán de forma consecutiva porque determinan el contrato seguro que consumirá Angular. Las fases posteriores se iniciarán solo cuando sus dependencias y validaciones estén completas.
