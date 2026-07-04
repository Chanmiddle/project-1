$pwd = 'D:\IQ 000000.01\Accomodation system'
Set-Location $pwd
$java = Join-Path $pwd '.tools\jdk21\jdk-21.0.11+10\bin\java.exe'
$jar = Join-Path $pwd 'target\nearby-accommodation-finder-1.0.0.jar'
if (-not (Test-Path $java)) { Write-Error 'Local JDK not found'; exit 1 }
if (-not (Test-Path $jar)) { Write-Error 'JAR not found'; exit 1 }
$out = Join-Path $pwd 'app.log'
$err = Join-Path $pwd 'app.err.log'
if (Get-Process -Name java -ErrorAction SilentlyContinue | Where-Object { $_.Path -eq $java }) {
    Write-Output 'A matching java process is already running.'
} else {
    Write-Output 'Starting application process...'
    Start-Process -FilePath $java -ArgumentList '-jar', $jar -WorkingDirectory $pwd -RedirectStandardOutput $out -RedirectStandardError $err -PassThru | Select-Object Id,ProcessName,Path
}
Start-Sleep -Seconds 5
Write-Output '=== STDOUT LOG ==='
if (Test-Path $out) { Get-Content $out -Tail 50 } else { Write-Output 'No stdout log yet.' }
Write-Output '=== STDERR LOG ==='
if (Test-Path $err) { Get-Content $err -Tail 50 } else { Write-Output 'No stderr log yet.' }
Write-Output '=== PORT 8080 ==='
netstat -ano | Select-String ':8080' | Select-Object -First 20
