# Costa Norte

Sistema de gestión para un restaurante cevichería. Spring Boot sirve la API y la interfaz Angular ya compilada en el puerto **8080**. Para usar la aplicación basta con iniciar MySQL y Spring Boot.

## 1. Descargar el proyecto

En **Windows PowerShell**, con Git, **JDK 21**, Maven y **MySQL Server 8.0 o superior** instalados, ejecuta lo siguiente. El comando `mvn -version` debe indicar Java 21. Si Windows no reconoce `mysql`, agrega la carpeta `bin` de MySQL Server al `PATH` y abre otra terminal.

```powershell
git clone https://github.com/DavidGamero7/Costa-Norte-Avance-03-del-proyecto-final.git
cd Costa-Norte-Avance-03-del-proyecto-final
mvn -version
mysql --version
```

## 2. Preparar MySQL una sola vez

Inicia el servicio de MySQL en el puerto **3306**. Desde la raíz del repositorio, pega el bloque completo e introduce la contraseña de `root` cuando la pida MySQL. Se crea **`costa_norte_local`**, se importa el respaldo y se aplican las migraciones V006 a V009 en orden. El filtro omite las órdenes del respaldo que seleccionan la antigua base, eliminan tablas o modifican la replicación.

```powershell
$OutputEncoding = [System.Text.UTF8Encoding]::new($false)
& {
    'CREATE DATABASE costa_norte_local CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;'
    'USE costa_norte_local;'
    Get-Content .\database\snapshots\ejemplo_fase1_inicial_20261116.sql -Encoding UTF8 |
        Where-Object { $_ -notmatch '^(CREATE DATABASE|USE |DROP TABLE|SET .*GTID_PURGED|SET .*SQL_LOG_BIN)' }
    Get-ChildItem .\database\migrations\V*.sql | Sort-Object Name | ForEach-Object {
        Get-Content -LiteralPath $_.FullName -Encoding UTF8
    }
} | mysql --host=127.0.0.1 --port=3306 --user=root --password --default-character-set=utf8mb4 --batch
```

Si la base ya existe, MySQL se detiene antes de importar. Si ya completaste este paso, ve directamente al arranque.

## 3. Iniciar el sistema completo

Desde la **raíz del repositorio**, ejecuta este bloque en PowerShell. La primera ventana pide la clave de MySQL. La clave que firma las sesiones de la aplicación se genera automáticamente en esa terminal.

```powershell
$conexion = Get-Credential -UserName root -Message "Contraseña de tu MySQL local"
$env:SPRING_DATASOURCE_USERNAME = $conexion.UserName
$env:SPRING_DATASOURCE_PASSWORD = $conexion.GetNetworkCredential().Password
$env:SPRING_DATASOURCE_URL = 'jdbc:mysql://127.0.0.1:3306/costa_norte_local?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'

$bytes = New-Object byte[] 64
$generador = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$generador.GetBytes($bytes)
$generador.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)

mvn -f .\backend\restaurante-backend\pom.xml spring-boot:run
```

El primer arranque puede tardar mientras Maven descarga las dependencias. Cuando aparezca **`Started AppApplication`**, abre [Costa Norte](http://localhost:8080/login) e inicia sesión. En una instalación nueva, **Carta y comanda** muestra 11 productos y **Salón y mesas** muestra 8 mesas. Esos datos llegan desde MySQL a través de la API.

Para detener el servidor, pulsa **Ctrl+C**. Para volver a iniciarlo en la misma terminal, repite solo la última línea. Si abres otra terminal, repite el paso 3.

<details>
<summary>Primer acceso si necesitas tu propio administrador local</summary>

Con el sistema en marcha, abre **otra PowerShell** y ejecuta este bloque una vez para tu instalación nueva. Elige una contraseña de al menos seis caracteres para `admin@costanorte.test`. Al final, MySQL pedirá la clave de `root` para asignar el rol ADMIN en la base local.

```powershell
$admin = Get-Credential -UserName admin@costanorte.test -Message "Elige la contraseña de la aplicación"
$alta = @{
    firstName = 'Admin'; lastName = 'Local'; edad = 25
    email = 'admin@costanorte.test'; password = $admin.GetNetworkCredential().Password
} | ConvertTo-Json
$creado = Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/users' -ContentType 'application/json; charset=utf-8' -Body ([Text.Encoding]::UTF8.GetBytes($alta)) -ErrorAction Stop
if ($creado.id -and $creado.email -eq 'admin@costanorte.test') {
    $id = [long]$creado.id
    $permiso = @"
INSERT INTO user_roles (user_id, role)
SELECT id, 'ROLE_ADMIN' FROM users
WHERE id = $id AND email = 'admin@costanorte.test'
  AND NOT EXISTS (SELECT 1 FROM user_roles WHERE user_id = $id AND role = 'ROLE_ADMIN');
"@
    mysql --host=127.0.0.1 --port=3306 --user=root --password costa_norte_local --execute="$permiso"
}
```

Vuelve al login e ingresa con `admin@costanorte.test` y la contraseña que elegiste.

</details>
