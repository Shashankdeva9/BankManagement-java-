# 🚀 Complete Deployment Guide - Banking Management System

## 📋 Prerequisites Check

Before deployment, ensure you have:
- ✅ JDK 11 or higher installed
- ✅ Maven installed
- ✅ MySQL installed and running
- ✅ Database setup completed (schema + sample data)

## 🎯 Three Deployment Options

Choose the option that works best for you:

---

## 🟢 **OPTION 1: Embedded Tomcat (EASIEST - RECOMMENDED)**

### This option doesn't require installing Tomcat separately!

### Step 1: Update Dependencies
```powershell
cd "C:\Users\dell\Desktop\bank management java app"
mvn clean package
```

### Step 2: Run the Embedded Server
```powershell
mvn exec:java -Dexec.mainClass="com.bankingsystem.EmbeddedServer"
```

**OR** compile and run directly:
```powershell
mvn clean compile
java -cp "target/classes;%USERPROFILE%\.m2\repository\*" com.bankingsystem.EmbeddedServer
```

### Step 3: Access the Application
Open your browser and go to:
```
http://localhost:8080/banking-system
```

### Step 4: Login
Use these credentials:
- **Admin:** `admin` / `admin123`
- **User:** `john_doe` / `user123`

### To Stop:
Press `Ctrl + C` in the PowerShell window

---

## 🔵 **OPTION 2: Install Apache Tomcat (Traditional Method)**

### Step 1: Download Tomcat

**Method A - Windows Installer (Easier):**
1. Visit: https://tomcat.apache.org/download-90.cgi
2. Download: **"32-bit/64-bit Windows Service Installer"** (apache-tomcat-9.0.xx.exe)
3. Run the installer
4. During installation:
   - Choose installation directory: `C:\Program Files\Apache Software Foundation\Tomcat 9.0`
   - Set administrator username: `admin`
   - Set administrator password: `admin123` (or your choice)
   - Port number: `8080` (default)
   - Click **"Install"**

**Method B - ZIP Version (Portable):**
1. Visit: https://tomcat.apache.org/download-90.cgi
2. Download: **"64-bit Windows zip"** (apache-tomcat-9.0.xx-windows-x64.zip)
3. Extract to: `C:\tomcat9`
4. Set environment variable (optional):
   ```powershell
   setx CATALINA_HOME "C:\tomcat9"
   ```

### Step 2: Verify Tomcat Installation

**For Installer Version:**
```powershell
# Check if service is running
Get-Service Tomcat9

# Or open in browser
http://localhost:8080
```
You should see the Tomcat welcome page.

**For ZIP Version:**
```powershell
# Navigate to Tomcat directory
cd C:\tomcat9\bin

# Start Tomcat
.\startup.bat

# Test in browser
http://localhost:8080
```

### Step 3: Deploy the Application

**Method A - Use the Deployment Script:**
```powershell
cd "C:\Users\dell\Desktop\bank management java app"
.\deploy-to-tomcat.bat
```
When prompted, enter your Tomcat installation path:
```
C:\Program Files\Apache Software Foundation\Tomcat 9.0
```
OR
```
C:\tomcat9
```

**Method B - Manual Deployment:**
```powershell
# 1. Stop Tomcat (if running)
# For Installer: 
net stop Tomcat9
# For ZIP:
C:\tomcat9\bin\shutdown.bat

# 2. Copy WAR file
copy "target\banking-system.war" "C:\Program Files\Apache Software Foundation\Tomcat 9.0\webapps\"
# OR for ZIP version:
copy "target\banking-system.war" "C:\tomcat9\webapps\"

# 3. Start Tomcat
# For Installer:
net start Tomcat9
# For ZIP:
C:\tomcat9\bin\startup.bat

# 4. Wait 10-20 seconds for deployment
```

### Step 4: Access the Application

Open browser and go to:
```
http://localhost:8080/banking-system
```

### Tomcat Manager (Optional)

Access Tomcat Manager to view deployed applications:
```
http://localhost:8080/manager/html
```
Login with the username/password you set during installation.

---

## 🟡 **OPTION 3: Maven Jetty Plugin (Alternative)**

### Step 1: Add Jetty Plugin to pom.xml

This is already configured! Just run:

```powershell
cd "C:\Users\dell\Desktop\bank management java app"
mvn jetty:run
```

### Step 2: Access the Application
```
http://localhost:8080/banking-system
```

### To Stop:
Press `Ctrl + C`

---

## 📝 Detailed Step-by-Step for OPTION 2 (Tomcat Installation)

### A. Installing Tomcat (Windows Installer Version)

1. **Download**
   - Open browser
   - Go to: https://tomcat.apache.org/download-90.cgi
   - Scroll down to "Binary Distributions" → "Core"
   - Click: **"32-bit/64-bit Windows Service Installer (pgp, sha512)"**
   - Save the `.exe` file to your Downloads folder

2. **Install**
   - Double-click the downloaded `.exe` file
   - Click "Next" on welcome screen
   - Accept the license agreement
   - **Choose Components**: Select all (default)
   - Click "Next"
   
3. **Configuration**
   - **HTTP/1.1 Connector Port**: `8080` (keep default)
   - **Shutdown Port**: `8005` (keep default)
   - **Administrator Login**: 
     - Username: `admin`
     - Password: `admin123` (remember this!)
   - Click "Next"
   
4. **Java Selection**
   - It will auto-detect your JRE
   - If not found, click "Browse" and select your Java installation
   - Example: `C:\Program Files\Java\jdk-11.0.xx`
   - Click "Next"
   
5. **Install Location**
   - Default: `C:\Program Files\Apache Software Foundation\Tomcat 9.0`
   - You can change if needed
   - Click "Install"
   
6. **Finish**
   - Check "Run Apache Tomcat" (optional)
   - Click "Finish"

### B. Verifying Tomcat Installation

```powershell
# Check if Tomcat service is running
Get-Service Tomcat9

# Output should show:
# Status   Name               DisplayName
# ------   ----               -----------
# Running  Tomcat9            Apache Tomcat 9.0 Tomcat9

# Test in browser
start http://localhost:8080
```

You should see:
```
Apache Tomcat/9.0.xx

If you're seeing this, you've successfully installed Tomcat. Congratulations!
```

### C. Deploying Your Application

```powershell
# 1. Navigate to your project
cd "C:\Users\dell\Desktop\bank management java app"

# 2. Ensure WAR file exists
dir target\banking-system.war

# 3. Stop Tomcat service
net stop Tomcat9

# 4. Delete old deployment (if exists)
del "C:\Program Files\Apache Software Foundation\Tomcat 9.0\webapps\banking-system.war"
rmdir /s /q "C:\Program Files\Apache Software Foundation\Tomcat 9.0\webapps\banking-system"

# 5. Copy new WAR file
copy target\banking-system.war "C:\Program Files\Apache Software Foundation\Tomcat 9.0\webapps\"

# 6. Start Tomcat
net start Tomcat9

# 7. Wait for deployment (10-20 seconds)
timeout /t 15

# 8. Open application
start http://localhost:8080/banking-system
```

### D. Understanding Tomcat Directory Structure

```
C:\Program Files\Apache Software Foundation\Tomcat 9.0\
│
├── bin\                    # Executable scripts
│   ├── startup.bat        # Start Tomcat
│   ├── shutdown.bat       # Stop Tomcat
│   └── catalina.bat       # Main script
│
├── conf\                   # Configuration files
│   ├── server.xml         # Server configuration
│   ├── web.xml            # Default web app config
│   └── tomcat-users.xml   # User credentials
│
├── logs\                   # Log files
│   ├── catalina.out       # Main log
│   └── localhost.log      # Local access log
│
├── webapps\               # 🎯 DEPLOYED APPLICATIONS GO HERE
│   ├── banking-system.war      # Your WAR file
│   └── banking-system\         # Auto-extracted folder
│       ├── WEB-INF\
│       ├── css\
│       └── *.jsp files
│
├── work\                   # Temporary files
└── temp\                   # Temporary files
```

### E. Checking Deployment Status

**View Tomcat Logs:**
```powershell
# View deployment logs
type "C:\Program Files\Apache Software Foundation\Tomcat 9.0\logs\catalina.*.log" | more

# Look for lines like:
# INFO [main] org.apache.catalina.startup.HostConfig.deployWAR Deploying web application archive [banking-system.war]
# INFO [main] org.apache.catalina.startup.HostConfig.deployWAR Deployment of web application archive [banking-system.war] has finished in [X] ms
```

**Check if App is Running:**
```powershell
# List deployed applications
start http://localhost:8080/manager/html
# Login with admin/admin123
```

### F. Troubleshooting

**Problem: Port 8080 already in use**
```powershell
# Find what's using port 8080
netstat -ano | findstr :8080

# Kill the process (replace PID with actual number)
taskkill /PID <PID> /F

# Or change Tomcat port in:
# C:\Program Files\Apache Software Foundation\Tomcat 9.0\conf\server.xml
# Change line: <Connector port="8080" ... to another port like 8081
```

**Problem: Database connection error**
```powershell
# Check MySQL is running
Get-Service MySQL*

# Verify database exists
mysql -u root -p -e "SHOW DATABASES LIKE 'banking_system';"

# Check credentials in:
notepad "src\main\resources\db.properties"
```

**Problem: Application doesn't deploy**
```powershell
# Check Tomcat logs for errors
type "C:\Program Files\Apache Software Foundation\Tomcat 9.0\logs\catalina.*.log" | Select-String -Pattern "ERROR"

# Common issues:
# - Missing database
# - Wrong database credentials
# - Port already in use
# - Missing dependencies
```

---

## 🎯 Quick Reference Commands

### Start/Stop Tomcat (Service):
```powershell
net start Tomcat9
net stop Tomcat9
net restart Tomcat9
```

### Start/Stop Tomcat (Manual):
```powershell
# Start
"C:\Program Files\Apache Software Foundation\Tomcat 9.0\bin\startup.bat"

# Stop
"C:\Program Files\Apache Software Foundation\Tomcat 9.0\bin\shutdown.bat"
```

### View Logs:
```powershell
# Real-time log viewing
Get-Content "C:\Program Files\Apache Software Foundation\Tomcat 9.0\logs\catalina.*.log" -Wait -Tail 50
```

### Rebuild and Redeploy:
```powershell
cd "C:\Users\dell\Desktop\bank management java app"
mvn clean package
net stop Tomcat9
copy /Y target\banking-system.war "C:\Program Files\Apache Software Foundation\Tomcat 9.0\webapps\"
net start Tomcat9
```

---

## ✅ Post-Deployment Checklist

After deployment, verify:

1. ✅ Application loads: `http://localhost:8080/banking-system`
2. ✅ Login page appears
3. ✅ Can login with default credentials
4. ✅ User dashboard loads
5. ✅ Can view accounts
6. ✅ Transactions are color-coded (green/red)
7. ✅ Can transfer money
8. ✅ Admin can see deposit requests
9. ✅ Check logs directory exists: `C:\Users\dell\Desktop\bank management java app\logs\`

---

## 🎓 Understanding the Deployment Process

### What Happens When You Deploy:

1. **Copy WAR file** → Tomcat's `webapps/` folder
2. **Tomcat detects** new WAR file
3. **Auto-extracts** WAR to folder: `webapps/banking-system/`
4. **Reads web.xml** to understand servlet mappings
5. **Loads all servlets** (LoginServlet, DashboardServlet, etc.)
6. **Initializes database connection** from db.properties
7. **Application is ready** at: `/banking-system`

### URL Structure:
```
http://localhost:8080/banking-system/login
│         │      │         │            │
│         │      │         │            └─ Servlet mapping
│         │      │         └─ Context path (from WAR filename)
│         │      └─ Port number
│         └─ Server host
└─ Protocol
```

---

## 🆘 Need Help?

If you encounter issues:

1. **Check Tomcat is running**: `netstat -an | findstr :8080`
2. **Check database**: `mysql -u root -p banking_system -e "SELECT COUNT(*) FROM users;"`
3. **View logs**: Check `logs/application.log` and Tomcat's `logs/catalina.*.log`
4. **Test database connection**: Run `src/test/java` tests with `mvn test`

---

## 🎉 Success!

Once deployed, you can:
- Access the application at `http://localhost:8080/banking-system`
- Login as admin or user
- Manage accounts and transactions
- View color-coded transaction history (green incoming, red outgoing)
- Approve deposit requests

**Congratulations! Your banking system is now live!** 🎊
