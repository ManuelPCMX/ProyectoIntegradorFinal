# =====================================================================
#  respaldar.ps1 — Respalda el directorio de datos en un tar.gz con fecha
#  (mismo formato que respaldar.sh), verifica que se puede leer, registra
#  su SHA-256 y conserva los N más recientes.
#  Detenga SIGSOP-Lab antes de respaldar (se verifica en /salud).
#  Uso:  scripts\respaldar.ps1 [-Datos datos] [-Destino respaldos] [-Conservar 10] [-Forzar]
#  Requiere tar.exe (incluido en Windows 10 1803 y posteriores).
# =====================================================================
param(
    [string]$Datos = 'datos',
    [string]$Destino = 'respaldos',
    [int]$Conservar = 10,
    [string]$Url = 'http://127.0.0.1:8080',
    [switch]$Forzar
)
$ErrorActionPreference = 'Stop'
if (-not (Test-Path $Datos -PathType Container)) { Write-Error "No existe el directorio de datos: $Datos" }
if (-not ((Test-Path (Join-Path $Datos 'sigsop.mv.db')) -or (Test-Path (Join-Path $Datos 'usuarios.tsv')))) {
    Write-Error "$Datos no contiene datos de SIGSOP-Lab"
}
if (-not $Forzar) {
    try {
        Invoke-RestMethod -Uri "$Url/salud" -TimeoutSec 2 | Out-Null
        Write-Error "SIGSOP-Lab está en ejecución en ${Url}: deténgalo antes de respaldar (o use -Forzar)."
    } catch [System.Net.WebException] { }
}
New-Item -ItemType Directory -Force $Destino | Out-Null
$destinoAbs = (Resolve-Path $Destino).Path
$nombre = 'sigsop-datos-' + (Get-Date -Format 'yyyyMMdd-HHmmss')
$archivo = Join-Path $destinoAbs "$nombre.tar.gz"
$n = 1
while (Test-Path $archivo) { $archivo = Join-Path $destinoAbs "$nombre-$n.tar.gz"; $n++ }
& tar.exe -czf $archivo -C (Resolve-Path $Datos).Path .
if ($LASTEXITCODE -ne 0) { Write-Error 'tar no pudo crear el respaldo.' }
$base = & tar.exe -tzf $archivo | Where-Object { $_ -like '*sigsop.mv.db' }
if ($LASTEXITCODE -ne 0) { Write-Error 'El respaldo no se puede leer.' }
$hash = (Get-FileHash -Algorithm SHA256 $archivo).Hash.ToLower()
Add-Content -Encoding ascii -Path (Join-Path $destinoAbs 'SHA256SUMS.txt') -Value "$hash *$(Split-Path -Leaf $archivo)"
$contenido = if ($base) { 'base de datos' } else { 'archivos TSV (1.0.x)' }
Write-Host "Respaldo verificado: $contenido · $((Get-Item $archivo).Length) bytes"
Get-ChildItem $destinoAbs -Filter 'sigsop-datos-*.tar.gz' | Sort-Object LastWriteTime -Descending |
    Select-Object -Skip $Conservar | ForEach-Object { Remove-Item $_.FullName; Write-Host "Rotación: se eliminó $($_.Name)" }
Write-Output $archivo
