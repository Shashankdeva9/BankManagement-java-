# Banking System - Quick Start Guide

## 🎯 Easiest Way to Run (No Tomcat Installation Required)

### Step 1: Ensure Database is Ready
```powershell
mysql -u root -p -e "SHOW DATABASES LIKE 'banking_system';"
```
If database doesn't exist, run:
```powershell
.\setup.bat
```

### Step 2: Update Database Credentials
Edit `src\main\resources\db.properties`:
- Set your MySQL username
- Set your MySQL password

### Step 3: Run the Application
Double-click: **`run-embedded.bat`**

OR run in PowerShell:
```powershell
.\run-embedded.bat
```

### Step 4: Access the Application
Open browser: `http://localhost:8080/banking-system`

### Step 5: Login
- **Admin:** `admin` / `admin123`
- **User:** `john_doe` / `user123`

---

## 📚 What Each File Does

### Setup & Deployment Scripts:
- **`setup.bat`** - Sets up database (run once)
- **`run-embedded.bat`** - Runs app without Tomcat (easiest)
- **`deploy-to-tomcat.bat`** - Deploys to installed Tomcat

### Documentation:
- **`README.md`** - Project overview
- **`DEPLOYMENT_GUIDE.md`** - Detailed deployment instructions (read this!)
- **`SETUP_GUIDE.md`** - Database setup guide
- **`PROJECT_SUMMARY.md`** - Complete feature list
- **`FEATURE_CHECKLIST.md`** - All implemented features

### Application Files:
- **`pom.xml`** - Maven configuration
- **`src/`** - Source code (Java, JSP, CSS)
- **`database/`** - SQL scripts
- **`target/`** - Compiled files (after mvn package)

---

## 🔧 Common Commands

### Build Project:
```powershell
mvn clean package
```

### Run Tests:
```powershell
mvn test
```

### Run Embedded Server:
```powershell
.\run-embedded.bat
```

### Deploy to Tomcat:
```powershell
.\deploy-to-tomcat.bat
```

---

## 🆘 Troubleshooting

### Application won't start:
1. Check MySQL is running: `Get-Service MySQL*`
2. Verify database exists: `mysql -u root -p -e "USE banking_system;"`
3. Check db.properties has correct credentials

### Port 8080 in use:
```powershell
# Find process using port 8080
netstat -ano | findstr :8080

# Kill the process (replace PID)
taskkill /PID <PID> /F
```

### Database connection error:
1. Open `src\main\resources\db.properties`
2. Update username and password
3. Rebuild: `mvn clean package`

---

## 🎉 You're All Set!

Your banking management system includes:
- ✅ User and Admin dashboards
- ✅ Money transfers between accounts
- ✅ Deposit request workflow (user requests, admin approves)
- ✅ Transaction history with pagination (10 per page)
- ✅ Color-coded transactions (🟢 green incoming, 🔴 red outgoing)
- ✅ Complete logging system
- ✅ Professional UI

**Enjoy your banking system!** 🏦
