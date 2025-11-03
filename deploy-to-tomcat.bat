@echo off
REM Banking System - Tomcat Deployment Script
REM This script deploys the WAR file to Tomcat

echo ============================================
echo Banking System - Tomcat Deployment
echo ============================================
echo.

REM Check if WAR file exists
if not exist "target\banking-system.war" (
    echo [ERROR] WAR file not found!
    echo Please run 'mvn clean package' first
    pause
    exit /b 1
)

echo [INFO] WAR file found: target\banking-system.war
echo.

REM Ask for Tomcat installation path
set /p TOMCAT_HOME="Enter Tomcat installation path (e.g., C:\Program Files\Apache Software Foundation\Tomcat 9.0): "

REM Check if Tomcat directory exists
if not exist "%TOMCAT_HOME%" (
    echo [ERROR] Tomcat directory not found: %TOMCAT_HOME%
    echo Please check the path and try again
    pause
    exit /b 1
)

REM Check if webapps directory exists
if not exist "%TOMCAT_HOME%\webapps" (
    echo [ERROR] webapps directory not found in Tomcat installation
    pause
    exit /b 1
)

echo [INFO] Tomcat found at: %TOMCAT_HOME%
echo.

REM Stop Tomcat if running
echo Stopping Tomcat (if running)...
"%TOMCAT_HOME%\bin\shutdown.bat" 2>nul
timeout /t 5 /nobreak >nul

REM Remove old deployment
if exist "%TOMCAT_HOME%\webapps\banking-system.war" (
    echo Removing old WAR file...
    del "%TOMCAT_HOME%\webapps\banking-system.war"
)

if exist "%TOMCAT_HOME%\webapps\banking-system" (
    echo Removing old deployment directory...
    rmdir /s /q "%TOMCAT_HOME%\webapps\banking-system"
)

REM Copy new WAR file
echo Copying new WAR file to Tomcat webapps...
copy "target\banking-system.war" "%TOMCAT_HOME%\webapps\"

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Failed to copy WAR file
    pause
    exit /b 1
)

echo [SUCCESS] WAR file copied successfully!
echo.

REM Start Tomcat
echo Starting Tomcat...
start "" "%TOMCAT_HOME%\bin\startup.bat"

echo.
echo ============================================
echo Deployment Complete!
echo ============================================
echo.
echo Tomcat is starting up...
echo Wait 10-20 seconds for deployment to complete
echo.
echo Then access your application at:
echo http://localhost:8080/banking-system
echo.
echo To view logs:
echo %TOMCAT_HOME%\logs\catalina.out
echo.
echo To stop Tomcat:
echo %TOMCAT_HOME%\bin\shutdown.bat
echo.

pause
