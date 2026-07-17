param(
    [int]$Count = 1000000,
    [int]$BatchSize = 5000,
    [string]$Token = "JELLY_LOAD_TEST",
    [string]$BaseUrl = "http://localhost:8080",
    [string]$ResultFile = "load-test-million-result.json",
    [string]$ErrorFile = "load-test-million-error.log"
)

$ErrorActionPreference = "Stop"

try {
    if (Test-Path -LiteralPath $ResultFile) {
        Remove-Item -LiteralPath $ResultFile -Force
    }
    if (Test-Path -LiteralPath $ErrorFile) {
        Remove-Item -LiteralPath $ErrorFile -Force
    }

    $url = "$BaseUrl/api/load-test/questions?count=$Count&batchSize=$BatchSize&token=$Token"
    Invoke-RestMethod -Method Post $url -TimeoutSec 7200 |
        ConvertTo-Json -Depth 10 |
        Set-Content -LiteralPath $ResultFile -Encoding UTF8
} catch {
    $_.Exception.ToString() | Set-Content -LiteralPath $ErrorFile -Encoding UTF8
    exit 1
}
