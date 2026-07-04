#!/usr/bin/env pwsh
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Definition
$projectDir = Split-Path -Parent $scriptDir
$schema = Join-Path $scriptDir "migrations\mysql\001_application_schema.sql"
$databaseName = $env:DB_NAME
$username = $env:DB_USERNAME
$password = $env:DB_PASSWORD

if ([string]::IsNullOrWhiteSpace($databaseName)) {
    $databaseName = "nearby_accommodation_finder"
}
if ([string]::IsNullOrWhiteSpace($username)) {
    $username = "root"
}

if (Test-Path (Join-Path $projectDir ".env")) {
    Get-Content (Join-Path $projectDir ".env") | ForEach-Object {
        if ($_ -match '^\s*#' -or $_ -notmatch '=') { return }
        $parts = $_ -split '=', 2
        if ($parts.Length -eq 2) {
            $name = $parts[0].Trim()
            $value = $parts[1].Trim()
            if ($name -eq "DB_USERNAME") { $script:username = $value }
            if ($name -eq "DB_PASSWORD") { $script:password = $value }
        }
    }
}

if (-not (Get-Command mysql -ErrorAction SilentlyContinue)) {
    Write-Error "mysql client was not found in PATH. Install MySQL/XAMPP client tools or run $schema manually in phpMyAdmin."
    exit 1
}
if (-not (Test-Path $schema)) {
    Write-Error "Schema file not found: $schema"
    exit 1
}

$authArgs = @("-u", $username)
if (-not [string]::IsNullOrEmpty($password)) {
    $authArgs += "-p$password"
}

Write-Output "Creating database '$databaseName' if needed..."
& mysql @authArgs -e "CREATE DATABASE IF NOT EXISTS $databaseName CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
Get-Content -LiteralPath $schema -Raw | & mysql @authArgs $databaseName --binary-mode=1 --comments --force

if ($LASTEXITCODE -ne 0) {
    Write-Error "Database setup failed."
    exit $LASTEXITCODE
}

Write-Output "Database setup completed for '$databaseName'."
