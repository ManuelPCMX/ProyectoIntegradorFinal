# =====================================================================
#  restaurar.ps1 — Restaura un respaldo tar.gz en el directorio de datos.
#  El contenido actual se conserva como <datos>.antes-de-restaurar-<fecha>.
#  Detenga SIGSOP-Lab antes de restaurar (se verifica en /salud).
#  Uso:  scripts\restaurar.ps1 -Archivo respaldos\sigsop-datos-AAAAMMDD-HHMMSS.tar.gz [-Datos datos] [-Forzar]
# =====================================================================
param(
    [Parameter(Mandatory = $true)][string]$Archivo,
    [string]$Datos = 'datos',
    [string]$Url = 'http://127.0.0.1:8080',
    [switch]$Forzar
)
$ErrorActionPreference = 'Stop'
if (-not (Test-Path $Archivo -PathType Leaf)) { Write-Error "No existe el respaldo: $Archivo" }
$archivoAbs = (Resolve-Path $Archivo).Path
$sumas = Join-Path (Split-Path -Parent $archivoAbs) 'SHA256SUMS.txt'
$hoja = Split-Path -Leaf $archivoAbs
if (Test-Path $sumas) {
    $linea = Get-Content $sumas | Where-Object { $_ -match "[ *]$([regex]::Escape($hoja))$" } | Select-Object -Last 1
    if ($linea) {
        $esperado = ($linea -split '\s+')[0]
        if ((Get-FileHash -Algorithm SHA256 $archivoAbs).Hash.ToLower() -ne $esperado) { Write-Error 'La suma SHA-256 del respaldo no coincide.' }
        Write-Host "${hoja}: OK"
    }
}
if (-not (& tar.exe -tzf $archivoAbs | Where-Object { $_ -like '*usuarios.tsv' })) { Write-Error 'El respaldo no contiene usuarios.tsv' }
if (-not $Forzar) {
    try {
        Invoke-RestMethod -Uri "$Url/salud" -TimeoutSec 2 | Out-Null
        Write-Error "SIGSOP-Lab está en ejecución en ${Url}: deténgalo antes de restaurar (o use -Forzar)."
    } catch [System.Net.WebException] { }
}
if (Test-Path $Datos) {
    $previo = $Datos.TrimEnd('\', '/') + '.antes-de-restaurar-' + (Get-Date -Format 'yyyyMMdd-HHmmss')
    Move-Item $Datos $previo
    Write-Host "Datos actuales conservados en $previo"
}
New-Item -ItemType Directory -Force $Datos | Out-Null
& tar.exe -xzf $archivoAbs -C (Resolve-Path $Datos).Path
if ($LASTEXITCODE -ne 0) { Write-Error 'No se pudo extraer el respaldo.' }
Write-Host "Restaurado $hoja en $Datos ($((Get-ChildItem $Datos -Filter *.tsv).Count) tablas)."
