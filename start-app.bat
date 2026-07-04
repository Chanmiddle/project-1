@echo off
cd /d "D:\IQ 000000.01\Accomodation system"
"D:\IQ 000000.01\Accomodation system\.tools\jdk21\jdk-21.0.11+10\bin\java.exe" -jar "D:\IQ 000000.01\Accomodation system\target\nearby-accommodation-finder-1.0.0.jar" --spring.profiles.active=dev > "D:\IQ 000000.01\Accomodation system\app-startup.log" 2>&1
