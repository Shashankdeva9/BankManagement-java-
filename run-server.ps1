# Banking System - Run with Embedded Tomcat
# No Tomcat installation required!

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "Banking Management System" -ForegroundColor Cyan
Write-Host "Starting Embedded Server..." -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# Check if compiled
if (-Not (Test-Path "target\classes\com\bankingsystem\EmbeddedServer.class")) {
    Write-Host "[INFO] Building project..." -ForegroundColor Yellow
    mvn clean compile
    
    if ($LASTEXITCODE -ne 0) {
        Write-Host "[ERROR] Build failed" -ForegroundColor Red
        Read-Host "Press Enter to exit"
        exit 1
    }
    Write-Host ""
}

Write-Host "[INFO] Starting embedded Tomcat server..." -ForegroundColor Green
Write-Host ""
Write-Host "This will start the application on:" -ForegroundColor White
Write-Host "http://localhost:8080/banking-system" -ForegroundColor Yellow
Write-Host ""
Write-Host "Test page: http://localhost:8080/banking-system/test-servlets.jsp" -ForegroundColor Cyan
Write-Host ""
Write-Host "Default credentials:" -ForegroundColor White
Write-Host "  Admin: admin / virtusa@123" -ForegroundColor Yellow
Write-Host "  User:  john_doe / user123" -ForegroundColor Yellow
Write-Host ""
Write-Host "Press Ctrl+C to stop the server" -ForegroundColor Red
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# Run the server
mvn exec:java -D"exec.mainClass=com.bankingsystem.EmbeddedServer"

Write-Host ""
Write-Host ""
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "Server has stopped" -ForegroundColor Red
Write-Host "============================================" -ForegroundColor Cyan
Read-Host "Press Enter to exit"
