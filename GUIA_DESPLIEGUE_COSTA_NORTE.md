# Costa Norte · inicio y entrega integrada

## Decisión de entrega

La aplicación se entrega integrada: Angular se compila en archivos estáticos y Spring Boot los sirve desde el mismo origen. Así, en la entrega se inicia un solo servidor y Angular usa la API relativa (`/api/...`). La base MySQL se mantiene como `ejemplo`; no se importa ningún dump ni se modifica el esquema durante este proceso.

## Requisitos locales

- MySQL en ejecución con la base `ejemplo` ya preparada.
- Java 21, Maven y Node.js/npm instalados.
- Variables de sesión configuradas en la misma consola donde se inicia Spring Boot:

```powershell
$env:SPRING_DATASOURCE_PASSWORD="<contrasena-de-mysql>"
$env:JWT_SECRET="<clave-jwt-de-al-menos-64-caracteres>"
```

## Preparar la interfaz para entrega

Desde la carpeta `New Rest`:

```powershell
.\build-integrated.ps1
```

El script compila Angular en modo producción y copia el resultado a `backend/restaurante-backend/src/main/resources/static`. No inicia servicios, no borra la base de datos y no ejecuta migraciones.

## Iniciar Costa Norte

```powershell
cd .\backend\restaurante-backend
mvn spring-boot:run
```

Abrir `http://localhost:8080`. Las rutas internas como `/operacion/carta-pedido` y `/administracion/productos` se resuelven correctamente al recargar. Swagger permanece disponible en `http://localhost:8080/swagger-ui/index.html`.

Si el puerto 8080 ya estuviera ocupado, antes de iniciar define `$env:SERVER_PORT="8081"` y usa `http://localhost:8081`.

## Desarrollo diario

Para trabajar solo el frontend sin recopiar archivos al backend:

```powershell
cd .\frontend\costa-norte-web
npm start
```

El frontend de desarrollo usa `http://localhost:8081` para la API, por lo que el backend debe estar iniciado en ese puerto durante ese modo.

## Verificación final mínima

1. Ejecutar `.\build-integrated.ps1`.
2. Iniciar Spring Boot con las dos variables de entorno.
3. Abrir la URL del servidor y comprobar que aparece el login Costa Norte.
4. Iniciar sesión con una cuenta existente de `ejemplo` y comprobar el perfil correspondiente.

No guardar contraseñas ni claves JWT en archivos versionados.
