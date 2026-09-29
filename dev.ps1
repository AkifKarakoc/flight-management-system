<#
Local development launcher.
  - loads .env into the environment (child windows inherit it)
  - starts MySQL/Redis/Kafka via docker-compose-infra.yml
  - opens reference-service, flight-service and the Vite dev server in separate windows

Usage:  ./dev.ps1            # everything
        ./dev.ps1 -SkipInfra # infra already running
        ./dev.ps1 -NoFrontend
Stop a service with Ctrl+C in its window; stop infra with:
        docker-compose -f docker-compose-infra.yml down
#>
param(
    [switch]$SkipInfra,
    [switch]$NoFrontend
)

$root = $PSScriptRoot
$envFile = Join-Path $root '.env'

if (-not (Test-Path $envFile)) {
    throw ".env not found at $envFile. Create it from the template first:  Copy-Item .env.example .env"
}

Get-Content $envFile | ForEach-Object {
    if ($_ -match '^\s*([^#=\s][^=]*)=(.*)$') {
        Set-Item -Path "env:$($Matches[1].Trim())" -Value $Matches[2].Trim()
    }
}

foreach ($name in 'JWT_SECRET', 'SERVICE_PASSWORD', 'SUPERADMIN_PASSWORD') {
    if (-not (Get-Item "env:$name" -ErrorAction SilentlyContinue)) { throw "$name is missing in .env" }
}

if (-not $SkipInfra) {
    docker-compose -f (Join-Path $root 'docker-compose-infra.yml') up -d
    if ($LASTEXITCODE -ne 0) { throw 'docker-compose failed' }
    # An open TCP port is not enough: Docker publishes 3307 before MySQL is up, and on a fresh
    # volume MySQL initialises and restarts once. Wait for the container healthcheck instead.
    Write-Host 'Waiting for MySQL to become healthy (the first start on a new volume can take a minute)...'
    $healthy = $false
    for ($i = 0; $i -lt 90 -and -not $healthy; $i++) {
        $status = (docker inspect --format '{{.State.Health.Status}}' mysql-fms 2>$null)
        $healthy = ($status -eq 'healthy')
        if (-not $healthy) { Start-Sleep -Seconds 2 }
    }
    if (-not $healthy) { throw 'MySQL did not become healthy within 3 minutes (check: docker logs mysql-fms)' }
}

function Start-Window($title, $dir, $command) {
    Start-Process powershell -WorkingDirectory $dir -ArgumentList '-NoExit', '-Command', "`$Host.UI.RawUI.WindowTitle='$title'; $command"
}

Start-Window 'reference-service' (Join-Path $root 'reference-service') './mvnw spring-boot:run'
Start-Sleep -Seconds 5
Start-Window 'flight-service' (Join-Path $root 'flight-service') './mvnw spring-boot:run'

if (-not $NoFrontend) {
    Start-Window 'frontend' (Join-Path $root 'frontend') 'npm run dev'
}

Write-Host 'Started. Frontend: http://localhost:5173  (reference :8081, flight :8082)'
