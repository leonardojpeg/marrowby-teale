<#
.SYNOPSIS
    Starts a private MySQL 8.4 server for local development on 127.0.0.1:3307.

.DESCRIPTION
    Needs no admin rights and installs no Windows service. The data directory lives outside the
    repository, in %LOCALAPPDATA%\marrowby-teale\mysql. On the first run the server is initialised
    with a passwordless root, which is then given MARROWBYTEALE_DB_ROOT_PASSWORD at once. Every run
    starts the server if nothing listens on port 3307 yet, then creates (idempotently) the databases
    marrowbyteale and marrowbyteale_test and the user 'marrowbyteale' with MARROWBYTEALE_DB_PASSWORD.

    Passwords come only from the git-ignored .env at the repository root (see .env.example). They
    are written to a temporary option file that is deleted afterwards, never to a command line.

    The MySQL Windows service on port 3306 is not used or touched.

.PARAMETER Stop
    Shuts the private server down.

.EXAMPLE
    powershell -NoProfile -ExecutionPolicy Bypass -File scripts\local-mysql.ps1
    powershell -NoProfile -ExecutionPolicy Bypass -File scripts\local-mysql.ps1 -Stop
#>
[CmdletBinding()]
param(
    [switch] $Stop
)

$ErrorActionPreference = 'Stop'

$Port = 3307
$BindAddress = '127.0.0.1'
$RepoRoot = Split-Path -Parent $PSScriptRoot
$EnvFile = Join-Path $RepoRoot '.env'
$DataDir = Join-Path $env:LOCALAPPDATA 'marrowby-teale\mysql'

function Read-DotEnv([string] $path) {
    if (-not (Test-Path -LiteralPath $path)) {
        throw "No .env at $path. Copy .env.example to .env and fill in the passwords."
    }
    $values = @{}
    foreach ($line in Get-Content -LiteralPath $path) {
        $trimmed = $line.Trim()
        if ($trimmed -eq '' -or $trimmed.StartsWith('#')) { continue }
        $eq = $trimmed.IndexOf('=')
        if ($eq -lt 1) { continue }
        $values[$trimmed.Substring(0, $eq).Trim()] = $trimmed.Substring($eq + 1).Trim()
    }
    return $values
}

function Get-RequiredPassword([hashtable] $values, [string] $key) {
    $value = $values[$key]
    if ([string]::IsNullOrEmpty($value)) {
        throw "$key is missing or empty in $EnvFile."
    }
    # The value goes into a MySQL option file and an SQL string literal; these characters would need
    # escaping in one or the other, so they are refused instead.
    if ($value -match '[\s"''\\`]') {
        throw "$key must not contain spaces, quotes, backslashes or backticks."
    }
    return $value
}

function Test-Listening {
    $null -ne (Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue)
}

# Runs a MySQL client tool; stderr is shown but never turned into a PowerShell error, the exit code decides.
function Invoke-Native([string] $exe, [string[]] $arguments, [string] $stdin = $null, [switch] $Quiet) {
    $previous = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try {
        if ($Quiet) {
            & $exe @arguments 2>$null | Out-Null
        } elseif ($stdin) {
            $stdin | & $exe @arguments | Out-Host
        } else {
            & $exe @arguments | Out-Host
        }
        return $LASTEXITCODE
    } finally {
        $ErrorActionPreference = $previous
    }
}

function New-OptionFile([string] $password) {
    $path = Join-Path $env:TEMP ("marrowbyteale-mysql-" + [guid]::NewGuid().ToString('N') + '.cnf')
    $text = "[client]`r`nuser=root`r`nhost=$BindAddress`r`nport=$Port`r`n"
    if ($password) { $text += "password=`"$password`"`r`n" }
    [IO.File]::WriteAllText($path, $text, (New-Object Text.UTF8Encoding $false))
    return $path
}

$dotEnv = Read-DotEnv $EnvFile
$binDir = if ($dotEnv['MARROWBYTEALE_MYSQL_BIN']) { $dotEnv['MARROWBYTEALE_MYSQL_BIN'] }
          elseif ($env:MARROWBYTEALE_MYSQL_BIN) { $env:MARROWBYTEALE_MYSQL_BIN }
          else { Join-Path $env:USERPROFILE 'mysql\mysql-8.4.9-winx64\bin' }
$mysqld = Join-Path $binDir 'mysqld.exe'
$mysql = Join-Path $binDir 'mysql.exe'
$mysqladmin = Join-Path $binDir 'mysqladmin.exe'
foreach ($exe in @($mysqld, $mysql, $mysqladmin)) {
    if (-not (Test-Path -LiteralPath $exe)) {
        throw "Not found: $exe. Set MARROWBYTEALE_MYSQL_BIN to the bin folder of MySQL 8.4."
    }
}

$rootPassword = Get-RequiredPassword $dotEnv 'MARROWBYTEALE_DB_ROOT_PASSWORD'

if ($Stop) {
    if (-not (Test-Listening)) {
        Write-Host "Nothing listens on port $Port; the private MySQL server is not running."
        exit 0
    }
    $optionFile = New-OptionFile $rootPassword
    try {
        $code = Invoke-Native $mysqladmin @("--defaults-file=$optionFile", 'shutdown')
        if ($code -ne 0) { throw "mysqladmin shutdown failed with exit code $code." }
    } finally {
        Remove-Item -LiteralPath $optionFile -Force -ErrorAction SilentlyContinue
    }
    Write-Host "Private MySQL server on $BindAddress`:$Port stopped."
    exit 0
}

$appPassword = Get-RequiredPassword $dotEnv 'MARROWBYTEALE_DB_PASSWORD'

if (-not (Test-Path -LiteralPath (Join-Path $DataDir 'mysql'))) {
    New-Item -ItemType Directory -Force -Path (Split-Path -Parent $DataDir) | Out-Null
    if ((Test-Path -LiteralPath $DataDir) -and (Get-ChildItem -LiteralPath $DataDir -Force | Select-Object -First 1)) {
        throw "$DataDir exists, is not empty and holds no MySQL system schema. Remove it or move it away first."
    }
    Write-Host "Initialising a new data directory in $DataDir ..."
    $code = Invoke-Native $mysqld @('--no-defaults', '--initialize-insecure', "--datadir=$DataDir", '--console')
    if ($code -ne 0) { throw "mysqld --initialize-insecure failed with exit code $code." }
}

if (Test-Listening) {
    Write-Host "A server already listens on port $Port; reusing it."
} else {
    Write-Host "Starting mysqld on $BindAddress`:$Port ..."
    $serverArgs = @('--no-defaults', "--datadir=`"$DataDir`"", "--port=$Port", "--bind-address=$BindAddress",
                    '--mysqlx=OFF', "--log-error=`"$(Join-Path $DataDir 'mysqld.err')`"")
    Start-Process -FilePath $mysqld -ArgumentList $serverArgs -WindowStyle Hidden | Out-Null
    $deadline = (Get-Date).AddSeconds(60)
    while (-not (Test-Listening)) {
        if ((Get-Date) -gt $deadline) {
            throw "mysqld did not open port $Port within 60 s; see $(Join-Path $DataDir 'mysqld.err')."
        }
        Start-Sleep -Milliseconds 500
    }
}

$optionFile = New-OptionFile $rootPassword
$insecureFile = $null
try {
    if ((Invoke-Native $mysql @("--defaults-file=$optionFile", '--batch', '-e', 'SELECT 1') -Quiet) -ne 0) {
        # Only a freshly initialised server has a passwordless root; give it the password from .env now.
        Write-Host "Root password not accepted; trying the passwordless root of a fresh data directory ..."
        $insecureFile = New-OptionFile $null
        $sql = "ALTER USER 'root'@'localhost' IDENTIFIED BY '$rootPassword';"
        $code = Invoke-Native $mysql @("--defaults-file=$insecureFile", '--batch') $sql
        if ($code -ne 0) {
            throw "Could not log in as root on port $Port. Is MARROWBYTEALE_DB_ROOT_PASSWORD the one this data directory was set up with?"
        }
        Write-Host "Root password set."
    }

    $setup = @"
CREATE DATABASE IF NOT EXISTS marrowbyteale CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS marrowbyteale_test CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER IF NOT EXISTS 'marrowbyteale'@'127.0.0.1';
CREATE USER IF NOT EXISTS 'marrowbyteale'@'localhost';
ALTER USER 'marrowbyteale'@'127.0.0.1' IDENTIFIED BY '$appPassword';
ALTER USER 'marrowbyteale'@'localhost' IDENTIFIED BY '$appPassword';
GRANT ALL PRIVILEGES ON marrowbyteale.* TO 'marrowbyteale'@'127.0.0.1', 'marrowbyteale'@'localhost';
GRANT ALL PRIVILEGES ON marrowbyteale_test.* TO 'marrowbyteale'@'127.0.0.1', 'marrowbyteale'@'localhost';
"@
    $code = Invoke-Native $mysql @("--defaults-file=$optionFile", '--batch') $setup
    if ($code -ne 0) { throw "Creating the databases and the app user failed with exit code $code." }
} finally {
    Remove-Item -LiteralPath $optionFile -Force -ErrorAction SilentlyContinue
    if ($insecureFile) { Remove-Item -LiteralPath $insecureFile -Force -ErrorAction SilentlyContinue }
}

Write-Host "MySQL ready on $BindAddress`:$Port with databases marrowbyteale and marrowbyteale_test (user marrowbyteale)."
