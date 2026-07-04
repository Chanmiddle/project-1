#!/usr/bin/env pwsh
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Definition
Set-Location $scriptDir

# Load .env (optional)
if (Test-Path "$scriptDir\.env") {
    Get-Content "$scriptDir\.env" | ForEach-Object {
        if ($_ -match '^\s*#' -or $_ -notmatch '=') { return }
        $parts = $_ -split '=',2
        if ($parts.Length -eq 2) {
            $name = $parts[0].Trim()
            $value = $parts[1].Trim()
            [System.Environment]::SetEnvironmentVariable($name, $value, 'Process')
        }
    }
}

# Set sensible defaults if not provided. PowerShell -or returns booleans, so use
# explicit fallback logic to preserve string values such as API keys.
function Set-ProcessEnvDefault($name, $fallback) {
    $value = [System.Environment]::GetEnvironmentVariable($name)
    if ([string]::IsNullOrWhiteSpace($value)) {
        $value = $fallback
    }
    $null = [System.Environment]::SetEnvironmentVariable($name, $value, 'Process')
}

Set-ProcessEnvDefault 'DB_URL' 'jdbc:mysql://localhost:3306/nearby_accommodation_finder?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
Set-ProcessEnvDefault 'DB_USERNAME' 'root'
Set-ProcessEnvDefault 'DB_PASSWORD' ''
Set-ProcessEnvDefault 'GOOGLE_MAPS_API_KEY' ''
Set-ProcessEnvDefault 'GOOGLE_MAPS_BROWSER_API_KEY' ([System.Environment]::GetEnvironmentVariable('GOOGLE_MAPS_API_KEY'))

# Path to bundled JDK
$java = Join-Path $scriptDir ".tools\jdk21\jdk-21.0.11+10\bin\java.exe"
if (-not (Test-Path $java)) {
    Write-Error "Local java not found at $java. Please install Java or update the path."
    exit 1
}

$jar = Join-Path $scriptDir "target\nearby-accommodation-finder-1.0.0.jar"
if (-not (Test-Path $jar)) {
    Write-Error "Built JAR not found at $jar. Build the project first (see build-and-run.ps1)."
    exit 1
}

$profile = [System.Environment]::GetEnvironmentVariable('SPRING_PROFILES_ACTIVE', 'Process')
if ($profile -and $profile.Trim() -ne '') {
    Write-Output "Starting Nearby Accommodation Finder using profile: $profile"
    & $java -jar $jar "--spring.profiles.active=$profile"
} else {
    Write-Output "Starting Nearby Accommodation Finder using dev profile (H2 database)"
    & $java -jar $jar "--spring.profiles.active=dev"
}
