# Pre-Launch Checklist

## ✅ Before Running the Application

### System Requirements
- [ ] Java 21+ installed (`java -version`)
- [ ] Maven 3.8+ installed (`mvn --version`)
- [ ] MySQL 8.0+ installed and running on localhost:3306
- [ ] Port 8080 available (or willing to use different port)
- [ ] At least 2GB RAM available

### Database Setup
- [ ] MySQL server is running
- [ ] Database `nearby_accommodation_finder` exists
  ```sql
  CREATE DATABASE nearby_accommodation_finder;
  ```
- [ ] MySQL root user configured (default: no password)

### Google Maps Integration (Optional but Recommended)
- [ ] Google Cloud Project created
- [ ] Maps JavaScript API enabled
- [ ] Distance Matrix API enabled
- [ ] Backend API Key created and restricted to Distance Matrix API
- [ ] Browser API Key created and restricted to Maps JavaScript API
- [ ] Browser API Key has HTTP referrer restrictions configured

### Environment Variables Set
- [ ] `GOOGLE_MAPS_API_KEY` set to backend key (or leave empty for demo)
- [ ] `GOOGLE_MAPS_BROWSER_API_KEY` set to browser key (or leave empty for demo)
- [ ] `DB_URL` set (default: jdbc:mysql://localhost:3306/nearby_accommodation_finder)
- [ ] `DB_USERNAME` set (default: root)
- [ ] `DB_PASSWORD` set (default: empty)

**How to verify:**
```bash
# Windows
echo %GOOGLE_MAPS_API_KEY%

# Linux/Mac
echo $GOOGLE_MAPS_API_KEY
```

---

## 🚀 Quick Start Commands

### Windows (Command Prompt)

```cmd
REM Set API Keys (if you have them)
setx GOOGLE_MAPS_API_KEY "your-backend-key"
setx GOOGLE_MAPS_BROWSER_API_KEY "your-browser-key"

REM Navigate to project
cd "d:\IQ 000000.01\Accomodation system"

REM Run application
mvn clean install
mvn spring-boot:run
```

### Windows (PowerShell)

```powershell
# Set API Keys
[System.Environment]::SetEnvironmentVariable("GOOGLE_MAPS_API_KEY", "your-backend-key", "User")
[System.Environment]::SetEnvironmentVariable("GOOGLE_MAPS_BROWSER_API_KEY", "your-browser-key", "User")

# Close and reopen PowerShell, then:

cd "d:\IQ 000000.01\Accomodation system"
mvn clean install
mvn spring-boot:run
```

### Linux/Mac

```bash
# Set API Keys (temporary - session only)
export GOOGLE_MAPS_API_KEY="your-backend-key"
export GOOGLE_MAPS_BROWSER_API_KEY="your-browser-key"

# Or add to ~/.bashrc for permanent (reload after editing)
echo 'export GOOGLE_MAPS_API_KEY="your-backend-key"' >> ~/.bashrc
source ~/.bashrc

# Navigate and run
cd "d/IQ 000000.01/Accomodation system"
mvn clean install
mvn spring-boot:run
```

---

## ⏱️ Expected Startup Time

| Phase | Time | What's Happening |
|-------|------|------------------|
| Maven Build | 30-60s | Downloading dependencies, compiling code |
| Spring Initialization | 10-20s | Loading configuration, initializing beans |
| Tomcat Startup | 5s | Starting web server |
| **Total** | **45-85s** | Application ready to use |

---

## 🎯 After Application Starts

### 1. Verify Startup Success

Look for this in console:
```
Tomcat started on port(s): 8080 (http)
Application 'nearby-accommodation-finder' is running!
```

### 2. Open in Browser

```
http://localhost:8080/portal
```

### 3. Test Basic Features

- [ ] Portal page loads with map
- [ ] Map shows center (Dar es Salaam)
- [ ] "Use My Location" button is visible
- [ ] "I need a driver" toggle is visible (if you scroll down)
- [ ] No JavaScript errors in browser console (F12)

### 4. Test with Google Maps (Optional)

If you set API keys:
- [ ] Click "Use My Location" button
- [ ] Allow browser location access
- [ ] Map centers on your location
- [ ] Toggle "I need a driver" switch
- [ ] Select a property from the list
- [ ] Fare estimate appears within 2 seconds

---

## 📊 Troubleshooting Quick Reference

| Issue | Cause | Solution |
|-------|-------|----------|
| Port 8080 already in use | Another app on port 8080 | Kill process or use different port |
| MySQL connection failed | MySQL not running | Start MySQL service |
| Database doesn't exist | Not created | Run: `CREATE DATABASE nearby_accommodation_finder;` |
| Map doesn't show | API key not set | Set GOOGLE_MAPS_BROWSER_API_KEY environment variable |
| Fare calculation fails | Backend API key not set | Set GOOGLE_MAPS_API_KEY environment variable |
| Application won't start | Java version wrong | Install Java 21+ |
| Slow startup | First run, downloading deps | Wait 1-2 minutes, subsequent runs are faster |

---

## 📁 Project Structure Quick Reference

```
d:\IQ 000000.01\Accomodation system\
├── src/main/java/              Java source code
│   ├── controller/             REST endpoints
│   ├── service/                Business logic (Distance Matrix API here)
│   ├── entity/                 Database models
│   ├── repository/             Database queries
│   └── utility/                Helper classes (Google API Key loading)
├── src/main/resources/         Configuration files
│   ├── application.properties   Main config
│   └── templates/              HTML pages
├── target/                     Compiled code
├── pom.xml                     Maven configuration
├── HOW_TO_RUN.md              ← Start here
├── GOOGLE_MAPS_SETUP.md       ← For API keys
└── IMPLEMENTATION_SUMMARY.md  ← For overview
```

---

## 🔄 Typical Development Workflow

### First Run (Setup)
```bash
# 1. Set environment variables (Windows/Linux/Mac)
# 2. Navigate to project directory
# 3. Run: mvn clean install && mvn spring-boot:run
# 4. Wait for "Tomcat started" message
# 5. Open http://localhost:8080/portal
```

### Subsequent Runs (Faster)
```bash
# Just run:
mvn spring-boot:run

# Should start in ~30 seconds
```

### During Development (with Auto-reload)
```bash
# Spring Boot DevTools auto-reloads on file changes
# Just save files and refresh browser (F5)

# To full restart:
# Ctrl+C to stop
# mvn spring-boot:run to start again
```

---

## 🐛 Enable Debug Mode (If Needed)

### In IDE (IntelliJ)
1. Run → Edit Configurations
2. Add to VM options: `-Dlogging.level.root=DEBUG`
3. Run application
4. Check console for detailed logs

### In Terminal
```bash
mvn spring-boot:run -Dlogging.level.root=DEBUG
```

---

## 🎯 Target Milestones

### ✅ Just Ran Successfully
- [x] Got "Tomcat started on port 8080" message
- [x] Browser shows portal page with map

### ✅ API Keys Configured  
- [x] Set GOOGLE_MAPS_API_KEY environment variable
- [x] Set GOOGLE_MAPS_BROWSER_API_KEY environment variable
- [x] Map displays correctly on portal page
- [x] Driver fare calculation works

### ✅ Running in Production
- [x] All environment variables set via secure means
- [x] Using https:// (not http://)
- [x] Database on separate server
- [x] Application running in Docker/Kubernetes
- [x] Monitoring and logging in place

---

## 📞 Common Questions

**Q: Can I run this without Google API keys?**
A: Yes! The application will start and run. Map display and fare calculation won't work, but you can still browse accommodations.

**Q: How do I change the port from 8080?**
A: Add to run command: `--server.port=8081`
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

**Q: Can I use a different database?**
A: Yes, PostgreSQL, SQL Server, etc. Update DB_URL environment variable and database driver in pom.xml.

**Q: How do I see database queries?**
A: Enable debug logging (see section above)

**Q: Is it normal for the first build to take a long time?**
A: Yes! Maven downloads all dependencies (~200MB) first time. Subsequent builds are much faster.

---

## 📚 Documentation Index

| Document | Purpose | When to Read |
|----------|---------|--------------|
| **HOW_TO_RUN.md** | This document | Before running |
| **GOOGLE_MAPS_SETUP.md** | Get and configure API keys | When setting up Maps |
| **GOOGLE_API_SECURITY.md** | Understand security model | For security details |
| **ENVIRONMENT_VARIABLES.md** | Configure all env vars | For detailed config |
| **IMPLEMENTATION_SUMMARY.md** | See what was built | For feature overview |

---

## ✨ Ready to Launch? Here's What to Do:

```
1. Run: mvn clean install && mvn spring-boot:run
2. Wait for: "Tomcat started on port(s): 8080"
3. Open: http://localhost:8080/portal
4. Enjoy! 🎉
```

**That's it!** Your application is now running.

---

**Last Updated:** May 2026  
**Status:** Ready to Deploy ✅
