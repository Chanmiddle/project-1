# Google Maps & Distance Matrix API Integration - Complete Setup Guide

## Overview

This guide explains how to securely integrate Google Maps JavaScript API and Google Distance Matrix API into your Spring Boot accommodation finder application while keeping your API keys private and within Google's free tier limits.

## Architecture

### Security Model

Your application uses a **dual-key architecture** for maximum security:

1. **Backend API Key** (`GOOGLE_MAPS_API_KEY`)
   - Used ONLY on the server-side for Distance Matrix API calls
   - Never exposed to the browser
   - Fully restricted in Google Cloud Console
   
2. **Browser API Key** (`GOOGLE_MAPS_BROWSER_API_KEY`)
   - Used ONLY in frontend JavaScript for Maps display
   - Each request from browser is validated by Google
   - Restricted to JavaScript Maps API only
   - Can be restricted by HTTP referrer/domain

### Data Flow

```
User Browser
    ↓
Frontend JavaScript (with browser key)
    ├─→ Google Maps API (display map)
    └─→ Your Spring Boot Backend
         ↓
    Your Backend Java Code
         ├─→ (stores backend key in memory, never logs it)
         └─→ Google Distance Matrix API (backend key)
              ↓
         Returns calculated fare
         ↓
    Frontend displays fare estimate
```

### Key Never Sent to Browser

The backend API key used for Distance Matrix API **never** goes to the browser:
- Backend receives fare request from frontend
- Backend calls Google Distance Matrix API server-to-server using its backend key
- Backend sends only the calculated result back to frontend
- Frontend never sees the backend API key

---

## Step 1: Create Google Cloud Project & Get API Keys

### 1.1 Create a New Project in Google Cloud Console

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Click **Select a Project** → **New Project**
3. Enter project name: `Accommodation Finder` (or your choice)
4. Click **Create**
5. Wait for project creation to complete

### 1.2 Enable Required APIs

In the Google Cloud Console for your project:

1. Click **APIs & Services** → **Library**
2. Search for **"Maps JavaScript API"** and click it
   - Click **ENABLE**
3. Search for **"Distance Matrix API"** and click it
   - Click **ENABLE**

These are the only two APIs needed for this project.

### 1.3 Create API Keys

**Create Backend API Key (for Distance Matrix API):**

1. Go to **APIs & Services** → **Credentials**
2. Click **+ CREATE CREDENTIALS** → **API Key**
3. A new API key will be created and shown in a dialog
4. Copy this key and save it as `GOOGLE_MAPS_API_KEY` - this is your **Backend Key**
5. Click **CLOSE**

**Create Browser API Key (for Maps JavaScript API):**

1. Click **+ CREATE CREDENTIALS** → **API Key** again
2. Copy this key and save it as `GOOGLE_MAPS_BROWSER_API_KEY` - this is your **Browser Key**
3. Click **CLOSE**

---

## Step 2: Restrict Your API Keys in Google Cloud Console

### 2.1 Restrict Backend API Key (Distance Matrix API Only)

**This key should ONLY work with Distance Matrix API:**

1. Go to **APIs & Services** → **Credentials**
2. Find your backend API key in the list
3. Click on it to open the edit dialog
4. Under **API restrictions**, select **Restrict key**
5. Select only **Distance Matrix API** from the checkbox list
6. Click **SAVE**

**Set IP Restrictions (Optional but Recommended):**

For extra security, restrict by IP address:
1. In the same edit dialog, find **Application restrictions**
2. Select **IP addresses (IPv4 or IPv6)**
3. Add your server's IP address (or range)
4. Click **SAVE**

### 2.2 Restrict Browser API Key (Maps JavaScript API Only)

**This key should ONLY work with Google Maps JavaScript API:**

1. Go to **APIs & Services** → **Credentials**
2. Find your browser API key in the list
3. Click on it to open the edit dialog
4. Under **API restrictions**, select **Restrict key**
5. Select only **Maps JavaScript API** from the checkbox list
6. Click **SAVE**

**Set HTTP Referrer Restrictions (Recommended):**

This restricts the key to work only from your domain:

1. In the same edit dialog, find **Application restrictions**
2. Select **HTTP referrers (web sites)**
3. Add your domain referrers:
   ```
   https://yourdomain.com/*
   http://localhost:8080/*          (for local development)
   ```
4. Click **SAVE**

---

## Step 3: Configure Environment Variables

### Option A: Environment Variables (Production - RECOMMENDED)

This is the most secure method for production environments.

**On Linux/Mac (in your shell initialization file like `.bashrc` or `.zshrc`):**

```bash
export GOOGLE_MAPS_API_KEY="your-backend-api-key-here"
export GOOGLE_MAPS_BROWSER_API_KEY="your-browser-api-key-here"
```

**On Windows (Command Prompt):**

```cmd
setx GOOGLE_MAPS_API_KEY "your-backend-api-key-here"
setx GOOGLE_MAPS_BROWSER_API_KEY "your-browser-api-key-here"
```

**On Windows (PowerShell):**

```powershell
[System.Environment]::SetEnvironmentVariable("GOOGLE_MAPS_API_KEY", "your-backend-api-key-here", "User")
[System.Environment]::SetEnvironmentVariable("GOOGLE_MAPS_BROWSER_API_KEY", "your-browser-api-key-here", "User")
```

### Option B: application-dev.properties (Development Only)

For local development ONLY (never commit to version control):

Edit `src/main/resources/application-dev.properties`:

```properties
google.maps.api-key=your-backend-api-key-here
google.maps.browser-api-key=your-browser-api-key-here
```

### Option C: Environment Variables in Docker

If using Docker, pass environment variables:

```bash
docker run -e GOOGLE_MAPS_API_KEY="your-key" \
           -e GOOGLE_MAPS_BROWSER_API_KEY="your-key" \
           your-app
```

### Option D: Kubernetes Secrets (Production - BEST)

```yaml
apiVersion: v1
kind: Secret
metadata:
  name: google-api-keys
type: Opaque
stringData:
  GOOGLE_MAPS_API_KEY: "your-backend-api-key-here"
  GOOGLE_MAPS_BROWSER_API_KEY: "your-browser-api-key-here"
```

---

## Step 4: Verify Configuration

### Test Backend API Key

Run this before deploying:

```bash
curl "https://maps.googleapis.com/maps/api/distancematrix/json?origins=6.7924,-39.2083&destinations=6.8000,-39.2000&key=GOOGLE_MAPS_API_KEY"
```

You should get a JSON response with distance data.

### Test in Application

1. Start your Spring Boot application
2. Navigate to the portal page (`http://localhost:8080/portal`)
3. Allow browser location access
4. Map should display with your location
5. Toggle "I need a driver" switch
6. Select a property - fare estimate should appear within 2 seconds

---

## Step 5: API Usage & Quotas (Stay Within Free Tier)

### Current Implementation Optimization

Your application is optimized to stay within free tier:

✓ **Distance Matrix API calls are minimized:**
- Only called when user explicitly toggles "Need a Driver" ON
- Not called on page load or property list
- Cached at frontend level to avoid duplicate calls

✓ **Frontend optimization:**
- Uses basic markers (no custom render)
- Batch requests for efficiency
- No advanced features that increase API cost

### Google's Free Tier Limits (as of 2024)

**Distance Matrix API:**
- **Free Tier:** 25,000 requests per day
- **Each request:** Up to 100 elements (origin-destination pairs)
- This translates to **millions of daily requests** for a small-to-medium app

**Maps JavaScript API:**
- **Free Tier:** Unlimited requests
- No daily quota

### Monitoring Your Usage

1. Go to **APIs & Services** → **Quotas**
2. Click on **Distance Matrix API** and **Maps JavaScript API**
3. View daily usage charts
4. Set up billing alerts in **Billing** section

---

## Frontend Implementation Details

### How the Frontend Works

1. **On Page Load:**
   ```javascript
   // Geolocation disabled in init, called only on user action
   initMap();  // Centers on Dar es Salaam
   requestBrowserLocation();  // Requests browser geolocation
   ```

2. **User Enables "I need a driver" Toggle:**
   ```javascript
   // Frontend calls your backend REST API
   GET /api/driver-fare-estimate?originLat=X&originLng=Y&destLat=A&destLng=B
   
   // Your backend calls Google Distance Matrix API with backend key
   // Returns fare estimate to frontend
   // Frontend displays without showing any API key
   ```

3. **JavaScript Code Locations:**
   - Map initialization: `src/main/resources/templates/portal.html`
   - Driver fare calculation UI: `src/main/resources/templates/portal.html`
   - No API keys appear anywhere in frontend code

---

## Backend Implementation Details

### Service Layer: DistanceMatrixService.java

Located at: `src/main/java/com/nearbyaccommodation/service/DistanceMatrixService.java`

Key Features:
- Loads backend key from `GoogleApiKeyProvider` 
- Never logs or exposes the key
- Handles all Google API errors gracefully
- Calculates fare in Tanzanian Shillings: `Base + (Distance_km × Per_km_rate)`

### REST Controller: DriverController.java

Located at: `src/main/java/com/nearbyaccommodation/controller/DriverController.java`

- Endpoint: `GET /api/driver-fare-estimate`
- Validates coordinates (latitude -90 to 90, longitude -180 to 180)
- Calls DistanceMatrixService
- Returns DriverFareEstimate with distance, time, and fare

### Configuration: GoogleApiKeyProvider.java

Located at: `src/main/java/com/nearbyaccommodation/utility/GoogleApiKeyProvider.java`

- Loads keys from environment via Spring `@Value` annotation
- Stores in memory (never in logs)
- Provides secure accessor methods
- Validates key availability on startup (warning only, doesn't fail)

---

## Security Checklist

Before deploying to production, verify:

- [ ] Backend API key is restricted to Distance Matrix API only in Google Cloud Console
- [ ] Browser API key is restricted to Maps JavaScript API only in Google Cloud Console
- [ ] Browser API key has HTTP referrer restrictions set to your domain
- [ ] No API keys appear in source code (use `.gitignore`)
- [ ] No API keys in commit history
- [ ] Environment variables are set on production server
- [ ] `application-dev.properties` is in `.gitignore`
- [ ] No API keys in logs (already handled by GoogleApiKeyProvider)
- [ ] HTTPS enabled on production website
- [ ] Database credentials also loaded from environment variables

---

## Troubleshooting

### "Google Maps API key is not configured"

**Symptom:** Warning message on application startup

**Fix:** 
- Set environment variables as described in Step 3
- Or add keys to `application-dev.properties` for development

### Map doesn't appear on portal page

**Possible Causes:**
1. Browser key not set: Check environment variables
2. Maps API not enabled in Google Cloud Console: Enable it
3. Domain not in referrer whitelist: Add it to browser key restrictions

**Fix:** 
- Check browser console for errors (F12)
- Verify key in browser network tab
- Check Google Cloud Console → APIs & Services → Enabled APIs

### "Failed to call Google Distance Matrix API"

**Possible Causes:**
1. Backend API key not set: Check environment variables
2. Backend API key not restricted to Distance Matrix API: Configure in Console
3. API quota exceeded: Check Usage section above
4. Invalid coordinates passed: Latitude must be -90 to 90, longitude -180 to 180

**Fix:**
- Check application logs for specific error message
- Verify coordinates are valid
- Check quotas in Google Cloud Console

### Driver fare doesn't calculate

**Check:**
1. Is "I need a driver" toggle actually enabled?
2. Do you have location enabled in browser? (Check permission dialog)
3. Is a property selected on the map?
4. Open browser console (F12) for JavaScript errors
5. Check Spring Boot application logs for backend errors

---

## Best Practices Summary

1. **Never commit API keys to version control**
   - Use `.gitignore` to exclude `application-dev.properties`

2. **Use separate keys for backend and frontend**
   - Easier to rotate, easier to restrict

3. **Restrict keys in Google Cloud Console**
   - Backend key: Distance Matrix API only
   - Browser key: Maps JS API + HTTP referrer

4. **Use environment variables for secrets**
   - Don't hardcode in application
   - Different values per environment

5. **Monitor API usage**
   - Check quotas regularly
   - Set up billing alerts

6. **Rotate keys periodically**
   - Create new key
   - Update environment variables
   - Delete old key after verification

---

## Support & Additional Resources

- [Google Cloud Console](https://console.cloud.google.com/)
- [Maps JavaScript API Documentation](https://developers.google.com/maps/documentation/javascript)
- [Distance Matrix API Documentation](https://developers.google.com/maps/documentation/distance-matrix)
- [API Key Restrictions Best Practices](https://cloud.google.com/docs/authentication/api-keys)

---

**Last Updated:** May 2026
**Version:** 1.0
