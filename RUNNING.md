# Running Nearby Accommodation Finder (Development)

This document explains everything needed to run the application locally and exact commands to start it.

Prerequisites included in repo:
- Bundled JDK: `.tools/jdk21/jdk-21.0.11+10` (used by scripts)
- Bundled Maven: `.tools/maven/apache-maven-3.9.15` (optional)
- Prebuilt JAR: `target/nearby-accommodation-finder-1.0.0.jar` (if present)

1) Configure environment variables

 - Copy `.env.example` to `.env` and fill values (or set OS env vars).

2) To run the already-built JAR (recommended quick start)

PowerShell (from project root):

```powershell
Set-Location "g:\IQ 000000.01\Accomodation system"
.\run-dev.ps1
```

This script will load `.env` (if present), set reasonable defaults, and run the JAR using the bundled JDK.
It defaults to `SPRING_PROFILES_ACTIVE=dev` for local development so the application uses the H2 dev database.

3) To build from source and run

```powershell
Set-Location "g:\IQ 000000.01\Accomodation system"
.\uild-and-run.ps1
```

The build script will try to use the bundled Maven; if not available it will call `mvn` from PATH.

4) Default URL

- Open `http://localhost:8080` (port configured in `src/main/resources/application.properties`)

5) Troubleshooting

- If you see database errors, confirm `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in `.env` or OS env vars. The project defaults to MySQL; for quick dev you can use the H2 dev profile (`application-dev.properties`).
- If the bundled JDK path changes, edit `run-dev.ps1` to point to the correct `java.exe`.
