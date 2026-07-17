param(
    [string]$NacosBaseUrl = "http://localhost:8848",
    [string]$Group = "DEFAULT_GROUP"
)

$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$configFiles = @(
    "jellystudy-question-app.properties",
    "jellystudy-growth-app.properties"
)

foreach ($fileName in $configFiles) {
    $configFile = Join-Path $projectRoot ("nacos-config\" + $fileName)

    if (-not (Test-Path -LiteralPath $configFile)) {
        throw "Nacos config file not found: $configFile"
    }

    $content = Get-Content -LiteralPath $configFile -Raw
    $publishResult = Invoke-RestMethod `
        -Method Post `
        -Uri "$NacosBaseUrl/nacos/v1/cs/configs" `
        -Body @{
            dataId = $fileName
            group = $Group
            type = "properties"
            content = $content
        } `
        -ContentType "application/x-www-form-urlencoded; charset=UTF-8"

    Write-Output "Published Nacos config: dataId=$fileName group=$Group result=$publishResult"
}
