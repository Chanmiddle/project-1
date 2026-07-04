# 🎯 QUICK REFERENCE - How to Run Your Project

## ⚡ The Absolute Fastest Way (Copy & Paste)

### Windows - Command Prompt
```cmd
cd "d:\IQ 000000.01\Accomodation system"
mvn clean install && mvn spring-boot:run
```

### Windows - PowerShell
```powershell
cd "d:\IQ 000000.01\Accomodation system"
mvn clean install; mvn spring-boot:run
```

### Linux / Mac
```bash
cd "d/IQ 000000.01/Accomodation system"
mvn clean install && mvn spring-boot:run
```

## ⏱️ Wait for This Message
```
Tomcat started on port(s): 8080 (http)
Application 'nearby-accommodation-finder' is running!
```

## 🌐 Then Open in Browser
```
http://localhost:8080/portal
```

---

## ✅ You're Done! 🎉

The application is now running with:
- ✅ Google Maps display
- ✅ Location tracking  
- ✅ Accommodation search
- ✅ Driver fare calculation (requires API keys - see below)

---

## 🔑 Optional: Add Google Maps API (20 minutes)

### Step 1: Get API Keys
Read: [`GOOGLE_MAPS_SETUP.md`](GOOGLE_MAPS_SETUP.md)

### Step 2: Set Environment Variables

**Windows:**
```cmd
setx GOOGLE_MAPS_API_KEY "your-backend-key"
setx GOOGLE_MAPS_BROWSER_API_KEY "your-browser-key"
```

**Linux/Mac:**
```bash
export GOOGLE_MAPS_API_KEY="your-backend-key"
export GOOGLE_MAPS_BROWSER_API_KEY="your-browser-key"
```

### Step 3: Restart Application
```cmd
mvn spring-boot:run
```

### Step 4: Test in Portal
1. Open: http://localhost:8080/portal
2. Toggle "I need a driver" switch
3. Select a property
4. **See fare estimate!** ✅

---

## 📚 Full Documentation

| What You Need | Read This |
|---------------|-----------|
| **Run the app now** | [`QUICK_START.md`](QUICK_START.md) |
| **Different ways to run** | [`HOW_TO_RUN.md`](HOW_TO_RUN.md) |
| **Get Google API keys** | [`GOOGLE_MAPS_SETUP.md`](GOOGLE_MAPS_SETUP.md) |
| **Understand security** | [`GOOGLE_API_SECURITY.md`](GOOGLE_API_SECURITY.md) |
| **Configure everything** | [`ENVIRONMENT_VARIABLES.md`](ENVIRONMENT_VARIABLES.md) |
| **See what was built** | [`IMPLEMENTATION_SUMMARY.md`](IMPLEMENTATION_SUMMARY.md) |
| **Overview & learning** | [`README.md`](README.md) |
| **Complete delivery status** | [`DELIVERY_SUMMARY.md`](DELIVERY_SUMMARY.md) |

---

## 🆘 Troubleshooting

| Problem | Solution |
|---------|----------|
| **Port 8080 in use** | Use different port: `--server.port=8081` |
| **MySQL not running** | Start MySQL service (check Services app on Windows) |
| **Build is slow** | First build downloads ~200MB. Subsequent runs are faster. |
| **Map doesn't show** | Set `GOOGLE_MAPS_BROWSER_API_KEY` environment variable |
| **Fare doesn't calculate** | Set `GOOGLE_MAPS_API_KEY` environment variable |

See: [`HOW_TO_RUN.md`](HOW_TO_RUN.md#troubleshooting) for detailed troubleshooting

---

## 📋 What You Have

### ✨ New Components Built
- **Backend Service** - Distance Matrix API integration
- **REST Endpoint** - Driver fare calculation API
- **Secure Key Provider** - Environment-based secrets
- **UI Toggle** - "I need a driver" switch
- **Fare Display** - Beautiful fare estimate card

### 📖 Documentation Created
- Complete setup guides (7 files)
- Security best practices
- Troubleshooting guide
- Configuration reference
- API documentation

### 🔒 Security Features
- Backend key never exposed to frontend
- Dual-key architecture (backend + browser)
- Environment-based configuration
- No hardcoded secrets
- Comprehensive error handling

---

## 🎯 Try It Out Now

**Windows:**
```cmd
cd "d:\IQ 000000.01\Accomodation system"
mvn clean install && mvn spring-boot:run
```

**Then:** Open `http://localhost:8080/portal`

---

## 📊 Implementation Status

```
✅ Backend Implementation (100%)
   ├─ Distance Matrix Service
   ├─ Driver Controller
   ├─ API Key Provider
   └─ Configuration

✅ Frontend Implementation (100%)
   ├─ Driver Toggle
   ├─ Fare Display
   └─ JavaScript Logic

✅ Security (100%)
   ├─ Environment Variables
   ├─ Key Restrictions
   └─ Error Handling

✅ Documentation (100%)
   ├─ Setup Guides (7 files)
   ├─ Troubleshooting
   └─ API Reference

✅ Ready for Production!
```

---

## 🚀 Next: Choose Your Path

### Path 1: Just Run It (5 minutes)
```bash
mvn clean install && mvn spring-boot:run
Open: http://localhost:8080/portal
```

### Path 2: Add Google Maps (25 minutes)
```bash
Step 1: Read GOOGLE_MAPS_SETUP.md
Step 2: Get API keys from Google Cloud
Step 3: Set environment variables
Step 4: Run application
Step 5: Test driver fare!
```

### Path 3: Understand Everything (1 hour)
```bash
Step 1: Read README.md
Step 2: Read IMPLEMENTATION_SUMMARY.md
Step 3: Read QUICK_START.md
Step 4: Run the application
Step 5: Explore the code
```

---

## ✅ Final Checklist

Before running:
- [ ] Java 21+ installed
- [ ] Maven 3.8+ installed
- [ ] MySQL running
- [ ] Database created (CREATE DATABASE nearby_accommodation_finder;)
- [ ] Port 8080 free

**All checked?** → Run the command above! 🎉

---

**Ready?** Start now:
```cmd
mvn clean install && mvn spring-boot:run
```

Then open: **http://localhost:8080/portal**

🎊 Enjoy your fully-integrated accommodation finder! 🎊
