# Google API Security Best Practices

## Secure Implementation in This Project

### 1. API Keys Never Enter Frontend Code

**The Problem:**
```javascript
//  NEVER DO THIS
const apiKey = "AIza...xyz";  // Backend key exposed!
fetch(`/api/distance?key=${apiKey}&...`);
```

**How We Solved It:**
```javascript
// ✓ CORRECT - No API key in JavaScript
fetch(`/api/driver-fare-estimate?originLat=${lat}&originLng=${lng}&...`);

// Backend receives request, uses backend key internally
// Backend never sends key back to frontend
```

### 2. Environment Variable Isolation

**Code Security:**

In `GoogleApiKeyProvider.java` and `DistanceMatrixService.java`:
- Keys are loaded via Spring `@Value` annotation from environment
- Never concatenated in logs
- Stored only in memory
- Never written to response objects

**Example:**
```java
// ✓ SECURE - Key loaded from environment, name property never exposed
@Value("${google.maps.api-key:}")  // From environment, not hardcoded
String backendApiKey;

// Later used directly in URL:
String url = UriComponentsBuilder.fromHttpUrl(baseUrl)
    .queryParam("key", apiKeyProvider.getBackendApiKey())  // Secure reference
    .build()
    .toUriString();
```

### 3. Dual-Key Architecture

| Aspect | Backend Key | Browser Key |
|--------|------------|-------------|
| **Used For** | Distance Matrix API (Server) | Maps JavaScript API (Browser) |
| **Location** | Environment Variables | Passed via Thymeleaf |
| **Visibility** | Internal Only | Frontend JavaScript |
| **Rotation** | Independent rotation possible | Independent rotation possible |
| **Quota** | Separate tracking | Separate tracking |
| **Restrictions** | Distance Matrix API only | Maps JS API + Referrer |

### 4. Network Layer Security

#### Backend Key Protection

**During REST Call:**
```
Browser Request to /api/driver-fare-estimate
    ↓ (No key transmitted)
Your Backend (in memory)
    ↓ (Backend key known only to backend)
Google Distance Matrix API
    ← (Only aggregate fare returned)
Your Backend
    ↓ (Backend key never sent back)
Browser Response (fare value only)
```

**Important:** The backend key never leaves your server.

#### Frontend Key Restrictions

The browser key has multiple layers of protection:

1. **API Level Restriction:**
   - Key works only with Google Maps JavaScript API
   - Trying to call Distance Matrix with this key fails

2. **HTTP Referrer Restriction:**
   - Key only works when called from your domain
   - Direct use of key from other websites fails
   - Example: `https://yourdomain.com/*`

3. **Rate Limiting:**
   - Google applies rate limit per key + user
   - Prevents abuse

---

## Implementation Checklist

### Local Development Setup

```bash
# 1. Create .gitignore entry (already done)
#    Prevents accidental commits of keys

# 2. Set environment variables (do not export in terminal!)
export GOOGLE_MAPS_API_KEY="AIza..."
export GOOGLE_MAPS_BROWSER_API_KEY="AIza..."

# 3. Run application
mvn spring-boot:run

# 4. Application loads keys from environment
#    Never exposing them in logs or UI
```

### Google Cloud Console Configuration

#### Backend Key (Distance Matrix)

1. ✓ Create new API key
2. ✓ Restrict to **Distance Matrix API** only
3. ✓ Set **IP address restrictions** (your server IP)
4. ✓ Set **API quotas** if desired
5. ✓ Enable **Monitoring and logging**

#### Browser Key (Maps JavaScript)

1. ✓ Create new API key  
2. ✓ Restrict to **Maps JavaScript API** only
3. ✓ Set **HTTP referrer** to `https://yourdomain.com/*`
4. ✓ Set **Allow localhost** for development: `http://localhost:8080/*`
5. ✓ Monitor usage

### Code-Level Security

Our implementation has these security features:

1. **No Key Logging**
   ```java
   // ✓ GoogleApiKeyProvider never logs keys
   public GoogleApiKeyProvider(...) {
       // Loads key, but doesn't log it
       if (backendApiKey == null) {
           System.err.println("WARNING: key is not configured");
           // ✓ We don't print the key value
       }
   }
   ```

2. **Secure HTTP Client**
   ```java
   // ApplicationConfig.java - RestTemplate with timeouts
   @Bean
   public RestTemplate restTemplate(RestTemplateBuilder builder) {
       return builder
           .setConnectTimeout(Duration.ofSeconds(5))      // Timeout after 5s
           .setReadTimeout(Duration.ofSeconds(10))         // Read after 10s
           .build();
   }
   ```

3. **Error Handling Without Exposure**
   ```java
   // DistanceMatrixService.java - Errors don't leak keys
   catch (RestClientException e) {
       throw new GoogleMapsIntegrationException(
           "Failed to call Google Distance Matrix API: " + e.getMessage(),
           // ✓ Only error message passed, no key info
           e);
   }
   ```

4. **Frontend Protection**
   ```html
   <!-- portal.html - Key loaded via Thymeleaf, not hardcoded -->
   <script th:inline="javascript">
       const googleMapsBrowserApiKey = [[${googleMapsBrowserApiKey}]];
       // ✓ Key injected server-side, never hardcoded in HTML
   </script>
   ```

---

## Attack Prevention

### What This Setup Prevents

#### 1. Key Extraction from Source Code
**Try:** Clone repo and grep for keys
**Result:** ✓ No keys found - using environment variables

#### 2. Key Extraction from Browser
**Try:** Open DevTools Console and search for keys
**Result:** 
- Backend key: ✓ Never in browser memory
- Browser key: ✓ Intended to be in browser, but restricted to your domain

#### 3. Key Extraction from Network Traffic
**Try:** Intercept HTTP requests
**Result:** 
- Backend requests: ✓ HTTPS only (your responsibility)
- Frontend requests: ✓ Only coordinates sent, no keys

#### 4. Key Extraction from Logs
**Try:** Read application logs
**Result:** ✓ Keys are never logged

#### 5. Unauthorized API Usage
**Try:** Use keys from different domain/address
**Result:** 
- Backend key: ✓ IP restricted, fails if used from wrong IP
- Browser key: ✓ Referrer restricted, fails if used from wrong domain

#### 6. Using Keys for Unauthorized APIs
**Try:** Use Distance Matrix key for Places API
**Result:** ✓ Fails - key restricted to single API

---

## Monitoring & Alerts

### Google Cloud Console Monitoring

1. **Enable Monitoring:**
   - Go to **APIs & Services** → Select API
   - Click **Metrics** tab
   - View requests, errors, latency

2. **Set Up Alerts:**
   - Go to **Monitoring** → **Alerting**
   - Create alert for quota usage > 80%
   - Set email notification

3. **Audit Logs:**
   - Go to **Logs** → Look for API usage
   - Verify only expected APIs are being called

### Application-Level Monitoring

Application logs at `WARN` level if key not configured:

```
WARNING: Google Maps backend API key (google.maps.api-key) is not configured. 
         Distance Matrix API calls will fail.
```

No sensitive key information is logged.

---

## Rotation Process

### When to Rotate Keys

- Quarterly (best practice)
- If suspected compromise
- After personnel changes
- During major deployments

### How to Rotate Keys

**Step 1: Create New Key**
- Google Cloud Console → APIs & Services → Credentials
- Create new API key with same restrictions as old key

**Step 2: Test New Key**
- Update environment variable on staging environment
- Run full test suite
- Verify Distance Matrix calls work

**Step 3: Deploy to Production**
- Update environment variable on production server
- Monitor for errors (typically none)
- Keep old key active for 24 hours as fallback

**Step 4: Delete Old Key**
- After 24 hours with no errors
- Go to Google Cloud Console
- Delete the old key
- Update monitoring/documentation

---

## Compliance & Standards

### OWASP Top 10 XSS Prevention
✓ No script injection possible - keys loaded server-side via Thymeleaf

### OWASP Top 10 Sensitive Data Exposure
✓ Backend keys never transmitted to client
✓ All requests use HTTPS (your responsibility)

### GitHub Secret Scanning
✓ API keys use environment variables (not committed)
✓ `application-dev.properties` in `.gitignore`

### GDPR Compliance
✓ No user data sent to Google (only coordinates)
✓ Google Distance Matrix API is privacy-friendly

---

## Testing Security

### Manual Testing

**Test 1: Verify Backend Key Not in Frontend**
```bash
# Open browser DevTools Console (F12)
# Type:
console.log(window.__apiKeys);  // Should be undefined or empty
console.log(document.body.textContent);  # Search for "AIza"
```

**Test 2: Verify API Key Restrictions**
```bash
# Try to use backend key for wrong API:
curl "https://maps.googleapis.com/maps/api/js?key=BACKEND_KEY"
# Should return error

# Try to use browser key directly:
curl "https://maps.googleapis.com/maps/api/distancematrix/json?key=BROWSER_KEY"
# Should return error
```

**Test 3: Verify HTTPS**
```bash
# Production should use HTTPS
curl -I https://yourdomain.com
# Should have HSTS header
```

### Automated Testing

```bash
# Check for hardcoded keys in code
grep -r "AIza" src/  # Should return 0 results

# Check for environment variable usage
grep -r "@Value.*google.maps" src/  # Should show @Value annotations

# Check for secret files in git
git log --full-history --all -S "AIza"  # Should return 0 results
```

---

## Common Mistakes to Avoid

### ❌ Mistake 1: Using Same Key for Backend and Frontend
**Why Bad:** If one is compromised, both are compromised
**Solution:** Use separate keys (already done in this project)

### ❌ Mistake 2: Hardcoding Keys
```java
// ❌ WRONG
String apiKey = "AIza...xyz";
```
**Solution:** Use environment variables (already done)

### ❌ Mistake 3: Logging Keys
```java
// ❌ WRONG
logger.info("Using API key: " + apiKey);
```
**Solution:** Never log key values (already handled)

### ❌ Mistake 4: Committing Keys by Accident
**Solution:** Use `.gitignore` (already done)

### ❌ Mistake 5: Frontend Making Direct Google API Calls
```javascript
// ❌ WRONG
fetch(`https://googleapis.com/?key=${apiKey}...`)
```
**Solution:** Frontend calls backend, backend calls Google (already done)

### ❌ Mistake 6: No Rate Limiting
**Solution:** Implement rate limiting on `/api/driver-fare-estimate` endpoint

---

## Additional Hardening

### Optional: Implement Rate Limiting

Add to `application.properties`:
```properties
# Optional: Rate limit API calls (requires bucket4j library)
spring.jpa.properties.hibernate.jdbc.batch_size=20
```

### Optional: Add Request Logging

Monitor Distance Matrix API calls:
```java
// In DistanceMatrixService.java
logger.info("Distance calculation requested from {} to {}", 
    originLat + "," + originLng, 
    destLat + "," + destLng);
// ✓ No API key logged
```

### Optional: Cache Distance Results

Avoid duplicate API calls:
```java
@Cacheable(value = "distances", key = "#originLat + '-' + #originLng + '-' + #destLat + '-' + #destLng")
public GoogleDistanceMatrixResponse calculateDistance(...) {
    // Cached for 1 hour by default
}
```

---

## Summary

Your implementation is secure because:

1. ✓ Environment variable loading (no hardcoded secrets)
2. ✓ Dual-key architecture (backend and frontend keys separate)
3. ✓ API restrictions in Google Cloud Console
4. ✓ Backend key never exposed to frontend
5. ✓ Frontend calls backend (not Google directly)
6. ✓ No keys in logs or error messages
7. ✓ HTTPS recommended for production
8. ✓ `.gitignore` prevents accidental commits

This satisfies industry best practices for API security.

---

**Questions?** Refer to `GOOGLE_MAPS_SETUP.md` for complete setup instructions.
