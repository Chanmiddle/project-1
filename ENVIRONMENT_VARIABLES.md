# Environment Variables Configuration Guide

## Overview

Environment variables are the secure way to provide secrets to your application without storing them in source code. This guide explains all environment variables used in the Accommodation Finder application.

---

## Google Maps API Variables

### GOOGLE_MAPS_API_KEY
**Purpose:** Backend API key for Distance Matrix API calls
**Type:** Required for driver fare estimation
**Value Format:** `AIza...` (40+ character string from Google Cloud Console)

**Where it's used:**
- `DistanceMatrixService.java` - Server-side API calls
- Never exposed to browser
- Restricted to Distance Matrix API only

**How to set:**

**Linux/Mac:**
```bash
export GOOGLE_MAPS_API_KEY="AIzaSyD..."
# Add to ~/.bashrc or ~/.zshrc for persistence
echo 'export GOOGLE_MAPS_API_KEY="AIzaSyD..."' >> ~/.bashrc
source ~/.bashrc
```

**Windows CMD:**
```cmd
setx GOOGLE_MAPS_API_KEY "AIzaSyD..."
# Restart terminal for changes to take effect
```

**Windows PowerShell:**
```powershell
[System.Environment]::SetEnvironmentVariable("GOOGLE_MAPS_API_KEY", "AIzaSyD...", "User")
# Restart terminal for changes to take effect
```

**Docker:**
```dockerfile
ENV GOOGLE_MAPS_API_KEY="AIzaSyD..."
```

**Kubernetes:**
```yaml
env:
  - name: GOOGLE_MAPS_API_KEY
    valueFrom:
      secretKeyRef:
        name: google-api-keys
        key: maps-api-key
```

---

### GOOGLE_MAPS_BROWSER_API_KEY
**Purpose:** Browser API key for Google Maps JavaScript API
**Type:** Required for map display
**Value Format:** `AIza...` (40+ character string from Google Cloud Console)

**Where it's used:**
- `portal.html` - Passed to frontend JavaScript
- `checkout.html` - (if map needed)
- Restricted to Maps JavaScript API + HTTP referrer

**How to set:**

Same methods as `GOOGLE_MAPS_API_KEY` above

**Default Behavior:**
If `GOOGLE_MAPS_BROWSER_API_KEY` is not set, the application will use `GOOGLE_MAPS_API_KEY` as fallback:
```properties
google.maps.browser-api-key=${GOOGLE_MAPS_BROWSER_API_KEY:${GOOGLE_MAPS_API_KEY:}}
```

This means if you only have one key, you can use it for both (not recommended).

---

## Database Variables

### DB_URL
**Purpose:** Database connection URL
**Type:** Required for application
**Default:** `jdbc:mysql://localhost:3306/nearby_accommodation_finder?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`

**Example values:**
```
# Local development
DB_URL=jdbc:mysql://localhost:3306/nearby_accommodation_finder?useSSL=false

# Production (AWS RDS)
DB_URL=jdbc:mysql://prod-db.rds.amazonaws.com:3306/accommodation_db?useSSL=true

# Cloud SQL (Google Cloud)
DB_URL=jdbc:mysql://10.0.0.3:3306/accommodation_db?useSSL=false
```

---

### DB_USERNAME
**Purpose:** Database user credentials
**Type:** Required for application
**Default:** `root`

**Example values:**
```
DB_USERNAME=root              # Local dev
DB_USERNAME=admin             # Production
DB_USERNAME=accommodation_app # Production isolation
```

---

### DB_PASSWORD
**Purpose:** Database user password
**Type:** Required for application
**Default:** Empty string (no password)

**Important:** Use strong passwords in production

**Example values:**
```
DB_PASSWORD=                           # Local (no password)
DB_PASSWORD=MySecurePassword123!       # Production
```

**How to set:**

```bash
# Never use passwords in bash_history
export DB_PASSWORD=""
read -s DB_PASSWORD  # Prompts for input without echoing

# Or set in secure file
export $(cat /etc/accommodation-app/secrets | grep DB_PASSWORD)
```

---

## Transport Fare Variables

### TRANSPORT_FARE_BASE_TZS
**Purpose:** Base fare (in Tanzanian Shillings) for driver transportation
**Type:** Optional, numeric
**Default:** `3000`
**Unit:** TZS (Tanzanian Shillings)

**Formula:** `Total Fare = BASE + (Distance_km × PER_KM_RATE)`

**Example values:**
```bash
TRANSPORT_FARE_BASE_TZS=3000   # Base 3000 TZS
TRANSPORT_FARE_BASE_TZS=5000   # Base 5000 TZS
```

---

### TRANSPORT_FARE_PER_KM_TZS
**Purpose:** Per-kilometer rate for driver transportation
**Type:** Optional, numeric
**Default:** `1200`
**Unit:** TZS per km (Tanzanian Shillings per kilometer)

**Formula:** `Distance Fare = Distance_km × PER_KM_RATE`

**Example values:**
```bash
TRANSPORT_FARE_PER_KM_TZS=1200   # 1200 TZS per km
TRANSPORT_FARE_PER_KM_TZS=1500   # 1500 TZS per km
```

**Example calculation:**
```
Base Fare: 3000 TZS
Distance: 5 km
Per-km Rate: 1200 TZS

Total Fare = 3000 + (5 × 1200) = 3000 + 6000 = 9000 TZS
```

---

## Setting All Variables Together

### Linux/Mac Setup Script

Create a file `~/accommodation-app-env.sh`:

```bash
#!/bin/bash

# Google Maps API Keys
export GOOGLE_MAPS_API_KEY="AIzaSyD..."
export GOOGLE_MAPS_BROWSER_API_KEY="AIzaSyD..."

# Database
export DB_URL="jdbc:mysql://localhost:3306/nearby_accommodation_finder"
export DB_USERNAME="root"
export DB_PASSWORD="secure_password"

# Transport Fares
export TRANSPORT_FARE_BASE_TZS=3000
export TRANSPORT_FARE_PER_KM_TZS=1200

echo "Environment variables loaded for Accommodation Finder"
```

Then load it:
```bash
source ~/accommodation-app-env.sh

# Or add to ~/.bashrc for automatic loading
echo 'source ~/accommodation-app-env.sh' >> ~/.bashrc
```

### Windows Setup Script

Create a file `accommodation-app-env.bat`:

```batch
@echo off
REM Google Maps API Keys
setx GOOGLE_MAPS_API_KEY "AIzaSyD..."
setx GOOGLE_MAPS_BROWSER_API_KEY "AIzaSyD..."

REM Database
setx DB_URL "jdbc:mysql://localhost:3306/nearby_accommodation_finder"
setx DB_USERNAME "root"
setx DB_PASSWORD "secure_password"

REM Transport Fares
setx TRANSPORT_FARE_BASE_TZS 3000
setx TRANSPORT_FARE_PER_KM_TZS 1200

echo Environment variables set for Accommodation Finder
pause
```

Run with admin privileges:
```
Right-click accommodation-app-env.bat → Run as Administrator
```

---

## Docker Compose Setup

Create `docker-compose.yml`:

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: ${DB_PASSWORD}
      MYSQL_DATABASE: nearby_accommodation_finder
    ports:
      - "3306:3306"

  app:
    image: accommodation-finder:latest
    environment:
      # Google Maps
      GOOGLE_MAPS_API_KEY: ${GOOGLE_MAPS_API_KEY}
      GOOGLE_MAPS_BROWSER_API_KEY: ${GOOGLE_MAPS_BROWSER_API_KEY}
      
      # Database
      DB_URL: jdbc:mysql://mysql:3306/nearby_accommodation_finder
      DB_USERNAME: ${DB_USERNAME}
      DB_PASSWORD: ${DB_PASSWORD}
      
      # Transport
      TRANSPORT_FARE_BASE_TZS: ${TRANSPORT_FARE_BASE_TZS}
      TRANSPORT_FARE_PER_KM_TZS: ${TRANSPORT_FARE_PER_KM_TZS}
    ports:
      - "8080:8080"
    depends_on:
      - mysql
```

Create `.env` file in same directory:
```
GOOGLE_MAPS_API_KEY=AIzaSyD...
GOOGLE_MAPS_BROWSER_API_KEY=AIzaSyD...
DB_USERNAME=root
DB_PASSWORD=secure_password
TRANSPORT_FARE_BASE_TZS=3000
TRANSPORT_FARE_PER_KM_TZS=1200
```

Run:
```bash
docker-compose up
```

---

## Kubernetes Secrets Setup

Create a secret:

```bash
kubectl create secret generic google-api-keys \
  --from-literal=GOOGLE_MAPS_API_KEY="AIzaSyD..." \
  --from-literal=GOOGLE_MAPS_BROWSER_API_KEY="AIzaSyD..."

kubectl create secret generic database-credentials \
  --from-literal=DB_USERNAME="root" \
  --from-literal=DB_PASSWORD="secure_password"
```

Use in deployment:

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: accommodation-app
spec:
  template:
    spec:
      containers:
      - name: app
        image: accommodation-finder:latest
        env:
        # Google Maps
        - name: GOOGLE_MAPS_API_KEY
          valueFrom:
            secretKeyRef:
              name: google-api-keys
              key: GOOGLE_MAPS_API_KEY
        - name: GOOGLE_MAPS_BROWSER_API_KEY
          valueFrom:
            secretKeyRef:
              name: google-api-keys
              key: GOOGLE_MAPS_BROWSER_API_KEY
        
        # Database
        - name: DB_USERNAME
          valueFrom:
            secretKeyRef:
              name: database-credentials
              key: DB_USERNAME
        - name: DB_PASSWORD
          valueFrom:
            secretKeyRef:
              name: database-credentials
              key: DB_PASSWORD
        
        # Transport (from ConfigMap for non-sensitive data)
        - name: TRANSPORT_FARE_BASE_TZS
          value: "3000"
        - name: TRANSPORT_FARE_PER_KM_TZS
          value: "1200"
```

---

## Verification

### Check if Variables are Set

**Linux/Mac:**
```bash
echo $GOOGLE_MAPS_API_KEY
echo $DB_PASSWORD
# Should print values (or empty if not set)
```

**Windows:**
```cmd
echo %GOOGLE_MAPS_API_KEY%
echo %DB_PASSWORD%
```

### Check in Application

When Spring Boot starts, you should see in logs:
```
Tomcat started on port(s): 8080
Application 'nearby-accommodation-finder' is running!
```

If API key is missing, you'll see:
```
WARNING: Google Maps backend API key (google.maps.api-key) is not configured.
```

### Test API Endpoint

```bash
# Start application first
# Then test:
curl "http://localhost:8080/portal"
# Should display the portal page with map
```

---

## Security Best Practices

1. **Never commit .env files to git**
   ```bash
   echo ".env" >> .gitignore
   ```

2. **Use different values per environment**
   - Development: Real keys
   - Staging: Separate keys  
   - Production: Separate keys

3. **Rotate keys regularly**
   - Change `TRANSPORT_FARE_*` values quarterly
   - Rotate API keys monthly

4. **Audit access**
   - Log who has access to environment variables
   - Restrict to necessary personnel

5. **Use secrets management tools**
   - HashiCorp Vault
   - AWS Secrets Manager
   - Azure Key Vault
   - Google Secret Manager

---

## Troubleshooting

### "Failed to load properties [...] GOOGLE_MAPS_API_KEY"

**This warning is normal if not set.** The application uses defaults.

### "ENOENT: no such file or directory"
Might indicate database connection issue from missing `DB_URL`.

**Fix:**
```bash
export DB_URL="jdbc:mysql://localhost:3306/nearby_accommodation_finder"
```

### Application Won't Start
Check all three required variables are set:
```bash
echo "API Key: $GOOGLE_MAPS_API_KEY"
echo "DB_URL: $DB_URL"  
echo "DB_USERNAME: $DB_USERNAME"
```

---

## Reference Table

| Variable | Required | Default | Unit |
|----------|----------|---------|------|
| `GOOGLE_MAPS_API_KEY` | ✓ Yes* | None | String |
| `GOOGLE_MAPS_BROWSER_API_KEY` | ✓ Yes* | Falls back to API_KEY | String |
| `DB_URL` | ✓ Yes | localhost:3306 | URL |
| `DB_USERNAME` | ✓ Yes | root | String |
| `DB_PASSWORD` | ✓ Yes | Empty | String |
| `TRANSPORT_FARE_BASE_TZS` | - No | 3000 | TZS |
| `TRANSPORT_FARE_PER_KM_TZS` | - No | 1200 | TZS/km |

*Required for full functionality, but application can start without them.

---

**For more information:** See `GOOGLE_MAPS_SETUP.md` for complete configuration guide.
