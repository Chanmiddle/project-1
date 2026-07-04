# How to Run the Accommodation Finder Project

## Quick Start (5 minutes)

### Prerequisites

1. **Java 21** installed
   ```bash
   java -version
   # Should output: Java version 21.x.x
   ```

2. **Maven 3.8+** installed
   ```bash
   mvn --version
   # Should output: Apache Maven 3.8+
   ```

3. **MySQL 8.0+** installed and running locally
   - Default: localhost:3306
   - username: `root`
   - password: (empty or your password)

4. **Google API Keys** (optional, but required for driver fare feature)
   - See `GOOGLE_MAPS_SETUP.md` to get keys
   - Set as environment variables (see below)

---

## Running the Application

### Option 1: Using Maven (Recommended for Development)

**Step 1: Set Environment Variables**

**Windows (Command Prompt):**
```cmd
setx GOOGLE_MAPS_API_KEY "your-backend-api-key"
setx GOOGLE_MAPS_BROWSER_API_KEY "your-browser-api-key"
```

**Windows (PowerShell):**
```powershell
[System.Environment]::SetEnvironmentVariable("GOOGLE_MAPS_API_KEY", "your-backend-api-key", "User")
[System.Environment]::SetEnvironmentVariable("GOOGLE_MAPS_BROWSER_API_KEY", "your-browser-api-key", "User")
```

**Linux/Mac:**
```bash
export GOOGLE_MAPS_API_KEY="your-backend-api-key"
export GOOGLE_MAPS_BROWSER_API_KEY="your-browser-api-key"
```

**Step 2: Navigate to Project Directory**

```bash
cd "d:\IQ 000000.01\Accomodation system"
```

**Step 3: Run the Application**

```bash
mvn clean install
mvn spring-boot:run
```

Or all in one command:
```bash
mvn clean install && mvn spring-boot:run
```

**Step 4: Wait for Startup**

Look for this message in the console:
```
Tomcat started on port(s): 8080 (http)
Application 'nearby-accommodation-finder' is running!
```

**Step 5: Open in Browser**

```
http://localhost:8080/portal
```

---

### Option 2: Using IntelliJ IDEA (Easiest for Development)

**Step 1: Set Environment Variables (Same as Option 1)**

**Step 2: Open Project in IntelliJ**

1. Open IntelliJ IDEA
2. Click **File** → **Open**
3. Navigate to: `d:\IQ 000000.01\Accomodation system`
4. Click **OK**
5. IntelliJ will auto-detect it's a Maven project

**Step 3: Configure SDK**

1. Go to **File** → **Project Structure**
2. Click **Project** in left panel
3. Set **SDK** to Java 21
4. Click **OK**

**Step 4: Run the Application**

**Option A: Using Run Button**
1. Open `NearbyAccommodationFinderApplication.java`
2. Click the green **Play ▶** button next to the class name
3. Select **Run 'NearbyAccommodationFinderApplication'**

**Option B: Using Maven**
1. Right-click on project root in Project Explorer
2. Click **Run** → **Run Maven Goals**
3. Type: `clean install && spring-boot:run`
4. Click **OK**

**Option C: Using Run Configuration**
1. Click **Run** → **Edit Configurations**
2. Click **+** → **Maven**
3. Name: "Run App"
4. Command line: `clean install spring-boot:run`
5. Click **OK**
6. Press **Shift+F10** to run (or click Run button)

**Step 5: Open in Browser**

```
http://localhost:8080/portal
```

---

### Option 3: Using Eclipse

**Step 1: Set Environment Variables (Same as Option 1)**

**Step 2: Import Project**

1. Open Eclipse
2. **File** → **Import**
3. Select **Existing Maven Projects**
4. Click **Browse**
5. Navigate to: `d:\IQ 000000.01\Accomodation system`
6. Click **Finish**

**Step 3: Run the Application**

1. Right-click on project
2. **Run As** → **Maven Build...**
3. Goals: `spring-boot:run`
4. Click **Run**

**Step 4: Open in Browser**

```
http://localhost:8080/portal
```

---

### Option 4: Using Docker

**Step 1: Build Docker Image**

```bash
# From project root directory
docker build -t accommodation-finder:latest .
```

**Step 2: Run Docker Container**

```bash
docker run -d \
  --name accommodation-app \
  -p 8080:8080 \
  -e GOOGLE_MAPS_API_KEY="your-backend-api-key" \
  -e GOOGLE_MAPS_BROWSER_API_KEY="your-browser-api-key" \
  -e DB_URL="jdbc:mysql://host.docker.internal:3306/nearby_accommodation_finder" \
  -e DB_USERNAME="root" \
  -e DB_PASSWORD="" \
  accommodation-finder:latest
```

**Step 3: Verify Running**

```bash
docker logs accommodation-app
# Should show startup messages
```

**Step 4: Open in Browser**

```
http://localhost:8080/portal
```

---

### Option 5: Using Docker Compose

**Step 1: Create `Dockerfile` (if not exists)**

```dockerfile
FROM maven:3.8-eclipse-temurin-21 AS builder
WORKDIR /build
COPY . .
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=builder /build/target/nearby-accommodation-finder-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Step 2: Create `docker-compose.yml`**

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: accommodation-mysql
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: nearby_accommodation_finder
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      timeout: 20s
      retries: 10

  app:
    build: .
    container_name: accommodation-app
    ports:
      - "8080:8080"
    environment:
      GOOGLE_MAPS_API_KEY: ${GOOGLE_MAPS_API_KEY}
      GOOGLE_MAPS_BROWSER_API_KEY: ${GOOGLE_MAPS_BROWSER_API_KEY}
      DB_URL: jdbc:mysql://mysql:3306/nearby_accommodation_finder
      DB_USERNAME: root
      DB_PASSWORD: root
      TRANSPORT_FARE_BASE_TZS: 3000
      TRANSPORT_FARE_PER_KM_TZS: 1200
    depends_on:
      mysql:
        condition: service_healthy

volumes:
  mysql_data:
```

**Step 3: Create `.env` file**

```
GOOGLE_MAPS_API_KEY=your-backend-api-key
GOOGLE_MAPS_BROWSER_API_KEY=your-browser-api-key
```

**Step 4: Run with Docker Compose**

```bash
docker-compose up
```

**Step 5: Open in Browser**

```
http://localhost:8080/portal
```

---

## Verify Application is Running

### 1. Check in Browser

Open: `http://localhost:8080/portal`

You should see:
- Navigation bar with "Nearby Accommodation Finder"
- Map in the center
- Search radius selector (5, 10, 20, 50, 100 km)
- "Use My Location" button
- Alert asking for location permission

### 2. Check in Terminal/Console

Look for messages like:
```
Tomcat started on port(s): 8080 (http) with context path ''
Application 'nearby-accommodation-finder' is running!
```

### 3. Test API Endpoints

**In Browser Console (F12):**

```bash
# Test portal endpoint
curl http://localhost:8080/portal

# Test API (requires accommodations in database)
curl "http://localhost:8080/api/accommodations/nearby?latitude=6.7924&longitude=-39.2083&radiusKm=20"
```

---

## Configuration for Different Scenarios

### Development Setup (Local)

**application.properties** (already configured):
```properties
server.port=8080
spring.jpa.hibernate.ddl-auto=validate
```

**Environment Variables:**
```bash
# Windows
setx GOOGLE_MAPS_API_KEY "AIza..."
setx DB_URL "jdbc:mysql://localhost:3306/nearby_accommodation_finder"
setx DB_USERNAME "root"

# Linux/Mac
export GOOGLE_MAPS_API_KEY="AIza..."
export DB_URL="jdbc:mysql://localhost:3306/nearby_accommodation_finder"
export DB_USERNAME="root"
```

### Testing Setup

**Create `application-test.properties`:**
```properties
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=create-drop
```

**Run Tests:**
```bash
mvn test
```

### Production Setup

**Use environment variables ONLY:**
```bash
export GOOGLE_MAPS_API_KEY="production-key"
export GOOGLE_MAPS_BROWSER_API_KEY="production-key"
export DB_URL="jdbc:mysql://prod-db-server:3306/db"
export DB_USERNAME="prod_user"
export DB_PASSWORD="secure_password"
export TRANSPORT_FARE_BASE_TZS=3000
export TRANSPORT_FARE_PER_KM_TZS=1200
```

---

## Common Issues & Solutions

### Issue 1: "Port 8080 already in use"

**Error Message:**
```
Address already in use: bind
```

**Solution A: Stop the process using port 8080**

**Windows:**
```bash
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

**Linux/Mac:**
```bash
lsof -i :8080
kill -9 <PID>
```

**Solution B: Use different port**

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

---

### Issue 2: "Could not find driver class 'com.mysql.cj.jdbc.Driver'"

**Error Message:**
```
ClassNotFoundException: com.mysql.cj.jdbc.Driver
```

**Causes:**
1. MySQL is not running
2. MySQL JDBC driver not downloaded

**Solution:**

**Step 1: Verify MySQL is Running**

```bash
# Windows
Services.msc → Find MySQL → Check Status

# Linux
sudo service mysql status

# Mac
brew services list | grep mysql
```

**Step 2: Clean and Rebuild**

```bash
mvn clean install -U
```

---

### Issue 3: "Access denied for user 'root'@'localhost'"

**Error Message:**
```
Access denied for user 'root'@'localhost'
```

**Causes:**
1. MySQL root password not matching environment variable
2. DB_USERNAME or DB_PASSWORD not set correctly

**Solution:**

```bash
# Verify your MySQL root password
# Set correct environment variables

# Windows
setx DB_USERNAME "root"
setx DB_PASSWORD "your_mysql_password"

# Linux/Mac
export DB_USERNAME="root"
export DB_PASSWORD="your_mysql_password"

# Restart application
mvn spring-boot:run
```

---

### Issue 4: Database "nearby_accommodation_finder" doesn't exist

**Error Message:**
```
Unknown database 'nearby_accommodation_finder'
```

**Solution: Create the database**

```sql
-- Connect to MySQL first
mysql -u root -p

-- Create database
CREATE DATABASE nearby_accommodation_finder;

-- Verify
SHOW DATABASES;
```

---

### Issue 5: "Map not showing on portal page"

**Causes:**
1. Google Maps API key not set
2. Browser API key not configured
3. Maps JavaScript API not enabled

**Solution:**

1. Verify environment variable is set:
   ```bash
   echo %GOOGLE_MAPS_BROWSER_API_KEY%  # Windows
   echo $GOOGLE_MAPS_BROWSER_API_KEY   # Linux/Mac
   ```

2. Check browser console (F12) for errors

3. Follow `GOOGLE_MAPS_SETUP.md` to enable Maps JavaScript API

---

### Issue 6: "This API project is not authorized to use this API"

**Cause:** Maps JavaScript API not enabled in Google Cloud Console

**Solution:**
1. Go to Google Cloud Console
2. APIs & Services → Library
3. Search for "Maps JavaScript API"
4. Click → **ENABLE**

---

## Performance Tips

### 1. Build Faster

```bash
# Skip tests during build
mvn clean install -DskipTests

# Skip javadoc
mvn clean install -DskipTests -Dspeed=true
```

### 2. Run Faster in IDE

Use Spring Boot DevTools for hot reload:

Already included in `pom.xml`. Application will reload when you save files.

### 3. Debug Issues

```bash
# Run with verbose logging
mvn spring-boot:run -Dlogging.level.root=DEBUG

# Or in IDE:
# Run → Edit Configurations → VM options: -Dlogging.level.root=DEBUG
```

---

## Testing in Browser After Startup

### Test 1: Access Portal Page

```
http://localhost:8080/portal
```

Expected: Portal page loads with map and search controls

### Test 2: Check Admin Dashboard

```
http://localhost:8080/admin/dashboard
```

Expected: Admin dashboard page loads

### Test 3: API Health Check

```bash
curl -i http://localhost:8080/portal
```

Expected: HTTP 200 status code

### Test 4: API Endpoint (if database has data)

```bash
curl "http://localhost:8080/api/accommodations/nearby?latitude=6.7924&longitude=-39.2083&radiusKm=20&limit=10"
```

Expected: JSON array of accommodations (or empty if no data in database)

---

## Stopping the Application

### Option 1: Maven Running in Terminal

```bash
Press Ctrl+C
```

### Option 2: IntelliJ IDEA

1. Click the **Stop** ⏹ button in the Run panel
2. Or press **Ctrl+F2**

### Option 3: Eclipse

1. Click the **Stop** ⏹ button in the Console panel

### Option 4: Docker

```bash
docker stop accommodation-app
```

---

## Next Steps After Running

### 1. Test the Application

1. Open `http://localhost:8080/portal`
2. Click "Allow" when browser asks for location permission
3. Map should center on your location
4. See nearby accommodations (if database has data)

### 2. Get Google API Keys

Follow `GOOGLE_MAPS_SETUP.md` to:
1. Create Google Cloud project
2. Get API keys
3. Set environment variables
4. Test driver fare calculation

### 3. Load Sample Data

If database is empty, add sample accommodations:

```sql
INSERT INTO accommodation (accommodation_name, accommodation_type, street_address, district, region, latitude, longitude, contact_phone, description)
VALUES 
('Hotel Tanzania', 'HOTEL', '123 Main St', 'Dar es Salaam', 'Dar es Salaam', -6.7924, 39.2083, '+255 123 456 789', 'Luxury hotel in city center'),
('Guest House Serena', 'GUEST_HOUSE', '456 Beach Rd', 'Dar es Salaam', 'Dar es Salaam', -6.8100, 39.2400, '+255 987 654 321', 'Comfortable guest house near beach');
```

### 4. Create Sample Rooms

```sql
INSERT INTO room (room_name, room_type, description, capacity_adults, capacity_children, price_tzs, availability_status, accommodation_id)
VALUES 
('Deluxe Suite', 'SUITE', 'Spacious suite with ocean view', 2, 1, 250000, 'AVAILABLE', 1),
('Standard Room', 'STANDARD', 'Comfortable standard room', 2, 0, 150000, 'AVAILABLE', 1),
('Basic Room', 'BASIC', 'Simple and clean room', 1, 0, 75000, 'AVAILABLE', 2);
```

---

## Summary - Quick Command Reference

**Windows Setup:**
```cmd
REM Set environment variables
setx GOOGLE_MAPS_API_KEY "your-key-here"
setx GOOGLE_MAPS_BROWSER_API_KEY "your-key-here"

REM Navigate to project
cd "d:\IQ 000000.01\Accomodation system"

REM Run application
mvn clean install && mvn spring-boot:run
```

**Linux/Mac Setup:**
```bash
# Set environment variables
export GOOGLE_MAPS_API_KEY="your-key-here"
export GOOGLE_MAPS_BROWSER_API_KEY="your-key-here"

# Navigate to project
cd "d/IQ 000000.01/Accomodation system"

# Run application
mvn clean install && mvn spring-boot:run
```

**Access Application:**
```
Browser: http://localhost:8080/portal
```

---

## Getting Help

1. **Application won't start?** → Check "Common Issues & Solutions" above
2. **Need Google API keys?** → Read `GOOGLE_MAPS_SETUP.md`
3. **Security questions?** → Read `GOOGLE_API_SECURITY.md`
4. **Configuration help?** → Read `ENVIRONMENT_VARIABLES.md`
5. **General overview?** → Read `IMPLEMENTATION_SUMMARY.md`

---

**Version:** 1.0  
**Last Updated:** May 2026  
**Java Version Required:** 21+  
**Spring Boot Version:** 3.3.5
