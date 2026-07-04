#!/usr/bin/env pwsh
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Definition
Set-Location $scriptDir

# Try to use bundled Maven if present
$mvn = Join-Path $scriptDir ".tools\maven\apache-maven-3.9.15\bin\mvn.cmd"
if (Test-Path $mvn) {
    Write-Output "Building project with bundled Maven..."
    & $mvn clean package -DskipTests
} else {
    Write-Output "Bundled Maven not found. Attempting to run 'mvn' from PATH..."
    if (Get-Command mvn -ErrorAction SilentlyContinue) {
        mvn clean package -DskipTests
    } else {
        Write-Error "Maven not available. Install Maven or use the prebuilt JAR in target/."
        exit 1
    }
}

if (-not (Test-Path "$scriptDir\target\nearby-accommodation-finder-1.0.0.jar")) {
    Write-Error "Build failed or JAR missing. Check the Maven output."
    exit 1
}

# Run the app using the run-dev script
& "$scriptDir\run-dev.ps1"
