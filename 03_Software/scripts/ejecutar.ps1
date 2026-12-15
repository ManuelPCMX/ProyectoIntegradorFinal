# =====================================================================
#  ejecutar.ps1 — Inicia SIGSOP-Lab en Windows (PowerShell 5.1 o 7).
#  Si no existe config\sigsop.properties lo crea a partir del ejemplo.
#  Uso:  powershell -ExecutionPolicy Bypass -File scripts\ejecutar.ps1
# =====================================================================
$ErrorActionPreference = 'Stop'
$raiz = Split-Path -Parent $PSScriptRoot
Set-Location $raiz
if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    Write-Error 'Se requiere Java 17 o superior (java no está en el PATH).'
}
$version = (Get-Content -Raw VERSION).Trim()
$jar = @("sigsop-lab-$version.jar", "dist\sigsop-lab-$version.jar") | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $jar) { Write-Error "No se encontró sigsop-lab-$version.jar (¿ejecutó scripts/construir.sh?)." }
if (-not (Test-Path 'config\sigsop.properties')) {
    Copy-Item 'config\sigsop.properties.ejemplo' 'config\sigsop.properties'
    Write-Host 'Se creó config\sigsop.properties a partir del ejemplo (revíselo antes de usarlo en producción).'
}
& java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' -jar $jar '--config=config/sigsop.properties' @args
exit $LASTEXITCODE
