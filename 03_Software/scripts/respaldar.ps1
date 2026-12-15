# =====================================================================
#  respaldar.ps1 — Respalda el directorio de datos en un tar.gz con fecha
#  (mismo formato que respaldar.sh), verifica que se puede leer, registra
#  su SHA-256 y conserva los N más recientes.
#  Uso:  scripts\respaldar.ps1 [-Datos datos] [-Destino respaldos] [-Conservar 10]
#  Requiere tar.exe (incluido en Windows 10 1803 y posteriores).
# =====================================================================
param(
    [string]$Datos = 'datos',
    [string]$Destino = 'respaldos',
    [int]$Conservar = 10
)
$ErrorActionPreference = 'Stop'
if (-not (Test-Path $Datos -PathType Container)) { Write-Error "No existe el directorio de datos: $Datos" }
New-Item -ItemType Directory -Force $Destino | Out-Null
$destinoAbs = (Resolve-Path $Destino).Path
$nombre = 'sigsop-datos-' + (Get-Date -Format 'yyyyMMdd-HHmmss')
$archivo = Join-Path $destinoAbs "$nombre.tar.gz"
$n = 1
while (Test-Path $archivo) { $archivo = Join-Path $destinoAbs "$nombre-$n.tar.gz"; $n++ }
& tar.exe -czf $archivo -C (Resolve-Path $Datos).Path .
if ($LASTEXITCODE -ne 0) { Write-Error 'tar no pudo crear el respaldo.' }
$tablas = (& tar.exe -tzf $archivo | Where-Object { $_ -like '*.tsv' }).Count
if ($LASTEXITCODE -ne 0) { Write-Error 'El respaldo no se puede leer.' }
$hash = (Get-FileHash -Algorithm SHA256 $archivo).Hash.ToLower()
Add-Content -Encoding ascii -Path (Join-Path $destinoAbs 'SHA256SUMS.txt') -Value "$hash *$(Split-Path -Leaf $archivo)"
Write-Host "Respaldo verificado: $tablas tablas · $((Get-Item $archivo).Length) bytes"
Get-ChildItem $destinoAbs -Filter 'sigsop-datos-*.tar.gz' | Sort-Object LastWriteTime -Descending |
    Select-Object -Skip $Conservar | ForEach-Object { Remove-Item $_.FullName; Write-Host "Rotación: se eliminó $($_.Name)" }
Write-Output $archivo
