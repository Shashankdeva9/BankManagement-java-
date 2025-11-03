@echo off
REM Banking Management System - Quick Setup Script for Windows
REM This script helps set up the database and build the project

echo ============================================
echo Banking Management System - Quick Setup
echo ============================================
echo.

REM Check if MySQL is installed
where mysql >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] MySQL is not installed or not in PATH
    echo Please install MySQL and add it to your system PATH
    pause
    exit /b 1
)

REM Check if Maven is installed
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Maven is not installed or not in PATH
    echo Please install Maven and add it to your system PATH
    pause
    exit /b 1
)

echo [INFO] All prerequisites found!
echo.

REM Get MySQL credentials
set /p MYSQL_USER="Enter MySQL username (default: root): " || set MYSQL_USER=root
set /p MYSQL_PASS="Enter MySQL password: "

echo.
echo ============================================
echo Step 1: Creating Database
echo ============================================

REM Create database
echo Creating banking_system database...
mysql -u %MYSQL_USER% -p%MYSQL_PASS% -e "CREATE DATABASE IF NOT EXISTS banking_system;"

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Failed to create database
    pause
    exit /b 1
)

echo [SUCCESS] Database created successfully!
echo.

REM Run schema
echo Running database schema...
mysql -u %MYSQL_USER% -p%MYSQL_PASS% banking_system < database\schema.sql

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Failed to run schema
    pause
    exit /b 1
)

echo [SUCCESS] Database schema created successfully!
echo.

REM Ask about sample data
set /p LOAD_SAMPLE="Do you want to load sample data? (Y/N): "
if /i "%LOAD_SAMPLE%"=="Y" (
    echo Loading sample data...
    mysql -u %MYSQL_USER% -p%MYSQL_PASS% banking_system < database\sample_data.sql
    echo [SUCCESS] Sample data loaded successfully!
    echo.
)

echo ============================================
echo Step 2: Configuring Database Connection
echo ============================================

REM Update db.properties
echo Updating database configuration...
(
echo # Database Configuration
echo db.url=jdbc:mysql://localhost:3306/banking_system?useSSL=false^&serverTimezone=UTC
echo db.username=%MYSQL_USER%
echo db.password=%MYSQL_PASS%
echo.
echo # Connection Pool Settings
echo db.initialSize=5
echo db.maxTotal=10
echo db.maxIdle=5
echo db.minIdle=2
) > src\main\resources\db.properties

echo [SUCCESS] Database configuration updated!
echo.

echo ============================================
echo Step 3: Building Project
echo ============================================

echo Running Maven build...
call mvn clean package

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Maven build failed
    pause
    exit /b 1
)

echo [SUCCESS] Project built successfully!
echo.

echo ============================================
echo Setup Complete!
echo ============================================
echo.
echo WAR file created at: target\banking-system.war
echo.
echo Next Steps:
echo 1. Deploy target\banking-system.war to Tomcat webapps folder
echo 2. Start Tomcat server
echo 3. Access http://localhost:8080/banking-system
echo.
echo Default Credentials:
echo   Admin: admin / admin123
echo   User:  john_doe / user123
echo.

pause
