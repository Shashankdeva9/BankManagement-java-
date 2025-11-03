@echo off
REM Fix Admin Password Script

echo ============================================
echo Fixing Admin Password Hash
echo ============================================
echo.
echo This will update the password hash for admin
echo Password: virtusa@123
echo.
echo Enter your MySQL root password when prompted:
echo.

mysql -u root -p banking_system < database\fix-admin-password.sql

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ============================================
    echo Password updated successfully!
    echo ============================================
    echo.
    echo You can now login with:
    echo   Username: admin
    echo   Password: virtusa@123
    echo.
) else (
    echo.
    echo [ERROR] Failed to update password
    echo Please check your MySQL connection
    echo.
)

pause
