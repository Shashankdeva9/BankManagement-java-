@echo off
REM Banking System - Run with Embedded Tomcat
REM No Tomcat installation required!

echo ============================================
echo Banking Management System
echo Starting Embedded Server...
echo ============================================
echo.

REM Always rebuild to ensure classes are up to date
echo [INFO] Building project...
call mvn clean compile
    
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Build failed
    pause
    exit /b 1
)

echo.
echo [INFO] Starting embedded Tomcat server...
echo.
echo This will start the application on:
echo http://localhost:8080/banking-system
echo.
echo Test page: http://localhost:8080/banking-system/test-servlets.jsp
echo.
echo Press Ctrl+C to stop the server
echo.
echo ============================================
echo.

REM Run the embedded server
echo Running server...
echo.
call mvn exec:java -Dexec.mainClass="com.bankingsystem.EmbeddedServer"

echo.
echo.
echo ============================================
echo Server has stopped
echo ============================================
pause
