@echo off
REM ================================================
REM Banking System - Quick Database Setup
REM ================================================
echo.
echo ================================================
echo Banking Management System
echo Database Setup Script
echo ================================================
echo.

REM Check if MySQL is in PATH
where mysql >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: MySQL not found in PATH!
    echo Please install MySQL or add it to your system PATH.
    echo.
    echo Common MySQL locations:
    echo   C:\Program Files\MySQL\MySQL Server 8.0\bin
    echo   C:\xampp\mysql\bin
    echo.
    pause
    exit /b 1
)

echo This script will:
echo  1. Create the banking_system database
echo  2. Create all tables, views, and triggers
echo  3. Create admin account (admin/virtusa@123)
echo  4. Set initial balance to Rs.100,000
echo.
echo ================================================
echo.

set /p confirm="Continue with database setup? (Y/N): "
if /i not "%confirm%"=="Y" (
    echo Setup cancelled.
    pause
    exit /b 0
)

echo.
echo ================================================
echo Running database setup...
echo ================================================
echo.
echo Please enter your MySQL root password when prompted.
echo.

REM Run the setup script
mysql -u root -p < database\setup-complete.sql

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ================================================
    echo SUCCESS! Database setup completed.
    echo ================================================
    echo.
    echo Next steps:
    echo  1. Update db.properties with your MySQL password
    echo  2. Run: mvn clean package
    echo  3. Run: run-embedded.bat
    echo  4. Open: http://localhost:8080/banking-system
    echo.
    echo Default admin credentials:
    echo   Username: admin
    echo   Password: virtusa@123
    echo ================================================
) else (
    echo.
    echo ================================================
    echo ERROR: Database setup failed!
    echo ================================================
    echo.
    echo Common issues:
    echo  - Wrong MySQL password
    echo  - MySQL server not running
    echo  - Insufficient privileges
    echo.
    echo Try running MySQL manually:
    echo   mysql -u root -p
    echo.
    echo Then run this script from MySQL:
    echo   source database/setup-complete.sql
    echo ================================================
)

echo.
pause
