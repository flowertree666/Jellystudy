param(
    [string]$JavaHome = "C:\Program Files\Java\jdk-21",
    [string]$DeepSeekApiKey = "",
    [switch]$SkipBuild,
    [switch]$SkipInfra
)

$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$runRoot = Join-Path $projectRoot "run"
$serviceLogs = Join-Path $runRoot "logs"
$servicePids = Join-Path $runRoot "pids"

New-Item -ItemType Directory -Force -Path $runRoot, $serviceLogs, $servicePids | Out-Null

$env:JAVA_HOME = $JavaHome
if (-not [string]::IsNullOrWhiteSpace($DeepSeekApiKey)) {
    $env:DEEPSEEK_API_KEY = $DeepSeekApiKey
}

if (-not $SkipInfra) {
    try {
        docker version | Out-Null
    } catch {
        throw "Docker Desktop is not running. Start Docker Desktop first or rerun with -SkipInfra."
    }
    Push-Location $projectRoot
    try {
        docker compose up -d redis rabbitmq nacos zipkin
    } finally {
        Pop-Location
    }
}

if (-not $SkipBuild) {
    Push-Location $projectRoot
    try {
        mvn -s .mvn-mirror-settings.xml -q -DskipTests package
    } finally {
        Pop-Location
    }
}

$publishScript = Join-Path $PSScriptRoot "publish-nacos-config.ps1"
if (Test-Path -LiteralPath $publishScript) {
    try {
        & $publishScript | Write-Output
    } catch {
        Write-Warning "Failed to publish Nacos config automatically: $($_.Exception.Message)"
    }
}

function Start-ServiceProcess {
    param(
        [string]$Name,
        [string]$JarPath,
        [string[]]$ArgumentList = @()
    )

    $outLog = Join-Path $serviceLogs "$Name.out.log"
    $errLog = Join-Path $serviceLogs "$Name.err.log"
    $pidFile = Join-Path $servicePids "$Name.pid"

    if (Test-Path -LiteralPath $outLog) {
        Remove-Item -LiteralPath $outLog -Force
    }
    if (Test-Path -LiteralPath $errLog) {
        Remove-Item -LiteralPath $errLog -Force
    }

    $launchArgs = @("-jar", $JarPath) + $ArgumentList

    $process = Start-Process -FilePath (Join-Path $env:JAVA_HOME "bin\java.exe") `
        -ArgumentList $launchArgs `
        -WorkingDirectory $projectRoot `
        -RedirectStandardOutput $outLog `
        -RedirectStandardError $errLog `
        -WindowStyle Hidden `
        -PassThru

    Set-Content -LiteralPath $pidFile -Value $process.Id -Encoding ASCII
    [PSCustomObject]@{
        Name = $Name
        JarPath = $JarPath
        Pid = $process.Id
        OutLog = $outLog
        ErrLog = $errLog
    }
}

$knowledgeJar = Join-Path $projectRoot "jellystudy-knowledge-app\target\jellystudy-knowledge-app-0.0.1-SNAPSHOT.jar"
$questionJar = Join-Path $projectRoot "jellystudy-question-app\target\jellystudy-question-app-0.0.1-SNAPSHOT.jar"
$evaluationJar = Join-Path $projectRoot "jellystudy-evaluation-app\target\jellystudy-evaluation-app-0.0.1-SNAPSHOT.jar"
$growthJar = Join-Path $projectRoot "jellystudy-growth-app\target\jellystudy-growth-app-0.0.1-SNAPSHOT.jar"

foreach ($jar in @($knowledgeJar, $questionJar, $evaluationJar, $growthJar)) {
    if (-not (Test-Path -LiteralPath $jar)) {
        throw "Jar not found: $jar . Run the script without -SkipBuild or build the project first."
    }
}

$started = @(
    Start-ServiceProcess -Name "knowledge-app" -JarPath $knowledgeJar
    Start-ServiceProcess -Name "question-app" -JarPath $questionJar
    Start-ServiceProcess -Name "evaluation-app" -JarPath $evaluationJar
    Start-ServiceProcess -Name "growth-app" -JarPath $growthJar
)

$started | Format-Table -AutoSize | Out-String | Write-Output
Write-Output "Zipkin UI: http://localhost:9411"
Write-Output "Question API: http://localhost:8082"
Write-Output "Question runtime config: http://localhost:8082/api/system/runtime"
Write-Output "Growth API: http://localhost:8085"
Write-Output "Growth runtime config: http://localhost:8085/api/growth/system/runtime"
Write-Output "Evaluation API provider port: tri://127.0.0.1:50053"
