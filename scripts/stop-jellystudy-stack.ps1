param(
    [switch]$StopInfra
)

$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$pidRoot = Join-Path $projectRoot "run\pids"

if (Test-Path -LiteralPath $pidRoot) {
    Get-ChildItem -LiteralPath $pidRoot -Filter *.pid | ForEach-Object {
        $pidValue = Get-Content -LiteralPath $_.FullName | Select-Object -First 1
        if ($pidValue -match '^\d+$') {
            $process = Get-Process -Id ([int]$pidValue) -ErrorAction SilentlyContinue
            if ($null -ne $process) {
                Stop-Process -Id $process.Id -Force
            }
        }
        Remove-Item -LiteralPath $_.FullName -Force
    }
}

if ($StopInfra) {
    Push-Location $projectRoot
    try {
        docker compose down
    } finally {
        Pop-Location
    }
}
