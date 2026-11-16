# Costa Norte Backend

Backend Spring Boot del sistema POS Costa Norte. La base de continuidad es MySQL, esquema `ejemplo`, heredado de la versión 3.

## Configuración local segura

No escribas contraseñas ni claves JWT en `application.properties`. Define estas variables antes de iniciar el proyecto:

```powershell
$env:SPRING_DATASOURCE_PASSWORD="TU_CONTRASENA_MYSQL"
$env:JWT_SECRET="UN_SECRETO_ALEATORIO_DE_AL_MENOS_64_CARACTERES"
mvn spring-boot:run -Dmaven.test.skip=true
```

También puedes crear `src/main/resources/application-local.properties`; este archivo está ignorado por Git. Usa `.env.example` como referencia. La configuración por defecto valida el esquema en vez de modificarlo automáticamente.

## Reglas de base de datos

- No ejecutar el dump V3 sobre una base que contenga trabajo actual: elimina y recrea tablas.
- Crear un respaldo antes de cualquier migración.
- Añadir cambios de esquema mediante migraciones versionadas en `../../database/migrations`.

## Contrato para frontend

El contrato temporal que consumirá Angular está documentado en [`../CONTRATO_API_V1.md`](../CONTRATO_API_V1.md). La interfaz empaquetada actual se conserva solo como puente visual; siempre debe usar la API real.

La guía de arranque, validación, migración aplicada y entrega está en [`../../GUIA_ENTREGA_BACKEND.md`](../../GUIA_ENTREGA_BACKEND.md).

## Módulos actuales

Clientes, productos, categorías, pedidos, mesas, mozos, caja, movimientos, auditoría y usuarios. Las fases 1 a 7 ya estabilizaron seguridad, permisos, inventario, caja e integración temporal antes de Angular.

---

## 🚀 Pasos para ejecutar en Visual Studio Code:

1. **Instala las extensiones recomendadas en VS Code:**
   - *Extension Pack for Java*
   - *Spring Boot Extension Pack*
   - *Thunder Client*

2. **Abrir el proyecto en VS Code:**
   - Abre la carpeta raíz del proyecto en VS Code (`File > Open Folder...`).
   - Espera a que la extensión de Java configure el proyecto Maven (verás el mensaje "Java: Ready" en la barra inferior).

3. **Ejecutar el Backend:**
   - Abre el archivo `src/main/java/com/ejemplo/app/AppApplication.java` y haz clic en el botón superior **"Run"** o presiona **F5**.
   - O bien, desde la terminal integrada:
     ```bash
     mvn spring-boot:run
     ```

4. **Acceder a los servicios:**
   - **Servidor REST:** `http://localhost:8080`
   - **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`

---

## ⚡ Probar con Thunder Client en VS Code:

1. Abre la pestaña **Thunder Client** en la barra lateral de VS Code (icono de rayo ⚡).
2. Haz clic en **Collections > Import** y selecciona el archivo `thunder-collection_restaurante_api.json` que puedes descargar desde esta app.
3. ¡Listo! Ya tienes todas las peticiones GET, POST, PUT, DELETE precargadas con sus cuerpos JSON de ejemplo.
