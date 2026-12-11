<#
.SYNOPSIS
    Runs the Bruno collection in bruno/marrowby-teale against the local app on 127.0.0.1:8080.

.DESCRIPTION
    Start MySQL (scripts\local-mysql.ps1) and the app (mvn spring-boot:run, local profile, so the demo
    accounts exist) first. The demo password comes from MARROWBYTEALE_DEMO_PASSWORD in the git-ignored
    .env at the repository root. It is handed to Bruno through this process's environment, which the
    collection's local environment reads as {{process.env.MARROWBYTEALE_DEMO_PASSWORD}}, so it never
    appears on a command line.

    The collection registers fresh players and creates its own content on every run, so it can be run
    again and again. The exit code is Bruno's: 0 when every request and test passed.

.PARAMETER ReportPath
    Where Bruno writes its JSON report. Defaults to %TEMP%\bruno-report.json (outside the repository).

.EXAMPLE
    powershell -NoProfile -ExecutionPolicy Bypass -File scripts\run-bruno.ps1
#>
[CmdletBinding()]
param(
    [string] $ReportPath = (Join-Path $env:TEMP 'bruno-report.json')
)

$ErrorActionPreference = 'Stop'

$RepoRoot = Split-Path -Parent $PSScriptRoot
$EnvFile = Join-Path $RepoRoot '.env'
$Collection = Join-Path $RepoRoot 'bruno\marrowby-teale'
$BrunoCli = '@usebruno/cli@4.4.0'

if (-not (Test-Path -LiteralPath $EnvFile)) {
    throw "No .env at $EnvFile. Copy .env.example to .env and fill it in."
}
$password = $null
foreach ($line in Get-Content -LiteralPath $EnvFile) {
    $trimmed = $line.Trim()
    if ($trimmed.StartsWith('MARROWBYTEALE_DEMO_PASSWORD=')) {
        $password = $trimmed.Substring('MARROWBYTEALE_DEMO_PASSWORD='.Length).Trim()
    }
}
if ([string]::IsNullOrEmpty($password)) {
    throw "MARROWBYTEALE_DEMO_PASSWORD is missing or empty in $EnvFile."
}

$previous = $env:MARROWBYTEALE_DEMO_PASSWORD
$env:MARROWBYTEALE_DEMO_PASSWORD = $password
Push-Location -LiteralPath $Collection
try {
    # Bodies and headers stay out of the report: they hold the demo password and the access tokens.
    & npx -y $BrunoCli run --env local --reporter-json $ReportPath --reporter-skip-body --reporter-skip-all-headers
    $code = $LASTEXITCODE
} finally {
    Pop-Location
    $env:MARROWBYTEALE_DEMO_PASSWORD = $previous
}
Write-Host "Bruno report: $ReportPath"
exit $code
