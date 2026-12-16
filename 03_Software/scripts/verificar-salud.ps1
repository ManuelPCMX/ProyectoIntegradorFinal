# =====================================================================
#  verificar-salud.ps1 — Comprueba que SIGSOP-Lab responde en /salud con
#  estado OK (y, si se indica, con la versión esperada).
#  Uso:  scripts\verificar-salud.ps1 [-Url http://127.0.0.1:8080] [-Version 0.9.0] [-Segundos 30]
# =====================================================================
param(
    [string]$Url = 'http://127.0.0.1:8080',
    [string]$Version = '',
    [int]$Segundos = 30
)
$Version = $Version.TrimStart('v')
$ultima = 'sin respuesta'
for ($i = 1; $i -le $Segundos; $i++) {
    try {
        $r = Invoke-RestMethod -Uri "$Url/salud" -TimeoutSec 3
        $ultima = ($r | ConvertTo-Json -Compress)
        if ($r.estado -eq 'OK' -and ($Version -eq '' -or $r.version -eq $Version)) {
            Write-Host "Salud OK · versión $($r.version) · $ultima"
            exit 0
        }
    } catch { }
    Start-Sleep -Seconds 1
}
Write-Host "Salud NO OK en $Url/salud tras $Segundos s (versión esperada: $(if ($Version) { $Version } else { 'cualquiera' })). Última respuesta: $ultima"
exit 1
