@echo off
REM Create Admin Account Script

echo ============================================
echo Creating Admin Account
echo ============================================
echo.
echo Username: admin
echo Password: virtusa@123
echo.
echo Enter your MySQL root password when prompted:
echo.

mysql -u root -p banking_system < database\create-admin.sql

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ============================================
    echo Admin account created successfully!
    echo ============================================
    echo.
    echo You can now login with:
    echo   Username: admin
    echo   Password: virtusa@123
    echo.
) else (
    echo.
    echo [ERROR] Failed to create admin account
    echo Please check your MySQL connection
    echo.
)

pause
