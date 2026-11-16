<#
Compila Angular y deja sus archivos listos para que Spring Boot los sirva.
No toca la base de datos ni ejecuta Maven.
#>
param([switch]$SkipFrontendBuild)

$projectRoot = Split-Path -Parent $PSCommandPath
$frontendRoot = Join-Path $projectRoot 'frontend\costa-norte-web'
$frontendOutput = Join-Path $frontendRoot 'dist\costa-norte-web\browser'
$staticOutput = Join-Path $projectRoot 'backend\restaurante-backend\src\main\resources\static'

if (-not $SkipFrontendBuild) {
    Push-Location $frontendRoot
    try {
        npm.cmd run build
        if ($LASTEXITCODE -ne 0) { throw 'La compilación de Angular no finalizó correctamente.' }
    }
    finally {
        Pop-Location
    }
}

if (-not (Test-Path -LiteralPath $frontendOutput)) {
    throw "No se encontró el resultado de Angular: $frontendOutput"
}

New-Item -ItemType Directory -Path $staticOutput -Force | Out-Null
Copy-Item -Path (Join-Path $frontendOutput '*') -Destination $staticOutput -Recurse -Force
Write-Host 'Angular integrado en Spring Boot. Inicia el backend y abre http://localhost:8080.'
